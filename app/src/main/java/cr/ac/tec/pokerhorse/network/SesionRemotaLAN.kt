package cr.ac.tec.pokerhorse.network

import cr.ac.tec.pokerhorse.application.*
import cr.ac.tec.pokerhorse.core.domain.Accion
import cr.ac.tec.pokerhorse.core.engine.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.net.InetSocketAddress
import java.net.Socket
import java.io.IOException

class SesionRemotaLAN private constructor(
    private val canal: CanalLAN, inicial: VistaVersionada, perfilesIniciales: PerfilesMesa
) : SesionConPerfiles, AutoCloseable {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _vista = MutableStateFlow(inicial)
    override val vista = _vista.asStateFlow()
    private val _perfiles = MutableStateFlow(perfilesIniciales)
    override val perfiles = _perfiles.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    private val mutex = Mutex()
    private val pendientes = java.util.concurrent.ConcurrentHashMap<Long, CompletableDeferred<RespuestaComando>>()
    private var secuencia = 0L

    init {
        scope.launch {
            try {
                while (isActive) {
                    val j = canal.recibir() ?: throw IOException("El anfitrión cerró la conexión")
                    when (j.getString("tipo")) {
                        "ESTADO" -> {
                            _perfiles.value = ProtocoloLAN.perfiles(j)
                            _vista.value = ProtocoloLAN.vista(j)
                        }
                        "RESPUESTA" -> pendientes[j.getLong("id")]?.complete(ProtocoloLAN.respuesta(j))
                        "ERROR" -> throw IOException(j.getString("mensaje"))
                    }
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Conexión perdida"
            } finally {
                pendientes.values.forEach { it.completeExceptionally(IOException("Conexión cerrada")) }
                runCatching { canal.close() }
            }
        }
    }
    private suspend fun solicitar(tipo: String, revision: Long, accion: Accion?): RespuestaComando =
        mutex.withLock {
            check(_error.value == null) { _error.value ?: "Conexión cerrada" }
            val id = ++secuencia
            val pendiente = CompletableDeferred<RespuestaComando>()
            pendientes[id] = pendiente
            try {
                withContext(Dispatchers.IO) {
                    canal.enviar(ProtocoloLAN.objeto("tipo" to tipo, "id" to id,
                        "revision" to revision, "accion" to accion?.let(ProtocoloLAN::accion)))
                }
                withTimeout(15000) { pendiente.await() }
            } finally { pendientes.remove(id) }
        }

    override suspend fun aplicar(revision: Long, accion: Accion) = solicitar("ACCION", revision, accion)
    override suspend fun siguienteMano(revision: Long) = solicitar("SIGUIENTE", revision, null)
    override suspend fun avanzarAutomaticos() = Unit

    override fun close() {
        runCatching { canal.close() }
        scope.cancel()
    }

    companion object {
        suspend fun conectar(ip: String, nombre: String, puerto: Int = 5000,
                             personaje: Personaje = Personaje.CABALLERO): SesionRemotaLAN =
            withContext(Dispatchers.IO) {
                val socket = Socket()
                try {
                    socket.connect(InetSocketAddress(ip, puerto), 5000)
                    socket.soTimeout = 120000
                    val canal = CanalLAN(socket)
                    canal.enviar(ProtocoloLAN.objeto("tipo" to "UNIRSE", "version" to ProtocoloLAN.VERSION,
                        "nombre" to nombre, "personaje" to personaje.name))
                    while (true) {
                        val j = canal.recibir() ?: throw IOException("Sala cerrada")
                        when (j.getString("tipo")) {
                            "ESTADO" -> {
                                socket.soTimeout = 0
                                return@withContext SesionRemotaLAN(canal, ProtocoloLAN.vista(j), ProtocoloLAN.perfiles(j))
                            }
                            "ERROR" -> throw IOException(j.getString("mensaje"))
                        }
                    }
                    error("Sin estado inicial")
                } catch (e: Exception) {
                    runCatching { socket.close() }
                    throw e
                }
            }
    }
}
