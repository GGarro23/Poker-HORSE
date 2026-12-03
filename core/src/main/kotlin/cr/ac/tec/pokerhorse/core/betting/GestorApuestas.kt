package cr.ac.tec.pokerhorse.core.betting

import cr.ac.tec.pokerhorse.core.domain.*
import cr.ac.tec.pokerhorse.core.engine.*

internal class GestorApuestas {
    private fun objetivos(mano: EstadoMano, ronda: RondaApuestas, id: JugadorId): List<Long> {
        if (id !in ronda.derechoSubida || mano.activos().size < 2) return emptyList()
        if (ronda.abierta && mano.aumentosCalle >= ronda.maximoAumentos) return emptyList()
        return ronda.incrementos.sorted().mapNotNull { incremento ->
            val referencia = ronda.referenciaCompleta
            if (incremento <= Long.MAX_VALUE - referencia)
                (referencia + incremento).takeIf { it > ronda.objetivo }
            else null
        }
    }

    /** Media apuesta, redondeada hacia arriba sin desbordar Long. */
    private fun mediaApuesta(ronda: RondaApuestas): Long =
        ronda.incrementos.min().let { it / 2 + it % 2 }

    private fun incrementoCompleto(nuevoAporte: Long, ronda: RondaApuestas, objetivos: List<Long>,
                                   accion: Accion): Boolean {
        if (nuevoAporte <= ronda.objetivo) return false
        if (nuevoAporte in objetivos) return true
        // Un all-in que alcanza media apuesta desde la última apertura/subida
        // cuenta como aumento; varios all-in cortos pueden acumularse.
        return accion == Accion.AllIn && objetivos.isNotEmpty() &&
                nuevoAporte - ronda.referenciaCompleta >= mediaApuesta(ronda)
    }

    fun legales(mano: EstadoMano, ronda: RondaApuestas): List<Accion> {
        val id = mano.turno ?: return emptyList()
        val jugador = mano.buscarJugador(id)!!
        val participacion = mano.buscarParticipacion(id)!!
        val aporte = participacion.aporteCalle
        val deuda = (ronda.objetivo - aporte).coerceAtLeast(0L)
        val acciones = mutableListOf<Accion>(Accion.Fold)
        acciones.add(if (deuda == 0L) Accion.Check else Accion.Call)
        val objetivos = objetivos(mano, ronda, id)
        for (objetivo in objetivos) {
            val monto = objetivo - aporte
            if (monto <= jugador.fichas && monto > 0) {
                acciones.add(if (ronda.objetivo == 0L) Accion.Bet(monto) else Accion.Raise(objetivo))
            }
        }
        // All-in es una llamada corta o una apuesta/subida que no supera
        // el mayor objetivo completo disponible (incluidas opciones de Stud cuarta).
        val maximo = aporte + jugador.fichas
        if (jugador.fichas > 0 && (jugador.fichas <= deuda ||
                objetivos.any { it == maximo } ||
                (objetivos.isNotEmpty() && maximo > ronda.objetivo && maximo < objetivos.max()))) {
            acciones.add(Accion.AllIn)
        }
        return acciones.toList()
    }

    /** Fichas nuevas que exige una acción ya autorizada. */
    fun monto(mano: EstadoMano, ronda: RondaApuestas, accion: Accion): Long {
        val id = requireNotNull(mano.turno)
        val jugador = mano.buscarJugador(id)!!
        val participacion = mano.buscarParticipacion(id)!!
        return when (accion) {
            Accion.Fold, Accion.Check -> 0L
            Accion.Call -> minOf(jugador.fichas, (ronda.objetivo - participacion.aporteCalle).coerceAtLeast(0L))
            Accion.AllIn -> jugador.fichas
            is Accion.Bet -> accion.cantidad
            is Accion.Raise -> accion.hasta - participacion.aporteCalle
        }
    }

    fun aplicar(mano: EstadoMano, ronda: RondaApuestas, accion: Accion): Pair<EstadoMano, RondaApuestas> {
        require(accion in legales(mano, ronda))
        val id = mano.turno!!
        val jugador = mano.buscarJugador(id)!!
        val participacion = mano.buscarParticipacion(id)!!
        val monto = monto(mano, ronda, accion)
        val aporte = if (accion == Accion.Fold) ResultadoAporte(jugador,
            participacion.cambiarEstado(EstadoJugador.RETIRADO))
        else participacion.aportarFichas(jugador, monto)

        val nuevoAporte = aporte.participacion.aporteCalle
        val opciones = objetivos(mano, ronda, id)
        val completo = incrementoCompleto(nuevoAporte, ronda, opciones, accion)
        val objetivo = maxOf(ronda.objetivo, nuevoAporte)
        val aumentos = mano.aumentosCalle + if (completo && ronda.abierta) 1 else 0
        val actualizado = mano.reconstruir(
            jugadores = mano.obtenerJugadores().map { if (it.id == id) aporte.jugador else it },
            participaciones = mano.obtenerParticipaciones().map { if (it.jugadorId == id) aporte.participacion else it },
            turno = null, aumentos = aumentos)
        val activos = actualizado.activos()
        val pendientes = if (completo) activos - id else
            ((ronda.pendientes - id) + activos.filter {
                actualizado.buscarParticipacion(it)!!.aporteCalle < objetivo
            }).intersect(activos) - id
        val anteriores = if (accion == Accion.Check) ronda.derechoSubida else ronda.derechoSubida - id
        // Reapertura individual: quien igualó entre dos all-in cortos puede
        // enfrentar menos de media apuesta aunque otro jugador enfrente más.
        val reabiertos = when {
            nuevoAporte > ronda.objetivo && nuevoAporte in opciones -> activos - id
            objetivo > ronda.objetivo -> activos.filter { jugadorId ->
                jugadorId != id &&
                    objetivo - actualizado.buscarParticipacion(jugadorId)!!.aporteCalle >= mediaApuesta(ronda)
            }.toSet()
            else -> emptySet()
        }
        val derechos = (anteriores + reabiertos).intersect(activos)
        val incrementos = if (completo && ronda.incrementos.size > 1) {
            val elegido = nuevoAporte - ronda.referenciaCompleta
            if (elegido == ronda.incrementos.max()) setOf(elegido) else ronda.incrementos
        } else ronda.incrementos
        return actualizado to ronda.copy(pendientes = pendientes, derechoSubida = derechos,
            objetivo = objetivo, incrementos = incrementos, abierta = ronda.abierta || completo,
            referenciaCompleta = if (completo) objetivo else ronda.referenciaCompleta)
    }
}
