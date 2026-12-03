package cr.ac.tec.pokerhorse.network

import cr.ac.tec.pokerhorse.application.Personaje
import cr.ac.tec.pokerhorse.application.PerfilJugador
import cr.ac.tec.pokerhorse.core.domain.*
import cr.ac.tec.pokerhorse.core.engine.RespuestaComando
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Test

class IntegracionLANTest {
    @Test fun dosJugadoresYAccionAutoritativa() = runBlocking {
        val host = AnfitrionLAN(ConfiguracionPartida(cantidadJugadores = 2), "Host", 2, 0, Personaje.OSO)
        try {
            val remoto = SesionRemotaLAN.conectar("127.0.0.1", "Invitado", host.puerto, Personaje.ELFO)
            try {
                val local = withTimeout(5000) { host.esperarPartida() }
                val h = local.vista.value
                val r = remoto.vista.value
                assertEquals(JugadorId(0), h.vista.jugadorId)
                assertEquals(JugadorId(1), r.vista.jugadorId)
                assertEquals(h.revision, r.revision)
                assertTrue(h.vista.propias.intersect(r.vista.propias.toSet()).isEmpty())
                val perfiles = local.perfiles.value
                assertEquals(PerfilJugador(Personaje.OSO, false), perfiles[JugadorId(0)])
                assertEquals(PerfilJugador(Personaje.ELFO, false), perfiles[JugadorId(1)])
                assertEquals(perfiles, remoto.perfiles.value)
                val mensaje = ProtocoloLAN.vista(r, perfiles)
                assertEquals(r, ProtocoloLAN.vista(mensaje))
                assertEquals(perfiles, ProtocoloLAN.perfiles(mensaje))
                assertEquals(RespuestaComando.RevisionObsoleta, remoto.aplicar(r.revision - 1, Accion.Fold))
                assertEquals(RespuestaComando.Rechazado(ErrorDominio.ACCION_NO_PERMITIDA),
                    remoto.siguienteMano(r.revision))
                val actor = if (h.vista.turno == h.vista.jugadorId) local else remoto
                val v = actor.vista.value
                val accion = v.vista.accionesLegales.first()
                assertTrue(actor.aplicar(v.revision, accion) is RespuestaComando.Aceptado)
                val actualizado = withTimeout(5000) { remoto.vista.first { it.revision > r.revision } }
                assertEquals(local.vista.value.revision, actualizado.revision)
                remoto.close()
                val trasSalida = withTimeout(5000) {
                    local.perfiles.first { it[JugadorId(1)]?.bot == true }
                }
                assertEquals(PerfilJugador(Personaje.ELFO, true), trasSalida[JugadorId(1)])
            } finally { remoto.close() }
        } finally { host.close() }
    }
}
