package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import com.example.domain.calculator.GstCalculator
import com.example.domain.calculator.GstMode
import com.example.ui.components.CalcProTopBar
import com.example.ui.components.PrimaryActionPill
import com.example.ui.components.ResultDetailRow
import com.example.ui.viewmodel.GstViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GstCalculatorScreen(
    viewModel: GstViewModel,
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
                title = stringResource(R.string.gst_title),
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Mode selector (Add GST vs Remove GST)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = state.mode == GstMode.ADD_GST,
                        onClick = { viewModel.selectMode(GstMode.ADD_GST) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("gst_mode_add")
                    ) {
                        Text(stringResource(R.string.gst_mode_add))
                    }
                    SegmentedButton(
                        selected = state.mode == GstMode.REMOVE_GST,
                        onClick = { viewModel.selectMode(GstMode.REMOVE_GST) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("gst_mode_remove")
                    ) {
                        Text(stringResource(R.string.gst_mode_remove))
                    }
                }

                Text(
                    text = if (state.mode == GstMode.ADD_GST) {
                        stringResource(R.string.gst_exclusive_note)
                    } else {
                        stringResource(R.string.gst_inclusive_note)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = state.amountInput,
                    onValueChange = viewModel::updateAmount,
                    label = { Text(stringResource(R.string.gst_amount_label)) },
                    placeholder = { Text(stringResource(R.string.gst_amount_hint)) },
                    singleLine = true,
                    isError = state.isInvalidInput,
                    supportingText = if (state.isInvalidInput) {
                        { Text(stringResource(R.string.gst_invalid_amount)) }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gst_amount_input")
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.gst_rate_label),
                        style = MaterialTheme.typography.titleMedium
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GstCalculator.supportedRates.forEach { rate ->
                            FilterChip(
                                selected = state.selectedRate == rate,
                                onClick = { viewModel.selectRate(rate) },
                                label = { Text("$rate%") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("gst_rate_$rate")
                            )
                        }
                    }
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
                            .testTag("gst_result_card")
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            ResultDetailRow(
                                label = stringResource(R.string.gst_original_amount),
                                value = res.originalAmount.toPlainString(),
                                valueTestTag = "gst_original_value"
                            )
                            ResultDetailRow(
                                label = stringResource(R.string.gst_tax_amount, res.ratePercent.toString()),
                                value = res.gstAmount.toPlainString(),
                                valueColor = MaterialTheme.colorScheme.primary,
                                valueTestTag = "gst_tax_value"
                            )
                            val halfRate = if (res.ratePercent % 2 == 0) {
                                (res.ratePercent / 2).toString()
                            } else {
                                (res.ratePercent / 2.0).toString()
                            }
                            ResultDetailRow(
                                label = stringResource(R.string.gst_cgst_sgst, halfRate),
                                value = "${res.cgstAmount.toPlainString()} + ${res.sgstAmount.toPlainString()}"
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 10.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            ResultDetailRow(
                                label = stringResource(R.string.gst_final_amount),
                                value = res.finalAmount.toPlainString(),
                                valueColor = MaterialTheme.colorScheme.primary,
                                highlight = true,
                                valueTestTag = "gst_final_value"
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
                            testTag = "gst_save_button"
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
