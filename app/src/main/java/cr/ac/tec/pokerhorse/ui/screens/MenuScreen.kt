package cr.ac.tec.pokerhorse.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cr.ac.tec.pokerhorse.R
import cr.ac.tec.pokerhorse.application.Personaje
import cr.ac.tec.pokerhorse.ui.components.PixelSprite
import cr.ac.tec.pokerhorse.ui.components.retratoPersonaje
import cr.ac.tec.pokerhorse.ui.theme.*

private val FuenteMenu = FontFamily(Font(R.font.horse_pixel))
private val PanelMenu = Color(0xED28241F)
private val VerdeMenu = Color(0xFF315841)

@Composable
fun MenuScreen(
    jugar: () -> Unit,
    lan: () -> Unit,
    personaje: Personaje,
    elegir: (Personaje) -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Fondo)) {
        PixelSprite(R.drawable.tavern_background, Modifier.matchParentSize(), llenar = true)
        Box(Modifier.matchParentSize().background(Color(0x99221B15)))
        val horizontal = maxWidth >= 580.dp && maxWidth > maxHeight
        val alto = maxHeight
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .heightIn(min = (alto - 20.dp).coerceAtLeast(0.dp)),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (horizontal) {
                Row(
                    Modifier.widthIn(max = 900.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EntradaTaberna(jugar, lan, Modifier.weight(0.43f))
                    SelectorPersonaje(personaje, elegir, Modifier.weight(0.57f))
                }
            } else {
                EntradaTaberna(jugar, lan, Modifier.widthIn(max = 430.dp).fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                SelectorPersonaje(personaje, elegir, Modifier.widthIn(max = 430.dp).fillMaxWidth())
            }
        }
    }
}

@Composable
private fun EntradaTaberna(jugar: () -> Unit, lan: () -> Unit, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically) {
            PixelSprite(R.drawable.card_spades_a, Modifier.size(27.dp, 40.dp))
            PixelSprite(R.drawable.chip_500, Modifier.size(30.dp))
            PixelSprite(R.drawable.card_hearts_k, Modifier.size(27.dp, 40.dp))
        }
        Text("POKER", fontFamily = FuenteMenu, fontSize = 31.sp, color = Marfil,
            textAlign = TextAlign.Center)
        Text("H O R S E", fontFamily = FuenteMenu, fontSize = 24.sp, color = Dorado,
            textAlign = TextAlign.Center)
        Text("La taberna de las cinco variantes", fontFamily = FuenteMenu,
            fontSize = 11.sp, color = Marfil, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        BotonMenu("Partida local", VerdeMenu, jugar)
        BotonMenu("Multijugador LAN", Madera, lan)
        Text("Fichas virtuales · Sin conexión a Internet", fontSize = 11.sp,
            color = Marfil, textAlign = TextAlign.Center)
    }
}

@Composable
private fun BotonMenu(titulo: String, color: Color, accion: () -> Unit) {
    Button(
        onClick = accion,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = CutCornerShape(5.dp),
        border = BorderStroke(1.dp, Dorado),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Marfil)
    ) {
        Text(titulo, fontFamily = FuenteMenu, fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun SelectorPersonaje(personaje: Personaje, elegir: (Personaje) -> Unit, modifier: Modifier) {
    val forma = CutCornerShape(7.dp)
    Column(
        modifier.background(PanelMenu, forma).border(1.dp, Dorado, forma).padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text("ELEGÍ TU PERSONAJE", color = Dorado, fontFamily = FuenteMenu,
            fontSize = 13.sp, textAlign = TextAlign.Center)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PixelSprite(retratoPersonaje(personaje).recurso, Modifier.size(60.dp),
                descripcion = personaje.nombre)
            Column(Modifier.weight(1f)) {
                Text(personaje.nombre, color = Marfil, fontFamily = FuenteMenu, fontSize = 17.sp)
                Text("Tu aventurero en cualquier mesa", color = Dorado, fontSize = 11.sp)
            }
        }
        BoxWithConstraints(Modifier.fillMaxWidth().selectableGroup()) {
            val columnas = if (maxWidth >= 270.dp) 4 else 2
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Personaje.entries.chunked(columnas).forEach { grupo ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        grupo.forEach { opcion ->
                            val seleccionado = opcion == personaje
                            Column(
                                Modifier.weight(1f)
                                    .background(if (seleccionado) VerdeMenu else Color(0xFF3A3026), forma)
                                    .border(if (seleccionado) 2.dp else 1.dp,
                                        if (seleccionado) Dorado else Madera, forma)
                                    .selectable(selected = seleccionado, role = Role.RadioButton,
                                        onClick = { elegir(opcion) })
                                    .heightIn(min = 48.dp).padding(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                PixelSprite(retratoPersonaje(opcion).recurso, Modifier.size(39.dp))
                                Text(opcion.nombre, color = if (seleccionado) Dorado else Marfil,
                                    fontSize = 10.sp, textAlign = TextAlign.Center,
                                    maxLines = 2)
                            }
                        }
                        repeat(columnas - grupo.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}
