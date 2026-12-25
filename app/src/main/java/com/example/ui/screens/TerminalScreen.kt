package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.AetherViewModel
import com.example.ui.theme.*

@Composable
fun TerminalScreen(viewModel: AetherViewModel) {
    var cmdInput by remember { mutableStateOf("") }
    var termLogs by remember {
        mutableStateOf(
            listOf(
                "AETHER Safe Terminal v2.6 — type \"help\" for commands."
            )
        )
    }

    val runCommand = {
        if (cmdInput.isNotBlank()) {
            val cmd = cmdInput.trim().lowercase()
            val res = when {
                cmd == "help" -> "Commands: help, date, time, status, apps, clear, open <app>"
                cmd == "date" || cmd == "time" -> java.util.Date().toString()
                cmd == "status" -> "AETHER Core: ONLINE | Memory items: ${viewModel.memoryItems.size} | Tasks: ${viewModel.tasks.size}"
                cmd == "apps" -> "chat, chronos, image, tasks, notes, calendar, calc, terminal, memory, settings"
                cmd == "clear" -> {
                    termLogs = emptyList()
                    cmdInput = ""
                    ""
                }
                cmd.startsWith("open ") -> {
                    val app = cmd.split(" ")[1]
                    viewModel.openApp(app)
                    "Opening $app..."
                }
                else -> "Unknown command. Type \"help\"."
            }
            if (cmd != "clear") {
                termLogs = termLogs + "> $cmdInput" + res
            }
            cmdInput = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black, RoundedCornerShape(10.dp))
            .border(1.dp, BorderCyan, RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(termLogs) { log ->
                Text(
                    text = log,
                    fontSize = 11.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    color = NeonCyan
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "aether@os:~$",
                fontSize = 11.sp,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                color = Color.Green
            )
            OutlinedTextField(
                value = cmdInput,
                onValueChange = { cmdInput = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = SlateText,
                    unfocusedTextColor = SlateText
                ),
                textStyle = LocalTextStyle.current.copy(fontSize = 11.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { runCommand() })
            )

            Button(
                onClick = { runCommand() },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan.copy(alpha = 0.2f)),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text("RUN", fontSize = 10.sp, color = NeonCyan)
            }
        }
    }
}
