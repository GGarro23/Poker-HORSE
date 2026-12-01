package cr.ac.tec.pokerhorse.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cr.ac.tec.pokerhorse.R
import cr.ac.tec.pokerhorse.core.domain.Carta
import cr.ac.tec.pokerhorse.core.domain.Palo

// Orden de menor a mayor, según Rango.valor (2..14). Referencias estáticas a R.
private val picas = intArrayOf(
    R.drawable.card_spades_2, R.drawable.card_spades_3, R.drawable.card_spades_4,
    R.drawable.card_spades_5, R.drawable.card_spades_6, R.drawable.card_spades_7,
    R.drawable.card_spades_8, R.drawable.card_spades_9, R.drawable.card_spades_10,
    R.drawable.card_spades_j, R.drawable.card_spades_q, R.drawable.card_spades_k,
    R.drawable.card_spades_a,
)
private val corazones = intArrayOf(
    R.drawable.card_hearts_2, R.drawable.card_hearts_3, R.drawable.card_hearts_4,
    R.drawable.card_hearts_5, R.drawable.card_hearts_6, R.drawable.card_hearts_7,
    R.drawable.card_hearts_8, R.drawable.card_hearts_9, R.drawable.card_hearts_10,
    R.drawable.card_hearts_j, R.drawable.card_hearts_q, R.drawable.card_hearts_k,
    R.drawable.card_hearts_a,
)
private val treboles = intArrayOf(
    R.drawable.card_clubs_2, R.drawable.card_clubs_3, R.drawable.card_clubs_4,
    R.drawable.card_clubs_5, R.drawable.card_clubs_6, R.drawable.card_clubs_7,
    R.drawable.card_clubs_8, R.drawable.card_clubs_9, R.drawable.card_clubs_10,
    R.drawable.card_clubs_j, R.drawable.card_clubs_q, R.drawable.card_clubs_k,
    R.drawable.card_clubs_a,
)
private val diamantes = intArrayOf(
    R.drawable.card_diamonds_2, R.drawable.card_diamonds_3, R.drawable.card_diamonds_4,
    R.drawable.card_diamonds_5, R.drawable.card_diamonds_6, R.drawable.card_diamonds_7,
    R.drawable.card_diamonds_8, R.drawable.card_diamonds_9, R.drawable.card_diamonds_10,
    R.drawable.card_diamonds_j, R.drawable.card_diamonds_q, R.drawable.card_diamonds_k,
    R.drawable.card_diamonds_a,
)

internal fun recursoCarta(carta: Carta?): Int {
    if (carta == null) return R.drawable.card_back
    val recursos = when (carta.palo) {
        Palo.PICA -> picas
        Palo.CORAZON -> corazones
        Palo.TREBOL -> treboles
        Palo.DIAMANTE -> diamantes
    }
    return recursos[carta.rango.valor - 2]
}

/** null significa una carta oculta: no se consulta información privada del motor. */
@Composable
fun CartaVisual(carta: Carta?, modifier: Modifier = Modifier.size(30.dp, 45.dp)) {
    PixelSprite(
        recurso = recursoCarta(carta),
        modifier = modifier,
        descripcion = carta?.let { "${it.rango.name} de ${it.palo.name}" } ?: "Carta oculta"
    )
}
