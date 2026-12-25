package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.AetherViewModel
import com.example.ui.theme.*

@Composable
fun SettingsScreen(viewModel: AetherViewModel) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface, RoundedCornerShape(10.dp))
                .border(1.dp, BorderCyan, RoundedCornerShape(10.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "VOICE CONFIGURATION", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NeonCyan)
            Text(text = "Language: English (US) / Tamil (தமிழ்)", fontSize = 11.sp, color = SlateText)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Auto-speak AI replies", fontSize = 11.sp, color = SlateText)
                Checkbox(
                    checked = viewModel.autoSpeak,
                    onCheckedChange = { viewModel.autoSpeak = it },
                    colors = CheckboxDefaults.colors(checkedColor = NeonCyan)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface, RoundedCornerShape(10.dp))
                .border(1.dp, BorderCyan, RoundedCornerShape(10.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = "AI ENGINE & SECURITY", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NeonCyan)
            Text(text = "Active Model: gemini-3-flash-preview", fontSize = 11.sp, color = SlateText)
            Text(text = "Image Model: gemini-3.1-flash-lite-image", fontSize = 11.sp, color = SlateText)
            Text(text = "Live Grounding: Google Search Enabled", fontSize = 11.sp, color = CyanGlow)
        }
    }
}
