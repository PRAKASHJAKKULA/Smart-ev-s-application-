package com.example.ui.components

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.EvStation
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.NavigationTab
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EnergyGreen

@Composable
fun VoiceAssistantWidget(
    onTriggerSos: (String) -> Unit,
    onNavigateToStations: () -> Unit,
    onPreconditionBattery: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isListeningDialogShown by remember { mutableStateOf(false) }
    var lastRecognizedText by remember { mutableStateOf("") }
    var customVoiceQuery by remember { mutableStateOf("") }
    val context = LocalContext.current

    // Pulsing animation for mic button
    val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
    val micScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "micScale"
    )

    // Android Speech Recognition Launcher
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenResults = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val topSpoken = spokenResults?.firstOrNull() ?: ""
            if (topSpoken.isNotBlank()) {
                lastRecognizedText = topSpoken
                processVoiceCommand(
                    command = topSpoken,
                    onTriggerSos = onTriggerSos,
                    onNavigateToStations = onNavigateToStations,
                    onPreconditionBattery = onPreconditionBattery,
                    onShowMessage = onShowMessage
                )
            }
        }
    }

    fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Say 'Emergency SOS' or 'Navigate to charger'...")
        }
        try {
            speechLauncher.launch(intent)
        } catch (e: ActivityNotFoundException) {
            // Speech Recognizer intent not installed/supported on this device: open interactive Voice Assistant Modal
            isListeningDialogShown = true
        } catch (e: Exception) {
            isListeningDialogShown = true
        }
    }

    Surface(
        modifier = modifier
            .testTag("voice_assistant_widget")
            .clickable { isListeningDialogShown = true },
        shape = RoundedCornerShape(16.dp),
        color = ElectricBlue.copy(alpha = 0.12f),
        border = androidx.compose.foundation.BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .scale(if (isListeningDialogShown) micScale else 1f)
                        .clip(CircleShape)
                        .background(ElectricBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Voice Assistant",
                        tint = Color.Black,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "VOICE COMMANDS ACTIVE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = ElectricBlue,
                                fontSize = 9.sp,
                                letterSpacing = 1.sp
                            )
                        )
                    }
                    Text(
                        text = if (lastRecognizedText.isNotBlank()) "\"$lastRecognizedText\"" else "Tap microphone to speak hands-free...",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.sp
                        ),
                        maxLines = 1
                    )
                }
            }

            IconButton(
                onClick = { startListening() },
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(ElectricBlue.copy(alpha = 0.2f))
            ) {
                Icon(
                    imageVector = Icons.Default.GraphicEq,
                    contentDescription = "Start Voice Command",
                    tint = ElectricBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }

    // Voice Assistant Dialog Sheet
    if (isListeningDialogShown) {
        Dialog(onDismissRequest = { isListeningDialogShown = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 10.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .scale(micScale)
                                    .clip(CircleShape)
                                    .background(ElectricBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "HANDS-FREE DRIVING VOICE ASSISTANT",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = ElectricBlue,
                                        letterSpacing = 1.sp
                                    )
                                )
                                Text(
                                    text = "Listening for EV Commands",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                        }

                        IconButton(onClick = { isListeningDialogShown = false }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Voice Assistant",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Simulated Microphone Waveform Banner
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = ElectricBlue.copy(alpha = 0.12f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = null,
                                tint = ElectricBlue,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Speak into microphone or select a quick voice phrase...",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = ElectricBlue,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }

                    // Direct System Speech Recognizer Button
                    Button(
                        onClick = {
                            startListening()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Launch System Speech-to-Text Recognizer",
                            fontWeight = FontWeight.Black,
                            color = Color.Black,
                            fontSize = 12.sp
                        )
                    }

                    // QUICK VOICE PHRASES / PRESETS
                    Text(
                        text = "Or tap a voice command preset:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    )

                    val presets = listOf(
                        Triple("🚨 \"Emergency SOS!\"", AlertRed, "Emergency breakdown! Trigger SOS alert and dial 112"),
                        Triple("⚡ \"Navigate to nearest charger\"", EnergyGreen, "Find nearest fast charging station"),
                        Triple("🔋 \"Precondition battery\"", AmberWarning, "Warm EV battery for rapid DC charging"),
                        Triple("🌤️ \"Check weather impact\"", ElectricBlue, "Analyze live weather impact on battery range")
                    )

                    presets.forEach { (phrase, color, description) ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    lastRecognizedText = phrase
                                    processVoiceCommand(
                                        command = phrase,
                                        onTriggerSos = onTriggerSos,
                                        onNavigateToStations = onNavigateToStations,
                                        onPreconditionBattery = onPreconditionBattery,
                                        onShowMessage = onShowMessage
                                    )
                                    isListeningDialogShown = false
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = color.copy(alpha = 0.12f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = phrase,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Black,
                                            color = color,
                                            fontSize = 13.sp
                                        )
                                    )
                                    Text(
                                        text = description,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 10.sp
                                        )
                                    )
                                }

                                Icon(
                                    imageVector = Icons.Default.Send,
                                    contentDescription = "Execute Command",
                                    tint = color,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Custom Speech Input Box
                    OutlinedTextField(
                        value = customVoiceQuery,
                        onValueChange = { customVoiceQuery = it },
                        placeholder = { Text("Type custom voice phrase e.g. 'find charger'...", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    if (customVoiceQuery.isNotBlank()) {
                                        lastRecognizedText = customVoiceQuery
                                        processVoiceCommand(
                                            command = customVoiceQuery,
                                            onTriggerSos = onTriggerSos,
                                            onNavigateToStations = onNavigateToStations,
                                            onPreconditionBattery = onPreconditionBattery,
                                            onShowMessage = onShowMessage
                                        )
                                        customVoiceQuery = ""
                                        isListeningDialogShown = false
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Send,
                                    contentDescription = "Execute",
                                    tint = ElectricBlue
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

private fun processVoiceCommand(
    command: String,
    onTriggerSos: (String) -> Unit,
    onNavigateToStations: () -> Unit,
    onPreconditionBattery: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val lower = command.lowercase()
    when {
        lower.contains("sos") || lower.contains("emergency") || lower.contains("help") || lower.contains("accident") || lower.contains("breakdown") || lower.contains("112") -> {
            onTriggerSos("VOICE SOS ACTIVATED: User requested emergency assistance via speech command: \"$command\"")
            onShowMessage("🚨 Voice Command Recognized: Triggering Emergency SOS & Calling 112!")
        }
        lower.contains("charger") || lower.contains("station") || lower.contains("navigate") || lower.contains("find plug") || lower.contains("charging") || lower.contains("power") || lower.contains("plug") -> {
            onNavigateToStations()
            onShowMessage("⚡ Voice Command Recognized: Navigating to nearest EV Charging Stations...")
        }
        lower.contains("precondition") || lower.contains("warm") || lower.contains("heat battery") || lower.contains("prepare battery") -> {
            onPreconditionBattery()
            onShowMessage("🔋 Voice Command Recognized: Pre-conditioning EV Battery for Rapid DC Charge!")
        }
        else -> {
            onShowMessage("🎙️ Voice Command Processed: \"$command\". Executing EV Guardian smart routing...")
        }
    }
}
