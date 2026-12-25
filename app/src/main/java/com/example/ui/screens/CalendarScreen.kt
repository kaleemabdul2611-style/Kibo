package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.AetherViewModel
import com.example.ui.theme.*
import java.util.Calendar

@Composable
fun CalendarScreen(viewModel: AetherViewModel) {
    val calendar = Calendar.getInstance()
    val today = calendar.get(Calendar.DAY_OF_MONTH)
    val daysInMonth = 31

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "DECEMBER 2026",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = NeonCyan,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT").forEach { day ->
                Text(text = day, fontSize = 10.sp, color = SlateMuted)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Simple month grid
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val weeks = (1..daysInMonth).chunked(7)
            weeks.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    week.forEach { dayNum ->
                        val isToday = dayNum == today
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    if (isToday) NeonCyan.copy(alpha = 0.3f) else DarkSurface,
                                    RoundedCornerShape(8.dp)
                                )
                                .border(1.dp, if (isToday) NeonCyan else BorderCyan, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayNum.toString(),
                                fontSize = 12.sp,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                color = if (isToday) SlateText else SlateMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
