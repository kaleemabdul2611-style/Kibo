package com.example.ui.screens

import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.VoiceAssistantCore
import com.example.ui.theme.*
import com.example.viewmodel.AetherViewModel
import java.text.SimpleDateFormat
import java.util.*

data class AppDef(val id: String, val name: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

val ALL_APPS = listOf(
    AppDef("chat", "AI Chat", Icons.Default.Chat),
    AppDef("chronos", "CHRONOS", Icons.Default.History),
    AppDef("image", "Image Gen", Icons.Default.AutoAwesome),
    AppDef("notes", "Notes", Icons.Default.Note),
    AppDef("tasks", "Tasks", Icons.Default.Checklist),
    AppDef("calendar", "Calendar", Icons.Default.CalendarToday),
    AppDef("calc", "Calculator", Icons.Default.Calculate),
    AppDef("terminal", "Terminal", Icons.Default.Terminal),
    AppDef("memory", "AI Memory", Icons.Default.Psychology),
    AppDef("settings", "Settings", Icons.Default.Settings)
)

@Composable
fun DashboardScreen(viewModel: AetherViewModel) {
    val context = LocalContext.current

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val spokenText = results?.firstOrNull()
        if (!spokenText.isNullOrBlank()) {
            viewModel.sendChatMessage(spokenText)
        }
    }

    val startVoiceRecognition = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, viewModel.voiceLang)
        }
        try {
            speechLauncher.launch(intent)
        } catch (e: Exception) {
            // Speech recognition not available
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
    ) {
        // Desktop Surface Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 60.dp),
            contentAlignment = Alignment.Center
        ) {
            // Centerpiece JARVIS Core
            VoiceAssistantCore(
                isListening = viewModel.isListening,
                isSpeaking = viewModel.isSpeaking,
                coreStatus = viewModel.coreStatus,
                onCoreClick = { startVoiceRecognition() }
            )

            // Desktop Shortcuts (Left side)
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("chat", "chronos", "image", "tasks", "terminal").forEach { appId ->
                    val app = ALL_APPS.first { it.id == appId }
                    Column(
                        modifier = Modifier
                            .width(64.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { viewModel.openApp(app.id) }
                            .padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(ObsidianCard, RoundedCornerShape(12.dp))
                                .border(1.dp, BorderCyan, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(app.icon, contentDescription = app.name, tint = NeonCyan, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = app.name, fontSize = 10.sp, color = SlateText, maxLines = 1)
                    }
                }
            }

            // Floating App Windows Layer
            viewModel.openApps.forEach { appId ->
                val appDef = ALL_APPS.firstOrNull { it.id == appId } ?: return@forEach
                val isMax = viewModel.maximizedApps.contains(appId)

                AppWindowContainer(
                    title = appDef.name,
                    appId = appId,
                    isMaximized = isMax,
                    onClose = { viewModel.closeApp(appId) },
                    onMaximize = { viewModel.toggleMaximize(appId) },
                    onFocus = { viewModel.focusApp(appId) }
                ) {
                    when (appId) {
                        "chat" -> ChatScreen(viewModel)
                        "chronos" -> ChronosScreen(viewModel)
                        "image" -> ImageGenScreen(viewModel)
                        "tasks" -> TasksScreen(viewModel)
                        "notes" -> NotesScreen(viewModel)
                        "calendar" -> CalendarScreen(viewModel)
                        "calc" -> CalculatorScreen(viewModel)
                        "terminal" -> TerminalScreen(viewModel)
                        "memory" -> MemoryScreen(viewModel)
                        "settings" -> SettingsScreen(viewModel)
                    }
                }
            }

            // App Launcher Drawer
            if (viewModel.isLauncherOpen) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 12.dp, bottom = 72.dp)
                        .width(320.dp)
                        .height(280.dp)
                        .background(ObsidianCard, RoundedCornerShape(16.dp))
                        .border(1.dp, BorderCyan, RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "AETHER LAUNCHER", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NeonCyan)
                            Text(text = "v2.6 CORE", fontSize = 10.sp, color = SlateMuted)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(ALL_APPS) { app ->
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            viewModel.openApp(app.id)
                                            viewModel.toggleLauncher()
                                        }
                                        .padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(app.icon, contentDescription = app.name, tint = NeonCyan, modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(text = app.name, fontSize = 10.sp, color = SlateText, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Taskbar (Bottom Bar)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(60.dp)
                .background(ObsidianCard)
                .border(1.dp, BorderCyan)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Apps Grid Button
                Button(
                    onClick = { viewModel.toggleLauncher() },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan.copy(alpha = 0.2f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Apps, contentDescription = "Apps", tint = NeonCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("APPS", fontSize = 11.sp, color = NeonCyan)
                }

                // Open App Chips
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    viewModel.openApps.forEach { appId ->
                        val appDef = ALL_APPS.firstOrNull { it.id == appId } ?: return@forEach
                        Button(
                            onClick = { viewModel.openApp(appId) },
                            colors = ButtonDefaults.buttonColors(containerColor = DarkSurface),
                            border = BorderStroke(1.dp, BorderCyan),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(appDef.icon, contentDescription = appDef.name, tint = NeonCyan, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(appDef.name, fontSize = 10.sp, color = SlateText, maxLines = 1)
                        }
                    }
                }
            }

            // Quick Voice & Clock Controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { startVoiceRecognition() },
                    modifier = Modifier
                        .size(36.dp)
                        .background(NeonCyan.copy(alpha = 0.2f), CircleShape)
                        .border(1.dp, NeonCyan, CircleShape)
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Voice Toggle", tint = NeonCyan, modifier = Modifier.size(18.dp))
                }

                IconButton(
                    onClick = { viewModel.stopSpeaking() },
                    modifier = Modifier
                        .size(36.dp)
                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.2f), CircleShape)
                        .border(1.dp, MaterialTheme.colorScheme.error, CircleShape)
                ) {
                    Icon(Icons.Default.VolumeOff, contentDescription = "Stop Speaking", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                }

                // Clock
                Column(horizontalAlignment = Alignment.End) {
                    val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
                    val dateFormat = remember { SimpleDateFormat("MMM dd", Locale.getDefault()) }
                    var currentTime by remember { mutableStateOf(timeFormat.format(Date())) }
                    var currentDate by remember { mutableStateOf(dateFormat.format(Date()).uppercase()) }

                    LaunchedEffect(Unit) {
                        while (true) {
                            kotlinx.coroutines.delay(1000)
                            currentTime = timeFormat.format(Date())
                            currentDate = dateFormat.format(Date()).uppercase()
                        }
                    }

                    Text(text = currentTime, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NeonCyan)
                    Text(text = currentDate, fontSize = 9.sp, color = SlateMuted)
                }
            }
        }
    }
}
