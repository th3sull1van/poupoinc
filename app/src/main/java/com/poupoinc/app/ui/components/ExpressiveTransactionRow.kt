package com.poupoinc.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.poupoinc.app.domain.model.PiggyTransaction
import com.poupoinc.app.domain.model.TransactionType
import com.poupoinc.app.domain.util.CurrencyFormatter
import com.poupoinc.app.ui.theme.PoupOincTheme
import com.poupoinc.app.ui.theme.poupOincColors
import com.poupoinc.app.ui.theme.segmentedItemShape

@Composable
fun ExpressiveTransactionRow(
    transaction: PiggyTransaction,
    shape: Shape,
    showTimeOnly: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val semanticColors = MaterialTheme.poupOincColors
    val isDeposit = transaction.type == TransactionType.DEPOSIT

    val iconContainerColor = if (isDeposit) {
        semanticColors.depositContainer
    } else {
        semanticColors.withdrawContainer
    }
    val iconTint = if (isDeposit) {
        semanticColors.onDepositContainer
    } else {
        semanticColors.onWithdrawContainer
    }
    val amountColor = if (isDeposit) {
        semanticColors.deposit
    } else {
        semanticColors.withdraw
    }

    val titleText = transaction.reason.ifBlank {
        if (isDeposit) "Depósito" else "Retirada"
    }
    val subtitleText = if (showTimeOnly) {
        "Horário: ${CurrencyFormatter.formatTime(transaction.timestampMillis)}"
    } else {
        CurrencyFormatter.formatDateTime(transaction.timestampMillis)
    }
    val balanceAfterText = if (showTimeOnly) {
        "Saldo após: ${CurrencyFormatter.format(transaction.balanceAfterCents)}"
    } else {
        "Saldo: ${CurrencyFormatter.format(transaction.balanceAfterCents)}"
    }

    val rowContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconContainerColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isDeposit) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                    contentDescription = if (isDeposit) "Depósito" else "Retirada",
                    tint = iconTint,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = CurrencyFormatter.formatSigned(
                        cents = transaction.amountCents,
                        isDeposit = isDeposit,
                    ),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = amountColor,
                    maxLines = 1,
                )
                Text(
                    text = balanceAfterText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            rowContent()
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            rowContent()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ExpressiveTransactionRowPreview() {
    PoupOincTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ExpressiveTransactionRow(
                    transaction = PiggyTransaction(
                        id = 1L,
                        type = TransactionType.DEPOSIT,
                        amountCents = 5_000L,
                        reason = "Mesada",
                        balanceAfterCents = 5_000L,
                        timestampMillis = 1795708020000L,
                    ),
                    shape = segmentedItemShape(0, 2),
                    onClick = {},
                )
                ExpressiveTransactionRow(
                    transaction = PiggyTransaction(
                        id = 2L,
                        type = TransactionType.WITHDRAW,
                        amountCents = 2_000L,
                        reason = "Lanche da tarde",
                        balanceAfterCents = 3_000L,
                        timestampMillis = 1795711620000L,
                    ),
                    shape = segmentedItemShape(1, 2),
                    showTimeOnly = true,
                    onClick = {},
                )
            }
        }
    }
}
