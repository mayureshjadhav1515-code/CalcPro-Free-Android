package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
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
import androidx.compose.ui.draw.clip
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
import com.example.ui.components.CalcKeyButton
import com.example.ui.components.CalcProTopBar
import com.example.ui.components.calcErrorString
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.CalculatorViewModel
import kotlinx.coroutines.launch

@Composable
fun StandardCalculatorScreen(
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
                title = stringResource(R.string.tool_standard),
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
                            .testTag("copy_result_button")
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
                            .testTag("calc_history_button")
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
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Display Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant,
                            RoundedCornerShape(24.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Bottom,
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
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = if (state.expression.length > 14) 26.sp else 34.sp
                                ),
                                color = if (state.expression.isEmpty()) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                textAlign = TextAlign.End,
                                maxLines = 1,
                                modifier = Modifier.testTag("calc_expression_display")
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = displayedResult,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (state.errorType != null) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            textAlign = TextAlign.End,
                            maxLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calc_result_display")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bracket + Delete accessory row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CalcKeyButton(
                        label = "(",
                        onClick = { viewModel.appendDigitOrSymbol("(") },
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        minHeight = 48.dp,
                        fontSize = 18.sp,
                        testTag = "key_open_paren",
                        modifier = Modifier.weight(1f)
                    )
                    CalcKeyButton(
                        label = ")",
                        onClick = { viewModel.appendDigitOrSymbol(")") },
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        minHeight = 48.dp,
                        fontSize = 18.sp,
                        testTag = "key_close_paren",
                        modifier = Modifier.weight(1f)
                    )
                    CalcKeyButton(
                        label = "%",
                        onClick = { viewModel.appendDigitOrSymbol("%") },
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        minHeight = 48.dp,
                        fontSize = 18.sp,
                        testTag = "key_percent",
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = { viewModel.deleteLast() },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(18.dp)
                            )
                            .testTag("key_delete")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                contentDescription = stringResource(R.string.calc_delete),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 4x5 Main Keypad
                val keypadRows = listOf(
                    listOf("AC", "±", "÷", "×"),
                    listOf("7", "8", "9", "−"),
                    listOf("4", "5", "6", "+"),
                    listOf("1", "2", "3", "="),
                    listOf("00", "0", ".", "copy")
                )

                // Classic ergonomic 4x5: keep operators on right column and '=' bottom right!
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Row 1: AC, ±, %, ÷ -> wait % is above, let's do AC, (, )? Better:
                    // Row 1: AC, ±, %, ÷ is duplicated; instead let's put 00 in accessory or make 4x5 clean:
                    // Row 1: AC | ± | 00 | ÷
                    // Row 2: 7  | 8 | 9  | ×
                    // Row 3: 4  | 5 | 6  | −
                    // Row 4: 1  | 2 | 3  | +
                    // Row 5: 0  | . | DEL? No, 0 (2x) | . | =
                    StandardKeyRow(
                        keys = listOf("AC", "±", "00", "÷"),
                        onKeyPress = { key -> handleStandardKey(key, viewModel) }
                    )
                    StandardKeyRow(
                        keys = listOf("7", "8", "9", "×"),
                        onKeyPress = { key -> handleStandardKey(key, viewModel) }
                    )
                    StandardKeyRow(
                        keys = listOf("4", "5", "6", "−"),
                        onKeyPress = { key -> handleStandardKey(key, viewModel) }
                    )
                    StandardKeyRow(
                        keys = listOf("1", "2", "3", "+"),
                        onKeyPress = { key -> handleStandardKey(key, viewModel) }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CalcKeyButton(
                            label = "0",
                            onClick = { viewModel.appendDigitOrSymbol("0") },
                            isMono = true,
                            fontSize = 22.sp,
                            minHeight = 58.dp,
                            testTag = "key_0",
                            modifier = Modifier.weight(2f)
                        )
                        CalcKeyButton(
                            label = ".",
                            onClick = { viewModel.appendDigitOrSymbol(".") },
                            isMono = true,
                            fontSize = 22.sp,
                            minHeight = 58.dp,
                            testTag = "key_dot",
                            modifier = Modifier.weight(1f)
                        )
                        CalcKeyButton(
                            label = "=",
                            onClick = { viewModel.evaluate() },
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                            borderColor = MaterialTheme.colorScheme.secondary,
                            fontSize = 24.sp,
                            minHeight = 58.dp,
                            testTag = "key_equals",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun StandardKeyRow(
    keys: List<String>,
    onKeyPress: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        keys.forEach { key ->
            val isOp = key in setOf("÷", "×", "−", "+")
            val isAc = key == "AC"
            val isModifier = key == "±"
            val containerColor = when {
                isAc -> MaterialTheme.colorScheme.error.copy(alpha = 0.13f)
                isOp -> MaterialTheme.colorScheme.primaryContainer
                isModifier -> MaterialTheme.colorScheme.surfaceVariant
                else -> MaterialTheme.colorScheme.surface
            }
            val contentColor = when {
                isAc -> MaterialTheme.colorScheme.error
                isOp -> MaterialTheme.colorScheme.onPrimaryContainer
                else -> MaterialTheme.colorScheme.onSurface
            }
            val tag = when (key) {
                "AC" -> "key_ac"
                "±" -> "key_sign"
                "÷" -> "key_div"
                "×" -> "key_mul"
                "−" -> "key_sub"
                "+" -> "key_add"
                else -> "key_$key"
            }
            CalcKeyButton(
                label = key,
                onClick = { onKeyPress(key) },
                containerColor = containerColor,
                contentColor = contentColor,
                isMono = key.all { it.isDigit() },
                fontSize = 22.sp,
                minHeight = 58.dp,
                testTag = tag,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private fun handleStandardKey(key: String, viewModel: CalculatorViewModel) {
    when (key) {
        "AC" -> viewModel.clearAll()
        "±" -> viewModel.toggleSign()
        else -> viewModel.appendDigitOrSymbol(key)
    }
}
