package com.portosdev.pruebaredeban.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.portosdev.pruebaredeban.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions ORDER BY createdAtMillis DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransaction(transaction: TransactionEntity)

    @Query(
        """
        UPDATE transactions
        SET status = :status,
            statusCode = :statusCode,
            statusDescription = :statusDescription
        WHERE id = :transactionId
        """
    )
    suspend fun updateTransactionAfterAnnulment(
        transactionId: String,
        status: String,
        statusCode: String,
        statusDescription: String
    )

    @Query("SELECT * FROM transactions WHERE id = :transactionId LIMIT 1")
    suspend fun getTransactionById(transactionId: String): TransactionEntity?
}
