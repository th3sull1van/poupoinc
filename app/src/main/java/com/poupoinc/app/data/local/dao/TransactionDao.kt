package com.poupoinc.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.poupoinc.app.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query(
        "SELECT * FROM transactions WHERE piggyBankId = :piggyBankId " +
            "ORDER BY timestampMillis DESC, id DESC",
    )
    fun observeAllForPiggyBank(piggyBankId: Long = 1L): Flow<List<TransactionEntity>>

    @Query(
        "SELECT * FROM transactions WHERE piggyBankId = :piggyBankId " +
            "ORDER BY timestampMillis ASC, id ASC",
    )
    suspend fun getAllChronological(piggyBankId: Long = 1L): List<TransactionEntity>

    @Query(
        "SELECT * FROM transactions WHERE piggyBankId = :piggyBankId " +
            "ORDER BY timestampMillis DESC, id DESC",
    )
    suspend fun getAllNewestFirst(piggyBankId: Long = 1L): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE id = :transactionId LIMIT 1")
    suspend fun getById(transactionId: Long): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<TransactionEntity>)

    @Update
    suspend fun updateAll(transactions: List<TransactionEntity>)

    @Query("UPDATE transactions SET reason = :newReason WHERE id = :transactionId")
    suspend fun updateReason(transactionId: Long, newReason: String)

    @Query("DELETE FROM transactions WHERE id = :transactionId")
    suspend fun deleteById(transactionId: Long): Int

    @Query("DELETE FROM transactions WHERE piggyBankId = :piggyBankId")
    suspend fun deleteAllForPiggyBank(piggyBankId: Long = 1L)
}
