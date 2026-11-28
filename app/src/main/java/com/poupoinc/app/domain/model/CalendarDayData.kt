package com.poupoinc.app.domain.model

import java.time.LocalDate

data class CalendarDayData(
    val date: LocalDate,
    val depositedCents: Long,
    val withdrawnCents: Long,
    val transactions: List<PiggyTransaction>,
)
