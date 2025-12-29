package com.raman.verma.tripmmapp.data.db.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.raman.verma.tripmmapp.data.models.MemberBalance
import com.raman.verma.tripmmapp.data.models.TransactionData
import com.raman.verma.tripmmapp.data.models.TransactionSplit
import com.raman.verma.tripmmapp.data.models.TransactionWithSplits
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionData): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSplits(splits: List<TransactionSplit>)

    @Transaction
    suspend fun insertTransactionWithSplits(
        transactionWithSplits: TransactionWithSplits
    ) {
        val transactionId = insert(transactionWithSplits.transaction)
        val updatedSplits =
            transactionWithSplits.splits.map { it.copy(transactionId = transactionId) }
        insertSplits(updatedSplits)
    }

    @Query("SELECT * FROM transactions WHERE tripId = :tripId ORDER BY createdAt DESC")
    suspend fun getTransactionsByTrip(tripId: Long): List<TransactionData>

    @Query("SELECT * FROM transactions WHERE tripId = :tripId ORDER BY createdAt DESC")
    fun getPagedTransactions(tripId: Long): PagingSource<Int, TransactionData>


    @Query(
        """
    SELECT 
        m.id AS memberId,
        m.name AS memberName,
        m.email AS memberEmail,
        
        -- Total amount paid by member
        COALESCE(SUM(CASE WHEN t.payerId = m.id THEN t.totalAmount ELSE 0 END), 0) AS totalPaid,
        
        -- Total share assigned to member
        COALESCE(SUM(ts.shareAmount), 0) AS totalShare,
        
        -- Net balance (positive → gets back, negative → owes)
        (COALESCE(SUM(CASE WHEN t.payerId = m.id THEN t.totalAmount ELSE 0 END), 0) - 
         COALESCE(SUM(ts.shareAmount), 0)) AS netBalance,
        
        -- Number of transactions where member is payer or part of split
        COUNT(DISTINCT 
            CASE 
                WHEN t.payerId = m.id OR ts.memberId = m.id THEN t.id 
            END
        ) AS transactionCount,
        
        -- Number of transactions where member paid
        COUNT(DISTINCT 
            CASE WHEN t.payerId = m.id THEN t.id END
        ) AS timesPaid
        
    FROM members m
    LEFT JOIN transactions t ON t.tripId = :tripId
    LEFT JOIN transaction_splits ts ON ts.transactionId = t.id AND ts.memberId = m.id
    WHERE m.tripId = :tripId
    GROUP BY m.id, m.name, m.email
    """
    )
    fun getMemberBalances(tripId: Long): Flow<List<MemberBalance>>

    @Query("DELETE FROM transactions WHERE tripId = :tripId")
    suspend fun deleteTransactionsByTrip(tripId: Long)

}