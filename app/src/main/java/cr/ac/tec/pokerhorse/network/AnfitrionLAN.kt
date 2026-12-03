package cr.ac.tec.pokerhorse.network

import cr.ac.tec.pokerhorse.application.*
import cr.ac.tec.pokerhorse.core.bots.BotBasico
import cr.ac.tec.pokerhorse.core.domain.*
import cr.ac.tec.pokerhorse.core.engine.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ConcurrentHashMap

/** Una sala por anfitrión; los asientos se asignan en el servidor. */
class AnfitrionLAN(
    private val config: ConfiguracionPartida,
    private val nombre: String,
    private val humanos: Int,
    puerto: Int = 5000,
    personaje: Personaje = Personaje.CABALLERO,
    private val mazoInicial: Mazo? = null
) : AutoCloseable {
    init { require(humanos in 1..config.cantidadJugadores); require(nombre.isNotBlank()) }
    private val servidor = ServerSocket(puerto)
    val puerto: Int get() = servidor.localPort
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val lock = Any()
    private val conexiones = ConcurrentHashMap.newKeySet<Socket>()
    private val jugadores = linkedMapOf<JugadorId, Pair<String, CanalLAN>>()
    private val elecciones = mutableMapOf(JugadorId(0) to personaje)
    private val perfilesHost = MutableStateFlow<PerfilesMesa>(emptyMap())
    private val bots = mutableMapOf<JugadorId, BotBasico>()
    private val listo = CompletableDeferred<SesionConPerfiles>()
    private var autoridad: SesionAutoritativa? = null
    private var estadoHost: MutableStateFlow<VistaVersionada>? = null
    private var cerrado = false
    private var trabajoBots: Job? = null
    private val host = JugadorId(0)

    init {
        scope.launch {
            try {
                while (isActive) {
                    val socket = servidor.accept()
                    synchronized(lock) {
                        if (cerrado) socket.close()
                        else {
                            conexiones.add(socket)
                            scope.launch { atender(socket) }
                        }
                    }
                }
            } catch (e: Exception) {
                if (isActive) { listo.completeExceptionally(e); close() }
            }
        }
        synchronized(lock) { iniciarSiCompleta() }
    }

    suspend fun esperarPartida(): SesionConPerfiles = listo.await()

    private fun iniciarSiCompleta() {
        if (cerrado || autoridad != null || jugadores.size != humanos - 1) return
        val nombres = listOf(nombre) + (1 until config.cantidadJugadores).map {
            jugadores[JugadorId(it)]?.first ?: "Bot $it"
        }
        val motor = MotorDeJuego()
        // Inyección opcional de mazo para pruebas reproducibles de extremo a extremo.
        val inicial = mazoInicial?.let { motor.iniciar(config, nombres, it) }
            ?: motor.iniciar(config, nombres)
        val a = SesionAutoritativa(motor, inicial, host)
        autoridad = a
        for (i in humanos until config.cantidadJugadores) bots[JugadorId(i)] = BotBasico()
        val flujo = MutableStateFlow(a.vista(host))
        estadoHost = flujo
        perfilesHost.value = asignarPerfiles(config.cantidadJugadores, elecciones)
        listo.complete(object : SesionConPerfiles {
            override val perfiles = perfilesHost.asStateFlow()
            override val vista = flujo.asStateFlow()
            override suspend fun aplicar(revision: Long, accion: Accion) =
                withContext(Dispatchers.IO) { synchronized(lock) { ejecutar(host, revision, accion) } }
            override suspend fun siguienteMano(revision: Long) =
                withContext(Dispatchers.IO) { synchronized(lock) { ejecutar(host, revision, null) } }
            override suspend fun avanzarAutomaticos() = Unit
        })
        publicar()
        programarBots()
    }

    private fun atender(socket: Socket) {
        var id: JugadorId? = null
        var canal: CanalLAN? = null
        try {
            socket.soTimeout = 10000
            val c = CanalLAN(socket)
            canal = c
            val saludo = c.recibir() ?: return
            require(saludo.getString("tipo") == "UNIRSE")
            require(saludo.getInt("version") == ProtocoloLAN.VERSION) { "Protocolo incompatible" }
            val personajeRemoto = Personaje.valueOf(saludo.getString("personaje"))
            val nombreRemoto = saludo.getString("nombre").trim()
            require(nombreRemoto.isNotEmpty() && nombreRemoto.length <= 40)
            socket.soTimeout = 0
            synchronized(lock) {
                check(!cerrado && autoridad == null && jugadores.size < humanos - 1) { "Sala llena o iniciada" }
                val asiento = (1 until humanos).map(::JugadorId).first { it !in jugadores }
                id = asiento
                jugadores[asiento] = nombreRemoto to c
                elecciones[asiento] = personajeRemoto
                c.enviar(ProtocoloLAN.objeto("tipo" to "BIENVENIDA", "id" to asiento.identificador))
                iniciarSiCompleta()
            }
            while (true) {
                val j = c.recibir() ?: break
                synchronized(lock) {
                    val jugador = checkNotNull(id)
                    val tipo = j.getString("tipo")
                    if (tipo == "SALIR") return
                    require(tipo == "ACCION" || tipo == "SIGUIENTE")
                    val respuesta = ejecutar(jugador, j.getLong("revision"),
                        if (tipo == "ACCION") ProtocoloLAN.accion(j.getJSONObject("accion")) else null)
                    c.enviar(ProtocoloLAN.respuesta(j.getLong("id"), respuesta))
                }
            }
        } catch (e: Exception) {
            runCatching { canal?.enviar(ProtocoloLAN.objeto("tipo" to "ERROR", "mensaje" to (e.message ?: "Error de conexión"))) }
        } finally {
            runCatching { socket.close() }
            conexiones.remove(socket)
            synchronized(lock) {
                id?.let { jugador ->
                    jugadores.remove(jugador)
                    if (!cerrado && autoridad != null) {
                        bots[jugador] = BotBasico()
                        val anterior = perfilesHost.value.getValue(jugador)
                        perfilesHost.value = perfilesHost.value + (jugador to anterior.copy(bot = true))
                        publicar()
                        programarBots()
                    } else if (autoridad == null) {
                        elecciones.remove(jugador)
                    }
                }
            }
        }
    }

    private fun ejecutar(id: JugadorId, revision: Long, accion: Accion?): RespuestaComando {
        check(!cerrado) { "Sala cerrada" }
        val a = checkNotNull(autoridad) { "La partida todavía no empezó" }
        val r = if (accion == null) a.siguienteMano(id, revision) else a.aplicar(id, revision, accion)
        publicar()
        programarBots()
        return r
    }

    private fun publicar() {
        val a = checkNotNull(autoridad)
        estadoHost?.value = a.vista(host)
        jugadores.toList().forEach { (id, par) ->
            try { par.second.enviar(ProtocoloLAN.vista(a.vista(id), perfilesHost.value)) }
            catch (_: Exception) { runCatching { par.second.close() } }
        }
    }

    private fun programarBots() {
        if (cerrado || trabajoBots?.isActive == true) return
        trabajoBots = scope.launch {
            while (isActive) {
                delay(300)
                synchronized(lock) {
                    val a = autoridad
                    val turno = a?.vista(host)?.vista?.turno
                    val bot = turno?.let { bots[it] }
                    if (cerrado || a == null || turno == null || bot == null) {
                        trabajoBots = null
                        return@launch
                    }
                    val v = a.vista(turno)
                    val accion = bot.decidir(v.vista)
                    if (accion == null || a.aplicar(turno, v.revision, accion) !is RespuestaComando.Aceptado) {
                        trabajoBots = null
                        return@launch
                    }
                    publicar()
                }
            }
        }
    }

    override fun close() {
        // Cerrar sockets antes del lock: desbloquea lectores y escritores.
        runCatching { servidor.close() }
        conexiones.forEach { runCatching { it.close() } }
        synchronized(lock) {
            cerrado = true
            conexiones.forEach { runCatching { it.close() } }
            listo.cancel()
            scope.cancel()
        }
    }
}
