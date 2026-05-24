package com.raman.verma.tripmmapp.presentation.ui.screens.settlement

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raman.verma.tripmmapp.data.db.dao.TransactionDao
import com.raman.verma.tripmmapp.data.db.dao.TripDao
import com.raman.verma.tripmmapp.data.models.MemberBalance
import com.raman.verma.tripmmapp.data.models.Settlement
import com.raman.verma.tripmmapp.data.models.SettlementSummary
import com.raman.verma.tripmmapp.data.models.SplitType
import com.raman.verma.tripmmapp.data.models.TransactionData
import com.raman.verma.tripmmapp.data.models.TransactionSplit
import com.raman.verma.tripmmapp.data.models.TransactionWithSplits
import com.raman.verma.tripmmapp.utils.SettlementCalculator
import com.raman.verma.tripmmapp.utils.SettlementResult
import com.raman.verma.tripmmapp.utils.formatCurrency
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettlementViewModel @Inject constructor(
    private val transactionDao: TransactionDao,
    private val tripDao: TripDao
) : ViewModel() {

    private val _settlementState = MutableStateFlow<SettlementState>(SettlementState.Loading)
    val settlementState = _settlementState.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>()
    val snackbarMessage = _snackbarMessage.asSharedFlow()

    /**
     * Load settlements for a trip
     */
    fun loadSettlements(tripId: Long) {
        viewModelScope.launch {
            try {
                _settlementState.value = SettlementState.Loading

                transactionDao.getMemberBalances(tripId).collect { balances ->
                    when (val result = SettlementCalculator.calculateSettlements(balances)) {
                        is SettlementResult.Success -> {
                            val totalUnsettled = balances
                                .filter { it.netBalance > 0 }
                                .sumOf { it.netBalance }

                            val summary = SettlementSummary(
                                totalUnsettled = totalUnsettled,
                                settlements = result.settlements,
                                settledCount = 0,
                                pendingCount = result.settlements.size
                            )

                            _settlementState.value = SettlementState.Success(
                                balances = balances,
                                summary = summary
                            )
                        }

                        is SettlementResult.NoSettlementsNeeded -> {
                            _settlementState.value = SettlementState.AllSettled(result.message)
                        }

                        is SettlementResult.Error -> {
                            _settlementState.value = SettlementState.Error(result.message)
                        }
                    }
                }
            } catch (e: Exception) {
                _settlementState.value = SettlementState.Error(
                    "Failed to load settlements: ${e.message}"
                )
            }
        }
    }

    /**
     * Mark a settlement as completed
     * Creates a balancing transaction to settle the debt
     */
    fun markSettlementAsCompleted(tripId: Long, settlement: Settlement) {
        viewModelScope.launch {
            try {
                // Create a settlement transaction
                val settlementTransaction = TransactionData(
                    tripId = tripId,
                    description = "Settlement: ${settlement.fromMemberName} → ${settlement.toMemberName}",
                    totalAmount = settlement.amount,
                    payerId = settlement.fromMemberId,
                    splitType = SplitType.CUSTOM,
                    createdAt = System.currentTimeMillis()
                )

                // Create splits for settlement
                val splits = listOf(
                    TransactionSplit(
                        memberId = settlement.toMemberId,
                        shareAmount = settlement.amount,
                        splitType = SplitType.CUSTOM
                    )
                )

                val transactionWithSplits = TransactionWithSplits(
                    transaction = settlementTransaction,
                    splits = splits
                )

                transactionDao.insertTransactionWithSplits(transactionWithSplits)

                _snackbarMessage.emit("Settlement marked as paid!")

                // Reload settlements
                loadSettlements(tripId)

            } catch (e: Exception) {
                _snackbarMessage.emit("Failed to record settlement: ${e.message}")
            }
        }
    }

    /**
     * Send payment reminder (placeholder for future implementation)
     */
    fun sendReminder(settlement: Settlement) {
        viewModelScope.launch {
            // TODO: Implement actual reminder logic (SMS, Email, WhatsApp, etc.)
            _snackbarMessage.emit(
                "Reminder sent to ${settlement.fromMemberName} to pay ${settlement.toMemberName}"
            )
        }
    }

    /**
     * Share settlement summary
     */
    fun shareSettlementSummary(settlements: List<Settlement>, totalAmount: Double): String {
        val summary = buildString {
            appendLine("💰 Settlement Summary")
            appendLine("━━━━━━━━━━━━━━━━━━━")
            appendLine("Total to settle: ${formatCurrency(totalAmount)}")
            appendLine()
            appendLine("Payments needed:")
            settlements.forEachIndexed { index, settlement ->
                appendLine("${index + 1}. ${settlement.fromMemberName} pays ${settlement.toMemberName}")
                appendLine("   Amount: ${formatCurrency(settlement.amount)}")
            }
            appendLine()
            appendLine("━━━━━━━━━━━━━━━━━━━")
            appendLine("Generated by Trip Expense Tracker")
        }
        return summary
    }
}

/**
 * UI State for settlement screen
 */
sealed class SettlementState {
    object Loading : SettlementState()

    data class Success(
        val balances: List<MemberBalance>,
        val summary: SettlementSummary
    ) : SettlementState()

    data class AllSettled(val message: String) : SettlementState()

    data class Error(val message: String) : SettlementState()
}
