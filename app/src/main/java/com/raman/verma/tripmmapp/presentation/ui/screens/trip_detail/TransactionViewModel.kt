@file:OptIn(ExperimentalCoroutinesApi::class)

package com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.raman.verma.tripmmapp.data.models.MemberBalance
import com.raman.verma.tripmmapp.data.models.SplitType
import com.raman.verma.tripmmapp.data.models.TransactionData
import com.raman.verma.tripmmapp.data.models.TransactionSplit
import com.raman.verma.tripmmapp.data.models.TransactionWithSplits
import com.raman.verma.tripmmapp.data.models.TripStats
import com.raman.verma.tripmmapp.data.models.TripWithMembers
import com.raman.verma.tripmmapp.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OverviewUiState(
    val tripStats: TripStats? = null,
    val memberBalances: List<MemberBalance> = emptyList(),
    val recentTransactions: List<TransactionWithSplits> = emptyList(),
    val isLoading: Boolean = true
)


@HiltViewModel
class TransactionViewModel @Inject constructor(private val transactionRepository: TransactionRepository) : ViewModel() {

    private val currentTripId = MutableStateFlow<Long?>(null)
    val memberBalances = currentTripId
        .filterNotNull()
        .flatMapLatest { tripId ->                  // it called all the old flows only latest flow survives
            transactionRepository.getMemberBalances(tripId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val recentTransactions = currentTripId
        .filterNotNull()
        .flatMapLatest { tripId ->
            transactionRepository.getRecentTransactions(tripId, 3)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val tripStats = currentTripId
        .filterNotNull()
        .flatMapLatest { tripId ->
            transactionRepository.getTripStats(tripId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val getAllTransaction = currentTripId
        .filterNotNull()
        .flatMapLatest { tripId ->
            transactionRepository.getPagedTransactions(tripId)
        }
        .cachedIn(viewModelScope)


    val overviewUiState =
        combine(
            tripStats,
            memberBalances,
            recentTransactions
        ) { stats, balances, recent ->

            OverviewUiState(
                tripStats = stats,
                memberBalances = balances,
                recentTransactions = recent,
                isLoading = stats == null
            )
        }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = OverviewUiState()
            )

    fun setTripId(tripId: Long) {
        currentTripId.value = tripId
    }
    fun clearTripTransactions(tripId: Long) {
        viewModelScope.launch {
            transactionRepository.deleteTransactionsByTrip(tripId)
        }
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