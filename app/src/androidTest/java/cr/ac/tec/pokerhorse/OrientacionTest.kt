package cr.ac.tec.pokerhorse

import android.content.ComponentName
import android.content.pm.ActivityInfo
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test

class OrientacionTest {
    @Suppress("DEPRECATION")
    @Test fun manifestNoBloqueaOrientacion() {
        val contexto = InstrumentationRegistry.getInstrumentation().targetContext
        val actividad = contexto.packageManager.getActivityInfo(
            ComponentName(contexto, MainActivity::class.java), 0)
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED, actividad.screenOrientation)
    }
}
