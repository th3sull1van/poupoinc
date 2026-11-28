package com.poupoinc.app.ui.calendar

import com.poupoinc.app.domain.model.CalendarDayData
import com.poupoinc.app.domain.model.MonthlySummary
import com.poupoinc.app.domain.model.PiggyTransaction
import java.time.LocalDate
import java.time.YearMonth

data class CalendarUiState(
    val displayedMonth: YearMonth = YearMonth.now(),
    val today: LocalDate = LocalDate.now(),
    val selectedDate: LocalDate? = null,
    val monthlySummary: MonthlySummary = MonthlySummary(
        yearMonth = YearMonth.now(),
        depositedCents = 0L,
        withdrawnCents = 0L,
        netCents = 0L
    ),
    val daysMap: Map<LocalDate, CalendarDayData> = emptyMap(),
    val allTransactions: List<PiggyTransaction> = emptyList()
) {
    val isCurrentMonth: Boolean
        get() = displayedMonth == YearMonth.from(today)

    val selectedDayData: CalendarDayData?
        get() = selectedDate?.let { date ->
            daysMap[date] ?: CalendarDayData(
                date = date,
                depositedCents = 0L,
                withdrawnCents = 0L,
                transactions = emptyList()
            )
        }
}
