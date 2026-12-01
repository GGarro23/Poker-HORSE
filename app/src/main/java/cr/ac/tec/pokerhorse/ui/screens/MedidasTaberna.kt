package cr.ac.tec.pokerhorse.ui.screens

internal const val ANCHO_ESCENA = 720
internal const val ALTO_ESCENA = 284
private const val ALTO_HUD_VIRTUAL = 46
private const val ALTO_HUD_MINIMO = 50f

/** Medidas en dp calculadas a partir de la ventana disponible, no del modelo de teléfono. */
internal data class MedidasTaberna(
    val escala: Float,
    val anchoEscena: Float,
    val altoEscena: Float,
    val altoHud: Float
)

/**
 * Escala uniforme X/Y para toda la escena; no deforma la mesa ni sus sprites.
 * El HUD también escala, pero nunca baja de su altura táctil mínima.
 */
internal fun medidasTaberna(ancho: Float, alto: Float): MedidasTaberna {
    val espacioHud = ALTO_HUD_MINIMO.coerceAtMost(alto.coerceAtLeast(0f))
    val escala = minOf(
        ancho / ANCHO_ESCENA,
        alto / (ALTO_ESCENA + ALTO_HUD_VIRTUAL),
        (alto - espacioHud) / ALTO_ESCENA
    ).coerceAtLeast(0f)
    return MedidasTaberna(
        escala,
        ANCHO_ESCENA * escala,
        ALTO_ESCENA * escala,
        maxOf(espacioHud, ALTO_HUD_VIRTUAL * escala)
    )
}

/** Evita comprimir texto y controles en ventanas excepcionalmente pequeñas. */
internal fun puedeMostrarTaberna(ancho: Float, alto: Float, escalaFuente: Float): Boolean =
    ancho > alto && escalaFuente <= 1.15f &&
        medidasTaberna(ancho, alto).escala >= 0.73f * escalaFuente.coerceAtLeast(1f)
