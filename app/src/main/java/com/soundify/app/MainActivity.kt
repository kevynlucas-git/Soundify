package com.soundify.app

import androidx.compose.foundation.isSystemInDarkTheme
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soundify.app.audio.AudioEffectsController
import com.soundify.app.haptics.HapticsController
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SoundifyTheme { SoundifyApp() } }
    }
    override fun onDestroy() { AudioEffectsController.release(); super.onDestroy() }
}

@Composable
private fun SoundifyTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val context = LocalContext.current
    val colors = when {
        android.os.Build.VERSION.SDK_INT >= 31 && dark -> dynamicDarkColorScheme(context)
        android.os.Build.VERSION.SDK_INT >= 31 -> dynamicLightColorScheme(context)
        dark -> darkColorScheme()
        else -> lightColorScheme()
    }
    MaterialTheme(colorScheme = colors, typography = Typography(), content = content)
}

private data class Feature(val title: String, val subtitle: String, val icon: ImageVector, val description: String)
private val features = listOf(
    Feature("Equalizer", "Controle suas frequências", Icons.Filled.Equalizer, "Equalizador de cinco bandas e reforço de graves. A disponibilidade depende do driver de áudio."),
    Feature("Volume Booster", "Ajuste a intensidade sonora", Icons.Filled.VolumeUp, "Aumento de ganho por LoudnessEnhancer quando suportado pelo dispositivo."),
    Feature("Volume Styles", "Personalize o painel de volume", Icons.Filled.Tune, "Prévia de estilos do painel dentro do Soundify. Substituir o painel global do sistema exige integração específica do fabricante/acessibilidade."),
    Feature("Custom Haptics", "Personalize suas vibrações", Icons.Filled.Vibration, "Teste padrões hápticos no Soundify. O Android não permite alterar globalmente toda vibração de outros aplicativos."),
    Feature("Custom Sounds", "Escolha seus sons", Icons.Filled.NotificationsActive, "Selecione um som para tocar quando o dispositivo for conectado à energia."),
    Feature("Call/Alarm Vibrations", "Configure padrões de vibração", Icons.Filled.Alarm, "Detecta notificações classificadas pelo Android como chamadas ou alarmes. Requer acesso às notificações.")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SoundifyApp() {
    var selected by remember { mutableStateOf<Feature?>(null) }
    var drawerOpen by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    ModalNavigationDrawer(
        drawerState = rememberDrawerState(if (drawerOpen) DrawerValue.Open else DrawerValue.Closed),
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(24.dp))
                Text("Soundify", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 24.dp))
                Text("AUDIO & HAPTICS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 24.dp, top = 4.dp, bottom = 20.dp))
                NavigationDrawerItem(label = { Text("Início") }, selected = selected == null && !settingsOpen, onClick = { selected = null; settingsOpen = false; drawerOpen = false }, icon = { Icon(Icons.Filled.Home, null) }, modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding))
                NavigationDrawerItem(label = { Text("Configurações") }, selected = settingsOpen, onClick = { settingsOpen = true; selected = null; drawerOpen = false }, icon = { Icon(Icons.Filled.Settings, null) }, modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding))
            }
        }
    ) {
        AnimatedContent(targetState = Triple(selected, settingsOpen, drawerOpen), transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "screen") { state ->
            when {
                state.second -> SettingsScreen(onBack = { settingsOpen = false })
                state.first != null -> FeatureScreen(state.first!!, onBack = { selected = null })
                else -> HomeScreen(onMenu = { drawerOpen = true }, onSettings = { settingsOpen = true }, onFeature = { selected = it })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(onMenu: () -> Unit, onSettings: () -> Unit, onFeature: (Feature) -> Unit) {
    Scaffold(topBar = {
        TopAppBar(title = { Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text("Soundify", fontWeight = FontWeight.Bold)
            Text("AUDIO & HAPTICS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
        } }, navigationIcon = { IconButton(onClick = onMenu) { Icon(Icons.Filled.Menu, "Abrir menu") } }, actions = { IconButton(onClick = onSettings) { Icon(Icons.Filled.Settings, "Configurações") } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background))
    }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp, 12.dp, 20.dp, 28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(26.dp)).padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Personalize sua experiência", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                Text("Som, volume e vibração em um só lugar.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = .82f))
            } }
            items(features) { f -> Surface(onClick = { onFeature(f) }, shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Box(Modifier.size(58.dp).background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) { Icon(f.icon, null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(28.dp)) }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) { Text(f.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold); Text(f.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } }
            item { Text("A disponibilidade de efeitos varia conforme o Android, o fabricante e a rota de áudio.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FeatureScreen(feature: Feature, onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("soundify", android.content.Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    var eqReady by remember { mutableStateOf(false) }
    var eqOn by remember { mutableStateOf(false) }
    var bassOn by remember { mutableStateOf(false) }
    var bass by remember { mutableFloatStateOf(450f) }
    var boostOn by remember { mutableStateOf(false) }
    var gain by remember { mutableFloatStateOf(300f) }
    var chargingOn by remember { mutableStateOf(prefs.getBoolean("charging_sound_enabled", false)) }
    var chargingUri by remember { mutableStateOf(prefs.getString("charging_sound_uri", null)) }
    var callVibration by remember { mutableStateOf(prefs.getBoolean("call_alarm_vibration_enabled", true)) }
    var hapticStyle by remember { mutableIntStateOf(0) }
    var volumeStyle by remember { mutableIntStateOf(prefs.getInt("volume_style", 0)) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) { try { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) { }; chargingUri = uri.toString(); prefs.edit().putString("charging_sound_uri", uri.toString()).apply() }
    }
    LaunchedEffect(feature.title) { if (feature.title == "Equalizer" || feature.title == "Volume Booster") eqReady = AudioEffectsController.initialize() }

    Scaffold(topBar = { TopAppBar(title = { Text(feature.title) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Voltar") } }) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item { Text(feature.description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            when (feature.title) {
                "Equalizer" -> {
                    item { SettingSwitch("Ativar equalizador", eqOn, { eqOn = it; scope.launch { AudioEffectsController.setEqualizerEnabled(it) } }, "Efeito global quando aceito pelo dispositivo") }
                    item { Text(if (eqReady) "Efeito de equalização inicializado. ${AudioEffectsController.bandCount} bandas reportadas pelo dispositivo." else "O driver não disponibilizou o equalizador global. Teste com reprodução ativa em outro aplicativo/dispositivo.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall) }
                    val labels = listOf("60 Hz", "230 Hz", "910 Hz", "3.6 kHz", "14 kHz")
                    items(5) { index -> var value by remember { mutableFloatStateOf(0f) }; Column(verticalArrangement = Arrangement.spacedBy(4.dp)) { Row { Text(labels[index], Modifier.weight(1f)); Text("${"%.1f".format(value)} dB") }; Slider(value, { value = it; scope.launch { AudioEffectsController.setBand(index, it) } }, valueRange = -12f..12f, enabled = eqOn && eqReady) } }
                    item { SettingSwitch("Bass Boost", bassOn, { bassOn = it; scope.launch { AudioEffectsController.setBass(it, bass.toInt()) } }, "Reforço de graves quando suportado") }
                    item { Text("Intensidade dos graves: ${bass.toInt()} / 1000"); Slider(bass, { bass = it; scope.launch { AudioEffectsController.setBass(bassOn, it.toInt()) } }, valueRange = 0f..1000f, enabled = bassOn) }
                }
                "Volume Booster" -> {
                    item { SettingSwitch("Ativar amplificação", boostOn, { boostOn = it; scope.launch { AudioEffectsController.setBoost(it, gain.toInt()) } }, "LoudnessEnhancer pode não afetar todas as saídas") }
                    item { Text("Ganho: ${gain.toInt()} mB"); Slider(gain, { gain = it; scope.launch { AudioEffectsController.setBoost(boostOn, it.toInt()) } }, valueRange = 0f..1000f, enabled = boostOn) }
                    item { Text("Use volume moderado para evitar distorção e risco auditivo.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                }
                "Volume Styles" -> {
                    item { Text("Estilo de prévia", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
                    item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Compacto", "Arredondado", "Minimalista").forEachIndexed { i, label -> FilterChip(selected = volumeStyle == i, onClick = { volumeStyle = i; prefs.edit().putInt("volume_style", i).apply() }, label = { Text(label) }) } } }
                    item { Surface(shape = RoundedCornerShape(if (volumeStyle == 1) 28.dp else 12.dp), color = MaterialTheme.colorScheme.secondaryContainer) { Column(Modifier.fillMaxWidth().padding(18.dp)) { Text("Volume de mídia", fontWeight = FontWeight.Medium); var preview by remember { mutableFloatStateOf(.65f) }; Slider(preview, { preview = it }) } } }
                    item { Text("Esta versão personaliza a prévia dentro do Soundify; não substitui o painel nativo de volume.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                "Custom Haptics" -> {
                    item { Text("Padrão de vibração", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
                    item { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Toque curto", "Duplo pulso", "Pulso longo").forEachIndexed { i, label -> Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(hapticStyle == i, { hapticStyle = i }); Text(label) } } } }
                    item { Button(onClick = { HapticsController.preview(context, hapticStyle) }, enabled = HapticsController.supported(context)) { Icon(Icons.Filled.Vibration, null); Spacer(Modifier.width(8.dp)); Text("Testar vibração") } }
                    item { Text("Os padrões são reproduzidos pelo Soundify. O Android não permite impor vibração personalizada a todos os apps.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                "Custom Sounds" -> {
                    item { SettingSwitch("Som ao conectar o carregador", chargingOn, { chargingOn = it; prefs.edit().putBoolean("charging_sound_enabled", it).apply() }, "Reproduz o áudio selecionado ao conectar a energia") }
                    item { OutlinedButton(onClick = { picker.launch(arrayOf("audio/*")) }) { Icon(Icons.Filled.LibraryMusic, null); Spacer(Modifier.width(8.dp)); Text("Escolher arquivo de áudio") } }
                    item { Text(chargingUri?.let { "Arquivo selecionado: ${Uri.parse(it).lastPathSegment ?: "áudio"}" } ?: "Nenhum áudio selecionado", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                "Call/Alarm Vibrations" -> {
                    item { SettingSwitch("Vibrar em chamadas e alarmes notificados", callVibration, { callVibration = it; prefs.edit().putBoolean("call_alarm_vibration_enabled", it).apply() }, "Usa categorias de notificação CALL e ALARM") }
                    item { Button(onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }) { Icon(Icons.Filled.Notifications, null); Spacer(Modifier.width(8.dp)); Text("Conceder acesso às notificações") } }
                    item { Text("O Android/fabricante pode não publicar notificações de chamadas ou alarmes para terceiros. O Soundify não grava nem atende chamadas.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitch(title: String, checked: Boolean, onChecked: (Boolean) -> Unit, subtitle: String) {
    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) { Text(title, fontWeight = FontWeight.SemiBold); Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            Switch(checked, onChecked)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    Scaffold(topBar = { TopAppBar(title = { Text("Configurações") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Voltar") } }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Aparência", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("O Soundify acompanha automaticamente o tema e as cores dinâmicas do Android 12 ou superior. Em versões anteriores, usa as cores Material padrão.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }) { Text("Configurar acesso às notificações") }
        }
    }
}
