package cr.ac.tec.pokerhorse.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MedidasTabernaTest {
    @Test
    fun escenaConservaProporcionYNoExcedeLaVentana() {
        val tamanos = listOf(
            640f to 260f, 640f to 300f, 720f to 330f, 840f to 360f,
            1000f to 600f, 1280f to 720f, 2560f to 1080f
        )
        for ((ancho, alto) in tamanos) {
            val m = medidasTaberna(ancho, alto)
            assertTrue(m.escala > 0f)
            assertTrue(m.anchoEscena <= ancho + 0.01f)
            assertTrue(m.altoEscena + m.altoHud <= alto + 0.01f)
            assertTrue(m.altoHud >= 50f)
            assertEquals(720f / 284f, m.anchoEscena / m.altoEscena, 0.001f)
        }
    }

    @Test
    fun escalaAumentaEnVentanasProporcionales() {
        val pequena = medidasTaberna(720f, 360f)
        val grande = medidasTaberna(1440f, 720f)
        assertEquals(2f * pequena.escala, grande.escala, 0.001f)
    }

    @Test
    fun ventanasReducidasYFuentesGrandesTienenAlternativa() {
        assertTrue(puedeMostrarTaberna(640f, 260f, 1f))
        assertTrue(puedeMostrarTaberna(840f, 360f, 1f))
        assertFalse(puedeMostrarTaberna(360f, 720f, 1f))
        assertFalse(puedeMostrarTaberna(320f, 180f, 1f))
        assertFalse(puedeMostrarTaberna(840f, 360f, 1.5f))
        val minima = medidasTaberna(0f, 0f)
        assertEquals(0f, minima.escala, 0f)
        assertEquals(0f, minima.altoHud, 0f)
    }
}
