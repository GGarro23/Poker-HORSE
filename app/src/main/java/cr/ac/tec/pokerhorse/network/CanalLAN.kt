package cr.ac.tec.pokerhorse.network

import java.net.Socket
import java.io.IOException
import org.json.JSONObject

/** Un lector por conexión; las escrituras se serializan. */
internal class CanalLAN(private val socket: Socket) : AutoCloseable {
    private val entrada = socket.getInputStream().bufferedReader(Charsets.UTF_8)
    private val salida = socket.getOutputStream().bufferedWriter(Charsets.UTF_8)
    @Synchronized fun enviar(j: JSONObject) {
        salida.write(j.toString())
        salida.write("\n")
        salida.flush()
    }
    fun recibir(): JSONObject? {
        val linea = StringBuilder()
        while (true) {
            val c = entrada.read()
            if (c == -1) {
                if (linea.isEmpty()) return null
                throw IOException("Mensaje incompleto")
            }
            if (c == 10) return JSONObject(linea.toString())
            if (linea.length >= 65536) throw IOException("Mensaje demasiado grande")
            linea.append(c.toChar())
        }
    }
    override fun close() { socket.close() }
}
