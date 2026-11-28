package com.poupoinc.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.poupoinc.app.domain.model.PiggyTransaction
import com.poupoinc.app.domain.model.TransactionType

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = PiggyBankEntity::class,
            parentColumns = ["id"],
            childColumns = ["piggyBankId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["piggyBankId"]),
        Index(value = ["timestampMillis"]),
    ],
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val piggyBankId: Long = 1L,
    val type: String,
    val amountCents: Long,
    val reason: String,
    val balanceAfterCents: Long,
    val timestampMillis: Long,
)

fun TransactionEntity.toDomain(): PiggyTransaction = PiggyTransaction(
    id = id,
    piggyBankId = piggyBankId,
    type = runCatching { TransactionType.valueOf(type) }.getOrDefault(TransactionType.DEPOSIT),
    amountCents = amountCents,
    reason = reason,
    balanceAfterCents = balanceAfterCents,
    timestampMillis = timestampMillis,
)

fun PiggyTransaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    piggyBankId = piggyBankId,
    type = type.name,
    amountCents = amountCents,
    reason = reason,
    balanceAfterCents = balanceAfterCents,
    timestampMillis = timestampMillis,
)
