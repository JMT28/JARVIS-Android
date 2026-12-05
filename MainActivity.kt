package com.jarvis.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF080D16)
private val Panel = Color(0xFF111B2A)
private val Panel2 = Color(0xFF172438)
private val Cyan = Color(0xFF35D7F2)
private val Blue = Color(0xFF3987FF)
private val Muted = Color(0xFF8EA2BA)
private val Ink = Color(0xFFEAF4FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JarvisDashboard() }
    }
}

@Composable
fun JarvisDashboard() {
    var command by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf(0) }
    MaterialTheme(colorScheme = darkColorScheme(primary = Cyan, secondary = Blue, background = Bg, surface = Panel)) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    listOf("Painel", "Histórico", "Ajustes").forEachIndexed { i, label ->
                        NavigationBarItem(
                            selected = tab == i, onClick = { tab = i },
                            icon = { Icon(listOf(Icons.Default.Dashboard, Icons.Default.History, Icons.Default.Settings)[i], null) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { inset ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().background(Bg).padding(inset),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("J.A.R.V.I.S.", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                            Text("CENTRAL DE COMANDO  •  V0.1.0", color = Muted, fontSize = 10.sp, letterSpacing = 1.2.sp)
                        }
                        Surface(color = Color(0xFF12382F), shape = RoundedCornerShape(50)) {
                            Text("● INTERFACE ATIVA", color = Color(0xFF5CE0B0), fontSize = 10.sp, modifier = Modifier.padding(10.dp))
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatusCard("MOTOR DE IA", "NÃO CONFIGURADO", "Aguardando conexão", Modifier.weight(1f))
                        StatusCard("MEMÓRIA", "LOCAL", "Preparada para integração", Modifier.weight(1f))
                    }
                }
                item {
                    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text("SISTEMA", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Text("Interface nativa inicializada.", color = Ink, fontSize = 16.sp)
                        Text("O backend e o motor de IA ainda não foram conectados.", color = Muted, fontSize = 12.sp)
                    }
                }
                item {
                    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(if (tab == 0) "CONSOLE DE CONVERSA" else listOf("CONSOLE DE CONVERSA", "HISTÓRICO", "CONFIGURAÇÕES")[tab], color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Surface(color = Panel2, shape = RoundedCornerShape(12.dp)) {
                            Column(Modifier.fillMaxWidth().padding(13.dp)) {
                                Text("JARVIS", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(5.dp))
                                Text("Aguardando comando. Esta versão ainda não envia mensagens.", color = Ink, fontSize = 14.sp)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = command, onValueChange = { command = it }, modifier = Modifier.weight(1f),
                                placeholder = { Text("Digite um comando...") }, singleLine = true
                            )
                            IconButton(onClick = { }) { Icon(Icons.Default.Send, "Enviar", tint = Cyan) }
                        }
                    }
                }
                item {
                    Text("MÓDULOS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        ModuleCard("VOZ", Icons.Default.Mic, Modifier.weight(1f))
                        ModuleCard("MEMÓRIA", Icons.Default.Memory, Modifier.weight(1f))
                        ModuleCard("FERRAMENTAS", Icons.Default.Build, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusCard(title: String, value: String, detail: String, modifier: Modifier) {
    Column(modifier.background(Panel, RoundedCornerShape(16.dp)).padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(title, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text(detail, color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun ModuleCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    Column(modifier.background(Panel2, RoundedCornerShape(14.dp)).padding(vertical = 15.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Blue)
        Spacer(Modifier.height(7.dp))
        Text(title, color = Ink, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}
