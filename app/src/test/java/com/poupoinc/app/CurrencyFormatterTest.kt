package com.poupoinc.app

import com.poupoinc.app.domain.util.CurrencyFormatter
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CurrencyFormatterTest {

    private val saoPauloZone: ZoneId = ZoneId.of("America/Sao_Paulo")

    @Test
    fun format_formatsZeroPositiveThousandsMillionsAndNegatives() {
        assertEquals("R$ 0,00", CurrencyFormatter.format(0L))
        assertEquals("R$ 0,05", CurrencyFormatter.format(5L))
        assertEquals("R$ 50,00", CurrencyFormatter.format(5_000L))
        assertEquals("R$ 2.000,00", CurrencyFormatter.format(200_000L))
        assertEquals("R$ 1.234.567,89", CurrencyFormatter.format(123_456_789L))
        assertEquals("-R$ 20,00", CurrencyFormatter.format(-2_000L))
        assertEquals("-R$ 1.500,75", CurrencyFormatter.format(-150_075L))
        // Must use regular ASCII space, never NBSP
        assertFalse(CurrencyFormatter.format(5_000L).contains('\u00A0'))
    }

    @Test
    fun formatSigned_formatsDepositAndWithdrawWithSpaceAfterSign() {
        assertEquals("+ R$ 50,00", CurrencyFormatter.formatSigned(5_000L, isDeposit = true))
        assertEquals("- R$ 20,00", CurrencyFormatter.formatSigned(2_000L, isDeposit = false))
        assertEquals("- R$ 20,00", CurrencyFormatter.formatSigned(-2_000L, isDeposit = false))
        assertEquals("+ R$ 1.250,50", CurrencyFormatter.formatSigned(125_050L, isDeposit = true))
    }

    @Test
    fun formatNet_formatsPositiveZeroAndNegativeNet() {
        assertEquals("+R$ 50,00", CurrencyFormatter.formatNet(5_000L))
        assertEquals("+R$ 0,00", CurrencyFormatter.formatNet(0L))
        assertEquals("-R$ 20,00", CurrencyFormatter.formatNet(-2_000L))
        assertEquals("-R$ 3.400,10", CurrencyFormatter.formatNet(-340_010L))
    }

    @Test
    fun formatCompact_formatsCalendarPillValues() {
        assertEquals("0", CurrencyFormatter.formatCompact(0L))
        assertEquals("+50", CurrencyFormatter.formatCompact(5_000L))
        assertEquals("-20", CurrencyFormatter.formatCompact(-2_000L))
        assertEquals("+50,5", CurrencyFormatter.formatCompact(5_050L))
        assertEquals("+50,25", CurrencyFormatter.formatCompact(5_025L))
        assertEquals("+1k", CurrencyFormatter.formatCompact(100_000L))
        assertEquals("+1,5k", CurrencyFormatter.formatCompact(150_000L))
        assertEquals("-2,3k", CurrencyFormatter.formatCompact(-230_000L))
        assertEquals("+1M", CurrencyFormatter.formatCompact(100_000_000L))
        assertEquals("+1,5M", CurrencyFormatter.formatCompact(150_000_000L))
    }

    @Test
    fun formatDateTimeAndTime_formatsPtBrPatterns() {
        val millis = ZonedDateTime.of(2026, 11, 26, 12, 47, 0, 0, saoPauloZone)
            .toInstant()
            .toEpochMilli()

        assertEquals("26/11 às 12:47", CurrencyFormatter.formatDateTime(millis, saoPauloZone))
        assertEquals("12:47", CurrencyFormatter.formatTime(millis, saoPauloZone))
    }

    @Test
    fun formatDate_formatsDdMmYyyy() {
        assertEquals("26/11/2026", CurrencyFormatter.formatDate(LocalDate.of(2026, 11, 26)))
        assertEquals("05/01/2026", CurrencyFormatter.formatDate(LocalDate.of(2026, 1, 5)))
    }

    @Test
    fun formatMonthYear_capitalizesPortugueseMonths() {
        assertEquals("Janeiro de 2026", CurrencyFormatter.formatMonthYear(YearMonth.of(2026, 1)))
        assertEquals("Março de 2026", CurrencyFormatter.formatMonthYear(YearMonth.of(2026, 3)))
        assertEquals("Novembro de 2026", CurrencyFormatter.formatMonthYear(YearMonth.of(2026, 11)))
        assertEquals("Dezembro de 2026", CurrencyFormatter.formatMonthYear(YearMonth.of(2026, 12)))
    }
}
