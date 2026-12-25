package com.example.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.AetherViewModel
import com.example.ui.theme.*

@Composable
fun ImageGenScreen(viewModel: AetherViewModel) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = viewModel.imagePrompt,
                onValueChange = { viewModel.imagePrompt = it },
                placeholder = { Text("Describe the image to generate...", fontSize = 11.sp, color = SlateMuted) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = BorderCyan,
                    focusedTextColor = SlateText,
                    unfocusedTextColor = SlateText
                )
            )

            Button(
                onClick = { viewModel.generateAiImage(viewModel.imagePrompt) },
                colors = ButtonDefaults.buttonColors(containerColor = NeonBlue.copy(alpha = 0.25f)),
                border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.5f))
            ) {
                Text("GENERATE", fontSize = 11.sp, color = CyanGlow)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(DarkSurface, RoundedCornerShape(12.dp))
                .border(1.dp, BorderCyan, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            when {
                viewModel.imageLoading -> {
                    CircularProgressIndicator(color = NeonCyan)
                }
                viewModel.imageError != null -> {
                    Text(
                        text = "Failed: ${viewModel.imageError}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                viewModel.imageB64 != null -> {
                    val bytes = remember(viewModel.imageB64) {
                        try {
                            Base64.decode(viewModel.imageB64, Base64.DEFAULT)
                        } catch (e: Exception) {
                            null
                        }
                    }
                    val bitmap = remember(bytes) {
                        bytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }
                    }
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Generated AI Art",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                        )
                    } else {
                        Text("Error decoding generated image.", fontSize = 12.sp, color = SlateMuted)
                    }
                }
                else -> {
                    Text(
                        text = "Enter a prompt above to generate an AI image.",
                        fontSize = 12.sp,
                        color = SlateMuted
                    )
                }
            }
        }
    }
}
