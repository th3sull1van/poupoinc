package com.poupoinc.app

import com.poupoinc.app.data.export.ExportFormatter
import com.poupoinc.app.domain.model.PiggyBank
import com.poupoinc.app.domain.model.PiggyTransaction
import com.poupoinc.app.domain.model.TransactionType
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportFormatterTest {

    private val zone: ZoneId = ZoneId.of("America/Sao_Paulo")

    private fun millis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
        ZonedDateTime.of(year, month, day, hour, minute, 0, 0, zone).toInstant().toEpochMilli()

    @Test
    fun toCsv_startsWithUtf8BomAndHeader() {
        val csv = ExportFormatter.toCsv(emptyList(), zone)
        assertTrue(csv.startsWith(ExportFormatter.UTF8_BOM))
        assertEquals(
            "${ExportFormatter.UTF8_BOM}Data,Hora,Tipo,Motivo,Valor (R$),Saldo Após (R$)",
            csv,
        )
    }

    @Test
    fun toCsv_formatsRowsAndEscapesSpecialCharacters() {
        val txs = listOf(
            PiggyTransaction(
                id = 1,
                type = TransactionType.DEPOSIT,
                amountCents = 5_000L,
                reason = "Mesada, \"extra\"\nbonus",
                balanceAfterCents = 5_000L,
                timestampMillis = millis(2026, 11, 26, 12, 47),
            ),
            PiggyTransaction(
                id = 2,
                type = TransactionType.WITHDRAW,
                amountCents = 2_000L,
                reason = "Lanche",
                balanceAfterCents = 3_000L,
                timestampMillis = millis(2026, 11, 26, 18, 5),
            ),
        )

        val csv = ExportFormatter.toCsv(txs, zone)
        val withoutBom = csv.removePrefix(ExportFormatter.UTF8_BOM)

        assertTrue(withoutBom.startsWith("Data,Hora,Tipo,Motivo,Valor (R$),Saldo Após (R$)\n"))
        assertTrue(
            withoutBom.contains(
                "26/11/2026,12:47,Depósito,\"Mesada, \"\"extra\"\"\nbonus\",\"50,00\",\"50,00\"",
            ),
        )
        assertTrue(
            withoutBom.contains(
                "26/11/2026,18:05,Retirada,Lanche,\"-20,00\",\"30,00\"",
            ),
        )
    }

    @Test
    fun jsonBackup_roundTripPreservesPiggyBankAndTransactions() {
        val bank = PiggyBank(
            id = 1L,
            name = "Viagem 2027",
            balanceCents = 75_000L,
            goalCents = 500_000L,
            createdAtMillis = 1_700_000_000_000L,
        )
        val txs = listOf(
            PiggyTransaction(
                id = 10,
                type = TransactionType.DEPOSIT,
                amountCents = 100_000L,
                reason = "Salário",
                balanceAfterCents = 100_000L,
                timestampMillis = millis(2026, 11, 20, 9, 0),
            ),
            PiggyTransaction(
                id = 11,
                type = TransactionType.WITHDRAW,
                amountCents = 25_000L,
                reason = "Passagem",
                balanceAfterCents = 75_000L,
                timestampMillis = millis(2026, 11, 25, 14, 30),
            ),
        )

        val json = ExportFormatter.toJsonBackup(bank, txs, exportedAtMillis = 1_795_000_000_000L)
        val parsed = ExportFormatter.parseJsonBackup(json).getOrThrow()

        assertEquals("Viagem 2027", parsed.piggyBank.name)
        assertEquals(75_000L, parsed.piggyBank.balanceCents)
        assertEquals(500_000L, parsed.piggyBank.goalCents)
        assertEquals(1_700_000_000_000L, parsed.piggyBank.createdAtMillis)
        assertEquals(2, parsed.transactions.size)
        assertEquals(TransactionType.DEPOSIT, parsed.transactions[0].type)
        assertEquals(100_000L, parsed.transactions[0].amountCents)
        assertEquals("Salário", parsed.transactions[0].reason)
        assertEquals(TransactionType.WITHDRAW, parsed.transactions[1].type)
        assertEquals(25_000L, parsed.transactions[1].amountCents)
        assertEquals("Passagem", parsed.transactions[1].reason)
    }

    @Test
    fun parseJsonBackup_rejectsInvalidInputs() {
        assertTrue(ExportFormatter.parseJsonBackup("").isFailure)
        assertTrue(ExportFormatter.parseJsonBackup("not valid json").isFailure)

        val unsupportedVersion = """
            {
              "version": 99,
              "exportedAtMillis": 1000,
              "piggyBank": {"name": "Cofrinho", "balanceCents": 0, "goalCents": 1000, "createdAtMillis": 100},
              "transactions": []
            }
        """.trimIndent()
        assertTrue(ExportFormatter.parseJsonBackup(unsupportedVersion).isFailure)

        val negativeGoal = """
            {
              "version": 1,
              "exportedAtMillis": 1000,
              "piggyBank": {"name": "Cofrinho", "balanceCents": 0, "goalCents": -10, "createdAtMillis": 100},
              "transactions": []
            }
        """.trimIndent()
        assertTrue(ExportFormatter.parseJsonBackup(negativeGoal).isFailure)

        val badType = """
            {
              "version": 1,
              "exportedAtMillis": 1000,
              "piggyBank": {"name": "Cofrinho", "balanceCents": 0, "goalCents": 1000, "createdAtMillis": 100},
              "transactions": [
                {"type": "INVALID", "amountCents": 100, "reason": "X", "balanceAfterCents": 100, "timestampMillis": 1000}
              ]
            }
        """.trimIndent()
        assertTrue(ExportFormatter.parseJsonBackup(badType).isFailure)

        val zeroAmount = """
            {
              "version": 1,
              "exportedAtMillis": 1000,
              "piggyBank": {"name": "Cofrinho", "balanceCents": 0, "goalCents": 1000, "createdAtMillis": 100},
              "transactions": [
                {"type": "DEPOSIT", "amountCents": 0, "reason": "X", "balanceAfterCents": 0, "timestampMillis": 1000}
              ]
            }
        """.trimIndent()
        assertTrue(ExportFormatter.parseJsonBackup(zeroAmount).isFailure)
    }
}
