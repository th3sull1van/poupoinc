package com.poupoinc.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.poupoinc.app.data.local.entity.PiggyBankEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PiggyBankDao {

    @Query("SELECT * FROM piggy_banks WHERE id = :id LIMIT 1")
    fun observePiggyBank(id: Long = 1L): Flow<PiggyBankEntity?>

    @Query("SELECT * FROM piggy_banks WHERE id = :id LIMIT 1")
    suspend fun getPiggyBank(id: Long = 1L): PiggyBankEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOrIgnore(piggyBank: PiggyBankEntity): Long

    @Update
    suspend fun update(piggyBank: PiggyBankEntity)

    @Query("UPDATE piggy_banks SET balanceCents = :balanceCents WHERE id = :id")
    suspend fun updateBalance(id: Long, balanceCents: Long)

    @Query("UPDATE piggy_banks SET goalCents = :goalCents WHERE id = :id")
    suspend fun updateGoal(id: Long, goalCents: Long)

    @Query("UPDATE piggy_banks SET name = :name, goalCents = :goalCents, createdAtMillis = :createdAtMillis WHERE id = :id")
    suspend fun updateMetadata(id: Long, name: String, goalCents: Long, createdAtMillis: Long)
}
