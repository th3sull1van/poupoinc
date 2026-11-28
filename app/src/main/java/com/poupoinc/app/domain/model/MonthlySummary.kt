package com.poupoinc.app.domain.model

import java.time.YearMonth

data class MonthlySummary(
    val yearMonth: YearMonth,
    val depositedCents: Long,
    val withdrawnCents: Long,
    val netCents: Long,
)
