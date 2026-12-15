
package com.jarvis.assistant

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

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
    var apiToken by remember { mutableStateOf("") }

    var tokenSaved by remember {
        mutableStateOf(viewModel.hasApiToken())
    }

    val context = LocalContext.current

    LaunchedEffect(Unit) {
    VoiceCommandBus.commands.collect { command ->
        viewModel.sendMessage(command)
    }
    }

    val voiceDiagnostic by VoiceDiagnostic.state
    .collectAsStateWithLifecycle()

    
var whisperImportStatus by remember {
    mutableStateOf("Modelo Whisper ainda não importado.")
}

val whisperImporter = remember(context) {
    WhisperModelImporter(context)
}

val whisperFilePicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetMultipleContents()
) { uris ->

    if (uris.isNotEmpty()) {
        try {
            val imported = whisperImporter.importModels(uris)

            val manager = WhisperModelManager(context)

            whisperImportStatus = if (manager.isModelAvailable()) {
                "Whisper instalado! Os três arquivos estão disponíveis."
            } else {
                "Importados: ${imported.size}/3. Faltam: ${
                    manager.getMissingFiles().joinToString()
                }"
            }
        } catch (e: Exception) {
            whisperImportStatus = "Erro ao importar: ${e.message}"
        }
    }
}


    // Controle do microfone
    var microphoneEnabled by remember {
        mutableStateOf(false)
    }

    val microphonePermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {
                val intent = Intent(
                    context,
                    MicrophoneService::class.java
                ).apply {
                    action = MicrophoneService.ACTION_START
                }

                context.startForegroundService(intent)
                microphoneEnabled = true
            } else {
                microphoneEnabled = false
            }
        }

    // Ativação automática ao abrir o aplicativo
    LaunchedEffect(Unit) {
        val permissionGranted =
            context.checkSelfPermission(
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED

        if (permissionGranted) {
            val intent = Intent(
                context,
                MicrophoneService::class.java
            ).apply {
                action = MicrophoneService.ACTION_START
            }

            context.startForegroundService(intent)
            microphoneEnabled = true
        } else {
            microphonePermissionLauncher.launch(
                Manifest.permission.RECORD_AUDIO
            )
        }
    }

    val alarmManager = remember {
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    }

    var exactAlarmPermissionGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                alarmManager.canScheduleExactAlarms()
        )
    }

    val lifecycleOwner =
        androidx.lifecycle.compose.LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer =
            androidx.lifecycle.LifecycleEventObserver { _, event ->

                if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                    exactAlarmPermissionGranted =
                        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                            alarmManager.canScheduleExactAlarms()
                }
            }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    var notificationPermissionGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                context.checkSelfPermission(
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            notificationPermissionGranted = granted
        }

    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val addressForm by viewModel.addressForm.collectAsStateWithLifecycle()
    val isConnecting by viewModel.isConnecting.collectAsStateWithLifecycle()

    var showClearDialog by remember { mutableStateOf(false) }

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
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(
                                id = R.drawable.jarvis_logo
                            ),
                            contentDescription = "Logo do JARVIS",
                            modifier = Modifier
                                .width(70.dp)
                                .height(70.dp),
                            contentScale = ContentScale.Fit
                        )

                        Text(
                            "J.A.R.V.I.S.",
                            color = Ink,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                    }
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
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
                        Divider(color = Muted.copy(alpha = 0.3f))

Text(
    "DIAGNÓSTICO DE VOZ",
    color = Cyan,
    fontSize = 11.sp,
    fontWeight = FontWeight.Bold
)

Text(
    "Estado: ${voiceDiagnostic.status}",
    color = Ink,
    fontSize = 13.sp
)

Text(
    "Última transcrição:",
    color = Muted,
    fontSize = 12.sp
)

Text(
    voiceDiagnostic.transcription,
    color = Cyan,
    fontSize = 14.sp
)

                        
Button(
    onClick = {
        whisperFilePicker.launch("*/*")
    },
    modifier = Modifier.fillMaxWidth()
) {
    Icon(
        Icons.Default.FolderOpen,
        contentDescription = null
    )

    Spacer(Modifier.width(8.dp))

    Text("Importar modelos Whisper")
}

