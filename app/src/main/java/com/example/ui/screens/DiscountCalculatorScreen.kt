package com.example.ui.screens

import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.CalcProTopBar
import com.example.ui.components.PrimaryActionPill
import com.example.ui.components.ResultDetailRow
import com.example.ui.theme.EmeraldSavings
import com.example.ui.viewmodel.DiscountViewModel
import kotlinx.coroutines.launch

@Composable
fun DiscountCalculatorScreen(
    viewModel: DiscountViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val savedMsg = stringResource(R.string.gst_saved_msg)

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CalcProTopBar(
                title = stringResource(R.string.discount_title),
                onBack = onBack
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
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = state.originalPriceInput,
                    onValueChange = viewModel::updateOriginalPrice,
                    label = { Text(stringResource(R.string.discount_original_price)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("discount_price_input")
                )

                OutlinedTextField(
                    value = state.firstDiscountInput,
                    onValueChange = viewModel::updateFirstDiscount,
                    label = { Text(stringResource(R.string.discount_percent_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("discount_first_input")
                )

                if (state.hasExtraDiscount) {
                    OutlinedTextField(
                        value = state.secondDiscountInput,
                        onValueChange = viewModel::updateSecondDiscount,
                        label = { Text(stringResource(R.string.discount_second_percent_label)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("discount_second_input")
                    )
                }

                OutlinedButton(
                    onClick = { viewModel.toggleExtraDiscount(!state.hasExtraDiscount) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("discount_toggle_extra")
                ) {
                    Text(
                        text = if (state.hasExtraDiscount) {
                            stringResource(R.string.discount_remove_extra)
                        } else {
                            stringResource(R.string.discount_add_extra)
                        }
                    )
                }

                if (state.isInvalidInput) {
                    Text(
                        text = stringResource(R.string.discount_invalid_input),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                val res = state.result
                if (res != null) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(22.dp)
                            )
                            .testTag("discount_result_card")
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            ResultDetailRow(
                                label = stringResource(R.string.discount_original_price),
                                value = res.originalPrice.toPlainString()
                            )
                            ResultDetailRow(
                                label = stringResource(R.string.discount_amount_label),
                                value = "-${res.discountAmount.toPlainString()}",
                                valueColor = EmeraldSavings,
                                valueTestTag = "discount_amount_value"
                            )
                            ResultDetailRow(
                                label = stringResource(R.string.discount_savings),
                                value = res.savings.toPlainString(),
                                valueColor = EmeraldSavings,
                                valueTestTag = "discount_savings_value"
                            )
                            Text(
                                text = stringResource(
                                    R.string.discount_effective_rate,
                                    res.effectiveDiscountPercent.toPlainString()
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 10.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            ResultDetailRow(
                                label = stringResource(R.string.discount_final_price),
                                value = res.finalPrice.toPlainString(),
                                valueColor = MaterialTheme.colorScheme.primary,
                                highlight = true,
                                valueTestTag = "discount_final_value"
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        PrimaryActionPill(
                            label = stringResource(R.string.gst_save_history),
                            onClick = {
                                viewModel.saveToHistory()
                                scope.launch { snackbarHostState.showSnackbar(savedMsg) }
                            },
                            testTag = "discount_save_button"
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
