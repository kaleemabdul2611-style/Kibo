package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.AetherViewModel
import com.example.ui.theme.*

@Composable
fun CalculatorScreen(viewModel: AetherViewModel) {
    var display by remember { mutableStateOf("0") }
    var expr by remember { mutableStateOf("") }

    val buttons = listOf(
        listOf("7", "8", "9", "/"),
        listOf("4", "5", "6", "*"),
        listOf("1", "2", "3", "-"),
        listOf("C", "0", "=", "+")
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Obsidian, RoundedCornerShape(8.dp))
                .border(1.dp, BorderCyan, RoundedCornerShape(8.dp))
                .padding(12.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(text = display, fontSize = 20.sp, color = NeonCyan, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            buttons.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    row.forEach { k ->
                        Button(
                            onClick = {
                                if (k == "C") {
                                    expr = ""
                                    display = "0"
                                } else if (k == "=") {
                                    try {
                                        val res = evalSimpleExpr(expr)
                                        display = res.toString()
                                        expr = res.toString()
                                    } catch (e: Exception) {
                                        display = "Error"
                                        expr = ""
                                    }
                                } else {
                                    expr += k
                                    display = expr
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkSurface),
                            border = BorderStroke(1.dp, BorderCyan)
                        ) {
                            Text(text = k, fontSize = 14.sp, color = SlateText)
                        }
                    }
                }
            }
        }
    }
}

private fun evalSimpleExpr(expression: String): Double {
    // Basic fallback evaluator for prototype
    val clean = expression.replace(" ", "")
    val parts = clean.split(Regex("(?<=[-+*/])|(?=[-+*/])"))
    if (parts.size >= 3) {
        val a = parts[0].toDoubleOrNull() ?: 0.0
        val op = parts[1]
        val b = parts[2].toDoubleOrNull() ?: 0.0
        return when (op) {
            "+" -> a + b
            "-" -> a - b
            "*" -> a * b
            "/" -> if (b != 0.0) a / b else 0.0
            else -> b
        }
    }
    return clean.toDoubleOrNull() ?: 0.0
}
