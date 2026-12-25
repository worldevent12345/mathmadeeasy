package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MathToolbar(
    onSymbolClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val symbols = listOf(
        "x", "y", "=", "+", "-", "×", "÷",
        "²", "³", "^", "√", "π", "θ",
        "(", ")", "/", "±", "≤", "≥", "≠",
        "∫", "∑", "Δ", "∞", "°"
    )

    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 6.dp)
    ) {
        symbols.forEach { symbol ->
            val isPrimaryVar = symbol in listOf("x", "y", "=")
            val isOperator = symbol in listOf("+", "-", "×", "÷", "√", "∫", "∑")

            val bgColor = when {
                isPrimaryVar -> MaterialTheme.colorScheme.primaryContainer
                isOperator -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                else -> MaterialTheme.colorScheme.surface
            }

            val textColor = when {
                isPrimaryVar -> MaterialTheme.colorScheme.onPrimaryContainer
                isOperator -> MaterialTheme.colorScheme.onSecondaryContainer
                else -> MaterialTheme.colorScheme.primary
            }

            Surface(
                onClick = { onSymbolClick(symbol) },
                shape = RoundedCornerShape(10.dp),
                color = bgColor,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .shadow(1.dp, RoundedCornerShape(10.dp))
            ) {
                Text(
                    text = symbol,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                )
            }
        }
    }
}
