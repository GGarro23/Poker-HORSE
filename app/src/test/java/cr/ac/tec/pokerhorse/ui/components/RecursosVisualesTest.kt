package cr.ac.tec.pokerhorse.ui.components

import cr.ac.tec.pokerhorse.R
import cr.ac.tec.pokerhorse.core.domain.Carta
import cr.ac.tec.pokerhorse.core.domain.JugadorId
import cr.ac.tec.pokerhorse.core.domain.Palo
import cr.ac.tec.pokerhorse.core.domain.Rango
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class RecursosVisualesTest {
    @Test
    fun barajaCompletaYReverso() {
        val caras = Palo.entries.flatMap { palo ->
            Rango.entries.map { rango -> recursoCarta(Carta(palo, rango)) }
        }
        assertEquals(52, caras.size)
        assertEquals(52, caras.toSet().size)
        assertFalse(recursoCarta(null) in caras)
        assertEquals(R.drawable.card_back, recursoCarta(null))
        assertEquals(R.drawable.card_spades_a, recursoCarta(Carta(Palo.PICA, Rango.AS)))
        assertEquals(R.drawable.card_hearts_10, recursoCarta(Carta(Palo.CORAZON, Rango.DIEZ)))
        assertEquals(R.drawable.card_clubs_k, recursoCarta(Carta(Palo.TREBOL, Rango.REY)))
        assertEquals(R.drawable.card_diamonds_2, recursoCarta(Carta(Palo.DIAMANTE, Rango.DOS)))
    }

    @Test
    fun retratosEstablesYDistintos() {
        assertEquals(8, (0..7).map { retratoJugador(JugadorId(it)).recurso }.toSet().size)
        assertEquals(R.drawable.avatar_knight, retratoJugador(JugadorId(0)).recurso)
        assertEquals(R.drawable.avatar_frog, retratoJugador(JugadorId(1)).recurso)
    }

    @Test
    fun fichaRepresentativaPorDenominacion() {
        assertEquals(R.drawable.chip_1, recursoFicha(4))
        assertEquals(R.drawable.chip_5, recursoFicha(10))
        assertEquals(R.drawable.chip_25, recursoFicha(99))
        assertEquals(R.drawable.chip_100, recursoFicha(499))
        assertEquals(R.drawable.chip_500, recursoFicha(1000))
    }
}
