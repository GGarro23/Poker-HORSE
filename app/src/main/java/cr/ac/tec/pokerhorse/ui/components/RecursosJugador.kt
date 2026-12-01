package cr.ac.tec.pokerhorse.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cr.ac.tec.pokerhorse.R
import cr.ac.tec.pokerhorse.core.domain.JugadorId

internal data class Retrato(val nombre: String, val recurso: Int)

private val retratos = listOf(
    Retrato("Sir Gabriel", R.drawable.avatar_knight),
    Retrato("Sir Croak", R.drawable.avatar_frog),
    Retrato("Björn", R.drawable.avatar_bear),
    Retrato("Myco", R.drawable.avatar_myco),
    Retrato("Aldric", R.drawable.avatar_wizard),
    Retrato("Lady Nails", R.drawable.avatar_cat),
    Retrato("Elrion", R.drawable.avatar_elf),
    Retrato("Rootwick", R.drawable.avatar_ent)
)

// En sesión local los IDs 0..7 son estables durante todas las variantes.
// En LAN se podrá sustituir esta elección visual por un ID de retrato acordado.
internal fun retratoJugador(id: JugadorId): Retrato =
    retratos[id.identificador % retratos.size]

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
