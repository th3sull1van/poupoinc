package com.poupoinc.app.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.poupoinc.app.data.repository.PiggyBankRepository
import com.poupoinc.app.di.AppContainer
import com.poupoinc.app.domain.util.CalendarAggregator
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class CalendarViewModel(
    private val repository: PiggyBankRepository
) : ViewModel() {

    private val displayedMonth = MutableStateFlow(YearMonth.now())
    private val selectedDate = MutableStateFlow<LocalDate?>(null)

    val uiState: StateFlow<CalendarUiState> = combine(
        repository.transactions,
        displayedMonth,
        selectedDate
    ) { transactions, month, selected ->
        val summary = CalendarAggregator.buildMonthSummary(
            yearMonth = month,
            transactions = transactions
        )
        val daysMap = CalendarAggregator.buildDaysMap(
            yearMonth = month,
            transactions = transactions
        )
        val validSelected = selected?.takeIf { YearMonth.from(it) == month }
        CalendarUiState(
            displayedMonth = month,
            today = LocalDate.now(),
            selectedDate = validSelected,
            monthlySummary = summary,
            daysMap = daysMap,
            allTransactions = transactions
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalendarUiState()
    )

    fun goToPreviousMonth() {
        val target = displayedMonth.value.minusMonths(1)
        selectMonth(target)
    }

    fun goToNextMonth() {
        val target = displayedMonth.value.plusMonths(1)
        selectMonth(target)
    }

    fun selectMonth(yearMonth: YearMonth) {
        if (displayedMonth.value == yearMonth) return
        displayedMonth.value = yearMonth
        selectedDate.update { current ->
            current?.takeIf { YearMonth.from(it) == yearMonth }
        }
    }

    fun goToToday() {
        val currentMonth = YearMonth.now()
        displayedMonth.value = currentMonth
        selectedDate.update { current ->
            current?.takeIf { YearMonth.from(it) == currentMonth }
        }
    }

    fun selectDate(date: LocalDate?) {
        if (date == null || date == selectedDate.value) {
            selectedDate.value = null
        } else {
            val targetMonth = YearMonth.from(date)
            if (displayedMonth.value != targetMonth) {
                displayedMonth.value = targetMonth
            }
            selectedDate.value = date
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(CalendarViewModel::class.java)) {
                        "Unknown ViewModel class: ${modelClass.name}"
                    }
                    return CalendarViewModel(container.piggyBankRepository) as T
                }
            }
    }
}
