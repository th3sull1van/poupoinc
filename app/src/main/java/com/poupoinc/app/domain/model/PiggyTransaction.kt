package com.poupoinc.app.domain.model

data class PiggyTransaction(
    val id: Long = 0L,
    val piggyBankId: Long = 1L,
    val type: TransactionType,
    val amountCents: Long,
    val reason: String,
    val balanceAfterCents: Long,
    val timestampMillis: Long,
)
