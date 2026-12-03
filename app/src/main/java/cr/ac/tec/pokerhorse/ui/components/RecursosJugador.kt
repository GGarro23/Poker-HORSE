package cr.ac.tec.pokerhorse.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import cr.ac.tec.pokerhorse.application.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cr.ac.tec.pokerhorse.R
import cr.ac.tec.pokerhorse.core.domain.JugadorId
import cr.ac.tec.pokerhorse.core.engine.VistaParticipante

internal data class Retrato(val nombre: String, val recurso: Int)

internal fun retratoPersonaje(personaje: Personaje): Retrato = Retrato(
    personaje.nombre,
    when (personaje) {
        Personaje.CABALLERO -> R.drawable.avatar_knight
        Personaje.RANA -> R.drawable.avatar_frog
        Personaje.OSO -> R.drawable.avatar_bear
        Personaje.MYCO -> R.drawable.avatar_myco
        Personaje.MAGO -> R.drawable.avatar_wizard
        Personaje.GATA -> R.drawable.avatar_cat
        Personaje.ELFO -> R.drawable.avatar_elf
        Personaje.ENT -> R.drawable.avatar_ent
    }
)

internal fun retratoJugador(id: JugadorId): Retrato =
    retratoPersonaje(Personaje.entries[id.identificador % Personaje.entries.size])

/** Contexto visual de la mesa; nunca incluye información privada. */
internal val LocalPerfilesMesa = staticCompositionLocalOf<PerfilesMesa> { emptyMap() }

@Composable
internal fun retratoEnMesa(id: JugadorId): Retrato =
    LocalPerfilesMesa.current[id]?.let { retratoPersonaje(it.personaje) } ?: retratoJugador(id)

/** Mismo nombre visible en mesa, resultados y clasificación final. */
@Composable
internal fun nombreEnMesa(jugador: VistaParticipante): String {
    val perfil = LocalPerfilesMesa.current[jugador.id]
    return if (perfil == null || (perfil.bot == false && jugador.nombre != "Jugador"))
        jugador.nombre else retratoEnMesa(jugador.id).nombre
}

internal fun recursoFicha(cantidad: Long): Int = when {
    cantidad >= 500L -> R.drawable.chip_500
    cantidad >= 100L -> R.drawable.chip_100
    cantidad >= 25L -> R.drawable.chip_25
    cantidad >= 5L -> R.drawable.chip_5
    else -> R.drawable.chip_1
}

/** Icono representativo, no un cálculo de denominaciones físicas. El texto da el valor exacto. */
@Composable
fun FichaVisual(cantidad: Long, modifier: Modifier = Modifier.size(16.dp)) {
    PixelSprite(recursoFicha(cantidad), modifier)
}
