package com.raman.verma.tripmmapp.data.repository

import androidx.paging.PagingData
import com.raman.verma.tripmmapp.data.models.MemberBalance
import com.raman.verma.tripmmapp.data.models.TransactionWithSplits
import com.raman.verma.tripmmapp.data.models.TripStats
import com.raman.verma.tripmmapp.data.repository.impl.TransactionItem
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    suspend fun addTransaction(transactionWithSplits: TransactionWithSplits)
    fun getPagedTransactions(tripId: Long): Flow<PagingData<TransactionItem>>

    fun getMemberBalances(tripId: Long): Flow<List<MemberBalance>>

    suspend fun deleteTransactionsByTrip(tripId: Long)

    fun getTripStats(tripId: Long): Flow<TripStats>
    fun getRecentTransactions(tripId: Long, limit: Int): Flow<List<TransactionWithSplits>>

}