package cr.ac.tec.pokerhorse.core.engine

import cr.ac.tec.pokerhorse.core.domain.*
import cr.ac.tec.pokerhorse.core.bots.BotBasico
import kotlin.test.*

class VistaJugadorTest {
    @Test fun soloActorTieneOpcionesYCartasPrivadas() {
        val motor = MotorDeJuego()
        val estado = motor.iniciar(ConfiguracionPartida(cantidadJugadores = 3),
            listOf("A", "B", "C"), Mazo.crear())
        val actor = estado.mano.turno!!
        val vista = motor.vistaPara(estado, actor)
        assertEquals(2, vista.propias.size)
        assertTrue(vista.participantes.all { it.cartasVisibles.isEmpty() })
        assertTrue(vista.accionesLegales.isNotEmpty())
        assertTrue(vista.participantes.all { it.cantidadCartasOcultas == 2 })
        assertEquals(vista.accionesLegales.toSet(), vista.montosAcciones.keys)
        assertEquals(0L, vista.montosAcciones[Accion.Fold])
        assertEquals(20L, vista.montosAcciones[Accion.Call])
        val otro = estado.mano.obtenerJugadores().first { it.id != actor }.id
        assertTrue(motor.vistaPara(estado, otro).accionesLegales.isEmpty())
        assertTrue(motor.vistaPara(estado, otro).montosAcciones.isEmpty())
        val propuesta = BotBasico().decidir(vista)!!
        assertTrue(propuesta in vista.accionesLegales)
        assertIs<ResultadoTransicion.Exito<EstadoMotor>>(motor.aplicar(estado, actor, propuesta))
    }

    private fun actuar(motor: MotorDeJuego, estado: EstadoMotor, accion: Accion): EstadoMotor =
        assertIs<ResultadoTransicion.Exito<EstadoMotor>>(
            motor.aplicar(estado, requireNotNull(estado.mano.turno), accion)).estado

    @Test fun showdownRevelaContendientesPeroNoCartasPrivadasDeRetirados() {
        val motor = MotorDeJuego()
        var estado = motor.iniciar(ConfiguracionPartida(cantidadJugadores = 3),
            listOf("A", "B", "C"), Mazo.crear())
        estado = actuar(motor, estado, Accion.Fold)
        while (!estado.finalizada) {
            val legales = motor.accionesLegales(estado)
            estado = actuar(motor, estado, if (Accion.Check in legales) Accion.Check else Accion.Call)
        }
        val vista = motor.vistaPara(estado, JugadorId(1))
        assertTrue(vista.showdown)
        assertFalse(vista.partidaFinalizada)
        val retirado = vista.participantes.single { it.id == JugadorId(0) }
        assertTrue(retirado.cartasVisibles.isEmpty())
        assertEquals(2, retirado.cantidadCartasOcultas)
        vista.participantes.filter { it.id != retirado.id }.forEach {
            assertEquals(2, it.cartasVisibles.size)
            assertEquals(0, it.cantidadCartasOcultas)
        }
        assertTrue(vista.premios.all { it.tipo == TipoPremio.ALTA })
    }

    @Test fun victoriaPorFoldNoRevelaCartasPrivadas() {
        val motor = MotorDeJuego()
        var estado = motor.iniciar(ConfiguracionPartida(cantidadJugadores = 3),
            listOf("A", "B", "C"), Mazo.crear())
        estado = actuar(motor, estado, Accion.Fold)
        estado = actuar(motor, estado, Accion.Fold)
        val vista = motor.vistaPara(estado, JugadorId(0))
        assertTrue(vista.finalizada)
        assertFalse(vista.showdown)
        assertTrue(vista.participantes.all { it.cartasVisibles.isEmpty() })
        assertEquals(TipoPremio.SIN_DISPUTA, vista.premios.single().tipo)
    }

    @Test fun finDePartidaSePublicaATodosLosAsientos() {
        val motor = MotorDeJuego()
        var estado = motor.iniciar(ConfiguracionPartida(cantidadJugadores = 3, fichasIniciales = 20),
            listOf("A", "B", "C"), Mazo.crear())
        assertFalse(motor.vistaPara(estado, JugadorId(0)).partidaFinalizada)
        estado = actuar(motor, estado, Accion.Call)
        estado = actuar(motor, estado, Accion.Call)
        assertTrue(estado.finalizada)
        assertTrue(estado.partidaFinalizada)
        assertEquals(60L, estado.mano.buscarJugador(JugadorId(0))!!.fichas)
        for (id in (0..2).map { JugadorId(it) }) {
            val vista = motor.vistaPara(estado, id)
            assertTrue(vista.finalizada && vista.partidaFinalizada && vista.showdown)
            assertEquals(60L, vista.participantes.sumOf { it.fichas })
            assertTrue(vista.accionesLegales.isEmpty())
            assertEquals(60L, vista.premios.sumOf { it.cantidad })
        }
        assertEquals(ResultadoTransicion.Rechazo(ErrorDominio.PARTIDA_FINALIZADA),
            motor.siguienteMano(estado))
    }
}
