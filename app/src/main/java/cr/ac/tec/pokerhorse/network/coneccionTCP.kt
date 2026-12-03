package cr.ac.tec.pokerhorse.network

import java.net.Socket

class ConexionTCP(private val socket: Socket) {

    private val entrada = socket.getInputStream().bufferedReader(Charsets.UTF_8)
    private val salida = socket.getOutputStream().bufferedWriter(Charsets.UTF_8)

    fun enviar(mensaje: String){
        val msg= mensaje+"\n"
        salida.write(msg)
        salida.flush()
    }
    fun recibir(): String?{
        return entrada.readLine()
    }
    fun cerrar(){
        socket.close()
    }
}