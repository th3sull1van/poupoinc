package com.poupoinc.app.domain.util

import com.poupoinc.app.domain.model.CalendarDayData
import com.poupoinc.app.domain.model.EvolutionPoint
import com.poupoinc.app.domain.model.MonthlySummary
import com.poupoinc.app.domain.model.PiggyTransaction
import com.poupoinc.app.domain.model.TransactionType
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.TreeMap

object CalendarAggregator {

    fun buildMonthSummary(
        yearMonth: YearMonth,
        transactions: List<PiggyTransaction>,
    ): MonthlySummary = buildMonthSummary(yearMonth, transactions, ZoneId.systemDefault())

    fun buildMonthSummary(
        yearMonth: YearMonth,
        transactions: List<PiggyTransaction>,
        zoneId: ZoneId,
    ): MonthlySummary {
        var depositedCents = 0L
        var withdrawnCents = 0L

        for (tx in transactions) {
            val txMonth = YearMonth.from(Instant.ofEpochMilli(tx.timestampMillis).atZone(zoneId))
            if (txMonth == yearMonth) {
                when (tx.type) {
                    TransactionType.DEPOSIT -> depositedCents += tx.amountCents
                    TransactionType.WITHDRAW -> withdrawnCents += tx.amountCents
                }
            }
        }

        return MonthlySummary(
            yearMonth = yearMonth,
            depositedCents = depositedCents,
            withdrawnCents = withdrawnCents,
            netCents = depositedCents - withdrawnCents,
        )
    }

    fun buildDaysMap(
        yearMonth: YearMonth,
        transactions: List<PiggyTransaction>,
    ): Map<LocalDate, CalendarDayData> =
        buildDaysMap(yearMonth, transactions, ZoneId.systemDefault())

    fun buildDaysMap(
        yearMonth: YearMonth,
        transactions: List<PiggyTransaction>,
        zoneId: ZoneId,
    ): Map<LocalDate, CalendarDayData> {
        val grouped = mutableMapOf<LocalDate, MutableList<PiggyTransaction>>()

        for (tx in transactions) {
            val localDate = Instant.ofEpochMilli(tx.timestampMillis).atZone(zoneId).toLocalDate()
            if (YearMonth.from(localDate) == yearMonth) {
                grouped.getOrPut(localDate) { mutableListOf() }.add(tx)
            }
        }

        val result = TreeMap<LocalDate, CalendarDayData>()
        for ((date, dayTxs) in grouped) {
            val sortedTxs = dayTxs.sortedWith(
                compareByDescending<PiggyTransaction> { it.timestampMillis }
                    .thenByDescending { it.id },
            )
            var deposited = 0L
            var withdrawn = 0L
            for (tx in sortedTxs) {
                when (tx.type) {
                    TransactionType.DEPOSIT -> deposited += tx.amountCents
                    TransactionType.WITHDRAW -> withdrawn += tx.amountCents
                }
            }
            result[date] = CalendarDayData(
                date = date,
                depositedCents = deposited,
                withdrawnCents = withdrawn,
                transactions = sortedTxs,
            )
        }
        return result
    }

    fun buildEvolutionPoints(
        transactions: List<PiggyTransaction>,
        rangeDays: Int?,
    ): List<EvolutionPoint> = buildEvolutionPoints(
        transactions = transactions,
        rangeDays = rangeDays,
        nowMillis = System.currentTimeMillis(),
        zoneId = ZoneId.systemDefault(),
    )

    fun buildEvolutionPoints(
        transactions: List<PiggyTransaction>,
        rangeDays: Int?,
        nowMillis: Long,
        zoneId: ZoneId,
    ): List<EvolutionPoint> {
        if (transactions.isEmpty()) return emptyList()

        val chronological = transactions.sortedWith(
            compareBy<PiggyTransaction> { it.timestampMillis }
                .thenBy { it.id },
        )

        if (rangeDays == null || rangeDays <= 0) {
            val firstTx = chronological.first()
            val points = ArrayList<EvolutionPoint>(chronological.size + 1)
            points.add(
                EvolutionPoint(
                    timestampMillis = (firstTx.timestampMillis - 1L).coerceAtLeast(0L),
                    balanceCents = 0L,
                    deltaCents = 0L,
                    reason = "Início",
                    label = "Início",
                ),
            )
            for (tx in chronological) {
                points.add(tx.toEvolutionPoint(zoneId))
            }
            return points
        }

        val cutoffMillis = ZonedDateTime.ofInstant(Instant.ofEpochMilli(nowMillis), zoneId)
            .minusDays(rangeDays.toLong())
            .toInstant()
            .toEpochMilli()

        val beforeWindow = mutableListOf<PiggyTransaction>()
        val inWindow = mutableListOf<PiggyTransaction>()
        for (tx in chronological) {
            if (tx.timestampMillis < cutoffMillis) {
                beforeWindow.add(tx)
            } else {
                inWindow.add(tx)
            }
        }

        if (inWindow.isEmpty()) {
            val priorBalance = beforeWindow.lastOrNull()?.balanceAfterCents ?: return emptyList()
            return listOf(
                EvolutionPoint(
                    timestampMillis = cutoffMillis,
                    balanceCents = priorBalance,
                    deltaCents = 0L,
                    reason = "Saldo anterior",
                    label = CurrencyFormatter.formatDateTime(cutoffMillis, zoneId),
                ),
                EvolutionPoint(
                    timestampMillis = nowMillis,
                    balanceCents = priorBalance,
                    deltaCents = 0L,
                    reason = "Saldo atual",
                    label = CurrencyFormatter.formatDateTime(nowMillis, zoneId),
                ),
            )
        }

        val points = ArrayList<EvolutionPoint>(inWindow.size + 1)
        val lastBefore = beforeWindow.lastOrNull()
        if (lastBefore != null) {
            points.add(
                EvolutionPoint(
                    timestampMillis = cutoffMillis,
                    balanceCents = lastBefore.balanceAfterCents,
                    deltaCents = 0L,
                    reason = "Saldo anterior",
                    label = CurrencyFormatter.formatDateTime(cutoffMillis, zoneId),
                ),
            )
        } else {
            val firstInWindow = inWindow.first()
            points.add(
                EvolutionPoint(
                    timestampMillis = (firstInWindow.timestampMillis - 1L).coerceAtLeast(0L),
                    balanceCents = 0L,
                    deltaCents = 0L,
                    reason = "Início",
                    label = "Início",
                ),
            )
        }

        for (tx in inWindow) {
            points.add(tx.toEvolutionPoint(zoneId))
        }
        return points
    }

    private fun PiggyTransaction.toEvolutionPoint(zoneId: ZoneId): EvolutionPoint {
        val delta = when (type) {
            TransactionType.DEPOSIT -> amountCents
            TransactionType.WITHDRAW -> -amountCents
        }
        return EvolutionPoint(
            timestampMillis = timestampMillis,
            balanceCents = balanceAfterCents,
            deltaCents = delta,
            reason = reason,
            label = CurrencyFormatter.formatDateTime(timestampMillis, zoneId),
        )
    }
}
