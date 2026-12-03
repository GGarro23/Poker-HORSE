package cr.ac.tec.pokerhorse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import cr.ac.tec.pokerhorse.application.esTurnoBot
import cr.ac.tec.pokerhorse.R
import cr.ac.tec.pokerhorse.core.domain.*
import cr.ac.tec.pokerhorse.core.engine.VistaJugador
import cr.ac.tec.pokerhorse.core.engine.VistaParticipante
import cr.ac.tec.pokerhorse.core.engine.VistaVersionada
import cr.ac.tec.pokerhorse.ui.components.*
import cr.ac.tec.pokerhorse.ui.theme.*

private val HorsePixel = FontFamily(Font(R.font.horse_pixel))

/** Coordenadas del boceto de referencia (720 x 284 unidades, sin HUD inferior). */
private class Escena(val unidad: Dp) {
    fun d(n: Int): Dp = unidad * n.toFloat()
    fun texto(n: Int): TextUnit = maxOf(8.5f, unidad.value * n).sp
    fun area(x: Int, y: Int, w: Int, h: Int): Modifier =
        Modifier.offset(x = d(x), y = d(y)).size(d(w), d(h))
}

/** Una posición visual no determina asiento, turno ni estado del motor. */
internal data class PuestoTaberna(
    val x: Int, val y: Int, val w: Int, val h: Int,
    val cx: Int, val cy: Int, val cw: Int, val ch: Int,
    val vertical: Boolean = false
)

private val centroArriba = PuestoTaberna(286, 24, 145, 68, 434, 55, 120, 40)
private val izquierda = PuestoTaberna(6, 100, 120, 116, 148, 134, 110, 43, true)
private val derecha = PuestoTaberna(594, 100, 120, 116, 462, 134, 110, 43, true)
private val arribaIzquierda = PuestoTaberna(142, 14, 135, 53, 146, 69, 128, 32)
private val arribaCentro = PuestoTaberna(292, 14, 135, 53, 296, 69, 128, 32)
private val arribaDerecha = PuestoTaberna(442, 14, 135, 53, 446, 69, 128, 32)
private val abajoIzquierda = PuestoTaberna(130, 197, 128, 54, 130, 251, 128, 29)
private val abajoDerecha = PuestoTaberna(462, 197, 128, 54, 462, 251, 128, 29)
private val propioAmplio = PuestoTaberna(244, 216, 168, 64, 411, 222, 183, 50)
private val propioCompacto = PuestoTaberna(270, 197, 180, 54, 270, 251, 180, 29)

/** Orden alrededor de la mesa, empezando a la izquierda del jugador local. */
internal fun puestosRivales(cantidad: Int): List<PuestoTaberna> = when (cantidad) {
    0 -> emptyList()
    1 -> listOf(centroArriba)
    2 -> listOf(izquierda, derecha)
    3 -> listOf(izquierda, centroArriba, derecha)
    4 -> listOf(izquierda, arribaIzquierda, arribaDerecha, derecha)
    5 -> listOf(izquierda, arribaIzquierda, arribaCentro, arribaDerecha, derecha)
    6 -> listOf(abajoIzquierda, izquierda, arribaIzquierda, arribaDerecha, derecha, abajoDerecha)
    else -> listOf(abajoIzquierda, izquierda, arribaIzquierda, arribaCentro, arribaDerecha, derecha, abajoDerecha)
}

@Composable
private fun TextoTaberna(
    texto: String, size: TextUnit, color: Color = Marfil,
    modifier: Modifier = Modifier, maxLines: Int = 1,
    centrado: Boolean = false
) {
    Text(
        text = texto, modifier = modifier, color = color,
        fontSize = size, fontFamily = HorsePixel, lineHeight = size * 1.05f,
        textAlign = if (centrado) TextAlign.Center else TextAlign.Start,
        maxLines = maxLines, overflow = TextOverflow.Ellipsis,
        style = TextStyle(shadow = Shadow(Color(0xFF172018), Offset(1f, 2f), 0f))
    )
}

private fun Variante.nombreCorto() = when (this) {
    Variante.HOLD_EM -> "HOLD'EM"
    Variante.OMAHA_HI_LO -> "OMAHA HI-LO"
    Variante.RAZZ -> "RAZZ"
    Variante.STUD -> "STUD"
    Variante.STUD_HI_LO -> "STUD HI-LO"
}

