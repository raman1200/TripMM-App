package com.raman.verma.tripmmapp.data.repository.impl

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.insertSeparators
import androidx.paging.map
import com.raman.verma.tripmmapp.data.db.dao.TransactionDao
import com.raman.verma.tripmmapp.data.models.MemberBalance
import com.raman.verma.tripmmapp.data.models.TransactionData
import com.raman.verma.tripmmapp.data.models.TransactionWithSplits
import com.raman.verma.tripmmapp.data.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject


// Data class to hold grouped transactions
sealed class TransactionItem {
    data class DateHeader(val date: String) : TransactionItem()
    data class Transaction(val transaction: TransactionData) : TransactionItem()
}

class TransactionRepositoryImpl @Inject constructor(private val transactionDao: TransactionDao) :
    TransactionRepository {

    override suspend fun addTransaction(
        transactionWithSplits: TransactionWithSplits
    ) {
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

                        val afterTransaction = after.transaction

                        // Check if this is the first item or date changed
                        val beforeTransaction = before?.transaction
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

    private fun getDateGroup(dateMillis: Long?): String {
        if (dateMillis == null) return ""

        val calendar = Calendar.getInstance()
        val today = calendar.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis

        val yesterday = today - (24 * 60 * 60 * 1000)
        val transactionCal = Calendar.getInstance().apply { timeInMillis = dateMillis }
        val transactionDay = transactionCal.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis

        return when (transactionDay) {
            today -> "Today"
            yesterday -> "Yesterday"
            else -> {
                val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                sdf.format(Date(dateMillis))
            }
        }
    }

}

