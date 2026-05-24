package com.raman.verma.tripmmapp.utils

import com.raman.verma.tripmmapp.data.models.MemberBalance
import com.raman.verma.tripmmapp.data.models.Settlement

/**
 * Settlement calculation result
 */
sealed class SettlementResult {
    data class Success(val settlements: List<Settlement>) : SettlementResult()
    data class NoSettlementsNeeded(val message: String = "All members are settled up!") : SettlementResult()
    data class Error(val message: String) : SettlementResult()
}

/**
 * Settlement calculator using greedy algorithm
 * Minimizes number of transactions
 */
object SettlementCalculator {

    private const val EPSILON = 0.01

    /**
     * Calculate optimal settlements
     */
    fun calculateSettlements(balances: List<MemberBalance>): SettlementResult {
        return try {

            // 1️⃣ Remove already settled members
            val activeMembers = balances
                .filter { kotlin.math.abs(it.netBalance) > EPSILON }

            if (activeMembers.isEmpty()) {
                return SettlementResult.NoSettlementsNeeded()
            }

            // 2️⃣ Validate balances sum to zero
            val totalBalance = activeMembers.sumOf { it.netBalance }
            if (kotlin.math.abs(totalBalance) > EPSILON) {
                return SettlementResult.Error(
                    "Invalid balances: total doesn't sum to zero (${String.format("%.2f", totalBalance)})"
                )
            }

            // 3️⃣ Separate creditors and debtors
            val creditors = activeMembers
                .filter { it.netBalance > 0 }
                .sortedByDescending { it.netBalance }
                .toMutableList()

            val debtors = activeMembers
                .filter { it.netBalance < 0 }
                .map { it.copy(netBalance = kotlin.math.abs(it.netBalance)) }
                .sortedByDescending { it.netBalance }
                .toMutableList()

            val settlements = mutableListOf<Settlement>()

            // 4️⃣ Greedy settlement
            var i = 0
            var j = 0

            while (i < creditors.size && j < debtors.size) {
                val creditor = creditors[i]
                val debtor = debtors[j]

                val amount = minOf(creditor.netBalance, debtor.netBalance)

                if (amount > EPSILON) {
                    settlements.add(
                        Settlement(
                            fromMemberId = debtor.memberId,
                            fromMemberName = debtor.memberName,
                            toMemberId = creditor.memberId,
                            toMemberName = creditor.memberName,
                            amount = amount
                        )
                    )
                }

                creditors[i] = creditor.copy(netBalance = creditor.netBalance - amount)
                debtors[j] = debtor.copy(netBalance = debtor.netBalance - amount)

                if (creditors[i].netBalance < EPSILON) i++
                if (debtors[j].netBalance < EPSILON) j++
            }

            if (settlements.isEmpty()) {
                SettlementResult.NoSettlementsNeeded()
            } else {
                SettlementResult.Success(simplifySettlements(settlements))
            }

        } catch (e: Exception) {
            SettlementResult.Error("Error calculating settlements: ${e.message}")
        }
    }

    /**
     * Combine multiple payments between same members
     */
    private fun simplifySettlements(
        settlements: List<Settlement>
    ): List<Settlement> {
        return settlements
            .groupBy { it.fromMemberId to it.toMemberId }
            .map { (_, list) ->
                list.reduce { acc, s ->
                    acc.copy(amount = acc.amount + s.amount)
                }
            }
            .filter { it.amount > EPSILON }
    }
}

