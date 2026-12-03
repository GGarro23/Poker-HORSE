package cr.ac.tec.pokerhorse.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cr.ac.tec.pokerhorse.application.*
import cr.ac.tec.pokerhorse.core.domain.*
import cr.ac.tec.pokerhorse.core.engine.RespuestaComando
import cr.ac.tec.pokerhorse.network.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class PartidaViewModel : ViewModel() {
    private var recursoLAN: AutoCloseable? = null
    private var sesion: SesionPartida? = null
    private var observacion: Job? = null
    private var operacion: Job? = null
    private val _estado = MutableStateFlow(PartidaUiState())
    val estado = _estado.asStateFlow()
    private val _personaje = MutableStateFlow(Personaje.CABALLERO)
    val personaje = _personaje.asStateFlow()

    fun elegirPersonaje(personaje: Personaje) { _personaje.value = personaje }

    fun configurarLAN() { _estado.value = PartidaUiState(Pantalla.LAN) }

    fun configurar() { _estado.value = PartidaUiState(Pantalla.CONFIGURACION) }

    fun iniciar(config: ConfiguracionPartida, nombre: String) = ejecutar {
        val local = withContext(Dispatchers.Default) { SesionLocal.crear(config, nombre, personaje = _personaje.value) }
        instalar(local)
        withContext(Dispatchers.Default) { local.avanzarAutomaticos() }
    }

    fun alojar(config: ConfiguracionPartida, nombre: String, humanos: Int) = ejecutar {
        val host = withContext(Dispatchers.IO) { AnfitrionLAN(config, nombre, humanos, personaje = _personaje.value) }
        recursoLAN = host
        try {
            instalar(withTimeout(120000) { host.esperarPartida() })
        } catch (e: Exception) {
            host.close()
            recursoLAN = null
            if (e is TimeoutCancellationException) error("No llegaron todos los jugadores")
            throw e
        }
    }

    fun unir(ip: String, nombre: String) = ejecutar {
        val remota = SesionRemotaLAN.conectar(ip, nombre, personaje = _personaje.value)
        recursoLAN = remota
        instalar(remota)
        viewModelScope.launch {
            remota.error.filterNotNull().first().let { mensaje ->
                if (sesion === remota) _estado.update { it.copy(error = mensaje) }
            }
        }
    }

    private fun instalar(actual: SesionConPerfiles) {
        sesion = actual
        val inicial = actual.vista.value
        _estado.value = PartidaUiState(
            if (inicial.vista.partidaFinalizada) Pantalla.FIN else Pantalla.MESA,
            inicial, true, perfiles = actual.perfiles.value
        )
        observacion?.cancel()
        observacion = viewModelScope.launch {
            combine(actual.vista, actual.perfiles) { v, perfiles -> v to perfiles }
                .collect { (v, perfiles) ->
                    _estado.update {
                        it.copy(
                            pantalla = if (v.vista.partidaFinalizada) Pantalla.FIN else Pantalla.MESA,
                            mesa = v, perfiles = perfiles
                        )
                    }
                }
        }
    }

    fun actuar(revision: Long, accion: Accion) = ejecutar {
        val actual = sesion ?: return@ejecutar
        val respuesta = withContext(Dispatchers.Default) { actual.aplicar(revision, accion) }
        if (procesar(respuesta)) withContext(Dispatchers.Default) { actual.avanzarAutomaticos() }
    }

    fun siguiente(revision: Long) = ejecutar {
        val actual = sesion ?: return@ejecutar
        val respuesta = withContext(Dispatchers.Default) { actual.siguienteMano(revision) }
        if (procesar(respuesta)) withContext(Dispatchers.Default) { actual.avanzarAutomaticos() }
    }

    private fun procesar(respuesta: RespuestaComando): Boolean {
        _estado.update { it.copy(mesa = sesion?.vista?.value) }
        return when (respuesta) {
            is RespuestaComando.Aceptado -> true
            is RespuestaComando.Rechazado -> {
                _estado.update {
                    if (respuesta.error == ErrorDominio.PARTIDA_FINALIZADA)
                        it.copy(pantalla = Pantalla.FIN)
                    else it.copy(error = respuesta.error.name)
                }
                false
            }
            RespuestaComando.RevisionObsoleta -> {
                _estado.update { it.copy(error = "La mesa cambió. Intentá de nuevo.") }
                false
            }
        }
    }

    fun reintentarBots() = ejecutar {
        val actual = sesion ?: return@ejecutar
        withContext(Dispatchers.Default) { actual.avanzarAutomaticos() }
    }

    fun menu() {
        if (_estado.value.procesando) return
        observacion?.cancel()
        recursoLAN?.close()
        recursoLAN = null
        sesion = null
        _estado.value = PartidaUiState()
    }

    override fun onCleared() {
        recursoLAN?.close()
        super.onCleared()
    }

    private fun ejecutar(bloque: suspend () -> Unit) {
        if (_estado.value.procesando) return
        _estado.update { it.copy(procesando = true, error = null) }
        operacion = viewModelScope.launch {
            try { bloque() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { _estado.update { it.copy(error = e.message ?: "Error inesperado") } }
            finally { _estado.update { it.copy(procesando = false, mesa = sesion?.vista?.value) } }
        }
    }
}
