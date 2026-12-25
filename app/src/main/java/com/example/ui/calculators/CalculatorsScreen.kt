@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ui.calculators

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.MathEngine
import com.example.ui.components.GeometryDiagramViewer
import kotlin.math.*

enum class CalculatorType(val title: String) {
    BASIC("Basic"),
    SCIENTIFIC("Scientific"),
    PERCENTAGE("Percentage"),
    FRACTION("Fraction"),
    SQUARE_ROOT("Square Root"),
    GEOMETRY("Geometry 2D/3D"),
    TABLES("Tables 1-100")
}

@Composable
fun CalculatorsScreen(
    initialType: CalculatorType = CalculatorType.BASIC,
    modifier: Modifier = Modifier
) {
    var selectedCalc by remember { mutableStateOf(initialType) }

    Column(modifier = modifier.fillMaxSize()) {
        // Tab row for switching between all 7 calculators
        SecondaryScrollableTabRow(
            selectedTabIndex = selectedCalc.ordinal,
            edgePadding = 16.dp,
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            CalculatorType.entries.forEach { type ->
                Tab(
                    selected = selectedCalc == type,
                    onClick = { selectedCalc = type },
                    text = {
                        Text(
                            text = type.title,
                            fontWeight = if (selectedCalc == type) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    modifier = Modifier.testTag("calc_tab_${type.name.lowercase()}")
                )
            }
        }

        when (selectedCalc) {
            CalculatorType.BASIC -> BasicCalculatorView()
            CalculatorType.SCIENTIFIC -> ScientificCalculatorView()
            CalculatorType.PERCENTAGE -> PercentageCalculatorView()
            CalculatorType.FRACTION -> FractionCalculatorView()
            CalculatorType.SQUARE_ROOT -> SquareRootCalculatorView()
            CalculatorType.GEOMETRY -> GeometryCalculatorView()
            CalculatorType.TABLES -> MultiplicationTablesView()
        }
    }
}

private fun isBinaryOperator(ch: Char): Boolean = ch in listOf('+', '-', '×', '÷', '^')

private fun currentNumberTokenHasDot(expr: String): Boolean {
    for (i in expr.length - 1 downTo 0) {
        val c = expr[i]
        if (c == '.') return true
        if (!c.isDigit()) return false
    }
    return false
}

private fun appendCalcToken(
    current: String,
    token: String,
    justEvaluated: Boolean
): Pair<String, Boolean> {
    val isError = current == "Error" || current == "Undefined" || current == "Overflow"
    val isOp = token.length == 1 && isBinaryOperator(token[0])
    val isPostfix = token == "%" || token == "!"

    if (isError) {
        return when {
            isOp && token != "-" -> "0" to false
            isPostfix -> "0" to false
            token == "." -> "0." to false
            else -> token to false
        }
    }

    if (justEvaluated) {
        return when {
            isOp || isPostfix -> (current + token) to false
            token == "." -> "0." to false
            else -> token to false
        }
    }

    if (token == ".") {
        if (currentNumberTokenHasDot(current)) return current to false
        val last = current.lastOrNull()
        return if (last == null || (!last.isDigit() && last != '.')) {
            "${current}0." to false
        } else {
            "${current}." to false
        }
    }

    if (isOp) {
        val last = current.lastOrNull() ?: return "0$token" to false
        if (current == "0" && token == "-") {
            return "-" to false
        }
        if (last == '(') {
            return if (token == "-") "${current}-" to false else current to false
        }
        if (isBinaryOperator(last)) {
            if (token == "-" && (last == '×' || last == '÷' || last == '^')) {
                return "${current}-" to false
            }
            return (current.dropLast(1) + token) to false
        }
        return (current + token) to false
    }

    if (isPostfix) {
        val last = current.lastOrNull() ?: return current to false
        return if (last.isDigit() || last == ')' || last == 'π' || last == 'e') {
            (current + token) to false
        } else {
            current to false
        }
    }

    // Digits, parentheses, functions, constants
    return if (current == "0") {
        token to false
    } else {
        (current + token) to false
    }
}

private fun dropLastCalcToken(current: String): String {
    if (current == "Error" || current == "Undefined" || current == "Overflow" || current.length <= 1) {
        return "0"
    }
    val functionSuffixes = listOf("asin(", "acos(", "atan(", "sqrt(", "sin(", "cos(", "tan(", "log(", "ln(", "√(")
    for (fn in functionSuffixes) {
        if (current.endsWith(fn)) {
            val remaining = current.dropLast(fn.length)
            return remaining.ifEmpty { "0" }
        }
    }
    val remaining = current.dropLast(1)
    return remaining.ifEmpty { "0" }
}

@Composable
fun BasicCalculatorView() {
    var display by remember { mutableStateOf("0") }
    var expression by remember { mutableStateOf("") }
    var justEvaluated by remember { mutableStateOf(false) }

    val livePreview = remember(display, justEvaluated) {
        if (justEvaluated || display == "Error" || display == "0") {
            null
        } else {
            MathEngine.evaluateArithmetic(display)?.let { MathEngine.formatDouble(it) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Display Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.32f),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AssistChip(
                        onClick = {
                            val (next, evalState) = appendCalcToken(display, "%", justEvaluated)
                            display = next
                            justEvaluated = evalState
                        },
                        label = { Text("%", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("calc_btn_%")
                    )
                    Text(
                        text = expression,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = display,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (display == "Error") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End
                    )
                    if (livePreview != null && livePreview != display) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "= $livePreview",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Buttons Grid
        val buttonRows = listOf(
            listOf("C", "(", ")", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "⌫", "=")
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.68f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            buttonRows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { btn ->
                        val isOperator = btn in listOf("÷", "×", "-", "+", "=")
                        val isSpecial = btn in listOf("C", "(", ")", "⌫")

                        val btnColor = when {
                            btn == "=" -> MaterialTheme.colorScheme.primary
                            isOperator -> MaterialTheme.colorScheme.secondaryContainer
                            isSpecial -> MaterialTheme.colorScheme.surfaceVariant
                            else -> MaterialTheme.colorScheme.surface
                        }

                        val textColor = when {
                            btn == "=" -> MaterialTheme.colorScheme.onPrimary
                            isOperator -> MaterialTheme.colorScheme.onSecondaryContainer
                            else -> MaterialTheme.colorScheme.onSurface
                        }

                        Button(
                            onClick = {
                                when (btn) {
                                    "C" -> {
                                        display = "0"
                                        expression = ""
                                        justEvaluated = false
                                    }
                                    "⌫" -> {
                                        display = dropLastCalcToken(display)
                                        justEvaluated = false
                                    }
                                    "=" -> {
                                        val res = MathEngine.evaluateArithmetic(display)
                                        expression = display
                                        if (res != null) {
                                            display = MathEngine.formatDouble(res)
                                            justEvaluated = true
                                        } else {
                                            display = "Error"
                                            justEvaluated = false
                                        }
                                    }
                                    else -> {
                                        val (next, evalState) = appendCalcToken(display, btn, justEvaluated)
                                        display = next
                                        justEvaluated = evalState
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = btnColor),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("calc_btn_$btn")
                        ) {
                            Text(text = btn, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = textColor)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScientificCalculatorView() {
    var display by remember { mutableStateOf("0") }
    var expression by remember { mutableStateOf("") }
    var angleModeRad by remember { mutableStateOf(false) }
    var inverseMode by remember { mutableStateOf(false) }
    var justEvaluated by remember { mutableStateOf(false) }

    val livePreview = remember(display, angleModeRad, justEvaluated) {
        if (justEvaluated || display == "Error" || display == "Undefined" || display == "0") {
            null
        } else {
            MathEngine.evaluateArithmetic(display, useRadians = angleModeRad)?.let {
                MathEngine.formatDouble(it)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Output display
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.End
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = angleModeRad,
                            onClick = { angleModeRad = !angleModeRad },
                            label = { Text(if (angleModeRad) "RAD" else "DEG", fontWeight = FontWeight.Bold) }
                        )
                        FilterChip(
                            selected = inverseMode,
                            onClick = { inverseMode = !inverseMode },
                            label = { Text("INV", fontWeight = FontWeight.Bold) }
                        )
                    }
                    Text(
                        text = expression.ifEmpty { "Scientific Mode" },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = display,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (display == "Error" || display == "Undefined") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End
                )
                if (livePreview != null && livePreview != display) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "= $livePreview",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Scientific function grid
        val sciRows = if (inverseMode) {
            listOf(
                listOf("asin", "acos", "atan", "π"),
                listOf("eˣ", "10ˣ", "x²", "e"),
                listOf("√", "xʸ", "1/x", "n!"),
                listOf("C", "⌫", "(", ")")
            )
        } else {
            listOf(
                listOf("sin", "cos", "tan", "π"),
                listOf("ln", "log", "√", "e"),
                listOf("x²", "xʸ", "1/x", "n!"),
                listOf("C", "⌫", "(", ")")
            )
        }

        sciRows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { fn ->
                    OutlinedButton(
                        onClick = {
                            when (fn) {
                                "C" -> {
                                    display = "0"
                                    expression = ""
                                    justEvaluated = false
                                }
                                "⌫" -> {
                                    display = dropLastCalcToken(display)
                                    justEvaluated = false
                                }
                                "sin", "cos", "tan", "asin", "acos", "atan", "ln", "log", "√" -> {
                                    val prefix = "$fn("
                                    val (next, evalState) = appendCalcToken(display, prefix, justEvaluated)
                                    display = next
                                    justEvaluated = evalState
                                }
                                "π", "e", "(", ")" -> {
                                    val (next, evalState) = appendCalcToken(display, fn, justEvaluated)
                                    display = next
                                    justEvaluated = evalState
                                }
                                "x²" -> {
                                    if (display == "Error" || display == "Undefined") {
                                        display = "0"
                                    } else {
                                        display = if (justEvaluated) "($display)^2" else "$display^2"
                                        justEvaluated = false
                                    }
                                }
                                "xʸ" -> {
                                    val (next, evalState) = appendCalcToken(display, "^", justEvaluated)
                                    display = next
                                    justEvaluated = evalState
                                }
                                "eˣ" -> {
                                    val (next, evalState) = appendCalcToken(display, "e^(", justEvaluated)
                                    display = next
                                    justEvaluated = evalState
                                }
                                "10ˣ" -> {
                                    val (next, evalState) = appendCalcToken(display, "10^(", justEvaluated)
                                    display = next
                                    justEvaluated = evalState
                                }
                                "1/x" -> {
                                    if (display == "0" || display == "Error" || display == "Undefined") {
                                        display = "1/("
                                        justEvaluated = false
                                    } else {
                                        val evaluated = MathEngine.evaluateArithmetic(display, useRadians = angleModeRad)
                                        if (evaluated != null && abs(evaluated) > 1e-15) {
                                            expression = "1/($display)"
                                            display = MathEngine.formatDouble(1.0 / evaluated)
                                            justEvaluated = true
                                        } else {
                                            display = "Undefined"
                                            justEvaluated = false
                                        }
                                    }
                                }
                                "n!" -> {
                                    val (next, evalState) = appendCalcToken(display, "!", justEvaluated)
                                    display = next
                                    justEvaluated = evalState
                                }
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sci_btn_$fn")
                    ) {
                        Text(text = fn, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Numbers 0-9 and operators
        val numRows = listOf(
            listOf("7", "8", "9", "÷"),
            listOf("4", "5", "6", "×"),
            listOf("1", "2", "3", "-"),
            listOf("0", ".", "=", "+")
        )

        numRows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { btn ->
                    Button(
                        onClick = {
                            when (btn) {
                                "=" -> {
                                    val res = MathEngine.evaluateArithmetic(display, useRadians = angleModeRad)
                                    expression = display
                                    if (res != null) {
                                        display = MathEngine.formatDouble(res)
                                        justEvaluated = true
                                    } else {
                                        display = "Undefined"
                                        justEvaluated = false
                                    }
                                }
                                else -> {
                                    val (next, evalState) = appendCalcToken(display, btn, justEvaluated)
                                    display = next
                                    justEvaluated = evalState
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when (btn) {
                                "=" -> MaterialTheme.colorScheme.primary
                                "÷", "×", "-", "+" -> MaterialTheme.colorScheme.secondaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = when (btn) {
                                "=" -> MaterialTheme.colorScheme.onPrimary
                                "÷", "×", "-", "+" -> MaterialTheme.colorScheme.onSecondaryContainer
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("sci_num_btn_$btn")
                    ) {
                        Text(text = btn, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun PercentageCalculatorView() {
    var pPercent by remember { mutableStateOf("25") }
    var pTotal by remember { mutableStateOf("800") }
    var mode by remember { mutableIntStateOf(0) } // 0: X% of Y, 1: X is what % of Y, 2: % Change

    var val1 by remember { mutableStateOf("50") }
    var val2 by remember { mutableStateOf("75") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        SecondaryTabRow(selectedTabIndex = mode) {
            Tab(selected = mode == 0, onClick = { mode = 0 }, text = { Text("X% of Y") })
            Tab(selected = mode == 1, onClick = { mode = 1 }, text = { Text("X is % of Y") })
            Tab(selected = mode == 2, onClick = { mode = 2 }, text = { Text("% Change") })
        }

        Spacer(modifier = Modifier.height(20.dp))

        when (mode) {
            0 -> {
                OutlinedTextField(
                    value = pPercent,
                    onValueChange = { pPercent = it },
                    label = { Text("Percentage (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = pTotal,
                    onValueChange = { pTotal = it },
                    label = { Text("Base Number (Total)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(20.dp))

                val p = pPercent.toDoubleOrNull()
                val tot = pTotal.toDoubleOrNull()

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Calculation Result", style = MaterialTheme.typography.labelMedium)
                        if (p != null && tot != null) {
                            val result = (p / 100.0) * tot
                            Text(
                                text = MathEngine.formatDouble(result),
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${MathEngine.formatDouble(p)}% of ${MathEngine.formatDouble(tot)} = (${MathEngine.formatDouble(p)} / 100) × ${MathEngine.formatDouble(tot)} = ${MathEngine.formatDouble(result)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        } else {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Enter valid numbers above to calculate.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            1 -> {
                OutlinedTextField(
                    value = val1,
                    onValueChange = { val1 = it },
                    label = { Text("Value X") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = val2,
                    onValueChange = { val2 = it },
                    label = { Text("Total Y") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(20.dp))

                val x = val1.toDoubleOrNull()
                val y = val2.toDoubleOrNull()

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        when {
                            x == null || y == null -> {
                                Text("Enter valid numbers for Value X and Total Y.", style = MaterialTheme.typography.bodyMedium)
                            }
                            abs(y) < 1e-15 -> {
                                Text("Total Y cannot be 0.", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                            }
                            else -> {
                                val pct = (x / y) * 100.0
                                Text("$val1 is what percentage of $val2?", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = "${MathEngine.formatDouble(pct)}%",
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "(${MathEngine.formatDouble(x)} / ${MathEngine.formatDouble(y)}) × 100% = ${MathEngine.formatDouble(pct)}%",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
            2 -> {
                OutlinedTextField(
                    value = val1,
                    onValueChange = { val1 = it },
                    label = { Text("Original Value") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = val2,
                    onValueChange = { val2 = it },
                    label = { Text("New Value") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(20.dp))

                val orig = val1.toDoubleOrNull()
                val nw = val2.toDoubleOrNull()

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        when {
                            orig == null || nw == null -> {
                                Text("Enter valid Original and New values.", style = MaterialTheme.typography.bodyMedium)
                            }
                            abs(orig) < 1e-15 -> {
                                Text("Original Value cannot be 0.", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                            }
                            else -> {
                                val change = ((nw - orig) / abs(orig)) * 100.0
                                val changeWord = if (change >= 0) "Increase" else "Decrease"
                                Text("Percentage $changeWord", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = "${MathEngine.formatDouble(abs(change))}% $changeWord",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "[ (${MathEngine.formatDouble(nw)} - ${MathEngine.formatDouble(orig)}) / |${MathEngine.formatDouble(orig)}| ] × 100% = ${MathEngine.formatDouble(change)}%",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FractionCalculatorView() {
    var num1 by remember { mutableStateOf("3") }
    var den1 by remember { mutableStateOf("4") }
    var num2 by remember { mutableStateOf("2") }
    var den2 by remember { mutableStateOf("5") }
    var operation by remember { mutableStateOf("+") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Fraction Arithmetic", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        // Spacious responsive fraction inputs with active operator in center
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Fraction 1
            Column(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = num1,
                    onValueChange = { num1 = it },
                    label = { Text("Num 1") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), thickness = 2.dp)
                OutlinedTextField(
                    value = den1,
                    onValueChange = { den1 = it },
                    label = { Text("Den 1") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Active Operation Badge
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = operation,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Fraction 2
            Column(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = num2,
                    onValueChange = { num2 = it },
                    label = { Text("Num 2") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), thickness = 2.dp)
                OutlinedTextField(
                    value = den2,
                    onValueChange = { den2 = it },
                    label = { Text("Den 2") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Dedicated Operation Selector Row (never crowds fraction fields)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
        ) {
            listOf("+", "-", "×", "÷").forEach { op ->
                FilterChip(
                    selected = operation == op,
                    onClick = { operation = op },
                    label = {
                        Text(
                            text = op,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        val n1 = num1.trim().toLongOrNull()
        val d1 = den1.trim().toLongOrNull()
        val n2 = num2.trim().toLongOrNull()
        val d2 = den2.trim().toLongOrNull()

        val errorMsg = when {
            n1 == null || d1 == null || n2 == null || d2 == null ->
                "Enter whole numbers for all numerators and denominators."
            d1 == 0L || d2 == 0L ->
                "Denominator cannot be 0."
            operation == "÷" && n2 == 0L ->
                "Cannot divide by a zero fraction (Num 2 = 0)."
            else -> null
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Result", style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.height(4.dp))
                if (errorMsg != null) {
                    Text(
                        text = errorMsg,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                } else {
                    val f1 = MathEngine.Fraction(n1!!, d1!!)
                    val f2 = MathEngine.Fraction(n2!!, d2!!)
                    val resultFraction = when (operation) {
                        "+" -> f1 + f2
                        "-" -> f1 - f2
                        "×" -> f1 * f2
                        else -> f1 / f2
                    }.simplify()

                    val decimalVal = resultFraction.num.toDouble() / resultFraction.den.toDouble()
                    Text(
                        text = "$resultFraction",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Decimal: ${MathEngine.formatDouble(decimalVal)}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (resultFraction.den != 1L && abs(resultFraction.num) > resultFraction.den) {
                        val mixedWhole = resultFraction.num / resultFraction.den
                        val mixedRem = abs(resultFraction.num % resultFraction.den)
                        Text(
                            text = "Mixed Number: $mixedWhole $mixedRem/${resultFraction.den}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SquareRootCalculatorView() {
    var inputNum by remember { mutableStateOf("144") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Square Root & Radical Simplifier", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = inputNum,
            onValueChange = { inputNum = it },
            label = { Text("Enter Number (e.g. 144, 72, 50)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        val n = inputNum.trim().toDoubleOrNull()

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                if (n == null) {
                    Text("Enter a valid number to calculate roots.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    val cbrtVal = cbrt(n)
                    val intVal = inputNum.trim().toLongOrNull()

                    Text("Principal Square Root (√x)", style = MaterialTheme.typography.labelMedium)
                    if (n >= 0) {
                        val sqrtVal = sqrt(n)
                        Text(
                            text = "√$inputNum = ${MathEngine.formatDouble(sqrtVal)}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (intVal != null && intVal > 0L) {
                            val (outside, inside) = MathEngine.simplifyRadical(intVal)
                            val radicalStr = when {
                                inside == 1L -> "$outside (Exact Perfect Square)"
                                outside == 1L -> "√$inside (Irreducible)"
                                else -> "${outside}√$inside"
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Simplified Radical: $radicalStr",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Cube Root (∛x): ${MathEngine.formatDouble(cbrtVal)}", style = MaterialTheme.typography.bodyLarge)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Verification: (${MathEngine.formatDouble(sqrtVal)})² = ${MathEngine.formatDouble(sqrtVal * sqrtVal)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        val imagVal = sqrt(-n)
                        Text(
                            text = "√($inputNum) = ${MathEngine.formatDouble(imagVal)}i",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Complex imaginary principal root (negative radicand).", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Real Cube Root (∛x): ${MathEngine.formatDouble(cbrtVal)}", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun GeometryCalculatorView() {
    var geoShape by remember { mutableStateOf("Right Triangle") }
    var paramA by remember { mutableStateOf("6") }
    var paramB by remember { mutableStateOf("8") }

    val shapesList = listOf("Right Triangle", "Circle", "Square", "Rectangle", "Cylinder", "Sphere", "Cone")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            shapesList.forEach { shape ->
                FilterChip(
                    selected = geoShape == shape,
                    onClick = { geoShape = shape },
                    label = { Text(shape) },
                    modifier = Modifier.padding(end = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Visual diagram viewer
        val diagramTag = when (geoShape) {
            "Right Triangle" -> "RightTriangle"
            "Circle", "Sphere", "Cylinder", "Cone" -> "Circle"
            else -> "Rectangle"
        }
        val diagA = paramA.ifBlank { "a" }
        val diagB = if (geoShape == "Square") diagA else paramB.ifBlank { "b" }
        GeometryDiagramViewer(
            diagramType = diagramTag,
            labelA = diagA,
            labelB = diagB,
            labelC = if (geoShape == "Right Triangle") {
                val aVal = paramA.toDoubleOrNull()
                val bVal = paramB.toDoubleOrNull()
                if (aVal != null && bVal != null && aVal > 0 && bVal > 0) {
                    "c = ${MathEngine.formatDouble(sqrt(aVal * aVal + bVal * bVal))}"
                } else "c"
            } else "Result"
        )

        Spacer(modifier = Modifier.height(16.dp))

        when (geoShape) {
            "Right Triangle" -> {
                OutlinedTextField(
                    value = paramA,
                    onValueChange = { paramA = it },
                    label = { Text("Base (leg a)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = paramB,
                    onValueChange = { paramB = it },
                    label = { Text("Height (leg b)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                val a = paramA.toDoubleOrNull()
                val b = paramB.toDoubleOrNull()

                Spacer(modifier = Modifier.height(16.dp))
                GeometryResultCard {
                    if (a != null && b != null && a > 0 && b > 0) {
                        val c = sqrt(a * a + b * b)
                        val area = 0.5 * a * b
                        val angleA = Math.toDegrees(atan2(b, a))
                        val angleB = 90.0 - angleA
                        Text("Hypotenuse c: ${MathEngine.formatDouble(c)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Area: ${MathEngine.formatDouble(area)} sq units", style = MaterialTheme.typography.titleMedium)
                        Text("Perimeter: ${MathEngine.formatDouble(a + b + c)} units", style = MaterialTheme.typography.bodyMedium)
                        Text("Angles: ${MathEngine.formatDouble(angleA)}°, ${MathEngine.formatDouble(angleB)}°, 90°", style = MaterialTheme.typography.bodySmall)
                    } else {
                        Text("Enter positive values for legs a and b.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            "Circle" -> {
                OutlinedTextField(
                    value = paramA,
                    onValueChange = { paramA = it },
                    label = { Text("Radius (r)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                val r = paramA.toDoubleOrNull()

                Spacer(modifier = Modifier.height(16.dp))
                GeometryResultCard {
                    if (r != null && r > 0) {
                        val area = Math.PI * r * r
                        val circum = 2 * Math.PI * r
                        Text("Area: ${MathEngine.formatDouble(area)} sq units", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Circumference: ${MathEngine.formatDouble(circum)} units", style = MaterialTheme.typography.titleMedium)
                        Text("Diameter: ${MathEngine.formatDouble(2 * r)} units", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        Text("Enter a positive radius.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            "Square" -> {
                OutlinedTextField(
                    value = paramA,
                    onValueChange = { paramA = it },
                    label = { Text("Side Length (s)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                val s = paramA.toDoubleOrNull()

                Spacer(modifier = Modifier.height(16.dp))
                GeometryResultCard {
                    if (s != null && s > 0) {
                        Text("Area: ${MathEngine.formatDouble(s * s)} sq units", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Perimeter: ${MathEngine.formatDouble(4 * s)} units", style = MaterialTheme.typography.titleMedium)
                        Text("Diagonal: ${MathEngine.formatDouble(s * sqrt(2.0))} units", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        Text("Enter a positive side length.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            "Rectangle" -> {
                OutlinedTextField(
                    value = paramA,
                    onValueChange = { paramA = it },
                    label = { Text("Length (L)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = paramB,
                    onValueChange = { paramB = it },
                    label = { Text("Width (W)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                val l = paramA.toDoubleOrNull()
                val w = paramB.toDoubleOrNull()

                Spacer(modifier = Modifier.height(16.dp))
                GeometryResultCard {
                    if (l != null && w != null && l > 0 && w > 0) {
                        Text("Area: ${MathEngine.formatDouble(l * w)} sq units", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Perimeter: ${MathEngine.formatDouble(2 * (l + w))} units", style = MaterialTheme.typography.titleMedium)
                        Text("Diagonal: ${MathEngine.formatDouble(sqrt(l * l + w * w))} units", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        Text("Enter positive values for length and width.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            "Cylinder" -> {
                OutlinedTextField(
                    value = paramA,
                    onValueChange = { paramA = it },
                    label = { Text("Radius (r)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = paramB,
                    onValueChange = { paramB = it },
                    label = { Text("Height (h)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                val r = paramA.toDoubleOrNull()
                val h = paramB.toDoubleOrNull()

                Spacer(modifier = Modifier.height(16.dp))
                GeometryResultCard {
                    if (r != null && h != null && r > 0 && h > 0) {
                        val vol = Math.PI * r * r * h
                        val lateral = 2 * Math.PI * r * h
                        val surface = 2 * Math.PI * r * (r + h)
                        Text("Volume: ${MathEngine.formatDouble(vol)} cubic units", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Total Surface Area: ${MathEngine.formatDouble(surface)} sq units", style = MaterialTheme.typography.titleMedium)
                        Text("Lateral Surface Area: ${MathEngine.formatDouble(lateral)} sq units", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        Text("Enter positive values for radius and height.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            "Sphere" -> {
                OutlinedTextField(
                    value = paramA,
                    onValueChange = { paramA = it },
                    label = { Text("Radius (r)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                val r = paramA.toDoubleOrNull()

                Spacer(modifier = Modifier.height(16.dp))
                GeometryResultCard {
                    if (r != null && r > 0) {
                        val vol = (4.0 / 3.0) * Math.PI * r * r * r
                        val surface = 4.0 * Math.PI * r * r
                        Text("Volume: ${MathEngine.formatDouble(vol)} cubic units", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Surface Area: ${MathEngine.formatDouble(surface)} sq units", style = MaterialTheme.typography.titleMedium)
                    } else {
                        Text("Enter a positive radius.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            "Cone" -> {
                OutlinedTextField(
                    value = paramA,
                    onValueChange = { paramA = it },
                    label = { Text("Base Radius (r)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = paramB,
                    onValueChange = { paramB = it },
                    label = { Text("Height (h)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                val r = paramA.toDoubleOrNull()
                val h = paramB.toDoubleOrNull()

                Spacer(modifier = Modifier.height(16.dp))
                GeometryResultCard {
                    if (r != null && h != null && r > 0 && h > 0) {
                        val slant = sqrt(r * r + h * h)
                        val vol = (1.0 / 3.0) * Math.PI * r * r * h
                        val surface = Math.PI * r * (r + slant)
                        Text("Volume: ${MathEngine.formatDouble(vol)} cubic units", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Total Surface Area: ${MathEngine.formatDouble(surface)} sq units", style = MaterialTheme.typography.titleMedium)
                        Text("Slant Height: ${MathEngine.formatDouble(slant)} units", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        Text("Enter positive values for radius and height.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun GeometryResultCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(18.dp), content = content)
    }
}

@Composable
fun MultiplicationTablesView() {
    var tableNum by remember { mutableIntStateOf(7) }
    var tableInput by remember { mutableStateOf("7") }
    var maxMultiplier by remember { mutableIntStateOf(12) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Multiplication Tables 1–100", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))

        // Direct selector with - / + steppers and typed input
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalIconButton(
                onClick = {
                    if (tableNum > 1) {
                        tableNum--
                        tableInput = tableNum.toString()
                    }
                }
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease table number")
            }

            OutlinedTextField(
                value = tableInput,
                onValueChange = { raw ->
                    tableInput = raw
                    val parsed = raw.toIntOrNull()
                    if (parsed != null && parsed in 1..100) {
                        tableNum = parsed
                    }
                },
                label = { Text("Table (1–100)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            FilledTonalIconButton(
                onClick = {
                    if (tableNum < 100) {
                        tableNum++
                        tableInput = tableNum.toString()
                    }
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Increase table number")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Slider(
            value = tableNum.toFloat(),
            onValueChange = {
                tableNum = it.roundToInt().coerceIn(1, 100)
                tableInput = tableNum.toString()
            },
            valueRange = 1f..100f,
            steps = 98,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(10, 12, 20).forEach { limit ->
                FilterChip(
                    selected = maxMultiplier == limit,
                    onClick = { maxMultiplier = limit },
                    label = { Text("Up to ×$limit") }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                (1..maxMultiplier).forEach { i ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("$tableNum × $i", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                        Text("= ${tableNum * i}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    if (i < maxMultiplier) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                }
            }
        }
    }
}
