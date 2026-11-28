package com.poupoinc.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.poupoinc.app.data.repository.PiggyBankRepository
import com.poupoinc.app.di.AppContainer
import com.poupoinc.app.domain.audio.SoundEffectsManager
import com.poupoinc.app.domain.model.InsufficientBalanceException
import com.poupoinc.app.domain.model.TransactionType
import com.poupoinc.app.domain.util.CalendarAggregator
import com.poupoinc.app.domain.util.CurrencyFormatter
import java.time.YearMonth
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class HomeTransientState(
    val bounceTrigger: Int = 0,
    val lastWasDeposit: Boolean = true,
    val showConfetti: Boolean = false,
    val snackbarMessage: String? = null,
)

class HomeViewModel(
    private val repository: PiggyBankRepository,
    private val soundEffectsManager: SoundEffectsManager,
) : ViewModel() {

    private val transientState = MutableStateFlow(HomeTransientState())

    val uiState: StateFlow<HomeUiState> = combine(
        repository.piggyBank,
        repository.transactions,
        transientState,
    ) { piggyBank, transactions, transient ->
        val currentMonth = YearMonth.now()
        val summary = CalendarAggregator.buildMonthSummary(currentMonth, transactions)
        val recentReasons = buildReasonSuggestions(transactions.map { it.reason })

        HomeUiState(
            piggyBank = piggyBank,
            recentTransactions = transactions.take(3),
            totalTransactionCount = transactions.size,
            currentMonthSummary = summary,
            recentReasons = recentReasons,
            bounceTrigger = transient.bounceTrigger,
            lastWasDeposit = transient.lastWasDeposit,
            showConfetti = transient.showConfetti,
            snackbarMessage = transient.snackbarMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    fun submitTransaction(
        type: TransactionType,
        amountCents: Long,
        reason: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {},
    ): Boolean {
        if (amountCents <= 0L) {
            val message = "Informe um valor maior que zero."
            onError(message)
            showSnackbar(message)
            return false
        }

        val currentPiggy = uiState.value.piggyBank
        if (type == TransactionType.WITHDRAW && amountCents > currentPiggy.balanceCents) {
            val message = "Saldo insuficiente. Disponível: ${CurrencyFormatter.format(currentPiggy.balanceCents)}."
            onError(message)
            showSnackbar(message)
            return false
        }

        val previousBalance = currentPiggy.balanceCents
        val goalCents = currentPiggy.goalCents

        viewModelScope.launch {
            val result = repository.addTransaction(
                type = type,
                amountCents = amountCents,
                reason = reason.trim(),
            )
            result.onSuccess { tx ->
                val isDeposit = type == TransactionType.DEPOSIT
                val crossedGoal = isDeposit &&
                    goalCents > 0L &&
                    previousBalance < goalCents &&
                    tx.balanceAfterCents >= goalCents

                if (crossedGoal) {
                    soundEffectsManager.playGoalReached()
                } else if (isDeposit) {
                    soundEffectsManager.playDeposit()
                } else {
                    soundEffectsManager.playWithdraw()
                }

                val feedback = when {
                    crossedGoal ->
                        "Parabéns! Você atingiu sua meta de ${CurrencyFormatter.format(goalCents)}!"
                    isDeposit ->
                        "${CurrencyFormatter.format(amountCents)} guardado no cofrinho!"
                    else ->
                        "${CurrencyFormatter.format(amountCents)} retirado do cofrinho."
                }

                transientState.update { state ->
                    state.copy(
                        bounceTrigger = state.bounceTrigger + 1,
                        lastWasDeposit = isDeposit,
                        showConfetti = if (crossedGoal) true else state.showConfetti,
                        snackbarMessage = feedback,
                    )
                }
                onSuccess()
            }.onFailure { error ->
                val message = when (error) {
                    is InsufficientBalanceException ->
                        "Saldo insuficiente. Disponível: ${CurrencyFormatter.format(error.availableCents)}."
                    else ->
                        error.message ?: "Não foi possível registrar a movimentação."
                }
                showSnackbar(message)
                onError(message)
            }
        }
        return true
    }

    fun onPiggyTapped() {
        soundEffectsManager.playOinc()
        transientState.update { state ->
            state.copy(
                bounceTrigger = state.bounceTrigger + 1,
                lastWasDeposit = false,
            )
        }
    }

    fun updateGoal(goalCents: Long) {
        if (goalCents <= 0L) {
            showSnackbar("A meta precisa ser maior que zero.")
            return
        }
        val previousGoal = uiState.value.piggyBank.goalCents
        val currentBalance = uiState.value.piggyBank.balanceCents
        viewModelScope.launch {
            repository.updateGoal(goalCents)
            val reachedNow = previousGoal > currentBalance && currentBalance >= goalCents
            if (reachedNow) {
                soundEffectsManager.playGoalReached()
            }
            transientState.update { state ->
                state.copy(
                    showConfetti = if (reachedNow) true else state.showConfetti,
                    snackbarMessage = "Meta atualizada para ${CurrencyFormatter.format(goalCents)}.",
                )
            }
        }
    }

    fun resetPiggyBank() {
        viewModelScope.launch {
            repository.resetPiggyBank()
            transientState.update { state ->
                state.copy(
                    showConfetti = false,
                    snackbarMessage = "Cofrinho zerado com sucesso.",
                )
            }
        }
    }

    fun dismissConfetti() {
        transientState.update { it.copy(showConfetti = false) }
    }

    fun clearSnackbar() {
        transientState.update { it.copy(snackbarMessage = null) }
    }

    private fun showSnackbar(message: String) {
        transientState.update { it.copy(snackbarMessage = message) }
    }

    private fun buildReasonSuggestions(historyReasons: List<String>): List<String> {
        val seen = LinkedHashSet<String>()
        val result = mutableListOf<String>()
        val genericFallbacks = setOf("depósito", "retirada")

        fun addIfNew(raw: String) {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return
            val normalized = trimmed.lowercase(Locale.forLanguageTag("pt-BR"))
            if (normalized in genericFallbacks) return
            if (seen.add(normalized)) {
                result.add(trimmed)
            }
        }

        historyReasons.forEach(::addIfNew)
        DefaultTransactionReasons.forEach(::addIfNew)
        return result.take(8)
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                        return HomeViewModel(
                            repository = container.piggyBankRepository,
                            soundEffectsManager = container.soundEffectsManager,
                        ) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
                }
            }
    }
}
