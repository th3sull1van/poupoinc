package com.poupoinc.app.domain.model

class InsufficientBalanceException(
    val availableCents: Long,
    val requestedCents: Long,
) : IllegalStateException("Saldo insuficiente")
