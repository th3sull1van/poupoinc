package com.poupoinc.app.ui.statement

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FilterListOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poupoinc.app.domain.model.EvolutionPoint
import com.poupoinc.app.domain.model.PiggyBank
import com.poupoinc.app.domain.model.PiggyTransaction
import com.poupoinc.app.domain.model.TransactionType
import com.poupoinc.app.domain.util.CurrencyFormatter
import com.poupoinc.app.ui.components.EvolutionAreaChart
import com.poupoinc.app.ui.components.ExpressiveTransactionRow
import com.poupoinc.app.ui.theme.PoupOincTheme
import com.poupoinc.app.ui.theme.poupOincColors
import com.poupoinc.app.ui.theme.segmentedItemShape
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun StatementScreen(
    viewModel: StatementViewModel,
    onOpenExportSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage, uiState.showUndoAction) {
        val message = uiState.snackbarMessage ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = message,
            actionLabel = if (uiState.showUndoAction) "Desfazer" else null,
            duration = if (uiState.showUndoAction) SnackbarDuration.Long else SnackbarDuration.Short
        )
        if (result == SnackbarResult.ActionPerformed && uiState.showUndoAction) {
            viewModel.undoDelete()
        } else {
            viewModel.clearSnackbar()
        }
    }

    StatementScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onOpenExportSettings = onOpenExportSettings,
        onSelectChartRange = viewModel::selectChartRange,
        onSelectFilter = viewModel::selectFilter,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onClearFilters = viewModel::clearFilters,
        onTransactionClick = viewModel::openTransactionDetail,
        onDismissDetail = viewModel::dismissTransactionDetail,
        onSaveReason = { txId, reason -> viewModel.updateReason(txId, reason) },
        onDeleteTransaction = viewModel::deleteTransaction,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatementScreenContent(
    uiState: StatementUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onOpenExportSettings: () -> Unit = {},
    onSelectChartRange: (ChartRange) -> Unit = {},
    onSelectFilter: (TransactionFilter) -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onClearFilters: () -> Unit = {},
    onTransactionClick: (PiggyTransaction) -> Unit = {},
    onDismissDetail: () -> Unit = {},
    onSaveReason: (Long, String) -> Unit = { _, _ -> },
    onDeleteTransaction: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val semanticColors = MaterialTheme.poupOincColors

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Extrato & Evolução",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                actions = {
                    FilledTonalButton(
                        onClick = onOpenExportSettings,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Baixar",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Card: Evolução do Cofrinho
            item(key = "evolution_card") {
                EvolutionCard(
                    piggyBank = uiState.piggyBank,
                    points = uiState.evolutionPoints,
                    selectedRange = uiState.selectedChartRange,
                    onSelectRange = onSelectChartRange
                )
            }

            // Section Header: Últimas Movimentações
            item(key = "transactions_header") {
                val count = uiState.totalFilteredCount
                val countLabel = if (count == 1) "1 registro" else "$count registros"

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Últimas Movimentações",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = countLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    TextButton(
                        onClick = onOpenExportSettings,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Baixar",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Filter Chips + Search Field
            item(key = "filters_and_search") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(TransactionFilter.entries, key = { it.name }) { filter ->
                            val selected = uiState.selectedFilter == filter
                            val chipColors = when (filter) {
                                TransactionFilter.DEPOSIT -> FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = semanticColors.depositContainer,
                                    selectedLabelColor = semanticColors.onDepositContainer,
                                    selectedLeadingIconColor = semanticColors.deposit
                                )
                                TransactionFilter.WITHDRAW -> FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = semanticColors.withdrawContainer,
                                    selectedLabelColor = semanticColors.onWithdrawContainer,
                                    selectedLeadingIconColor = semanticColors.withdraw
                                )
                                TransactionFilter.ALL -> FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }

                            FilterChip(
                                selected = selected,
                                onClick = { onSelectFilter(filter) },
                                label = {
                                    Text(
                                        text = filter.label,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                leadingIcon = when (filter) {
                                    TransactionFilter.DEPOSIT -> {
                                        {
                                            Icon(
                                                imageVector = Icons.Rounded.ArrowDownward,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    TransactionFilter.WITHDRAW -> {
                                        {
                                            Icon(
                                                imageVector = Icons.Rounded.ArrowUpward,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    TransactionFilter.ALL -> null
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = chipColors
                            )
                        }
                    }

                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text("Buscar por motivo...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Limpar busca"
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(22.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Empty State or Date-grouped Segmented Transactions
            if (uiState.groupedTransactions.isEmpty()) {
                item(key = "empty_statement") {
                    StatementEmptyCard(
                        hasAnyTransactions = uiState.allTransactions.isNotEmpty(),
                        hasActiveFilters = uiState.hasActiveFilters,
                        onClearFilters = onClearFilters
                    )
                }
            } else {
                uiState.groupedTransactions.forEach { group ->
                    item(key = "header_${group.date}") {
                        Text(
                            text = group.dateHeader,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                        )
                    }

                    item(key = "group_${group.date}") {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            group.transactions.forEachIndexed { index, tx ->
                                ExpressiveTransactionRow(
                                    transaction = tx,
                                    shape = segmentedItemShape(index, group.transactions.size),
                                    showTimeOnly = false,
                                    onClick = { onTransactionClick(tx) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val selectedTx = uiState.selectedTransaction
    if (selectedTx != null) {
        TransactionDetailSheet(
            transaction = selectedTx,
            onDismiss = onDismissDetail,
            onSaveReason = { updatedReason -> onSaveReason(selectedTx.id, updatedReason) },
            onDelete = { onDeleteTransaction(selectedTx.id) }
        )
    }
}

@Composable
private fun EvolutionCard(
    piggyBank: PiggyBank,
    points: List<EvolutionPoint>,
    selectedRange: ChartRange,
    onSelectRange: (ChartRange) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Evolução do Cofrinho",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Acompanhe seu crescimento",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = CurrencyFormatter.format(piggyBank.balanceCents),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChartRange.entries.forEach { range ->
                    val isSelected = selectedRange == range
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectRange(range) },
                        label = {
                            Text(
                                text = range.label,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            EvolutionAreaChart(
                points = points,
                goalCents = piggyBank.goalCents,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )
        }
    }
}

@Composable
private fun StatementEmptyCard(
    hasAnyTransactions: Boolean,
    hasActiveFilters: Boolean,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    imageVector = if (hasActiveFilters) {
                        Icons.Rounded.FilterListOff
                    } else {
                        Icons.AutoMirrored.Rounded.ReceiptLong
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Text(
                text = if (hasAnyTransactions && hasActiveFilters) {
                    "Nenhuma movimentação encontrada"
                } else {
                    "Seu extrato ainda está vazio"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (hasAnyTransactions && hasActiveFilters) {
                    "Tente ajustar o filtro ou pesquisar por outro motivo."
                } else {
                    "Faça seu primeiro depósito na aba Cofrinho para acompanhar a evolução por aqui."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            if (hasActiveFilters) {
                Spacer(modifier = Modifier.height(4.dp))
                FilledTonalButton(
                    onClick = onClearFilters,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Text("Limpar filtros", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StatementScreenPreview() {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.of(2026, 11, 26)
    val t1 = today.atTime(9, 15).atZone(zone).toInstant().toEpochMilli()
    val t2 = today.atTime(12, 47).atZone(zone).toInstant().toEpochMilli()
    val sampleTxs = listOf(
        PiggyTransaction(
            id = 2,
            type = TransactionType.DEPOSIT,
            amountCents = 5_000L,
            reason = "Mesada",
            balanceAfterCents = 5_000L,
            timestampMillis = t2
        ),
        PiggyTransaction(
            id = 1,
            type = TransactionType.WITHDRAW,
            amountCents = 1_500L,
            reason = "Lanche",
            balanceAfterCents = 3_500L,
            timestampMillis = t1
        )
    )
    val points = listOf(
        EvolutionPoint(t1 - 3_600_000L, 0L, 0L, "Início", "26/11"),
        EvolutionPoint(t1, 3_500L, 3_500L, "Depósito inicial", "26/11 09:15"),
        EvolutionPoint(t2, 5_000L, 1_500L, "Mesada", "26/11 12:47")
    )

    PoupOincTheme(darkTheme = false, dynamicColor = false) {
        StatementScreenContent(
            uiState = StatementUiState(
                piggyBank = PiggyBank(balanceCents = 5_000L, goalCents = 200_000L),
                allTransactions = sampleTxs,
                filteredTransactions = sampleTxs,
                groupedTransactions = listOf(
                    StatementDateGroup(
                        date = today,
                        dateHeader = "Hoje",
                        transactions = sampleTxs
                    )
                ),
                evolutionPoints = points
            )
        )
    }
}
