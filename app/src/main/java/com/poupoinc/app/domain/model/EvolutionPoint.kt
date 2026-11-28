package com.poupoinc.app.domain.model

data class EvolutionPoint(
    val timestampMillis: Long,
    val balanceCents: Long,
    val deltaCents: Long,
    val reason: String,
    val label: String,
)
