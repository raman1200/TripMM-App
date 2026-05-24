package com.raman.verma.tripmmapp.data.repository.impl

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.insertSeparators
import androidx.paging.map
import com.raman.verma.tripmmapp.data.db.dao.TransactionDao
import com.raman.verma.tripmmapp.data.db.dao.TripDao
import com.raman.verma.tripmmapp.data.models.MemberBalance
import com.raman.verma.tripmmapp.data.models.TransactionWithSplits
import com.raman.verma.tripmmapp.data.models.TripStats
import com.raman.verma.tripmmapp.data.repository.TransactionRepository
import com.raman.verma.tripmmapp.utils.getDateGroup
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject


// Data class to hold grouped transactions
sealed class TransactionItem {
    data class DateHeader(val date: String) : TransactionItem()
    data class Transaction(val transactionWithSplits: TransactionWithSplits) : TransactionItem()
}

class TransactionRepositoryImpl @Inject constructor(private val transactionDao: TransactionDao, private val tripDao: TripDao) : TransactionRepository {

    override suspend fun addTransaction(transactionWithSplits: TransactionWithSplits) {
        transactionDao.insertTransactionWithSplits(transactionWithSplits)
    }

    override fun getPagedTransactions(tripId: Long): Flow<PagingData<TransactionItem>> {
        return Pager(
            config = PagingConfig(
                pageSize = 2,
                prefetchDistance = 1,  // Load next page when 1 item away from end
                initialLoadSize = 4,   // Load 6 items initially (3 pages)
                enablePlaceholders = false
            ),
            pagingSourceFactory = { transactionDao.getPagedTransactions(tripId) }
        ).flow
            .map { pagingData ->
                pagingData
                    .map { TransactionItem.Transaction(it) }
                    .insertSeparators { before, after ->
                        if (after == null) return@insertSeparators null

                        val afterTransaction = after.transactionWithSplits.transaction

                        // Check if this is the first item or date changed
                        val beforeTransaction = before?.transactionWithSplits?.transaction
                        val beforeDateGroup = getDateGroup(beforeTransaction?.createdAt)
                        val afterDateGroup = getDateGroup(afterTransaction.createdAt)

                        if (beforeTransaction == null || beforeDateGroup != afterDateGroup) {
                            TransactionItem.DateHeader(afterDateGroup)
                        } else {
                            null
                        }
                    }
            }

    }

    override fun getMemberBalances(tripId: Long): Flow<List<MemberBalance>> {
        return transactionDao.getMemberBalances(tripId)
    }

    override suspend fun deleteTransactionsByTrip(tripId: Long) {
        transactionDao.deleteTransactionsByTrip(tripId)
    }

    override fun getTripStats(tripId: Long): Flow<TripStats> =
    combine(
        transactionDao.getTotalSpentByTrip(tripId),
        transactionDao.getTransactionCountByTrip(tripId),
        tripDao.getActiveMemberCountByTrip(tripId),
        transactionDao.getLastTransactionByTrip(tripId),
        getMemberBalances(tripId)
    ) { totalSpent, transactionCount, memberCount, lastTransaction, balances ->

        val perPersonAverage = if (memberCount > 0) totalSpent / memberCount else 0.0
        val totalUnsettled = balances.sumOf { kotlin.math.abs(it.netBalance) } / 2 // Divide by 2 to avoid double counting
        val unsettledCount = balances.count { it.netBalance != 0.0 }

        // Get budget from trip (you'll need to add this to your Trip entity)
        val budget = 0.0 // This should come from your Trip entity

        TripStats(
            totalSpent = totalSpent,
            budgetLimit = budget,
            perPersonAverage = perPersonAverage,
            transactionCount = transactionCount,
            activeMemberCount = memberCount,
            totalUnsettled = totalUnsettled,
            unsettledCount = unsettledCount,
            lastTransactionDate = lastTransaction?.createdAt ?: 0L,
            mostRecentDescription = lastTransaction?.description ?: "No transactions"
        )
}

    override fun getRecentTransactions(tripId: Long, limit: Int): Flow<List<TransactionWithSplits>> {
        return transactionDao.getRecentTransactions(tripId, limit)
    }

}

