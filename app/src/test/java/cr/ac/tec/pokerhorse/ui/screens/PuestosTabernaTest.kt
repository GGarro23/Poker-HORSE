package cr.ac.tec.pokerhorse.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PuestosTabernaTest {
    @Test
    fun posicionesUnicasYDentroDelEscenario() {
        for (rivales in 1..7) {
            val puestos = puestosRivales(rivales)
            assertEquals(rivales, puestos.size)
            assertEquals(rivales, puestos.toSet().size)
            puestos.forEach {
                assertTrue(it.x >= 0 && it.y >= 0 && it.x + it.w <= 720 && it.y + it.h <= 284)
                assertTrue(it.cx >= 0 && it.cy >= 0 && it.cx + it.cw <= 720 && it.cy + it.ch <= 284)
            }
        }
    }
}
