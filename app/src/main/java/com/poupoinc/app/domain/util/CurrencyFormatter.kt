package com.poupoinc.app.domain.util

import java.time.Instant
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

object CurrencyFormatter {

    private val PT_BR: Locale = Locale.forLanguageTag("pt-BR")

    private val DATE_TIME_FORMATTER: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd/MM 'às' HH:mm", PT_BR)

    private val TIME_FORMATTER: DateTimeFormatter =
        DateTimeFormatter.ofPattern("HH:mm", PT_BR)

    private val DATE_FORMATTER: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd/MM/yyyy", PT_BR)

    /**
     * Formats [cents] in pt-BR BRL using integer math only (never Float/Double).
     * Uses normal ASCII space: `"R$ 50,00"` or `"-R$ 20,00"`.
     */
    fun format(cents: Long): String {
        val sign = if (cents < 0L) "-" else ""
        return "${sign}R$ ${formatAbsAmount(cents)}"
    }

    /**
     * Formats [cents] with explicit transaction sign and space:
     * `"+ R$ 50,00"` for deposits, `"- R$ 20,00"` for withdrawals.
     */
    fun formatSigned(cents: Long, isDeposit: Boolean): String {
        val prefix = if (isDeposit) "+ " else "- "
        return "${prefix}R$ ${formatAbsAmount(cents)}"
    }

    /**
     * Formats a net balance change:
     * `"+R$ 50,00"` when `netCents >= 0`, `"-R$ 20,00"` when `netCents < 0`.
     */
    fun formatNet(netCents: Long): String {
        val sign = if (netCents < 0L) "-" else "+"
        return "${sign}R$ ${formatAbsAmount(netCents)}"
    }

    /**
     * Compact pill formatting for calendar cells: e.g. `"+50"`, `"+1,5k"`, `"-20"`.
     */
    fun formatCompact(cents: Long): String {
        if (cents == 0L) return "0"
        val sign = if (cents < 0L) "-" else "+"
        val absReais = abs(cents / 100L)
        val absCentavos = abs(cents % 100L)

        return when {
            absReais >= 1_000_000L -> {
                val millions = absReais / 1_000_000L
                val tenths = (absReais % 1_000_000L) / 100_000L
                if (tenths == 0L) "${sign}${millions}M" else "${sign}${millions},${tenths}M"
            }
            absReais >= 1_000L -> {
                val thousands = absReais / 1_000L
                val hundreds = (absReais % 1_000L) / 100L
                if (hundreds == 0L) "${sign}${thousands}k" else "${sign}${thousands},${hundreds}k"
            }
            absCentavos == 0L -> "${sign}${absReais}"
            absCentavos % 10L == 0L -> "${sign}${absReais},${absCentavos / 10L}"
            else -> "${sign}${absReais},${absCentavos.toString().padStart(2, '0')}"
        }
    }

    /**
     * Formats a numeric decimal value in pt-BR without the currency symbol: e.g. `"50,00"` or `"-20,00"`.
     */
    fun formatDecimal(cents: Long): String {
        val sign = if (cents < 0L) "-" else ""
        return "${sign}${formatAbsAmount(cents)}"
    }

    /**
     * Formats [timestampMillis] as `"26/11 às 12:47"`.
     */
    fun formatDateTime(timestampMillis: Long): String =
        formatDateTime(timestampMillis, ZoneId.systemDefault())

    fun formatDateTime(timestampMillis: Long, zoneId: ZoneId): String {
        val zonedDateTime = Instant.ofEpochMilli(timestampMillis).atZone(zoneId)
        return DATE_TIME_FORMATTER.format(zonedDateTime)
    }

    /**
     * Formats [timestampMillis] as `"12:47"`.
     */
    fun formatTime(timestampMillis: Long): String =
        formatTime(timestampMillis, ZoneId.systemDefault())

    fun formatTime(timestampMillis: Long, zoneId: ZoneId): String {
        val zonedDateTime = Instant.ofEpochMilli(timestampMillis).atZone(zoneId)
        return TIME_FORMATTER.format(zonedDateTime)
    }

    /**
     * Formats [date] as `"26/11/2026"`.
     */
    fun formatDate(date: LocalDate): String = DATE_FORMATTER.format(date)

    /**
     * Formats [yearMonth] as `"Novembro de 2026"` with capitalized pt-BR month name.
     */
    fun formatMonthYear(yearMonth: YearMonth): String {
        val monthName = when (yearMonth.month) {
            Month.JANUARY -> "Janeiro"
            Month.FEBRUARY -> "Fevereiro"
            Month.MARCH -> "Março"
            Month.APRIL -> "Abril"
            Month.MAY -> "Maio"
            Month.JUNE -> "Junho"
            Month.JULY -> "Julho"
            Month.AUGUST -> "Agosto"
            Month.SEPTEMBER -> "Setembro"
            Month.OCTOBER -> "Outubro"
            Month.NOVEMBER -> "Novembro"
            Month.DECEMBER -> "Dezembro"
        }
        return "$monthName de ${yearMonth.year}"
    }

    private fun formatAbsAmount(cents: Long): String {
        val absReais = abs(cents / 100L)
        val absCentavos = abs(cents % 100L)
        val groupedReais = formatThousandsPtBr(absReais)
        val centavosStr = absCentavos.toString().padStart(2, '0')
        return "$groupedReais,$centavosStr"
    }

    private fun formatThousandsPtBr(value: Long): String {
        val digits = value.toString()
        if (digits.length <= 3) return digits
        val sb = StringBuilder(digits.length + digits.length / 3)
        val firstGroupLen = digits.length % 3
        if (firstGroupLen > 0) {
            sb.append(digits, 0, firstGroupLen)
        }
        var index = firstGroupLen
        while (index < digits.length) {
            if (sb.isNotEmpty()) sb.append('.')
            sb.append(digits, index, index + 3)
            index += 3
        }
        return sb.toString()
    }
}
