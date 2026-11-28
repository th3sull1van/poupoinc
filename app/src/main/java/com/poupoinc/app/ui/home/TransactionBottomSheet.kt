package com.poupoinc.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.poupoinc.app.domain.model.TransactionType
import com.poupoinc.app.domain.util.CurrencyFormatter
import com.poupoinc.app.ui.components.CurrencyTextField
import com.poupoinc.app.ui.theme.poupOincColors

private const val MAX_AMOUNT_CENTS = 999_999_999L

private val QuickAmountPresets = listOf(
    500L to "+R$ 5",
    1_000L to "+R$ 10",
    2_000L to "+R$ 20",
    5_000L to "+R$ 50",
    10_000L to "+R$ 100",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionBottomSheet(
    initialMode: TransactionType,
    currentBalanceCents: Long,
    recentReasons: List<String>,
    onDismiss: () -> Unit,
    onSubmit: (
        type: TransactionType,
        amountCents: Long,
        reason: String,
        onError: (String) -> Unit,
    ) -> Boolean,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = LocalHapticFeedback.current
    val semanticColors = MaterialTheme.poupOincColors

    var mode by rememberSaveable { mutableStateOf(initialMode) }
    var amountCents by rememberSaveable { mutableLongStateOf(0L) }
    var reason by rememberSaveable { mutableStateOf("") }
    var submitError by rememberSaveable { mutableStateOf<String?>(null) }

    val isDeposit = mode == TransactionType.DEPOSIT
    val isExceedingBalance = !isDeposit && amountCents > currentBalanceCents
    val isZeroBalanceWithdraw = !isDeposit && currentBalanceCents <= 0L

    val inlineError: String? = when {
        isZeroBalanceWithdraw ->
            "Saldo atual zerado. Não há valor disponível para retirada."
        isExceedingBalance ->
            "Valor maior que o saldo disponível (${CurrencyFormatter.format(currentBalanceCents)})."
        submitError != null -> submitError
        else -> null
    }

    val canSubmit = amountCents > 0L && !isExceedingBalance && !isZeroBalanceWithdraw

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isDeposit) {
                        semanticColors.depositContainer
                    } else {
                        semanticColors.withdrawContainer
                    },
                ) {
                    Text(
                        text = if (isDeposit) "Modo Depósito" else "Modo Retirada",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isDeposit) {
                            semanticColors.onDepositContainer
                        } else {
                            semanticColors.onWithdrawContainer
                        },
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Fechar",
                    )
                }
            }

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth(),
            ) {
                SegmentedButton(
                    selected = isDeposit,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        mode = TransactionType.DEPOSIT
                        submitError = null
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = semanticColors.depositContainer,
                        activeContentColor = semanticColors.onDepositContainer,
                        activeBorderColor = semanticColors.deposit,
                    ),
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    label = {
                        Text(
                            text = "Guardar Dinheiro",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    },
                )

                SegmentedButton(
                    selected = !isDeposit,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        mode = TransactionType.WITHDRAW
                        submitError = null
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = semanticColors.withdrawContainer,
                        activeContentColor = semanticColors.onWithdrawContainer,
                        activeBorderColor = semanticColors.withdraw,
                    ),
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    label = {
                        Text(
                            text = "Retirar Dinheiro",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    },
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isDeposit) {
                        "Digite o valor que deseja guardar:"
                    } else {
                        "Digite o valor que deseja retirar:"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                if (!isDeposit) {
                    Text(
                        text = "Disponível no cofrinho: ${CurrencyFormatter.format(currentBalanceCents)}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        fontWeight = FontWeight.Medium,
                        color = if (isExceedingBalance || isZeroBalanceWithdraw) {
                            semanticColors.withdraw
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }

            CurrencyTextField(
                cents = amountCents,
                onCentsChange = { newCents ->
                    amountCents = newCents.coerceIn(0L, MAX_AMOUNT_CENTS)
                    submitError = null
                },
                label = if (isDeposit) "Valor para guardar" else "Valor para retirar",
                isError = inlineError != null,
                supportingText = inlineError,
                modifier = Modifier.fillMaxWidth(),
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                if (!isDeposit && currentBalanceCents > 0L) {
                    item(key = "all_balance") {
                        AssistChip(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                amountCents = currentBalanceCents
                                submitError = null
                            },
                            label = {
                                Text(
                                    text = "Tudo (${CurrencyFormatter.format(currentBalanceCents)})",
                                    fontWeight = FontWeight.Bold,
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = semanticColors.withdrawContainer.copy(alpha = 0.7f),
                                labelColor = semanticColors.onWithdrawContainer,
                            ),
                            shape = RoundedCornerShape(14.dp),
                        )
                    }
                }

                items(QuickAmountPresets, key = { it.first }) { (deltaCents, label) ->
                    AssistChip(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            amountCents = (amountCents + deltaCents).coerceAtMost(MAX_AMOUNT_CENTS)
                            submitError = null
                        },
                        label = {
                            Text(
                                text = label,
                                fontWeight = FontWeight.SemiBold,
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                    )
                }

                if (amountCents > 0L) {
                    item(key = "clear_amount") {
                        AssistChip(
                            onClick = {
                                amountCents = 0L
                                submitError = null
                            },
                            label = { Text(text = "Limpar") },
                            shape = RoundedCornerShape(14.dp),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it.take(80) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    singleLine = true,
                    label = { Text(text = "Motivo (opcional)") },
                    placeholder = { Text(text = "Motivo (ex: Mesada, Lanche...)") },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),
                    trailingIcon = if (reason.isNotEmpty()) {
                        {
                            IconButton(onClick = { reason = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpar motivo",
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    } else {
                        null
                    },
                )

                if (recentReasons.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(recentReasons, key = { it }) { suggestion ->
                            val selected = reason.equals(suggestion, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    reason = if (selected) "" else suggestion
                                },
                                label = {
                                    Text(
                                        text = suggestion,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    if (amountCents <= 0L) {
                        submitError = "Informe um valor maior que R$ 0,00."
                        return@Button
                    }
                    if (!isDeposit && amountCents > currentBalanceCents) {
                        submitError =
                            "Valor maior que o saldo disponível (${CurrencyFormatter.format(currentBalanceCents)})."
                        return@Button
                    }
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSubmit(mode, amountCents, reason) { errorMessage ->
                        submitError = errorMessage
                    }
                },
                enabled = canSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDeposit) semanticColors.deposit else semanticColors.withdraw,
                    contentColor = if (isDeposit) semanticColors.onDeposit else semanticColors.onWithdraw,
                ),
            ) {
                Icon(
                    imageVector = if (isDeposit) Icons.Rounded.Add else Icons.Rounded.Remove,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isDeposit) "Adicionar ao Cofrinho" else "Retirar do Cofrinho",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