Text(
    whisperImportStatus,
    color = Cyan,
    fontSize = 12.sp
)


                        if (!notificationPermissionGranted) {
                            Button(
                                onClick = {
                                    notificationPermissionLauncher.launch(
                                        Manifest.permission.POST_NOTIFICATIONS
                                    )
                                }
                            ) {
                                Text("Ativar notificações")
                            }
                        } else {
                            Text(
                                "Notificações autorizadas.",
                                color = Color(0xFF5CE0B0),
                                fontSize = 12.sp
                            )
                        }

                        if (!exactAlarmPermissionGranted) {
                            Button(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                        val intent = Intent(
                                            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                            Uri.parse("package:${context.packageName}")
                                        )

                                        context.startActivity(intent)
                                    }
                                }
                            ) {
                                Text("Ativar alarmes e lembretes")
                            }
                        } else {
                            Text(
                                "Alarmes e lembretes autorizados.",
                                color = Color(0xFF5CE0B0),
                                fontSize = 12.sp
                            )
                        }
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

                            Divider(color = Muted.copy(alpha = 0.3f))

                            Text(
                                "CONEXÃO COM O SERVIDOR",
                                color = Cyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )

                            OutlinedTextField(
                                value = apiToken,
                                onValueChange = { apiToken = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Token de acesso") },
                                placeholder = { Text("Cole seu token aqui") },
                                singleLine = true,
                                visualTransformation =
                                    PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password
                                )
                            )

                            Button(
                                onClick = {
                                    if (apiToken.isNotBlank()) {
                                        viewModel.saveApiToken(apiToken)
                                        apiToken = ""
                                        tokenSaved = true
                                    }
                                },
                                enabled = apiToken.isNotBlank()
                            ) {
                                Text("Salvar token")
                            }

                            Text(
                                if (tokenSaved) "Token cadastrado."
                                else "Token não configurado.",
                                color = if (tokenSaved) {
                                    Color(0xFF5CE0B0)
                                } else {
                                    Muted
                                },
                                fontSize = 12.sp
                            )

                            OutlinedTextField(
                                value = addressForm,
                                onValueChange = {
                                    viewModel.saveAddressForm(it)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text("Digite seu nome ou tratamento...")
                                },
                                singleLine = true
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

                            if (tab == 0 && isConnecting) {
                                MessageBubble(
                                    role = "assistant",
                                    content = "Estou acordando, senhor...",
                                    saved = false
                                )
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
                                                if (command.isNotBlank()) {
                                                    viewModel.sendMessage(command)
                                                    command = ""
                                                }
                                            }
                                        )
                                    )

                                    IconButton(
                                        onClick = {
                                            if (command.isNotBlank()) {
                                                viewModel.sendMessage(command)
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
                            title = if (microphoneEnabled) {
                                "VOZ ATIVA"
                            } else {
                                "VOZ"
                            },
                            icon = if (microphoneEnabled) {
                                Icons.Default.Mic
                            } else {
                                Icons.Default.MicOff
                            },
                            modifier = Modifier.weight(1f),
                            active = microphoneEnabled,
                            onClick = {
                                if (microphoneEnabled) {
                                    context.stopService(
                                        Intent(
                                            context,
                                            MicrophoneService::class.java
                                        )
                                    )

                                    microphoneEnabled = false

                                } else {
                                    val permissionGranted =
                                        context.checkSelfPermission(
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED

                                    if (permissionGranted) {
                                        val intent = Intent(
                                            context,
                                            MicrophoneService::class.java
                                        ).apply {
                                            action = MicrophoneService.ACTION_START
                                        }

                                        context.startForegroundService(intent)
                                        microphoneEnabled = true
                                    } else {
                                        microphonePermissionLauncher.launch(
                                            Manifest.permission.RECORD_AUDIO
                                        )
                                    }
                                }
                            }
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
                    Text(
                        "Todas as mensagens salvas neste dispositivo serão apagadas."
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteHistory()
                            showClearDialog = false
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
    icon: ImageVector,
    modifier: Modifier,
    active: Boolean = false,
    onClick: () -> Unit = {}
) {
    Column(
        modifier
            .background(
                if (active) Color(0xFF123344) else Panel2,
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 15.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            icon,
            null,
            tint = if (active) Cyan else Blue
        )

        Spacer(Modifier.height(7.dp))

        Text(
            title,
            color = if (active) Cyan else Ink,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
