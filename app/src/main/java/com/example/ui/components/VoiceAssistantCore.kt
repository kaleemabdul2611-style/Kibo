package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.SlateText
import kotlinx.coroutines.delay
import kotlin.math.sin

@Composable
fun VoiceAssistantCore(
    isListening: Boolean,
    isSpeaking: Boolean,
    coreStatus: String,
    onCoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "core_anim")
    val outerRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_rot"
    )

    val midRotation by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mid_rot"
    )

    val isActive = isListening || isSpeaking
    val scaleAnim by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isActive) 1.08f else 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isActive) 600 else 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale_pulse"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(280.dp)
                .clickable { onCoreClick() },
            contentAlignment = Alignment.Center
        ) {
            // Outer HUD Ring
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(outerRotation)
            ) {
                drawCircle(
                    brush = Brush.sweepGradient(listOf(NeonCyan, NeonBlue, NeonCyan)),
                    radius = size.minDimension / 2f - 10.dp.toPx(),
                    style = Stroke(width = 2.dp.toPx())
                )
            }

            // Middle Counter-rotating Ring
            Canvas(
                modifier = Modifier
                    .size(210.dp)
                    .rotate(midRotation)
            ) {
                drawCircle(
                    color = NeonCyan.copy(alpha = 0.6f),
                    radius = size.minDimension / 2f,
                    style = Stroke(width = 3.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(30f, 20f)))
                )
            }

            // Central Microphone Emblem Button
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .scale(scaleAnim)
                    .background(ObsidianCard, CircleShape)
                    .border(2.dp, NeonCyan.copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = "Voice Assistant Microphone",
                    tint = NeonCyan,
                    modifier = Modifier.size(52.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Visualizer Waves
        VoiceVisualizer(isActive = isActive)

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "AETHER",
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            letterSpacing = 4.sp,
            color = NeonCyan
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = coreStatus,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = SlateText.copy(alpha = 0.8f)
        )
    }
}

@Composable
fun VoiceVisualizer(isActive: Boolean) {
    var tick by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(50)
            tick++
        }
    }

    Row(
        modifier = Modifier
            .width(220.dp)
            .height(36.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val bars = 24
        for (i in 0 until bars) {
            val dist = kotlin.math.abs(i - bars / 2f) / (bars / 2f)
            val env = 1f - dist
            val freq = if (isActive) 0.3f else 0.08f
            val amp = (sin(tick * freq + i * 0.4f) * 0.5f + 0.5f) * (if (isActive) 28f else 8f) + 4f
            val heightFraction = (amp * env).coerceIn(4f, 32f)

            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(heightFraction.dp)
                    .background(
                        if (isActive) NeonCyan.copy(alpha = 0.4f + env * 0.6f)
                        else NeonCyan.copy(alpha = 0.25f + env * 0.35f),
                        CircleShape
                    )
            )
        }
    }
}
