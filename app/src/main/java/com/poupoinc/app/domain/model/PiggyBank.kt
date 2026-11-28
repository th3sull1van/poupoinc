package com.poupoinc.app.domain.model

data class PiggyBank(
    val id: Long = 1L,
    val name: String = "Meu Cofrinho",
    val balanceCents: Long = 0L,
    val goalCents: Long = 200_000L,
    val createdAtMillis: Long = 0L,
)
