package cr.ac.tec.pokerhorse.core.engine

import cr.ac.tec.pokerhorse.core.domain.*
import kotlin.test.*

class MotorDeJuegoTest {
    private val motor = MotorDeJuego()
    private fun inicio(n: Int = 3, manos: Int = 6) = motor.iniciar(
        ConfiguracionPartida(cantidadJugadores = n, manosPorVariante = manos),
        List(n) { "J$it" }, Mazo.crear())

    private fun avanzar(estado: EstadoMotor, accion: Accion): EstadoMotor =
        assertIs<ResultadoTransicion.Exito<EstadoMotor>>(
            motor.aplicar(estado, estado.mano.turno!!, accion)).estado

    @Test fun rechazosSinMutaciones() {
        val estado = inicio()
        assertEquals(ResultadoTransicion.Rechazo(ErrorDominio.FUERA_DE_TURNO),
            motor.aplicar(estado, JugadorId(1), Accion.Fold))
        assertEquals(ResultadoTransicion.Rechazo(ErrorDominio.ACCION_NO_PERMITIDA),
            motor.aplicar(estado, JugadorId(0), Accion.Check))
        assertEquals(30L, estado.mano.pozo)
        assertEquals(JugadorId(0), estado.mano.turno)
    }

    @Test fun ciegaGrandeConservaOpcion() {
        var estado = inicio()
        estado = avanzar(estado, Accion.Call)
        estado = avanzar(estado, Accion.Call)
        assertEquals(Calle.PREFLOP, estado.mano.calle)
        assertEquals(JugadorId(2), estado.mano.turno)
        assertTrue(Accion.Check in motor.accionesLegales(estado))
        estado = avanzar(estado, Accion.Check)
        assertEquals(Calle.FLOP, estado.mano.calle)
        assertEquals(60L, estado.mano.pozo)
        assertEquals(0L, estado.mano.apuestaVigente)
    }

    @Test fun foldsLiquidanYDevuelvenExceso() {
        val original = inicio()
        var estado = avanzar(original, Accion.Fold)
        estado = avanzar(estado, Accion.Fold)
        assertTrue(estado.finalizada)
        assertEquals(20L, estado.resultado!!.premios.sumOf { it.cantidad })
        assertEquals(1010L, estado.mano.buscarJugador(JugadorId(2))!!.fichas)
        assertEquals(3000L, estado.mano.totalFichas)
        assertEquals(0L, estado.mano.pozo)
        assertEquals(1L, estado.partida.manosCompletadas)
        assertEquals(30L, original.mano.pozo)
    }

    @Test fun showdownYRotacionCompleta() {
        var estado = inicio(2, 1)
        val esperadas = listOf(Variante.HOLD_EM, Variante.OMAHA_HI_LO, Variante.RAZZ,
            Variante.STUD, Variante.STUD_HI_LO, Variante.HOLD_EM)
        for ((indice, variante) in esperadas.withIndex()) {
            assertEquals(variante, estado.mano.variante)
            var pasos = 0
            while (!estado.finalizada) {
                assertTrue(++pasos < 100)
                val legales = motor.accionesLegales(estado)
                estado = avanzar(estado, if (Accion.Check in legales) Accion.Check else Accion.Call)
                assertEquals(2000L, estado.mano.totalFichas)
            }
            assertEquals(indice.toLong() + 1, estado.partida.manosCompletadas)
            if (indice != esperadas.lastIndex) {
                estado = assertIs<ResultadoTransicion.Exito<EstadoMotor>>(
                    motor.siguienteMano(estado, Mazo.crear())).estado
            }
        }
    }

    @Test fun capDeTresAumentos() {
        var estado = inicio()
        for (objetivo in listOf(40L, 60L, 80L)) {
            estado = avanzar(estado, Accion.Raise(objetivo))
        }
        assertFalse(motor.accionesLegales(estado).any { it is Accion.Raise })
        assertEquals(3, estado.mano.aumentosCalle)
        assertEquals(80L, estado.mano.apuestaVigente)
    }

    @Test fun allInCortoNoReabreAccion() {
        val config = ConfiguracionPartida(cantidadJugadores = 3)
        val jugadores = listOf(
            Jugador(JugadorId(0), "A", Asiento(0), 1000L),
            Jugador(JugadorId(1), "B", Asiento(1), 25L),
            Jugador(JugadorId(2), "C", Asiento(2), 1975L))
        var estado = InicioMano().iniciar(config, jugadores, Asiento(0), Mazo.crear(),
            cr.ac.tec.pokerhorse.core.variants.TexasHoldem, 0)
        estado = avanzar(estado, Accion.Call)
        estado = avanzar(estado, Accion.AllIn)
        // La subida incompleta no desplaza la referencia de 20.
        assertTrue(Accion.Raise(40L) in motor.accionesLegales(estado))
        assertFalse(Accion.Raise(45L) in motor.accionesLegales(estado))
        estado = avanzar(estado, Accion.Call)
        assertEquals(JugadorId(0), estado.mano.turno)
        assertFalse(motor.accionesLegales(estado).any { it is Accion.Raise })
        assertEquals(EstadoJugador.ALL_IN, estado.mano.buscarParticipacion(JugadorId(1))!!.estado)
        estado = avanzar(estado, Accion.Call)
        assertEquals(Calle.FLOP, estado.mano.calle)
        assertEquals(75L, estado.mano.pozo)
    }

