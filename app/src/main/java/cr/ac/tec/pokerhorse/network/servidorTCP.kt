package cr.ac.tec.pokerhorse.network

import java.net.ServerSocket
import java.net.Socket

class ServidorTCP(private val puerto: Int = 5000){
    private var servidor: ServerSocket? = null
    fun iniciar(){
        check(servidor==null){
            "El servidor ya esta iniciado"
        }
        servidor = ServerSocket(puerto)

    }
    fun aceptarCliente(): ConexionTCP{
        val servidorSocket = checkNotNull(servidor){
            "El servidor no esta iniciado"
        }
        return ConexionTCP(servidorSocket.accept())
    }
    fun detener(){
        val servidorSocket = checkNotNull(servidor){
            "El servidor no esta iniciado"
        }
        servidorSocket.close()
        servidor = null
    }
}