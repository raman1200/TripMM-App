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

    /**
     * Insert transaction with splits
     */
    @Transaction
    suspend fun insertTransactionWithSplits(transactionWithSplits: TransactionWithSplits) {
        val transactionId = insert(transactionWithSplits.transaction)
        val updatedSplits = transactionWithSplits.splits.map { it.copy(transactionId = transactionId) }
        insertSplits(updatedSplits)
    }

    @Query("SELECT * FROM transactions WHERE tripId = :tripId ORDER BY createdAt DESC")
    suspend fun getTransactionsByTrip(tripId: Long): List<TransactionData>

    @Query("SELECT * FROM transactions WHERE tripId = :tripId ORDER BY createdAt DESC")
    fun getPagedTransactions(tripId: Long): PagingSource<Int, TransactionWithSplits>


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

    /**
     * Delete all transactions for a trip
     */
    @Query("DELETE FROM transactions WHERE tripId = :tripId")
    suspend fun deleteTransactionsByTrip(tripId: Long)


    /**
     * Get total spent amount for a trip
     */
    @Query("SELECT COALESCE(SUM(totalAmount), 0.0) FROM transactions WHERE tripId = :tripId")
    fun getTotalSpentByTrip(tripId: Long): Flow<Double>

    /**
     * Get transaction count for a trip
     */
    @Query("SELECT COUNT(*) FROM transactions WHERE tripId = :tripId")
    fun getTransactionCountByTrip(tripId: Long): Flow<Int>

    /**
     * Get the most recent transaction for a trip
     */
    @Query("SELECT * FROM transactions WHERE tripId = :tripId ORDER BY createdAt DESC LIMIT 1")
    fun getLastTransactionByTrip(tripId: Long): Flow<TransactionData?>

    /**
     * Get recent transactions with limit
     */
    @Transaction
    @Query("""
        SELECT * FROM transactions 
        WHERE tripId = :tripId 
        ORDER BY createdAt DESC 
        LIMIT :limit
    """)
    fun getRecentTransactions(tripId: Long, limit: Int): Flow<List<TransactionWithSplits>>

//    /**
//     * Get member balances for a trip
//     * Returns who owes whom and how much
//     */
//    @Query("""
//        SELECT
//            m.id as memberId,
//            m.name as memberName,
//            m.email as memberEmail,
//            COALESCE(SUM(CASE WHEN t.payerId = m.id THEN t.totalAmount ELSE 0 END), 0) as totalPaid,
//            COALESCE(SUM(ts.shareAmount), 0) as totalShare,
//            COALESCE(SUM(CASE WHEN t.payerId = m.id THEN t.totalAmount ELSE 0 END), 0) - COALESCE(SUM(ts.shareAmount), 0) as netBalance,
//            COUNT(DISTINCT ts.transactionId) as transactionCount,
//            COUNT(DISTINCT CASE WHEN t.payerId = m.id THEN t.id END) as timesPaid
//        FROM MemberData m
//        LEFT JOIN TransactionSplit ts ON m.id = ts.memberId
//        LEFT JOIN TransactionData t ON ts.transactionId = t.id
//        WHERE m.tripId = :tripId AND m.isActive = 1
//        GROUP BY m.id
//        ORDER BY ABS(netBalance) DESC
//    """)
//    fun getMemberBalancesForTrip(tripId: Long): Flow<List<MemberBalance>>

    /**
     * Get paged transactions for a trip
     */
    @Transaction
    @Query("""
        SELECT * FROM transactions 
        WHERE tripId = :tripId 
        ORDER BY createdAt DESC
    """)
    fun getPagedTransactionsByTrip(tripId: Long): PagingSource<Int, TransactionWithSplits>

}