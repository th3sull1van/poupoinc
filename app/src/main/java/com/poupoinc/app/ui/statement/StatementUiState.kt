package com.poupoinc.app.ui.statement

import com.poupoinc.app.domain.model.EvolutionPoint
import com.poupoinc.app.domain.model.PiggyBank
import com.poupoinc.app.domain.model.PiggyTransaction
import java.time.LocalDate

enum class ChartRange(val label: String, val days: Int?) {
    DAYS_7("7D", 7),
    DAYS_30("30D", 30),
    ALL("Tudo", null)
}

enum class TransactionFilter(val label: String) {
    ALL("Todos"),
    DEPOSIT("Depósitos"),
    WITHDRAW("Retiradas")
}

data class StatementDateGroup(
    val date: LocalDate,
    val dateHeader: String,
    val transactions: List<PiggyTransaction>
)

data class StatementUiState(
    val piggyBank: PiggyBank = PiggyBank(),
    val allTransactions: List<PiggyTransaction> = emptyList(),
    val filteredTransactions: List<PiggyTransaction> = emptyList(),
    val groupedTransactions: List<StatementDateGroup> = emptyList(),
    val evolutionPoints: List<EvolutionPoint> = emptyList(),
    val selectedChartRange: ChartRange = ChartRange.ALL,
    val selectedFilter: TransactionFilter = TransactionFilter.ALL,
    val searchQuery: String = "",
    val selectedTransaction: PiggyTransaction? = null,
    val lastDeletedTx: PiggyTransaction? = null,
    val snackbarMessage: String? = null,
    val showUndoAction: Boolean = false
) {
    val totalFilteredCount: Int
        get() = filteredTransactions.size

    val hasActiveFilters: Boolean
        get() = selectedFilter != TransactionFilter.ALL || searchQuery.isNotBlank()
}
