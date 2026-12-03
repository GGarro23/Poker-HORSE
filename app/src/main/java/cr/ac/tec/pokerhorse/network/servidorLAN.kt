package cr.ac.tec.pokerhorse.network

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

class ServidorLAN(private val puerto: Int = 5000) {

    private val servidor = ServidorTCP(puerto)

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    private var trabajoEscucha: Job? = null

    private val conexiones =
        ConcurrentHashMap.newKeySet<ConexionTCP>()

    private val trabajosClientes =
        ConcurrentHashMap.newKeySet<Job>()

    fun iniciar() {
        check(trabajoEscucha == null) {
            "El servidor LAN ya está iniciado"
        }

        servidor.iniciar()

        trabajoEscucha = scope.launch {
            try {
                while (isActive) {
                    val conexion = servidor.aceptarCliente()

                    conexiones.add(conexion)

                    val trabajo = scope.launch {
                        atenderCliente(conexion)
                    }

                    trabajosClientes.add(trabajo)

                    trabajo.invokeOnCompletion {
                        trabajosClientes.remove(trabajo)
                    }
                }
            } catch (e: IOException) {
                if (isActive) {
                    println("Error del servidor: ${e.message}")
                }
            }
        }
    }

    private fun atenderCliente(conexion: ConexionTCP) {
        try {
            while (true) {
                val mensaje = conexion.recibir() ?: break

                conexion.enviar(mensaje)
            }
        } catch (e: IOException) {
            println("Error de conexión: ${e.message}")
        } finally {
            cerrarConexion(conexion)
            conexiones.remove(conexion)
        }
    }

    private fun cerrarConexion(conexion: ConexionTCP) {
        try {
            conexion.cerrar()
        } catch (e: IOException) {
            println("Error al cerrar conexión: ${e.message}")
        }
    }

    suspend fun detener() = withContext(Dispatchers.IO) {
        val trabajo = trabajoEscucha
            ?: return@withContext

        trabajo.cancel()

        servidor.detener()

        trabajo.join()

        val clientes = trabajosClientes.toList()

        conexiones.toList().forEach { conexion ->
            cerrarConexion(conexion)
        }

        clientes.forEach { cliente ->
            cliente.join()
        }

        conexiones.clear()
        trabajosClientes.clear()

        trabajoEscucha = null
    }
}