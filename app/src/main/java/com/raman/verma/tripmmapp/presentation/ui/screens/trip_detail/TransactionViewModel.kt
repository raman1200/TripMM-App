package com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.raman.verma.tripmmapp.data.models.MemberBalance
import com.raman.verma.tripmmapp.data.models.SplitType
import com.raman.verma.tripmmapp.data.models.TransactionData
import com.raman.verma.tripmmapp.data.models.TransactionSplit
import com.raman.verma.tripmmapp.data.models.TransactionWithSplits
import com.raman.verma.tripmmapp.data.models.TripWithMembers
import com.raman.verma.tripmmapp.data.repository.TransactionRepository
import com.raman.verma.tripmmapp.data.repository.impl.TransactionItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransactionViewModel @Inject constructor(private val transactionRepository: TransactionRepository) :
    ViewModel() {

    private val _memberBalances = MutableStateFlow<List<MemberBalance>>(emptyList())
    val memberBalances = _memberBalances.asStateFlow()

    fun clearTripTransactions(tripId: Long) {
        viewModelScope.launch {
            transactionRepository.deleteTransactionsByTrip(tripId)
        }
    }

    fun loadMemberBalances(tripId: Long) {
        viewModelScope.launch {
            transactionRepository.getMemberBalances(tripId).collect { balances ->
                _memberBalances.value = balances
            }
        }
    }

    fun getTransactions(tripId: Long): Flow<PagingData<TransactionItem>> {
        return transactionRepository.getPagedTransactions(tripId)
            .cachedIn(viewModelScope)
    }

    fun getMemberBalances(tripId: Long): Flow<List<MemberBalance>> {
        return transactionRepository.getMemberBalances(tripId)
    }

    fun addTransaction(
        tripWithMembers: TripWithMembers,
        description: String,
        totalAmount: Double,
        payerId: Long,
        splitType: SplitType,
        customSplits: Map<Long, Double>
    ) {
        viewModelScope.launch {
            val members = tripWithMembers.members
            val transactionData = TransactionData(
                tripId = tripWithMembers.trip.id,
                description = description,
                totalAmount = totalAmount,
                payerId = payerId,
                splitType = splitType,
            )

            val transactionSplit = when (splitType) {
                SplitType.EQUAL -> {
                    val equalShare = totalAmount / members.size
                    members.map {
                        TransactionSplit(
                            memberId = it.id,
                            shareAmount = equalShare,
                            splitType = splitType
                        )
                    }
                }

                SplitType.EQUAL_SELECTED, SplitType.CUSTOM, SplitType.PERCENT -> {
                    customSplits.map { (memberId, amount) ->
                        TransactionSplit(
                            memberId = memberId,
                            shareAmount = amount,
                            splitType = splitType
                        )
                    }
                }
            }

            val transactionWithSplit = TransactionWithSplits(
                transaction = transactionData,
                splits = transactionSplit
            )
            transactionRepository.addTransaction(transactionWithSplit)
        }
    }
}