package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.AetherViewModel
import com.example.ui.theme.*

@Composable
fun MemoryScreen(viewModel: AetherViewModel) {
    var keyInput by remember { mutableStateOf("") }
    var valInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = keyInput,
                onValueChange = { keyInput = it },
                placeholder = { Text("Key...", fontSize = 11.sp, color = SlateMuted) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = BorderCyan,
                    focusedTextColor = SlateText,
                    unfocusedTextColor = SlateText
                )
            )
            OutlinedTextField(
                value = valInput,
                onValueChange = { valInput = it },
                placeholder = { Text("Value...", fontSize = 11.sp, color = SlateMuted) },
                modifier = Modifier.weight(1.5f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = BorderCyan,
                    focusedTextColor = SlateText,
                    unfocusedTextColor = SlateText
                )
            )
            Button(
                onClick = {
                    if (keyInput.isNotBlank() && valInput.isNotBlank()) {
                        viewModel.addMemory(keyInput, valInput)
                        keyInput = ""
                        valInput = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan.copy(alpha = 0.2f))
            ) {
                Text("SAVE", fontSize = 11.sp, color = NeonCyan)
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(viewModel.memoryItems) { mem ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkSurface, RoundedCornerShape(8.dp))
                        .border(1.dp, BorderCyan, RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${mem.key}: ${mem.valText}",
                        fontSize = 11.sp,
                        color = SlateText,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { viewModel.deleteMemory(mem.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Memory", tint = SlateMuted, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
