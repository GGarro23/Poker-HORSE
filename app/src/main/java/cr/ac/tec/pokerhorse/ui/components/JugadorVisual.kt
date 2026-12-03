package cr.ac.tec.pokerhorse.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cr.ac.tec.pokerhorse.core.domain.EstadoJugador
import cr.ac.tec.pokerhorse.core.engine.VistaJugador
import cr.ac.tec.pokerhorse.core.engine.VistaParticipante
import cr.ac.tec.pokerhorse.ui.theme.*

@Composable
fun JugadorVisual(
    jugador: VistaParticipante,
    vista: VistaJugador,
    modifier: Modifier = Modifier,
    compacto: Boolean = false
) {
    val turno = jugador.id == vista.turno
    val marco = modifier.background(Fondo)
        .border(if (turno) 2.dp else 1.dp, if (turno) Dorado else Madera)
        .padding(6.dp)
    if (compacto) {
        Row(marco, verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            JugadorDatos(jugador, vista, Modifier.weight(1f))
            CartasJugador(jugador, vista, Modifier.weight(1f))
        }
    } else {
        Column(marco, verticalArrangement = Arrangement.spacedBy(3.dp)) {
            JugadorDatos(jugador, vista)
            CartasJugador(jugador, vista)
        }
    }
}

@Composable
private fun JugadorDatos(jugador: VistaParticipante, vista: VistaJugador, modifier: Modifier = Modifier) {
    val propio = jugador.id == vista.jugadorId
    val turno = jugador.id == vista.turno
    val retrato = retratoEnMesa(jugador.id)
    val nombre = nombreEnMesa(jugador)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            PixelSprite(retrato.recurso, Modifier.size(40.dp))
            Column(Modifier.weight(1f)) {
                Text(buildString {
                    if (turno) append("▶ ")
                    append(nombre)
                    if (propio) append(" (vos)")
                    if (jugador.asiento == vista.boton) append(" · D")
                }, color = if (turno) Dorado else Marfil, style = MaterialTheme.typography.titleSmall)
                Text(retrato.nombre, color = Dorado, style = MaterialTheme.typography.bodySmall)
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (jugador.fichas > 0) FichaVisual(jugador.fichas)
            Text("Fichas: ${jugador.fichas}", style = MaterialTheme.typography.bodySmall)
        }
        Text("Aporte: ${jugador.aporteCalle} · Total: ${jugador.aporteTotal}",
            style = MaterialTheme.typography.bodySmall)
        val estado = when (jugador.estado) {
            EstadoJugador.ACTIVO -> "Activo"
            EstadoJugador.RETIRADO -> "Retirado"
            EstadoJugador.ALL_IN -> "All-in"
            null -> "Fuera de mano"
        }
        Text(if (LocalPerfilesMesa.current[jugador.id]?.bot == true) "Bot · $estado" else estado,
            style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun CartasJugador(jugador: VistaParticipante, vista: VistaJugador, modifier: Modifier = Modifier) {
    Row(
        modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        // Solo se dibuja lo que el contrato VistaJugador autoriza.
        if (jugador.id == vista.jugadorId) vista.propias.forEach { CartaVisual(it) }
        else {
            repeat(jugador.cantidadCartasOcultas) { CartaVisual(null) }
            jugador.cartasVisibles.forEach { CartaVisual(it) }
        }
    }
}
