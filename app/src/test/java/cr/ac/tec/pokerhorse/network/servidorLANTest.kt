package cr.ac.tec.pokerhorse.network

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ServidorLANTest {

    @Test(timeout = 10000)
    fun multiplesClientes() {
        runBlocking {
            val servidor = ServidorLAN(5000)

            val cliente1 = ClienteTCP("127.0.0.1", 5000)
            val cliente2 = ClienteTCP("127.0.0.1", 5000)
            val cliente3 = ClienteTCP("127.0.0.1", 5000)

            servidor.iniciar()

            try {
                val conexion1 = cliente1.conectar()
                val conexion2 = cliente2.conectar()
                val conexion3 = cliente3.conectar()

                conexion1.enviar("Jugador 1")
                conexion2.enviar("Jugador 2")
                conexion3.enviar("Jugador 3")

                assertEquals("Jugador 3", conexion3.recibir())
                assertEquals("Jugador 2", conexion2.recibir())
                assertEquals("Jugador 1", conexion1.recibir())

                servidor.detener()

                assertNull(conexion1.recibir())
                assertNull(conexion2.recibir())
                assertNull(conexion3.recibir())

            } finally {
                servidor.detener()

                runCatching { cliente1.desconectar() }
                runCatching { cliente2.desconectar() }
                runCatching { cliente3.desconectar() }
            }
        }
    }
}