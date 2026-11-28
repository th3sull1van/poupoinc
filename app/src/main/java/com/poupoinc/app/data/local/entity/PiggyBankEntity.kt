package com.poupoinc.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.poupoinc.app.domain.model.PiggyBank

@Entity(tableName = "piggy_banks")
data class PiggyBankEntity(
    @PrimaryKey val id: Long = 1L,
    val name: String = "Meu Cofrinho",
    val balanceCents: Long = 0L,
    val goalCents: Long = 200_000L,
    val createdAtMillis: Long = 0L,
)

fun PiggyBankEntity.toDomain(): PiggyBank = PiggyBank(
    id = id,
    name = name,
    balanceCents = balanceCents,
    goalCents = goalCents,
    createdAtMillis = createdAtMillis,
)

fun PiggyBank.toEntity(): PiggyBankEntity = PiggyBankEntity(
    id = id,
    name = name,
    balanceCents = balanceCents,
    goalCents = goalCents,
    createdAtMillis = createdAtMillis,
)
