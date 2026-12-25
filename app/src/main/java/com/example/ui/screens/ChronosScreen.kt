package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.AetherViewModel
import com.example.ui.theme.*

@Composable
fun ChronosScreen(viewModel: AetherViewModel) {
    val modes = listOf("PAST", "PRESENT", "FUTURE", "RESEARCH")
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Mode Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            modes.forEach { mode ->
                val isSelected = viewModel.chronosMode == mode
                Button(
                    onClick = { viewModel.chronosMode = mode },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) NeonCyan.copy(alpha = 0.3f) else DarkSurface
                    ),
                    border = BorderStroke(1.dp, if (isSelected) NeonCyan else BorderCyan),
                    contentPadding = PaddingValues(4.dp)
                ) {
                    Text(
                        text = mode,
                        fontSize = 10.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = if (isSelected) NeonCyan else SlateMuted
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = viewModel.chronosQuery,
                onValueChange = { viewModel.chronosQuery = it },
                placeholder = { Text("Enter topic, event, question or forecast...", fontSize = 11.sp, color = SlateMuted) },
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
                onClick = { viewModel.runChronosAnalysis(viewModel.chronosQuery) },
                colors = ButtonDefaults.buttonColors(containerColor = NeonBlue.copy(alpha = 0.25f)),
                border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.5f))
            ) {
                Text("ANALYZE", fontSize = 11.sp, color = CyanGlow)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(DarkSurface, RoundedCornerShape(12.dp))
                .border(1.dp, BorderCyan, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            if (viewModel.chronosLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = NeonCyan
                )
            } else {
                Text(
                    text = viewModel.chronosOutput,
                    fontSize = 12.sp,
                    color = SlateText,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
