package com.poupoinc.app.data.repository

import androidx.room.withTransaction
import com.poupoinc.app.data.export.ExportFormatter
import com.poupoinc.app.data.local.PoupOincDatabase
import com.poupoinc.app.data.local.entity.TransactionEntity
import com.poupoinc.app.data.local.entity.toDomain
import com.poupoinc.app.data.local.entity.toEntity
import com.poupoinc.app.domain.model.InsufficientBalanceException
import com.poupoinc.app.domain.model.PiggyBank
import com.poupoinc.app.domain.model.PiggyTransaction
import com.poupoinc.app.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

class PiggyBankRepository(
    private val database: PoupOincDatabase,
) {
    private val piggyBankDao = database.piggyBankDao()
    private val transactionDao = database.transactionDao()

    val piggyBank: Flow<PiggyBank> = piggyBankDao
        .observePiggyBank(PoupOincDatabase.DEFAULT_PIGGY_BANK_ID)
        .onStart { database.ensureDefaultPiggyBank() }
        .map { entity ->
            entity?.toDomain() ?: PiggyBank(
                id = PoupOincDatabase.DEFAULT_PIGGY_BANK_ID,
                name = PoupOincDatabase.DEFAULT_PIGGY_BANK_NAME,
                balanceCents = 0L,
                goalCents = PoupOincDatabase.DEFAULT_GOAL_CENTS,
            )
        }

    val transactions: Flow<List<PiggyTransaction>> = transactionDao
        .observeAllForPiggyBank(PoupOincDatabase.DEFAULT_PIGGY_BANK_ID)
        .map { entities -> entities.map { it.toDomain() } }

    suspend fun addTransaction(
        type: TransactionType,
        amountCents: Long,
        reason: String,
        timestampMillis: Long = System.currentTimeMillis(),
    ): Result<PiggyTransaction> {
        if (amountCents <= 0L) {
            return Result.failure(IllegalArgumentException("O valor deve ser maior que zero."))
        }

        val normalizedReason = reason.trim().ifBlank { defaultReasonFor(type) }

        return database.withTransaction {
            val currentBank = database.ensureDefaultPiggyBank()

            if (type == TransactionType.WITHDRAW && amountCents > currentBank.balanceCents) {
                return@withTransaction Result.failure(
                    InsufficientBalanceException(
                        availableCents = currentBank.balanceCents,
                        requestedCents = amountCents,
                    ),
                )
            }

            val tentativeBalance = when (type) {
                TransactionType.DEPOSIT -> currentBank.balanceCents + amountCents
                TransactionType.WITHDRAW -> (currentBank.balanceCents - amountCents).coerceAtLeast(0L)
            }

            val insertedId = transactionDao.insert(
                TransactionEntity(
                    id = 0L,
                    piggyBankId = PoupOincDatabase.DEFAULT_PIGGY_BANK_ID,
                    type = type.name,
                    amountCents = amountCents,
                    reason = normalizedReason,
                    balanceAfterCents = tentativeBalance,
                    timestampMillis = timestampMillis,
                ),
            )

            recalculateBalancesLocked()

            val savedEntity = transactionDao.getById(insertedId)
                ?: TransactionEntity(
                    id = insertedId,
                    piggyBankId = PoupOincDatabase.DEFAULT_PIGGY_BANK_ID,
                    type = type.name,
                    amountCents = amountCents,
                    reason = normalizedReason,
                    balanceAfterCents = tentativeBalance,
                    timestampMillis = timestampMillis,
                )

            Result.success(savedEntity.toDomain())
        }
    }

    suspend fun updateTransactionReason(transactionId: Long, newReason: String) {
        database.withTransaction {
            val existing = transactionDao.getById(transactionId) ?: return@withTransaction
            val txType = runCatching { TransactionType.valueOf(existing.type) }
                .getOrDefault(TransactionType.DEPOSIT)
            val normalized = newReason.trim().ifBlank { defaultReasonFor(txType) }
            transactionDao.updateReason(transactionId, normalized)
        }
    }

    suspend fun deleteTransaction(transactionId: Long): PiggyTransaction? {
        return database.withTransaction {
            val existing = transactionDao.getById(transactionId) ?: return@withTransaction null
            transactionDao.deleteById(transactionId)
            recalculateBalancesLocked()
            existing.toDomain()
        }
    }

    suspend fun restoreDeletedTransaction(tx: PiggyTransaction) {
        database.withTransaction {
            database.ensureDefaultPiggyBank()
            transactionDao.insert(
                tx.copy(piggyBankId = PoupOincDatabase.DEFAULT_PIGGY_BANK_ID).toEntity(),
            )
            recalculateBalancesLocked()
        }
    }

    suspend fun updateGoal(goalCents: Long) {
        val safeGoal = goalCents.coerceAtLeast(0L)
        database.withTransaction {
            database.ensureDefaultPiggyBank()
            piggyBankDao.updateGoal(PoupOincDatabase.DEFAULT_PIGGY_BANK_ID, safeGoal)
        }
    }

    suspend fun resetPiggyBank() {
        database.withTransaction {
            database.ensureDefaultPiggyBank()
            transactionDao.deleteAllForPiggyBank(PoupOincDatabase.DEFAULT_PIGGY_BANK_ID)
            piggyBankDao.updateBalance(PoupOincDatabase.DEFAULT_PIGGY_BANK_ID, 0L)
        }
    }

    suspend fun exportCsv(): String {
        val allTransactions = transactionDao
            .getAllNewestFirst(PoupOincDatabase.DEFAULT_PIGGY_BANK_ID)
            .map { it.toDomain() }
        return ExportFormatter.toCsv(allTransactions)
    }

    suspend fun exportJsonBackup(): String {
        val bank = database.ensureDefaultPiggyBank().toDomain()
        val allTransactions = transactionDao
            .getAllChronological(PoupOincDatabase.DEFAULT_PIGGY_BANK_ID)
            .map { it.toDomain() }
        return ExportFormatter.toJsonBackup(bank, allTransactions)
    }

    suspend fun importJsonBackup(json: String): Result<Int> {
        val parsed = ExportFormatter.parseJsonBackup(json).getOrElse { error ->
            return Result.failure(error)
        }

        return database.withTransaction {
            database.ensureDefaultPiggyBank()
            piggyBankDao.updateMetadata(
                id = PoupOincDatabase.DEFAULT_PIGGY_BANK_ID,
                name = parsed.piggyBank.name,
                goalCents = parsed.piggyBank.goalCents,
                createdAtMillis = parsed.piggyBank.createdAtMillis,
            )
            transactionDao.deleteAllForPiggyBank(PoupOincDatabase.DEFAULT_PIGGY_BANK_ID)

            val entities = parsed.transactions
                .sortedBy { it.timestampMillis }
                .map { tx ->
                    tx.copy(
                        id = 0L,
                        piggyBankId = PoupOincDatabase.DEFAULT_PIGGY_BANK_ID,
                    ).toEntity()
                }

            if (entities.isNotEmpty()) {
                transactionDao.insertAll(entities)
            }
            recalculateBalancesLocked()
            Result.success(entities.size)
        }
    }

    private suspend fun recalculateBalancesLocked(): Long {
        val chronological = transactionDao.getAllChronological(PoupOincDatabase.DEFAULT_PIGGY_BANK_ID)
        var runningBalance = 0L
        val changed = mutableListOf<TransactionEntity>()

        for (tx in chronological) {
            val delta = when (tx.type) {
                TransactionType.DEPOSIT.name -> tx.amountCents
                TransactionType.WITHDRAW.name -> -tx.amountCents
                else -> 0L
            }
            runningBalance = (runningBalance + delta).coerceAtLeast(0L)
            if (tx.balanceAfterCents != runningBalance) {
                changed.add(tx.copy(balanceAfterCents = runningBalance))
            }
        }

        if (changed.isNotEmpty()) {
            transactionDao.updateAll(changed)
        }
        piggyBankDao.updateBalance(PoupOincDatabase.DEFAULT_PIGGY_BANK_ID, runningBalance)
        return runningBalance
    }

    private fun defaultReasonFor(type: TransactionType): String = when (type) {
        TransactionType.DEPOSIT -> "Depósito"
        TransactionType.WITHDRAW -> "Retirada"
    }
}
