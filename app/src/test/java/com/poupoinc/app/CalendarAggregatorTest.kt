package com.poupoinc.app

import com.poupoinc.app.domain.model.PiggyTransaction
import com.poupoinc.app.domain.model.TransactionType
import com.poupoinc.app.domain.util.CalendarAggregator
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalendarAggregatorTest {

    private val zone: ZoneId = ZoneId.of("America/Sao_Paulo")

    private fun millis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
        ZonedDateTime.of(year, month, day, hour, minute, 0, 0, zone).toInstant().toEpochMilli()

    @Test
    fun buildMonthSummary_handlesEmptyList() {
        val summary = CalendarAggregator.buildMonthSummary(
            yearMonth = YearMonth.of(2026, 11),
            transactions = emptyList(),
            zoneId = zone,
        )
        assertEquals(YearMonth.of(2026, 11), summary.yearMonth)
        assertEquals(0L, summary.depositedCents)
        assertEquals(0L, summary.withdrawnCents)
        assertEquals(0L, summary.netCents)
    }

    @Test
    fun buildMonthSummary_aggregatesOnlyTargetMonth() {
        val txs = listOf(
            PiggyTransaction(
                id = 1,
                type = TransactionType.DEPOSIT,
                amountCents = 5_000L,
                reason = "Mesada",
                balanceAfterCents = 5_000L,
                timestampMillis = millis(2026, 11, 5, 10, 0),
            ),
            PiggyTransaction(
                id = 2,
                type = TransactionType.WITHDRAW,
                amountCents = 2_000L,
                reason = "Lanche",
                balanceAfterCents = 3_000L,
                timestampMillis = millis(2026, 11, 10, 14, 30),
            ),
            PiggyTransaction(
                id = 3,
                type = TransactionType.DEPOSIT,
                amountCents = 10_000L,
                reason = "Outro mês",
                balanceAfterCents = 13_000L,
                timestampMillis = millis(2026, 10, 31, 23, 59),
            ),
        )

        val novSummary = CalendarAggregator.buildMonthSummary(YearMonth.of(2026, 11), txs, zone)
        assertEquals(5_000L, novSummary.depositedCents)
        assertEquals(2_000L, novSummary.withdrawnCents)
        assertEquals(3_000L, novSummary.netCents)

        val octSummary = CalendarAggregator.buildMonthSummary(YearMonth.of(2026, 10), txs, zone)
        assertEquals(10_000L, octSummary.depositedCents)
        assertEquals(0L, octSummary.withdrawnCents)
        assertEquals(10_000L, octSummary.netCents)
    }

    @Test
    fun buildDaysMap_groupsByDateAndSortsTransactionsNewestFirst() {
        val txs = listOf(
            PiggyTransaction(
                id = 1,
                type = TransactionType.DEPOSIT,
                amountCents = 5_000L,
                reason = "Manhã",
                balanceAfterCents = 5_000L,
                timestampMillis = millis(2026, 11, 26, 9, 0),
            ),
            PiggyTransaction(
                id = 2,
                type = TransactionType.WITHDRAW,
                amountCents = 1_500L,
                reason = "Tarde",
                balanceAfterCents = 3_500L,
                timestampMillis = millis(2026, 11, 26, 16, 15),
            ),
            PiggyTransaction(
                id = 3,
                type = TransactionType.DEPOSIT,
                amountCents = 2_000L,
                reason = "Outro dia",
                balanceAfterCents = 5_500L,
                timestampMillis = millis(2026, 11, 27, 11, 0),
            ),
            PiggyTransaction(
                id = 4,
                type = TransactionType.DEPOSIT,
                amountCents = 9_900L,
                reason = "Mês seguinte",
                balanceAfterCents = 15_400L,
                timestampMillis = millis(2026, 12, 1, 8, 0),
            ),
        )

        val daysMap = CalendarAggregator.buildDaysMap(YearMonth.of(2026, 11), txs, zone)
        assertEquals(2, daysMap.size)

        val day26 = daysMap[LocalDate.of(2026, 11, 26)]!!
        assertEquals(5_000L, day26.depositedCents)
        assertEquals(1_500L, day26.withdrawnCents)
        assertEquals(listOf(2L, 1L), day26.transactions.map { it.id })

        val day27 = daysMap[LocalDate.of(2026, 11, 27)]!!
        assertEquals(2_000L, day27.depositedCents)
        assertEquals(0L, day27.withdrawnCents)
        assertEquals(1, day27.transactions.size)
    }

    @Test
    fun buildEvolutionPoints_emptyReturnsEmpty() {
        val points = CalendarAggregator.buildEvolutionPoints(emptyList(), rangeDays = null)
        assertTrue(points.isEmpty())
    }

    @Test
    fun buildEvolutionPoints_allTimeWithSingleTxStartsAtZero() {
        val txMillis = millis(2026, 11, 26, 12, 47)
        val txs = listOf(
            PiggyTransaction(
                id = 1,
                type = TransactionType.DEPOSIT,
                amountCents = 5_000L,
                reason = "Primeiro depósito",
                balanceAfterCents = 5_000L,
                timestampMillis = txMillis,
            ),
        )

        val points = CalendarAggregator.buildEvolutionPoints(
            transactions = txs,
            rangeDays = null,
            nowMillis = millis(2026, 11, 27, 12, 0),
            zoneId = zone,
        )

        assertEquals(2, points.size)
        assertEquals(0L, points[0].balanceCents)
        assertEquals("Início", points[0].label)
        assertEquals(5_000L, points[1].balanceCents)
        assertEquals(5_000L, points[1].deltaCents)
        assertEquals("26/11 às 12:47", points[1].label)
    }

    @Test
    fun buildEvolutionPoints_windowedUsesPriorBalanceAsBaseline() {
        val now = millis(2026, 11, 27, 12, 0)
        val txs = listOf(
            // Newest first input to ensure aggregator sorts chronologically
            PiggyTransaction(
                id = 3,
                type = TransactionType.WITHDRAW,
                amountCents = 1_500L,
                reason = "Lanche",
                balanceAfterCents = 6_500L,
                timestampMillis = millis(2026, 11, 26, 15, 0),
            ),
            PiggyTransaction(
                id = 2,
                type = TransactionType.DEPOSIT,
                amountCents = 3_000L,
                reason = "Bônus",
                balanceAfterCents = 8_000L,
                timestampMillis = millis(2026, 11, 24, 10, 0),
            ),
            PiggyTransaction(
                id = 1,
                type = TransactionType.DEPOSIT,
                amountCents = 5_000L,
                reason = "Antigo",
                balanceAfterCents = 5_000L,
                timestampMillis = millis(2026, 11, 1, 9, 0),
            ),
        )

        val points = CalendarAggregator.buildEvolutionPoints(
            transactions = txs,
            rangeDays = 7,
            nowMillis = now,
            zoneId = zone,
        )

        assertEquals(3, points.size)
        assertEquals(5_000L, points[0].balanceCents)
        assertEquals("Saldo anterior", points[0].reason)
        assertEquals(8_000L, points[1].balanceCents)
        assertEquals(3_000L, points[1].deltaCents)
        assertEquals(6_500L, points[2].balanceCents)
        assertEquals(-1_500L, points[2].deltaCents)
    }

    @Test
    fun buildEvolutionPoints_windowedWithOnlyOlderTransactionsProducesFlatBaseline() {
        val now = millis(2026, 11, 27, 12, 0)
        val txs = listOf(
            PiggyTransaction(
                id = 1,
                type = TransactionType.DEPOSIT,
                amountCents = 12_000L,
                reason = "Antigo",
                balanceAfterCents = 12_000L,
                timestampMillis = millis(2026, 10, 1, 9, 0),
            ),
        )

        val points = CalendarAggregator.buildEvolutionPoints(
            transactions = txs,
            rangeDays = 7,
            nowMillis = now,
            zoneId = zone,
        )

        assertEquals(2, points.size)
        assertEquals(12_000L, points[0].balanceCents)
        assertEquals(12_000L, points[1].balanceCents)
    }
}
