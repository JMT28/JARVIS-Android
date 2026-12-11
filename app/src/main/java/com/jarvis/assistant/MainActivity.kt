
package com.jarvis.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jarvis.assistant.data.JarvisDatabase
import com.jarvis.assistant.data.UserPreferencesRepository
import com.jarvis.assistant.data.MessageRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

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

        setContent {
            val jarvisViewModel: JarvisViewModel = viewModel()

            JarvisDashboard(jarvisViewModel)
        }
    }
}

@Composable
fun JarvisDashboard(
    viewModel: JarvisViewModel
) {
    var command by remember { mutableStateOf("") }
    var tab by remember { mutableIntStateOf(0) }

        val messages by viewModel.messages.collectAsStateWithLifecycle()

    val savedAddressForm by viewModel.addressForm.collectAsStateWithLifecycle()

    var addressFormInput by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(savedAddressForm) {
        if (addressFormInput == null) {
            addressFormInput = savedAddressForm
        }
    }

    LaunchedEffect(addressFormInput) {
        val value = addressFormInput ?: return@LaunchedEffect

        delay(500)

        viewModel.saveAddressForm(value)
    }

    var showClearDialog by remember { mutableStateOf(false) }

    val messages by repository.messages.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    val scope = rememberCoroutineScope()
    val assistantEngine = remember { AssistantEngine() }
    val listState = rememberLazyListState()

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Cyan,
            secondary = Blue,
            background = Bg,
            surface = Panel
        )
    ) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    listOf("Painel", "Histórico", "Ajustes")
                        .forEachIndexed { i, label ->
                            NavigationBarItem(
                                selected = tab == i,
                                onClick = { tab = i },
                                icon = {
                                    Icon(
                                        listOf(
                                            Icons.Default.Dashboard,
                                            Icons.Default.History,
                                            Icons.Default.Settings
                                        )[i],
                                        null
                                    )
                                },
                                label = { Text(label) }
                            )
                        }
                }
            }
        ) { inset ->

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Bg)
                    .padding(inset),
                state = listState,
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "J.A.R.V.I.S.",
                                color = Ink,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "CENTRAL DE COMANDO  •  V0.1.0",
                                color = Muted,
                                fontSize = 10.sp,
                                letterSpacing = 1.2.sp
                            )
                        }

                        Surface(
                            color = Color(0xFF12382F),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                "● INTERFACE ATIVA",
                                color = Color(0xFF5CE0B0),
                                fontSize = 10.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatusCard(
                            "MOTOR DE RESPOSTAS",
                            "LOCAL ATIVO",
                            "Respostas básicas disponíveis",
                            Modifier.weight(1f)
                        )

                        StatusCard(
                            "MEMÓRIA",
                            "LOCAL",
                            "${messages.size} mensagens salvas",
                            Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .background(Panel, RoundedCornerShape(18.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Text(
                            "SISTEMA",
                            color = Cyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )

                        Text(
                            "Banco de dados local inicializado.",
                            color = Ink,
                            fontSize = 16.sp
                        )

                        Text(
                            "Histórico salvo neste dispositivo.",
                            color = Muted,
                            fontSize = 12.sp
                        )
                    }
                }

                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .background(Panel, RoundedCornerShape(18.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                when (tab) {
                                    1 -> "HISTÓRICO DE CONVERSAS"
                                    2 -> "CONFIGURAÇÕES"
                                    else -> "CONSOLE DE CONVERSA"
                                },
                                color = Cyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )

                            if (messages.isNotEmpty()) {
                                TextButton(
                                    onClick = {
                                        showClearDialog = true
                                    }
                                ) {
                                    Text("Limpar", color = Muted)
                                }
                            }
                        }

                        if (tab == 2) {
                            Text(
                                "PERSONALIZAÇÃO",
                                color = Cyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Como devo chamar você?",
                                color = Ink,
                                fontSize = 15.sp
                            )

                            OutlinedTextField(
                                value = addressFormInput ?: "",
                                onValueChange = {
                                    addressFormInput = it
                                },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text("Digite seu nome ou tratamento...")
                                },
                                singleLine = true,
                                enabled = addressFormInput != null
                            )

                            Text(
                                "Essa informação será salva automaticamente.",
                                color = Muted,
                                fontSize = 11.sp
                            )
                        } else {
                            if (messages.isEmpty()) {
                                MessageBubble(
                                    role = "assistant",
                                    content = "Olá. Histórico inicializado. Aguardando comando.",
                                    saved = false
                                )
                            } else {
                                messages.forEach { message ->
                                    MessageBubble(
                                        role = message.role,
                                        content = message.content,
                                        saved = true
                                    )
                                }
                            }

                            if (tab == 0) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = command,
                                        onValueChange = {
                                            command = it
                                        },
                                        modifier = Modifier.weight(1f),
                                        placeholder = {
                                            Text("Digite uma mensagem...")
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            imeAction = ImeAction.Send
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onSend = {
                                                saveTestMessage(
                                                    command,
                                                    repository,
                                                    assistantEngine,
                                                    addressFormInput ?: "senhor",
                                                    scope
                                                ) {
                                                    command = ""
                                                }
                                            }
                                        )
                                    )

                                    IconButton(
                                        onClick = {
                                            saveTestMessage(
                                                command,
                                                repository,
                                                assistantEngine,
                                                addressFormInput ?: "senhor",
                                                scope
                                            ) {
                                                command = ""
                                            }
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Send,
                                            "Enviar",
                                            tint = Cyan
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        "MÓDULOS",
                        color = Muted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        ModuleCard(
                            "VOZ",
                            Icons.Default.Mic,
                            Modifier.weight(1f)
                        )

                        ModuleCard(
                            "MEMÓRIA",
                            Icons.Default.Memory,
                            Modifier.weight(1f)
                        )

                        ModuleCard(
                            "FERRAMENTAS",
                            Icons.Default.Build,
                            Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (showClearDialog) {
            AlertDialog(
                onDismissRequest = {
                    showClearDialog = false
                },
                title = {
                    Text("Apagar histórico?")
                },
                text = {
                    Text("Todas as mensagens salvas neste dispositivo serão apagadas.")
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            scope.launch {
                                repository.deleteHistory()
                                showClearDialog = false
                            }
                        }
                    ) {
                        Text("Apagar", color = Color.Red)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showClearDialog = false
                        }
                    ) {
                        Text("Cancelar")
                    }
                },
                containerColor = Panel,
                titleContentColor = Ink,
                textContentColor = Muted
            )
        }
    }
}

