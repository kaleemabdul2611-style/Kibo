package com.example.ui.screens

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun AppWindowContainer(
    title: String,
    appId: String,
    isMaximized: Boolean,
    onClose: () -> Unit,
    onMaximize: () -> Unit,
    onFocus: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    var offsetX by remember { mutableStateOf(40f + (appId.hashCode() % 100).toFloat()) }
    var offsetY by remember { mutableStateOf(40f + (appId.hashCode() % 80).toFloat()) }

    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (isMaximized) Modifier.fillMaxSize()
                else Modifier
                    .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                    .width(minOf(680.dp, 380.dp))
                    .height(minOf(520.dp, 440.dp))
            )
            .clip(shape)
            .background(ObsidianCard)
            .border(1.dp, BorderCyan, shape)
            .clickable(enabled = false) {} // capture clicks
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Window Header (Draggable / Title bar)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(DarkSurface)
                    .border(1.dp, BorderCyan)
                    .padding(horizontal = 12.dp)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            offsetX += dragAmount.x
                            offsetY += dragAmount.y
                            onFocus()
                        }
                    }
                    .clickable { onFocus() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = SlateText,
                    letterSpacing = 1.sp
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { onMaximize() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Minimize, contentDescription = "Minimize", tint = SlateMuted, modifier = Modifier.size(14.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { onMaximize() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CropSquare, contentDescription = "Maximize", tint = SlateMuted, modifier = Modifier.size(14.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { onClose() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = SlateMuted, modifier = Modifier.size(14.dp))
                    }
                }
            }

            // Window Content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(12.dp),
                content = content
            )
        }
    }
}
