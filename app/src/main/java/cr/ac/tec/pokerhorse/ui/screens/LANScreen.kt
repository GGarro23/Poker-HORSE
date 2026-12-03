package cr.ac.tec.pokerhorse.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import android.content.pm.PackageManager
import android.os.Build
import cr.ac.tec.pokerhorse.core.domain.ConfiguracionPartida

@Composable
fun LANScreen(procesando: Boolean, error: String?,
              alojar: (ConfiguracionPartida, String, Int) -> Unit,
              unir: (String, String) -> Unit, volver: () -> Unit) {
    var nombre by rememberSaveable { mutableStateOf("Jugador") }
    var ip by rememberSaveable { mutableStateOf("") }
    var total by rememberSaveable { mutableStateOf(4) }
    var humanos by rememberSaveable { mutableStateOf(2) }
    var permisoError by remember { mutableStateOf(false) }
    var pendiente by remember { mutableStateOf<(() -> Unit)?>(null) }
    val context = LocalContext.current
    val permiso = "android.permission.ACCESS_LOCAL_NETWORK"
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        permisoError = !concedido
        if (concedido) pendiente?.invoke()
        pendiente = null
    }
    fun conPermiso(accion: () -> Unit) {
        if (Build.VERSION.SDK_INT >= 37 && context.checkSelfPermission(permiso) != PackageManager.PERMISSION_GRANTED) {
            pendiente = accion
            launcher.launch(permiso)
        } else accion()
    }
    var direcciones by remember { mutableStateOf("") }
    LaunchedEffect(Unit, procesando) {
        direcciones = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                java.net.NetworkInterface.getNetworkInterfaces().toList()
                    .filter { it.isUp && !it.isLoopback }
                    .flatMap { it.inetAddresses.toList() }
                    .filterIsInstance<java.net.Inet4Address>()
                    .filter { !it.isLoopbackAddress }
                    .joinToString { it.hostAddress.orEmpty() }
            }.getOrDefault("")
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Multijugador LAN", style = MaterialTheme.typography.headlineSmall)
        Text("Conectá los dispositivos a la misma Wi-Fi o hotspot. Puerto: 5000.")
        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, enabled = !procesando, singleLine = true)
        Text("Crear sala")
        if (direcciones.isNotBlank()) Text("IP de este equipo: $direcciones")
        Row {
            OutlinedButton(onClick = { total--; humanos = minOf(humanos, total) }, enabled = !procesando && total > 2) { Text("−") }
            Text(" $total asientos ")
            OutlinedButton(onClick = { total++ }, enabled = !procesando && total < 8) { Text("+") }
        }
        Row {
            OutlinedButton(onClick = { humanos-- }, enabled = !procesando && humanos > 1) { Text("−") }
            Text(" $humanos humanos · ${total - humanos} bots ")
            OutlinedButton(onClick = { humanos++ }, enabled = !procesando && humanos < total) { Text("+") }
        }
        Button(enabled = !procesando && nombre.isNotBlank(), onClick = {
            conPermiso { alojar(ConfiguracionPartida(cantidadJugadores = total), nombre.trim(), humanos) }
        }) { Text("Crear sala") }
        HorizontalDivider()
        OutlinedTextField(ip, { ip = it }, label = { Text("IP del anfitrión") }, singleLine = true, enabled = !procesando)
        Button(enabled = !procesando && ip.isNotBlank() && nombre.isNotBlank(), onClick = {
            conPermiso { unir(ip.trim(), nombre.trim()) }
        }) { Text("Unirse") }
        if (procesando) { LinearProgressIndicator(); Text("Esperando conexión o jugadores (máximo 2 minutos)") }
        if (permisoError) Text("Permiso de red local denegado")
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        OutlinedButton(onClick = volver, enabled = !procesando) { Text("Volver") }
    }
}
