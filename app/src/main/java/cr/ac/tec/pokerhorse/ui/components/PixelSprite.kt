package cr.ac.tec.pokerhorse.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt

/** Dibuja un PNG sin interpolar colores y conserva su proporción original. */
@Composable
fun PixelSprite(
    recurso: Int,
    modifier: Modifier = Modifier,
    descripcion: String? = null,
    llenar: Boolean = false,
    altoFuente: Int? = null
) {
    val bitmap = ImageBitmap.imageResource(id = recurso)
    val accesibilidad = if (descripcion == null) Modifier else Modifier.semantics {
        contentDescription = descripcion
    }
    Canvas(modifier.then(accesibilidad).clipToBounds()) {
        // Permite mostrar un recorte nativo del fondo sin escalarlo de manera independiente.
        val hFuente = altoFuente?.coerceIn(1, bitmap.height) ?: bitmap.height
        val sx = size.width / bitmap.width
        val sy = size.height / hFuente
        val escala = if (llenar) maxOf(sx, sy) else minOf(sx, sy)
        val ancho = (bitmap.width * escala).roundToInt()
        val alto = (hFuente * escala).roundToInt()
        if (ancho > 0 && alto > 0) {
            drawImage(
                image = bitmap,
                srcSize = IntSize(bitmap.width, hFuente),
                dstOffset = IntOffset(
                    ((size.width - ancho) / 2).roundToInt(),
                    ((size.height - alto) / 2).roundToInt()
                ),
                dstSize = IntSize(ancho, alto),
                filterQuality = FilterQuality.None
            )
        }
    }
}
