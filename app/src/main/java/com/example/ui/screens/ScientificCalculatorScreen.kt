package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.math.AngleMode
import com.example.ui.components.CalcKeyButton
import com.example.ui.components.CalcProTopBar
import com.example.ui.components.calcErrorString
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.CalculatorViewModel
import kotlinx.coroutines.launch

@Composable
fun ScientificCalculatorScreen(
    viewModel: CalculatorViewModel,
    onBack: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val copiedMessage = stringResource(R.string.calc_copied)

    val displayedResult = when {
        state.errorType != null -> calcErrorString(state.errorType!!)
        state.justEvaluated && state.finalResult.isNotEmpty() -> state.finalResult
        state.previewResult.isNotEmpty() -> state.previewResult
        else -> ""
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CalcProTopBar(
                title = stringResource(R.string.tool_scientific),
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = {
                            val valueToCopy = state.finalResult.ifEmpty {
                                state.previewResult.ifEmpty { state.expression }
                            }
                            if (valueToCopy.isNotBlank()) {
                                clipboardManager.setText(AnnotatedString(valueToCopy))
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(copiedMessage)
                                }
                            }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("sci_copy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = stringResource(R.string.calc_copy_result)
                        )
                    }
                    IconButton(
                        onClick = onOpenHistory,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("sci_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = stringResource(R.string.calc_history_btn)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Display + DEG/RAD toggle
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant,
                            RoundedCornerShape(22.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = state.angleMode == AngleMode.DEG,
                                onClick = { viewModel.setAngleMode(AngleMode.DEG) },
                                label = { Text(stringResource(R.string.calc_mode_deg)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                                ),
                                modifier = Modifier.testTag("sci_mode_deg")
                            )
                            FilterChip(
                                selected = state.angleMode == AngleMode.RAD,
                                onClick = { viewModel.setAngleMode(AngleMode.RAD) },
                                label = { Text(stringResource(R.string.calc_mode_rad)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                                ),
                                modifier = Modifier.testTag("sci_mode_rad")
                            )
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.End
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Text(
                                    text = state.expression.ifEmpty { stringResource(R.string.calc_empty_hint) },
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = if (state.expression.length > 16) 20.sp else 26.sp
                                    ),
                                    color = if (state.expression.isEmpty()) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    modifier = Modifier.testTag("sci_expression_display")
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = displayedResult,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (state.errorType != null) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                textAlign = TextAlign.End,
                                maxLines = 1,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sci_result_display")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 5-column scientific + numeric keypad (8 compact rows, every key >= 48dp height)
                val rows = listOf(
                    listOf("sin", "cos", "tan", "π", "e"),
                    listOf("sin⁻¹", "cos⁻¹", "tan⁻¹", "x²", "x³"),
                    listOf("√", "∛", "xʸ", "log", "ln"),
                    listOf("(", ")", "n!", "%", "DEL"),
                    listOf("7", "8", "9", "÷", "AC"),
                    listOf("4", "5", "6", "×", "±"),
                    listOf("1", "2", "3", "−", "Ans"),
                    listOf("0", ".", "00", "+", "=")
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            row.forEach { key ->
                                val isDigit = key in setOf("0", "1", "2", "3", "4", "5", "6", "7", "8", "9", ".", "00")
                                val isOp = key in setOf("÷", "×", "−", "+")
                                val isEq = key == "="
                                val isAcOrDel = key == "AC" || key == "DEL"

                                val containerColor = when {
                                    isEq -> MaterialTheme.colorScheme.secondary
                                    isAcOrDel -> MaterialTheme.colorScheme.error.copy(alpha = 0.13f)
                                    isOp -> MaterialTheme.colorScheme.primaryContainer
                                    isDigit -> MaterialTheme.colorScheme.surface
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                                val contentColor = when {
                                    isEq -> MaterialTheme.colorScheme.onSecondary
                                    isAcOrDel -> MaterialTheme.colorScheme.error
                                    isOp -> MaterialTheme.colorScheme.onPrimaryContainer
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                                val borderColor = if (isEq) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                                val tag = "sci_key_${key.replace("⁻¹", "_inv").replace("²", "sq").replace("³", "cb").replace("ʸ", "pow")}"

                                CalcKeyButton(
                                    label = key,
                                    onClick = { handleScientificKey(key, state.lastAnswer, viewModel) },
                                    containerColor = containerColor,
                                    contentColor = contentColor,
                                    borderColor = borderColor,
                                    fontSize = if (key.length > 3) 14.sp else 17.sp,
                                    isMono = isDigit,
                                    minHeight = 48.dp,
                                    testTag = tag,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun handleScientificKey(
    key: String,
    lastAnswer: String,
    viewModel: CalculatorViewModel
) {
    when (key) {
        "AC" -> viewModel.clearAll()
        "DEL" -> viewModel.deleteLast()
        "±" -> viewModel.toggleSign()
        "=" -> viewModel.evaluate()
        "Ans" -> viewModel.appendDigitOrSymbol(lastAnswer)
        "sin" -> viewModel.appendFunction("sin(")
        "cos" -> viewModel.appendFunction("cos(")
        "tan" -> viewModel.appendFunction("tan(")
        "sin⁻¹" -> viewModel.appendFunction("sin⁻¹(")
        "cos⁻¹" -> viewModel.appendFunction("cos⁻¹(")
        "tan⁻¹" -> viewModel.appendFunction("tan⁻¹(")
        "√" -> viewModel.appendFunction("√(")
        "∛" -> viewModel.appendFunction("∛(")
        "log" -> viewModel.appendFunction("log(")
        "ln" -> viewModel.appendFunction("ln(")
        "x²" -> viewModel.appendDigitOrSymbol("²")
        "x³" -> viewModel.appendDigitOrSymbol("³")
        "xʸ" -> viewModel.appendDigitOrSymbol("^")
        "n!" -> viewModel.appendDigitOrSymbol("!")
        else -> viewModel.appendDigitOrSymbol(key)
    }
}
