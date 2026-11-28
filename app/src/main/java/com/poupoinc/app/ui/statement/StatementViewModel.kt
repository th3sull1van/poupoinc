package com.poupoinc.app.ui.statement

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.poupoinc.app.data.repository.PiggyBankRepository
import com.poupoinc.app.di.AppContainer
import com.poupoinc.app.domain.model.PiggyTransaction
import com.poupoinc.app.domain.model.TransactionType
import com.poupoinc.app.domain.util.CalendarAggregator
import com.poupoinc.app.domain.util.CurrencyFormatter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StatementViewModel(
    private val repository: PiggyBankRepository
) : ViewModel() {

    private data class FilterControls(
        val chartRange: ChartRange = ChartRange.ALL,
        val filter: TransactionFilter = TransactionFilter.ALL,
        val searchQuery: String = "",
        val selectedTransactionId: Long? = null
    )

    private data class FeedbackState(
        val lastDeletedTx: PiggyTransaction? = null,
        val snackbarMessage: String? = null,
        val showUndoAction: Boolean = false
    )

    private val controls = MutableStateFlow(FilterControls())
    private val feedback = MutableStateFlow(FeedbackState())

    val uiState: StateFlow<StatementUiState> = combine(
        repository.piggyBank,
        repository.transactions,
        controls,
        feedback
    ) { piggyBank, transactions, ctrl, fb ->
        val evolutionPoints = CalendarAggregator.buildEvolutionPoints(
            transactions = transactions,
            rangeDays = ctrl.chartRange.days
        )

        val normalizedQuery = ctrl.searchQuery.trim()
        val filtered = transactions.filter { tx ->
            val matchesType = when (ctrl.filter) {
                TransactionFilter.ALL -> true
                TransactionFilter.DEPOSIT -> tx.type == TransactionType.DEPOSIT
                TransactionFilter.WITHDRAW -> tx.type == TransactionType.WITHDRAW
            }
            val matchesSearch = normalizedQuery.isEmpty() ||
                tx.reason.contains(normalizedQuery, ignoreCase = true)
            matchesType && matchesSearch
        }

        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val grouped = groupTransactionsByDate(filtered, today, zone)
        val selectedTx = ctrl.selectedTransactionId?.let { id ->
            transactions.firstOrNull { it.id == id }
        }

        StatementUiState(
            piggyBank = piggyBank,
            allTransactions = transactions,
            filteredTransactions = filtered,
            groupedTransactions = grouped,
            evolutionPoints = evolutionPoints,
            selectedChartRange = ctrl.chartRange,
            selectedFilter = ctrl.filter,
            searchQuery = ctrl.searchQuery,
            selectedTransaction = selectedTx,
            lastDeletedTx = fb.lastDeletedTx,
            snackbarMessage = fb.snackbarMessage,
            showUndoAction = fb.showUndoAction
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatementUiState()
    )

    fun selectChartRange(range: ChartRange) {
        controls.update { it.copy(chartRange = range) }
    }

    fun selectFilter(filter: TransactionFilter) {
        controls.update { it.copy(filter = filter) }
    }

    fun onSearchQueryChange(query: String) {
        controls.update { it.copy(searchQuery = query) }
    }

    fun clearFilters() {
        controls.update {
            it.copy(
                filter = TransactionFilter.ALL,
                searchQuery = ""
            )
        }
    }

    fun openTransactionDetail(transaction: PiggyTransaction) {
        controls.update { it.copy(selectedTransactionId = transaction.id) }
    }

    fun dismissTransactionDetail() {
        controls.update { it.copy(selectedTransactionId = null) }
    }

    fun updateReason(txId: Long, newReason: String) {
        val trimmed = newReason.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repository.updateTransactionReason(txId, trimmed)
            controls.update { it.copy(selectedTransactionId = null) }
            feedback.update {
                it.copy(
                    snackbarMessage = "Motivo atualizado com sucesso",
                    showUndoAction = false
                )
            }
        }
    }

    fun deleteTransaction(txId: Long) {
        viewModelScope.launch {
            val deleted = repository.deleteTransaction(txId)
            controls.update { it.copy(selectedTransactionId = null) }
            if (deleted != null) {
                feedback.value = FeedbackState(
                    lastDeletedTx = deleted,
                    snackbarMessage = "Movimentação excluída",
                    showUndoAction = true
                )
            }
        }
    }

    fun undoDelete() {
        val toRestore = feedback.value.lastDeletedTx ?: return
        viewModelScope.launch {
            repository.restoreDeletedTransaction(toRestore)
            feedback.value = FeedbackState(
                lastDeletedTx = null,
                snackbarMessage = "Movimentação restaurada",
                showUndoAction = false
            )
        }
    }

    fun clearSnackbar() {
        feedback.update {
            it.copy(
                snackbarMessage = null,
                showUndoAction = false
            )
        }
    }

    companion object {
        private val ptBrLocale = Locale.forLanguageTag("pt-BR")
        private val sameYearDateFormatter = DateTimeFormatter.ofPattern("dd 'de' MMMM", ptBrLocale)

        fun groupTransactionsByDate(
            transactions: List<PiggyTransaction>,
            today: LocalDate = LocalDate.now(),
            zone: ZoneId = ZoneId.systemDefault()
        ): List<StatementDateGroup> {
            if (transactions.isEmpty()) return emptyList()
            val yesterday = today.minusDays(1)
            return transactions
                .groupBy { tx ->
                    Instant.ofEpochMilli(tx.timestampMillis).atZone(zone).toLocalDate()
                }
                .entries
                .sortedByDescending { it.key }
                .map { (date, list) ->
                    val header = when {
                        date == today -> "Hoje"
                        date == yesterday -> "Ontem"
                        date.year == today.year -> date.format(sameYearDateFormatter)
                            .replaceFirstChar { ch ->
                                if (ch.isLowerCase()) ch.titlecase(ptBrLocale) else ch.toString()
                            }
                        else -> CurrencyFormatter.formatDate(date)
                    }
                    StatementDateGroup(
                        date = date,
                        dateHeader = header,
                        transactions = list
                    )
                }
        }

        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(StatementViewModel::class.java)) {
                        "Unknown ViewModel class: ${modelClass.name}"
                    }
                    return StatementViewModel(container.piggyBankRepository) as T
                }
            }
    }
}
