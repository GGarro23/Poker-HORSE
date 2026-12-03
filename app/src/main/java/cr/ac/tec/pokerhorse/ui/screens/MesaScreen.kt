package cr.ac.tec.pokerhorse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import cr.ac.tec.pokerhorse.application.esTurnoBot
import cr.ac.tec.pokerhorse.R
import cr.ac.tec.pokerhorse.core.domain.*
import cr.ac.tec.pokerhorse.core.engine.VistaJugador
import cr.ac.tec.pokerhorse.core.engine.VistaVersionada
import cr.ac.tec.pokerhorse.ui.components.*
import cr.ac.tec.pokerhorse.ui.theme.*

private fun Variante.titulo() = when (this) {
    Variante.HOLD_EM -> "H · Texas Hold'em"
    Variante.OMAHA_HI_LO -> "O · Omaha Hi-Lo"
    Variante.RAZZ -> "R · Razz"
    Variante.STUD -> "S · Seven Card Stud"
    Variante.STUD_HI_LO -> "E · Stud Eight-or-Better"
}

@Composable
fun MesaScreen(version: VistaVersionada, ocupado: Boolean, error: String?,
    actuar: (Long, Accion) -> Unit, siguiente: (Long) -> Unit,
    reintentar: () -> Unit, salir: () -> Unit) {
    val vista = version.vista
    val escalaFuente = LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxSize().background(Fondo)) {
        val taberna = puedeMostrarTaberna(maxWidth.value, maxHeight.value, escalaFuente)
        if (taberna) {
            MesaTaberna(version, ocupado, error, actuar, siguiente, reintentar, salir)
        } else {
            // Alternativa accesible: no se comprime el tablero en una pantalla estrecha.
            Column(Modifier.fillMaxSize().padding(8.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MesaContenido(vista, columnas = 2)
                PanelAcciones(version, ocupado, error, actuar, siguiente, reintentar, salir)
            }
        }
    }
}

@Composable
private fun MesaContenido(vista: VistaJugador, columnas: Int, mostrarPropio: Boolean = true) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(vista.variante.titulo(), color = Dorado, style = MaterialTheme.typography.titleLarge)
        Text("${vista.calle.name} · Manos completadas: ${vista.manosCompletadas}")
        Text("Turno: " + (vista.participantes.firstOrNull { it.id == vista.turno }?.nombre ?: "Mano concluida"))
        MesaCentral(vista)
        val rivales = vista.participantes.filter { it.id != vista.jugadorId }
        rivales.chunked(columnas).forEach { grupo ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                grupo.forEach { JugadorVisual(it, vista, Modifier.weight(1f)) }
                repeat(columnas - grupo.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        if (mostrarPropio) {
            vista.participantes.firstOrNull { it.id == vista.jugadorId }?.let {
                JugadorVisual(it, vista, Modifier.fillMaxWidth())
            }
        }
    }
}

/** Mesa dibujada por Gabriel: 256 x 128, conservando la proporción 2:1. */
@Composable
private fun MesaCentral(vista: VistaJugador) {
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val anchoMesa = minOf(maxWidth, 340.dp)
        val anchoCarta = minOf(30.dp, anchoMesa * 0.105f)
        Box(Modifier.width(anchoMesa).aspectRatio(2f), contentAlignment = Alignment.Center) {
            PixelSprite(R.drawable.table, Modifier.matchParentSize())
            Column(
                Modifier.width(anchoMesa * 0.82f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (vista.pozo > 0) FichaVisual(vista.pozo)
                    Text("Pozo: ${vista.pozo}", color = Dorado,
                        style = MaterialTheme.typography.titleSmall)
                }
                // En Stud/Razz no se dibuja una fila inventada de comunitarias.
                if (vista.comunitarias.isNotEmpty()) {
                    Row(Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        vista.comunitarias.forEach {
                            CartaVisual(it, Modifier.size(anchoCarta, anchoCarta * 1.5f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PanelAcciones(version: VistaVersionada, ocupado: Boolean, error: String?,
    actuar: (Long, Accion) -> Unit, siguiente: (Long) -> Unit,
    reintentar: () -> Unit, salir: () -> Unit) {
    val vista = version.vista
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (vista.finalizada) {
            Text("Resultado de la mano", style = MaterialTheme.typography.titleLarge, color = Dorado)
            vista.premios.groupBy { it.jugadorId }.forEach { (id, premios) ->
                val nombre = vista.participantes.firstOrNull { it.id == id }?.nombre ?: id.identificador.toString()
                Text("$nombre recibe ${premios.sumOf { it.cantidad }} fichas")
            }
            if (vista.jugadorId.identificador == 0) {
                Button(onClick = { siguiente(version.revision) }, enabled = !ocupado,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Continuar") }
            } else Text("Esperando al anfitrión")
        } else {
            Text(when {
                vista.turno == vista.jugadorId -> "Tu turno"
                LocalPerfilesMesa.current.esTurnoBot(vista.turno) -> "Turno de bot"
                else -> "Turno de otro jugador"
            },
                style = MaterialTheme.typography.titleMedium)
            vista.accionesLegales.forEach { accion ->
                Button(onClick = { actuar(version.revision, accion) },
                    enabled = !ocupado && vista.turno == vista.jugadorId,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(etiqueta(accion, vista.montosAcciones[accion]))
                }
            }
        }
        if (ocupado) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let {
            Text(it, color = Marfil)
            if (!vista.finalizada && vista.turno != vista.jugadorId)
                OutlinedButton(onClick = reintentar, enabled = !ocupado) { Text("Reintentar") }
        }
        OutlinedButton(onClick = salir, enabled = !ocupado,
            modifier = Modifier.fillMaxWidth()) { Text("Salir") }
    }
}

internal fun etiqueta(accion: Accion, monto: Long?) = when (accion) {
    Accion.Fold -> "Retirarse"
    Accion.Check -> "Pasar"
    Accion.Call -> "Igualar" + (monto?.let { " $it" } ?: "")
    Accion.AllIn -> "All-in" + (monto?.let { " $it" } ?: "")
    is Accion.Bet -> "Apostar ${accion.cantidad}"
    is Accion.Raise -> "Subir a ${accion.hasta}" + (monto?.let { " (+$it)" } ?: "")
}

@Composable
fun FinScreen(vista: VistaJugador, menu: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("Fin de partida", style = MaterialTheme.typography.headlineLarge, color = Dorado)
        vista.participantes.sortedByDescending { it.fichas }.forEach {
            Text("${it.nombre} · ${it.fichas} fichas")
        }
        Button(onClick = menu) { Text("Menú principal") }
    }
}