private fun EstadoJugador?.nombreCorto() = when (this) {
    EstadoJugador.ACTIVO -> "Activo"
    EstadoJugador.RETIRADO -> "Retirado"
    EstadoJugador.ALL_IN -> "All-in"
    null -> "Fuera de mano"
}

@Composable
internal fun MesaTaberna(
    version: VistaVersionada, ocupado: Boolean, error: String?,
    actuar: (Long, Accion) -> Unit, siguiente: (Long) -> Unit,
    reintentar: () -> Unit, salir: () -> Unit
) {
    val vista = version.vista
    var detalle by remember { mutableStateOf<JugadorId?>(null) }
    BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xFF29251F))) {
        val medidas = medidasTaberna(maxWidth.value, maxHeight.value)
        val escala = Escena(medidas.escala.dp)
        // Decoración periférica para relaciones de aspecto distintas. Solo la escena
        // central contiene el fondo alineado exactamente con los objetos del juego.
        PixelSprite(R.drawable.tavern_background, Modifier.matchParentSize(), llenar = true)
        Box(Modifier.matchParentSize().background(Color(0xAA211D19)))
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(Modifier.size(medidas.anchoEscena.dp, medidas.altoEscena.dp).clipToBounds()) {
                    // 142 px nativos del fondo equivalen a las 284 unidades de la escena.
                    // El mismo factor escala fondo, mesa, cartas, avatares y anclajes.
                    PixelSprite(R.drawable.tavern_background, Modifier.matchParentSize(),
                        altoFuente = ALTO_ESCENA / 2)
                    PixelSprite(R.drawable.table, escala.area(128, 54, 464, 232))
                    Column(escala.area(274, 108, 172, 88),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(escala.d(5))) {
                        TextoTaberna("POZO", escala.texto(12), Dorado, centrado = true)
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(escala.d(4))) {
                            if (vista.pozo > 0) FichaVisual(vista.pozo, Modifier.size(escala.d(15)))
                            TextoTaberna(vista.pozo.toString(), escala.texto(16), Dorado)
                        }
                        if (vista.comunitarias.isNotEmpty()) {
                            CartasTaberna(vista.comunitarias, Modifier.fillMaxWidth().weight(1f),
                                escala, 32)
                        }
                    }
                    val humano = vista.participantes.firstOrNull { it.id == vista.jugadorId }
                    // Rotación visual por asiento, nunca por posición del dealer actual.
                    val orden = vista.participantes.sortedBy { it.asiento.posicion }
                    val inicio = orden.indexOfFirst { it.id == vista.jugadorId }
                    val rivales = if (inicio >= 0) {
                        (orden.drop(inicio + 1) + orden.take(inicio))
                    } else orden.filter { it.id != vista.jugadorId }
                    val puestos = puestosRivales(rivales.size)
                    rivales.zip(puestos).forEach { (jugador, puesto) ->
                        JugadorTaberna(jugador, vista, puesto, escala, false,
                            compacto = rivales.size > 3, abrir = { detalle = jugador.id })
                    }
                    humano?.let {
                        JugadorTaberna(it, vista,
                            if (rivales.size >= 6) propioCompacto else propioAmplio,
                            escala, true, compacto = rivales.size >= 6,
                            abrir = { detalle = it.id })
                    }
                    Column(escala.area(10, 9, 132, 44)) {
                        TextoTaberna(vista.variante.nombreCorto(), escala.texto(17), Dorado)
                        TextoTaberna(vista.calle.name, escala.texto(11))
                        TextoTaberna("Manos: ${vista.manosCompletadas}", escala.texto(10))
                    }
                    if (vista.finalizada) ResultadosTaberna(vista,
                        escala.area(270, 104, 180, 100), escala)
                    if (error != null) {
                        Column(
                            escala.area(185, 108, 350, 100)
                                .background(Color(0xF02C211F))
                                .border(1.dp, Rojo).padding(5.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            TextoTaberna(error, 12.sp, Marfil, maxLines = Int.MAX_VALUE)
                            if (!vista.finalizada && vista.turno != vista.jugadorId)
                                BotonTaberna("Reintentar", Modifier.fillMaxWidth(),
                                    enabled = !ocupado, color = Madera, onClick = reintentar)
                        }
                    }
                    // El botón de salida comparte el anclaje de la escena; el área
                    // táctil sigue siendo de al menos 48 dp.
                    BotonTaberna("Salir ×", Modifier.align(Alignment.TopEnd)
                        .padding(end = escala.d(8))
                        .width(maxOf(82.dp, escala.d(82))),
                        enabled = !ocupado, color = Color(0xFF49372B), pequeno = true,
                        escalaHud = medidas.escala.coerceAtLeast(1f), onClick = salir)
                }
            }
            AccionesTaberna(version, ocupado, medidas.altoHud.dp,
                medidas.escala.coerceAtLeast(1f), actuar, siguiente)
        }
        detalle?.let { id ->
            vista.participantes.firstOrNull { it.id == id }?.let { jugador ->
                Dialog(onDismissRequest = { detalle = null }) {
                    Surface(color = Fondo, shape = CutCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, Dorado, CutCornerShape(6.dp))) {
                        Column(Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            JugadorVisual(jugador, vista, Modifier.fillMaxWidth())
                            BotonTaberna("Cerrar", Modifier.fillMaxWidth(), true, Madera) {
                                detalle = null
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JugadorTaberna(
    jugador: VistaParticipante, vista: VistaJugador, puesto: PuestoTaberna,
    escala: Escena, propio: Boolean, compacto: Boolean, abrir: () -> Unit
) {
    val retrato = retratoEnMesa(jugador.id)
    val perfil = LocalPerfilesMesa.current[jugador.id]
    val turno = jugador.id == vista.turno
    val dealer = jugador.asiento == vista.boton
    val nombreJugador = nombreEnMesa(jugador)
    val nombre = buildString {
        if (turno) append("▶ ")
        append(nombreJugador)
    }
    val estado = buildString {
        if (propio) append("Vos · ")
        if (dealer) append("D · ")
        if (perfil?.bot == true) append("Bot · ")
        append(jugador.estado.nombreCorto())
    }
    val avatar = if (puesto.vertical || !compacto) 48 else 34
    val zona = escala.area(puesto.x, puesto.y, puesto.w, puesto.h).clickable(onClick = abrir)
    if (puesto.vertical) {
        Column(zona, horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            PixelSprite(retrato.recurso, Modifier.size(escala.d(avatar)))
            TextoTaberna(nombre, escala.texto(13), if (turno) Dorado else Marfil, centrado = true)
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(escala.d(3))) {
                if (jugador.fichas > 0) FichaVisual(jugador.fichas, Modifier.size(escala.d(12)))
                TextoTaberna(jugador.fichas.toString(), escala.texto(12))
            }
            TextoTaberna("Apuesta ${jugador.aporteCalle}", escala.texto(10), Dorado, centrado = true)
            TextoTaberna(estado, escala.texto(10), centrado = true)
        }
    } else {
        Row(zona, verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(escala.d(4))) {
            PixelSprite(retrato.recurso, Modifier.size(escala.d(avatar)))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                TextoTaberna(nombre, escala.texto(if (compacto) 11 else 13),
                    if (turno) Dorado else Marfil)
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(escala.d(2))) {
                    if (jugador.fichas > 0) FichaVisual(jugador.fichas, Modifier.size(escala.d(11)))
                    TextoTaberna(jugador.fichas.toString(), escala.texto(11))
                }
                TextoTaberna("A ${jugador.aporteCalle}", escala.texto(10), Dorado)
                TextoTaberna(estado, escala.texto(9))
            }
        }
    }
    // El contenido de las cartas respeta estrictamente la proyección del humano.
    val cartas: List<Carta?> = if (propio) vista.propias else
        List<Carta?>(jugador.cantidadCartasOcultas) { null } + jugador.cartasVisibles
    CartasTaberna(cartas,
        escala.area(puesto.cx, puesto.cy, puesto.cw, puesto.ch).clickable(onClick = abrir),
        escala, if (propio) 32 else 22,
        alineacion = if (puesto == propioAmplio || puesto == centroArriba)
            Alignment.CenterStart else Alignment.Center)
}

@Composable
private fun CartasTaberna(
    cartas: List<Carta?>, modifier: Modifier, escala: Escena, anchoMaximo: Int,
    alineacion: Alignment = Alignment.Center
) {
    if (cartas.isEmpty()) return
    BoxWithConstraints(modifier, contentAlignment = alineacion) {
        val separacion = escala.d(2)
        val disponible = maxWidth - separacion * (cartas.size - 1).toFloat()
        val ancho = minOf(escala.d(anchoMaximo), disponible / cartas.size.toFloat(), maxHeight / 1.5f)
        if (ancho > 1.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(separacion),
                verticalAlignment = Alignment.CenterVertically) {
                cartas.forEach { CartaVisual(it, Modifier.size(ancho, ancho * 1.5f)) }
            }
        }
    }
}

@Composable
private fun ResultadosTaberna(vista: VistaJugador, modifier: Modifier, escala: Escena) {
    Column(modifier.background(Color(0xF01B3027))
        .border(1.dp, Dorado).padding(4.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(3.dp)) {
        TextoTaberna(if (vista.showdown) "SHOWDOWN" else "RESULTADO", escala.texto(12), Dorado)
        if (vista.comunitarias.isNotEmpty()) {
            CartasTaberna(vista.comunitarias, Modifier.fillMaxWidth().height(escala.d(34)), escala, 20)
        }
        vista.premios.groupBy { it.jugadorId to it.tipo }.forEach { (clave, premios) ->
            val (id, tipo) = clave
            val jugador = vista.participantes.firstOrNull { it.id == id }
            val nombre = if (jugador != null) nombreEnMesa(jugador) else id.identificador.toString()
            TextoTaberna("$nombre · ${tipo.etiqueta()}: +${premios.sumOf { it.cantidad }}",
                escala.texto(10), maxLines = 3)
        }
    }
}

@Composable
private fun BotonTaberna(
    texto: String, modifier: Modifier, enabled: Boolean, color: Color,
    pequeno: Boolean = false, escalaHud: Float = 1f, onClick: () -> Unit
) {
    val borde = if (enabled) Dorado else Madera
    Box(modifier.heightIn(min = 48.dp).clickable(enabled = enabled,
        role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center) {
        val forma = CutCornerShape(3.dp)
        Box(Modifier.fillMaxWidth().height((if (pequeno) 26.dp else 38.dp) * escalaHud)
            .clip(forma).background(if (enabled) color else Color(0xFF443A2D))
            .border(1.dp, borde, forma).padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center) {
            TextoTaberna(texto, (if (pequeno) 11.sp else 13.sp) * escalaHud,
                if (enabled) Marfil else Marfil.copy(alpha = .5f), maxLines = 2, centrado = true)
        }
    }
}

@Composable
private fun AccionesTaberna(
    version: VistaVersionada, ocupado: Boolean, altura: Dp, escalaHud: Float,
    actuar: (Long, Accion) -> Unit, siguiente: (Long) -> Unit
) {
    val vista = version.vista
    val habilitado = !ocupado && vista.turno == vista.jugadorId
    BoxWithConstraints(Modifier.fillMaxWidth().height(altura)
        .background(Color(0xFF29251F)).padding(horizontal = 8.dp)) {
        val cantidad = if (vista.finalizada) 1 else vista.accionesLegales.size
        val anchoEstado = 95.dp * escalaHud
        val anchoBoton = maxOf(106.dp, (maxWidth - anchoEstado - 10.dp - 5.dp * maxOf(0, cantidad - 1).toFloat()) /
            maxOf(1, cantidad).toFloat())
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Column(Modifier.width(anchoEstado), verticalArrangement = Arrangement.Center) {
                TextoTaberna(when {
                    vista.finalizada -> "FIN DE MANO"
                    ocupado -> "PENSANDO..."
                    vista.turno == vista.jugadorId -> "TU TURNO"
                    LocalPerfilesMesa.current.esTurnoBot(vista.turno) -> "TURNO DE BOT"
                    else -> "TURNO RIVAL"
                }, 12.sp * escalaHud, Dorado, maxLines = 2)
                if (ocupado) LinearProgressIndicator(Modifier.fillMaxWidth().height(2.dp))
            }
            Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                if (vista.finalizada) {
                    if (vista.jugadorId.identificador == 0) {
                        BotonTaberna("Continuar", Modifier.width(anchoBoton), !ocupado,
                            Color(0xFF90632F), escalaHud = escalaHud) { siguiente(version.revision) }
                    } else {
                        TextoTaberna("Esperando al anfitrión", 12.sp * escalaHud, Dorado, maxLines = 2)
                    }
                } else {
                    vista.accionesLegales.forEach { accion ->
                        val color = when (accion) {
                            Accion.Fold -> Color(0xFF633735)
                            Accion.Call, Accion.Check -> Color(0xFF90632F)
                            else -> Color(0xFF37563E)
                        }
                        BotonTaberna(etiqueta(accion, vista.montosAcciones[accion]),
                            Modifier.width(anchoBoton), habilitado, color, escalaHud = escalaHud) {
                            actuar(version.revision, accion)
                        }
                    }
                }
            }
        }
    }
}