    private fun iniciarConPilas(pilas: List<Long>): EstadoMotor {
        val config = ConfiguracionPartida(cantidadJugadores = pilas.size)
        val jugadores = pilas.mapIndexed { i, fichas ->
            Jugador(JugadorId(i), "J$i", Asiento(i), fichas)
        }
        return InicioMano().iniciar(config, jugadores, Asiento(0), Mazo.crear(),
            cr.ac.tec.pokerhorse.core.variants.TexasHoldem, 0)
    }

    @Test fun mediaApuestaAllInReabreAccionYCuentaComoAumento() {
        var estado = iniciarConPilas(listOf(1000L, 30L, 1970L))
        estado = avanzar(estado, Accion.Call)
        estado = avanzar(estado, Accion.AllIn) // de 20 a 30: exactamente media apuesta
        assertEquals(1, estado.mano.aumentosCalle)
        assertTrue(Accion.Raise(50L) in motor.accionesLegales(estado))
        estado = avanzar(estado, Accion.Call)
        assertEquals(JugadorId(0), estado.mano.turno)
        assertTrue(Accion.Raise(50L) in motor.accionesLegales(estado))
        estado = avanzar(estado, Accion.Raise(50L))
        assertEquals(2, estado.mano.aumentosCalle)
        assertEquals(3000L, estado.mano.totalFichas)
    }

    @Test fun allInAcumuladosReabrenSoloAlJugadorQueEnfrentaMediaApuesta() {
        var estado = iniciarConPilas(listOf(1000L, 30L, 2944L, 1000L, 26L))
        assertEquals(JugadorId(3), estado.mano.turno)
        estado = avanzar(estado, Accion.Call)    // J3 iguala 20
        estado = avanzar(estado, Accion.AllIn)   // J4 sube a 26 (< media)
        estado = avanzar(estado, Accion.Call)    // J0 iguala 26
        estado = avanzar(estado, Accion.AllIn)   // J1 sube a 30 (acumulado 10)
        estado = avanzar(estado, Accion.Call)    // J2 iguala 30
        assertEquals(1, estado.mano.aumentosCalle)
        assertEquals(JugadorId(3), estado.mano.turno)
        assertTrue(Accion.Raise(50L) in motor.accionesLegales(estado))
        estado = avanzar(estado, Accion.Call)
        assertEquals(JugadorId(0), estado.mano.turno)
        assertFalse(motor.accionesLegales(estado).any { it is Accion.Raise })
        assertEquals(5000L, estado.mano.totalFichas)
    }

    @Test fun aperturaAllInCortaSeCompletaALaApuestaBase() {
        var estado = iniciarConPilas(listOf(1000L, 25L, 1975L))
        estado = avanzar(estado, Accion.Call)
        estado = avanzar(estado, Accion.Call)
        estado = avanzar(estado, Accion.Check)
        assertEquals(Calle.FLOP, estado.mano.calle)
        assertEquals(JugadorId(1), estado.mano.turno)
        estado = avanzar(estado, Accion.AllIn)   // quedan 5 fichas
        assertTrue(Accion.Raise(20L) in motor.accionesLegales(estado))
        assertFalse(Accion.Raise(25L) in motor.accionesLegales(estado))
        estado = avanzar(estado, Accion.Raise(20L))
        assertEquals(0, estado.mano.aumentosCalle)
        assertEquals(20L, estado.mano.apuestaVigente)
        assertEquals(3000L, estado.mano.totalFichas)
    }

    @Test fun aperturaAllInDesdeMediaApuestaPermiteSubidaCompleta() {
        var estado = iniciarConPilas(listOf(1000L, 30L, 1970L))
        estado = avanzar(estado, Accion.Call)
        estado = avanzar(estado, Accion.Call)
        estado = avanzar(estado, Accion.Check)
        assertEquals(Calle.FLOP, estado.mano.calle)
        estado = avanzar(estado, Accion.AllIn) // apertura de 10, umbral exacto
        assertTrue(Accion.Raise(30L) in motor.accionesLegales(estado))
        assertFalse(Accion.Raise(20L) in motor.accionesLegales(estado))
        assertEquals(0, estado.mano.aumentosCalle)
    }
}
