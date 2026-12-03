package cr.ac.tec.pokerhorse.network

import java.net.Socket

class ClienteTCP(
    private val direccionIP: String,
    private val puerto: Int = 5000
) {
    private var coneccion: ConexionTCP? = null

    fun conectar(): ConexionTCP {
        check(coneccion == null) {
            "El cliente ya está conectado"
        }

        val nuevaConexion = ConexionTCP(Socket(direccionIP, puerto))

        coneccion = nuevaConexion
        return nuevaConexion
    }

    fun desconectar() {
        val clienteSocket = checkNotNull(coneccion){
            "No se ha conectado a ningún servidor"
        }
        clienteSocket.cerrar()
        coneccion=null
    }
}