private fun saveTestMessage(
    command: String,
    repository: MessageRepository,
    assistantEngine: AssistantEngine,
    addressForm: String,
    scope: kotlinx.coroutines.CoroutineScope,
    onSaved: () -> Unit
) {
    val text = command.trim()

    if (text.isEmpty()) return

    scope.launch {
        repository.saveMessage("user", text)

        val response = assistantEngine.respond(
            text,
            addressForm
        )

        repository.saveMessage("assistant", response)

        onSaved()
    }
}

@Composable
private fun MessageBubble(
    role: String,
    content: String,
    saved: Boolean
) {
    val isUser = role == "user"

    Column(
        Modifier
            .fillMaxWidth()
            .background(
                if (isUser) Color(0xFF142B43) else Panel2,
                RoundedCornerShape(12.dp)
            )
            .padding(13.dp)
    ) {
        Text(
            if (isUser) "VOCÊ" else "JARVIS",
            color = if (isUser) Blue else Cyan,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(5.dp))

        Text(
            content,
            color = Ink,
            fontSize = 14.sp
        )

        if (saved) {
            Spacer(Modifier.height(5.dp))

            Text(
                "SALVO NO DISPOSITIVO",
                color = Muted,
                fontSize = 8.sp
            )
        }
    }
}

@Composable
private fun StatusCard(
    title: String,
    value: String,
    detail: String,
    modifier: Modifier
) {
    Column(
        modifier
            .background(Panel, RoundedCornerShape(16.dp))
            .padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(
            title,
            color = Muted,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            value,
            color = Cyan,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            detail,
            color = Muted,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun ModuleCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier
) {
    Column(
        modifier
            .background(Panel2, RoundedCornerShape(14.dp))
            .padding(vertical = 15.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = Blue)

        Spacer(Modifier.height(7.dp))

        Text(
            title,
            color = Ink,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
