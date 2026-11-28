package com.poupoinc.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.poupoinc.app.data.local.dao.PiggyBankDao
import com.poupoinc.app.data.local.dao.TransactionDao
import com.poupoinc.app.data.local.entity.PiggyBankEntity
import com.poupoinc.app.data.local.entity.TransactionEntity

@Database(
    entities = [
        PiggyBankEntity::class,
        TransactionEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class PoupOincDatabase : RoomDatabase() {

    abstract fun piggyBankDao(): PiggyBankDao
    abstract fun transactionDao(): TransactionDao

    suspend fun ensureDefaultPiggyBank(): PiggyBankEntity {
        val existing = piggyBankDao().getPiggyBank(DEFAULT_PIGGY_BANK_ID)
        if (existing != null) return existing

        val defaultEntity = PiggyBankEntity(
            id = DEFAULT_PIGGY_BANK_ID,
            name = DEFAULT_PIGGY_BANK_NAME,
            balanceCents = 0L,
            goalCents = DEFAULT_GOAL_CENTS,
            createdAtMillis = System.currentTimeMillis(),
        )
        piggyBankDao().insertOrIgnore(defaultEntity)
        return piggyBankDao().getPiggyBank(DEFAULT_PIGGY_BANK_ID) ?: defaultEntity
    }

    companion object {
        const val DATABASE_NAME = "poupoinc.db"
        const val DEFAULT_PIGGY_BANK_ID = 1L
        const val DEFAULT_PIGGY_BANK_NAME = "Meu Cofrinho"
        const val DEFAULT_GOAL_CENTS = 200_000L

        @Volatile
        private var INSTANCE: PoupOincDatabase? = null

        fun getInstance(context: Context): PoupOincDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(appContext: Context): PoupOincDatabase {
            return Room.databaseBuilder(
                appContext,
                PoupOincDatabase::class.java,
                DATABASE_NAME,
            )
                .addCallback(
                    object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            val now = System.currentTimeMillis()
                            db.execSQL(
                                "INSERT OR IGNORE INTO piggy_banks " +
                                    "(id, name, balanceCents, goalCents, createdAtMillis) " +
                                    "VALUES (?, ?, 0, ?, ?)",
                                arrayOf<Any>(
                                    DEFAULT_PIGGY_BANK_ID,
                                    DEFAULT_PIGGY_BANK_NAME,
                                    DEFAULT_GOAL_CENTS,
                                    now,
                                ),
                            )
                        }
                    },
                )
                .build()
        }
    }
}
