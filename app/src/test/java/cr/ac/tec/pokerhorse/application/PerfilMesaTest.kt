package cr.ac.tec.pokerhorse.application

import cr.ac.tec.pokerhorse.core.domain.ConfiguracionPartida
import cr.ac.tec.pokerhorse.core.domain.JugadorId
import org.junit.Assert.*
import org.junit.Test

class PerfilMesaTest {
    @Test fun eleccionLocalYRetratosDeBots() {
        val sesion = SesionLocal.crear(ConfiguracionPartida(cantidadJugadores = 8),
            "Gabriel", personaje = Personaje.ELFO)
        val perfiles = sesion.perfiles.value
        assertEquals(PerfilJugador(Personaje.ELFO, false), perfiles[JugadorId(0)])
        assertEquals(7, perfiles.values.count { it.bot })
        assertEquals(8, perfiles.values.map { it.personaje }.distinct().size)
    }

    @Test fun dosHumanosPuedenElegirElMismoPersonaje() {
        val perfiles = asignarPerfiles(8, mapOf(
            JugadorId(0) to Personaje.RANA, JugadorId(1) to Personaje.RANA))
        assertEquals(PerfilJugador(Personaje.RANA, false), perfiles[JugadorId(0)])
        assertEquals(PerfilJugador(Personaje.RANA, false), perfiles[JugadorId(1)])
        val bots = perfiles.values.filter { it.bot }.map { it.personaje }
        assertEquals(6, bots.distinct().size)
        assertFalse(Personaje.RANA in bots)
    }

    @Test fun turnoHumanoNuncaEsTurnoDeBot() {
        val perfiles = asignarPerfiles(3, mapOf(
            JugadorId(0) to Personaje.CABALLERO, JugadorId(1) to Personaje.OSO))
        assertFalse(perfiles.esTurnoBot(JugadorId(0)))
        assertFalse(perfiles.esTurnoBot(JugadorId(1)))
        assertTrue(perfiles.esTurnoBot(JugadorId(2)))
        assertFalse(perfiles.esTurnoBot(null))
        assertFalse(perfiles.esTurnoBot(JugadorId(7)))
    }
}
