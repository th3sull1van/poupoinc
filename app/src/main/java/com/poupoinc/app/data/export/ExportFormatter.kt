package com.poupoinc.app.data.export

import com.poupoinc.app.domain.model.PiggyBank
import com.poupoinc.app.domain.model.PiggyTransaction
import com.poupoinc.app.domain.model.TransactionType
import com.poupoinc.app.domain.util.CurrencyFormatter
import java.time.Instant
import java.time.ZoneId
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

object ExportFormatter {

    const val UTF8_BOM: String = "\uFEFF"
    const val CSV_HEADER: String = "Data,Hora,Tipo,Motivo,Valor (R$),Saldo Após (R$)"
    const val BACKUP_VERSION: Int = 1

    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    @Serializable
    data class BackupPayload(
        val version: Int = BACKUP_VERSION,
        val exportedAtMillis: Long,
        val piggyBank: BackupPiggyBank,
        val transactions: List<BackupTransaction>,
    )

    @Serializable
    data class BackupPiggyBank(
        val name: String,
        val balanceCents: Long,
        val goalCents: Long,
        val createdAtMillis: Long,
    )

    @Serializable
    data class BackupTransaction(
        val type: String,
        val amountCents: Long,
        val reason: String,
        val balanceAfterCents: Long,
        val timestampMillis: Long,
    )

    data class ParsedBackup(
        val piggyBank: PiggyBank,
        val transactions: List<PiggyTransaction>,
    )

    fun toCsv(transactions: List<PiggyTransaction>): String =
        toCsv(transactions, ZoneId.systemDefault())

    fun toCsv(
        transactions: List<PiggyTransaction>,
        zoneId: ZoneId,
    ): String {
        val sb = StringBuilder()
        sb.append(UTF8_BOM)
        sb.append(CSV_HEADER)

        for (tx in transactions) {
            val date = Instant.ofEpochMilli(tx.timestampMillis).atZone(zoneId).toLocalDate()
            val dateStr = CurrencyFormatter.formatDate(date)
            val timeStr = CurrencyFormatter.formatTime(tx.timestampMillis, zoneId)
            val typeStr = when (tx.type) {
                TransactionType.DEPOSIT -> "Depósito"
                TransactionType.WITHDRAW -> "Retirada"
            }
            val signedAmount = when (tx.type) {
                TransactionType.DEPOSIT -> tx.amountCents
                TransactionType.WITHDRAW -> -tx.amountCents
            }
            val amountStr = CurrencyFormatter.formatDecimal(signedAmount)
            val balanceAfterStr = CurrencyFormatter.formatDecimal(tx.balanceAfterCents)

            sb.append('\n')
            sb.append(escapeCsv(dateStr)).append(',')
            sb.append(escapeCsv(timeStr)).append(',')
            sb.append(escapeCsv(typeStr)).append(',')
            sb.append(escapeCsv(tx.reason)).append(',')
            sb.append(escapeCsv(amountStr)).append(',')
            sb.append(escapeCsv(balanceAfterStr))
        }

        return sb.toString()
    }

    fun escapeCsv(value: String): String {
        val needsQuoting = value.indexOfAny(charArrayOf(',', '"', '\n', '\r')) >= 0
        if (!needsQuoting) return value
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun toJsonBackup(
        piggyBank: PiggyBank,
        transactions: List<PiggyTransaction>,
        exportedAtMillis: Long = System.currentTimeMillis(),
    ): String {
        val payload = BackupPayload(
            version = BACKUP_VERSION,
            exportedAtMillis = exportedAtMillis,
            piggyBank = BackupPiggyBank(
                name = piggyBank.name,
                balanceCents = piggyBank.balanceCents,
                goalCents = piggyBank.goalCents,
                createdAtMillis = piggyBank.createdAtMillis,
            ),
            transactions = transactions.map { tx ->
                BackupTransaction(
                    type = tx.type.name,
                    amountCents = tx.amountCents,
                    reason = tx.reason,
                    balanceAfterCents = tx.balanceAfterCents,
                    timestampMillis = tx.timestampMillis,
                )
            },
        )
        return json.encodeToString(BackupPayload.serializer(), payload)
    }

    fun parseJsonBackup(jsonString: String): Result<ParsedBackup> {
        if (jsonString.isBlank()) {
            return Result.failure(IllegalArgumentException("Arquivo de backup vazio."))
        }

        val payload = runCatching {
            json.decodeFromString(BackupPayload.serializer(), jsonString)
        }.getOrElse { error ->
            return Result.failure(
                IllegalArgumentException("Formato de backup JSON inválido.", error),
            )
        }

        if (payload.version != BACKUP_VERSION) {
            return Result.failure(
                IllegalArgumentException("Versão de backup não suportada: ${payload.version}."),
            )
        }

        if (payload.piggyBank.goalCents < 0L) {
            return Result.failure(
                IllegalArgumentException("Meta inválida no arquivo de backup."),
            )
        }

        val parsedTransactions = ArrayList<PiggyTransaction>(payload.transactions.size)
        for ((index, rawTx) in payload.transactions.withIndex()) {
            val type = runCatching { TransactionType.valueOf(rawTx.type) }.getOrNull()
                ?: return Result.failure(
                    IllegalArgumentException(
                        "Tipo de transação inválido na posição ${index + 1}: ${rawTx.type}.",
                    ),
                )

            if (rawTx.amountCents <= 0L) {
                return Result.failure(
                    IllegalArgumentException(
                        "Valor inválido na transação ${index + 1}.",
                    ),
                )
            }

            if (rawTx.timestampMillis < 0L) {
                return Result.failure(
                    IllegalArgumentException(
                        "Data inválida na transação ${index + 1}.",
                    ),
                )
            }

            val cleanReason = rawTx.reason.trim().ifBlank {
                if (type == TransactionType.DEPOSIT) "Depósito" else "Retirada"
            }

            parsedTransactions.add(
                PiggyTransaction(
                    id = 0L,
                    piggyBankId = 1L,
                    type = type,
                    amountCents = rawTx.amountCents,
                    reason = cleanReason,
                    balanceAfterCents = rawTx.balanceAfterCents.coerceAtLeast(0L),
                    timestampMillis = rawTx.timestampMillis,
                ),
            )
        }

        val cleanName = payload.piggyBank.name.trim().ifBlank { "Meu Cofrinho" }
        val piggyBank = PiggyBank(
            id = 1L,
            name = cleanName,
            balanceCents = payload.piggyBank.balanceCents.coerceAtLeast(0L),
            goalCents = payload.piggyBank.goalCents,
            createdAtMillis = payload.piggyBank.createdAtMillis.coerceAtLeast(0L),
        )

        return Result.success(
            ParsedBackup(
                piggyBank = piggyBank,
                transactions = parsedTransactions,
            ),
        )
    }
}
