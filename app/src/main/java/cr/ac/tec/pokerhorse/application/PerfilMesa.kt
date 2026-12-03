package cr.ac.tec.pokerhorse.application

import cr.ac.tec.pokerhorse.core.domain.JugadorId
import kotlinx.coroutines.flow.StateFlow

/** Identificadores estables del protocolo; los recursos Android se resuelven en UI. */
enum class Personaje(val nombre: String) {
    CABALLERO("Sir Gabriel"),
    RANA("Sir Croak"),
    OSO("Björn"),
    MYCO("Myco"),
    MAGO("Aldric"),
    GATA("Lady Nails"),
    ELFO("Elrion"),
    ENT("Rootwick")
}

/** Información pública de presentación, independiente del motor y sus cartas. */
data class PerfilJugador(val personaje: Personaje, val bot: Boolean)

typealias PerfilesMesa = Map<JugadorId, PerfilJugador>

/** Extensión de la sesión para no modificar el contrato del motor ni el puerto base. */
interface SesionConPerfiles : SesionPartida {
    val perfiles: StateFlow<PerfilesMesa>
}

/** Los humanos eligen libremente; los bots reciben retratos libres y estables. */
internal fun asignarPerfiles(cantidad: Int, humanos: Map<JugadorId, Personaje>): PerfilesMesa {
    require(cantidad in 2..Personaje.entries.size)
    require(humanos.keys.all { it.identificador in 0 until cantidad })
    val disponibles = Personaje.entries.filterNot { it in humanos.values }.iterator()
    return (0 until cantidad).associate { asiento ->
        val id = JugadorId(asiento)
        val elegido = humanos[id]
        id to if (elegido != null) PerfilJugador(elegido, false)
        else PerfilJugador(disponibles.next(), true)
    }
}

/** La ausencia de metadatos no convierte un turno humano en uno de bot. */
internal fun PerfilesMesa.esTurnoBot(turno: JugadorId?): Boolean =
    turno?.let { this[it]?.bot } == true
