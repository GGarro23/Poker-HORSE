package cr.ac.tec.pokerhorse.network

import org.junit.Test
import org.junit.Assert.assertEquals

class ConexionTCPTest {

    @Test(timeout = 5000)
    fun comunicacionBidireccional() {
        val servidor = ServidorTCP(5000)
        val cliente = ClienteTCP("127.0.0.1", 5000)

        servidor.iniciar()

        try {
            val conexionCliente = cliente.conectar()

            try {
                val conexionServidor = servidor.aceptarCliente()

                try {
                    conexionCliente.enviar("Hola servidor")

                    assertEquals(
                        "Hola servidor",
                        conexionServidor.recibir()
                    )

                    conexionServidor.enviar("Hola cliente")

                    assertEquals(
                        "Hola cliente",
                        conexionCliente.recibir()
                    )
                } finally {
                    conexionServidor.cerrar()
                }
            } finally {
                cliente.desconectar()
            }
        } finally {
            servidor.detener()
        }
    }
}