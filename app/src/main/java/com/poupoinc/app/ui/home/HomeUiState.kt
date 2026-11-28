package com.poupoinc.app.ui.home

import androidx.compose.runtime.Immutable
import com.poupoinc.app.domain.model.MonthlySummary
import com.poupoinc.app.domain.model.PiggyBank
import com.poupoinc.app.domain.model.PiggyTransaction
import java.time.YearMonth

val DefaultTransactionReasons: List<String> = listOf(
    "Mesada",
    "Lanche",
    "Emergência",
    "Presente",
    "Economia",
    "Salário",
)

@Immutable
data class HomeUiState(
    val piggyBank: PiggyBank = PiggyBank(),
    val recentTransactions: List<PiggyTransaction> = emptyList(),
    val totalTransactionCount: Int = 0,
    val currentMonthSummary: MonthlySummary = MonthlySummary(
        yearMonth = YearMonth.now(),
        depositedCents = 0L,
        withdrawnCents = 0L,
        netCents = 0L,
    ),
    val recentReasons: List<String> = DefaultTransactionReasons,
    val bounceTrigger: Int = 0,
    val lastWasDeposit: Boolean = true,
    val showConfetti: Boolean = false,
    val snackbarMessage: String? = null,
)
