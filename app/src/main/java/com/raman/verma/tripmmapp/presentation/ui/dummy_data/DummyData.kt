package com.raman.verma.tripmmapp.presentation.ui.dummy_data

import com.raman.verma.tripmmapp.data.models.MemberBalance
import com.raman.verma.tripmmapp.data.models.MemberData
import com.raman.verma.tripmmapp.data.models.TransactionData
import com.raman.verma.tripmmapp.data.models.TripStats

object DummyData {

    fun provideFakeMembers() = listOf(
        MemberData(
            id = 1L,
            name = "Raman Verma",
            email = "raman@gmail.com",
            phone = "9876543210",
            tripId = 101L,
            isActive = true
        ),
        MemberData(
            id = 2L,
            name = "Aman Sharma",
            email = "aman@gmail.com",
            phone = "9123456780",
            tripId = 101L,
            isActive = true
        ),
        MemberData(
            id = 3L,
            name = "Neha Gupta",
            email = "neha@gmail.com",
            phone = "9012345678",
            tripId = 101L,
            isActive = false
        ),
        MemberData(
            id = 4L,
            name = "Rahul Mehta",
            email = "rahul@gmail.com",
            phone = "9988776655",
            tripId = 101L,
            isActive = true
        )
    )

    fun provideFakeMemberBalances() = listOf(
        MemberBalance(
            memberId = 1L,
            memberName = "Raman Verma",
            memberEmail = "raman@gmail.com",
            totalPaid = 2500.0,
            totalShare = 1800.0,
            netBalance = 700.0,      // should receive
            transactionCount = 6,
            timesPaid = 4
        ),
        MemberBalance(
            memberId = 2L,
            memberName = "Aman Sharma",
            memberEmail = "aman@gmail.com",
            totalPaid = 1200.0,
            totalShare = 1600.0,
            netBalance = -400.0,     // should pay
            transactionCount = 5,
            timesPaid = 2
        ),
        MemberBalance(
            memberId = 3L,
            memberName = "Neha Gupta",
            memberEmail = "neha@gmail.com",
            totalPaid = 800.0,
            totalShare = 1000.0,
            netBalance = -200.0,
            transactionCount = 4,
            timesPaid = 1
        ),
        MemberBalance(
            memberId = 4L,
            memberName = "Rahul Mehta",
            memberEmail = "rahul@gmail.com",
            totalPaid = 2000.0,
            totalShare = 2000.0,
            netBalance = 0.0,        // settled
            transactionCount = 5,
            timesPaid = 3
        )
    )
    fun provideFakeTransactions(tripId: Long): List<TransactionData> {
        val now = System.currentTimeMillis()
        val oneDay = 24 * 60 * 60 * 1000L

        return listOf(
            TransactionData(
                id = 1,
                tripId = tripId,
                description = "Lunch",
                totalAmount = 450.0,
                payerId = 1,
                createdAt = now
            ),
            TransactionData(
                id = 2,
                tripId = tripId,
                description = "Taxi",
                totalAmount = 300.0,
                payerId = 2,
                createdAt = now
            ),
            TransactionData(
                id = 3,
                tripId = tripId,
                description = "Dinner",
                totalAmount = 1200.0,
                payerId = 1,
                createdAt = now - oneDay
            ),
            TransactionData(
                id = 4,
                tripId = tripId,
                description = "Snacks",
                totalAmount = 200.0,
                payerId = 3,
                createdAt = now - (2 * oneDay)
            )
        )
    }

//    fun provideTransactionPagingData(
//        tripId: Long
//    ): PagingData<TransactionItem> {
//
//        val transactions = provideFakeTransactions(tripId)
//
//        val items = mutableListOf<TransactionItem>()
//        var lastDateGroup: String? = null
//
//        transactions.forEach { transaction ->
//            val currentGroup = getDateGroup(transaction.createdAt)
//
//            if (lastDateGroup != currentGroup) {
//                items.add(TransactionItem.DateHeader(currentGroup))
//                lastDateGroup = currentGroup
//            }
//
//            items.add(TransactionItem.Transaction(transaction))
//        }
//
//        return PagingData.from(items)
//    }

    fun provideFakeTripStats(): TripStats {
        return TripStats(
            totalSpent = 4150.0,
            budgetLimit = 6000.0,
            perPersonAverage = 1037.5,     // totalSpent / active members
            transactionCount = 12,
            activeMemberCount = 4,
            totalUnsettled = 1300.0,       // sum of negative balances absolute
            unsettledCount = 2,
            lastTransactionDate = System.currentTimeMillis(),
            mostRecentDescription = "Dinner at Cafe"
        )
    }


}