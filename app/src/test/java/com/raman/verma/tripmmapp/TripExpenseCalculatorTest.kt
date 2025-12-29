package com.raman.verma.tripmmapp

import com.raman.verma.tripmmapp.data.models.MemberBalance
import org.junit.Test
import org.junit.Assert.*
import org.junit.Before
import kotlin.math.abs
import com.raman.verma.tripmmapp.data.models.MemberData
import com.raman.verma.tripmmapp.data.models.SplitType
import com.raman.verma.tripmmapp.data.models.TransactionData
import com.raman.verma.tripmmapp.data.models.TransactionSplit
import com.raman.verma.tripmmapp.data.models.TripData
import com.raman.verma.tripmmapp.data.models.TripWithMembers
import com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.bottom_sheet.isSplitValid
import kotlin.collections.find

/**
 * Unit Tests for Trip MM Expense Calculator
 * Testing all 4 split modes: EQUAL, EQUAL_SELECTED, CUSTOM, PERCENT
 */
class TripExpenseCalculatorTest {

    // Test Data
    private lateinit var testMembers: List<MemberData>
    private lateinit var testTrip: TripData
    private lateinit var testTripWithMembers: TripWithMembers

    @Before
    fun setup() {
        testMembers = listOf(
            MemberData(id = 1L, tripId = 1L, name = "Alice", email = "alice@test.com", phone = ""),
            MemberData(id = 2L, tripId = 1L, name = "Bob", email = "bob@test.com", phone = ""),
            MemberData(
                id = 3L,
                tripId = 1L,
                name = "Charlie",
                email = "charlie@test.com",
                phone = ""
            ),
            MemberData(id = 4L, tripId = 1L, name = "David", email = "david@test.com", phone = ""),
            MemberData(id = 5L, tripId = 1L, name = "Eve", email = "eve@test.com", phone = "")
        )

        testTrip = TripData(
            id = 1L,
            name = "Test Trip",
            createdAt = 1L,
            endAt = 1L,
            status = "Test Status",
        )

        testTripWithMembers = TripWithMembers(
            trip = testTrip,
            members = testMembers
        )
    }


    // ============================================
    // SPLIT VALIDATION TESTS
    // ============================================

    @Test
    fun `test isSplitValid - EQUAL split is always valid`() {
        val result = isSplitValid(
            splitType = SplitType.EQUAL,
            totalAmount = 300.0,
            selectedMembers = emptySet(),
            customSplits = emptyMap()
        )
        assertTrue("EQUAL split should always be valid", result)
    }

    @Test
    fun `test isSplitValid - EQUAL_SELECTED requires selected members`() {
        val validResult = isSplitValid(
            splitType = SplitType.EQUAL_SELECTED,
            totalAmount = 300.0,
            selectedMembers = setOf(1L, 2L, 3L),
            customSplits = emptyMap()
        )
        assertTrue("EQUAL_SELECTED with members should be valid", validResult)

        val invalidResult = isSplitValid(
            splitType = SplitType.EQUAL_SELECTED,
            totalAmount = 300.0,
            selectedMembers = emptySet(),
            customSplits = emptyMap()
        )
        assertFalse("EQUAL_SELECTED without members should be invalid", invalidResult)
    }

    @Test
    fun `test isSplitValid - CUSTOM requires exact total match`() {
        val validSplits = mapOf(1L to 100.0, 2L to 100.0, 3L to 100.0)
        val validResult = isSplitValid(
            splitType = SplitType.CUSTOM,
            totalAmount = 300.0,
            selectedMembers = setOf(1L, 2L, 3L),
            customSplits = validSplits
        )
        assertTrue("CUSTOM split with exact total should be valid", validResult)

        val invalidSplits = mapOf(1L to 100.0, 2L to 100.0, 3L to 120.0)
        val invalidResult = isSplitValid(
            splitType = SplitType.CUSTOM,
            totalAmount = 300.0,
            selectedMembers = setOf(1L, 2L, 3L),
            customSplits = invalidSplits
        )
        assertFalse("CUSTOM split with incorrect total should be invalid", invalidResult)
    }

    @Test
    fun `test isSplitValid - PERCENT requires exactly 100 percent`() {
        val validSplits = mapOf(1L to 50.0, 2L to 30.0, 3L to 20.0)
        val validResult = isSplitValid(
            splitType = SplitType.PERCENT,
            totalAmount = 300.0,
            selectedMembers = setOf(1L, 2L, 3L),
            customSplits = validSplits
        )
        assertTrue("PERCENT split totaling 100% should be valid", validResult)

        val invalidSplits = mapOf(1L to 50.0, 2L to 30.0, 3L to 30.0)
        val invalidResult = isSplitValid(
            splitType = SplitType.PERCENT,
            totalAmount = 300.0,
            selectedMembers = setOf(1L, 2L, 3L),
            customSplits = invalidSplits
        )
        assertFalse("PERCENT split totaling more than 100% should be invalid", invalidResult)
    }

    @Test
    fun `test isSplitValid - handles floating point precision`() {
        // Test with values that might have floating point errors
        val splits = mapOf(
            1L to 33.33,
            2L to 33.33,
            3L to 33.34
        )
        val result = isSplitValid(
            splitType = SplitType.CUSTOM,
            totalAmount = 100.0,
            selectedMembers = setOf(1L, 2L, 3L),
            customSplits = splits
        )
        assertTrue("Should handle floating point precision", result)
    }

    // ============================================
    // SPLIT CALCULATION TESTS
    // ============================================

    @Test
    fun `test EQUAL split calculation`() {
        val totalAmount = 300.0
        val expectedSharePerMember = 60.0 // 300 / 5 members

        val splits = testMembers.map {
            TransactionSplit(
                memberId = it.id,
                shareAmount = totalAmount / testMembers.size,
                splitType = SplitType.EQUAL
            )
        }

        assertEquals("Should have 5 splits", 5, splits.size)
        splits.forEach { split ->
            assertEquals(
                "Each member should owe $60",
                expectedSharePerMember,
                split.shareAmount,
                0.01
            )
        }

        val totalSplit = splits.sumOf { it.shareAmount }
        assertEquals("Total splits should equal transaction amount", totalAmount, totalSplit, 0.01)
    }

    @Test
    fun `test EQUAL_SELECTED split calculation`() {
        val totalAmount = 300.0
        val selectedMemberIds = setOf(1L, 2L, 3L) // Alice, Bob, Charlie
        val selectedMembers = testMembers.filter { it.id in selectedMemberIds }
        val expectedSharePerMember = 100.0 // 300 / 3 selected members

        val splits = selectedMembers.map {
            TransactionSplit(
                memberId = it.id,
                shareAmount = totalAmount / selectedMembers.size,
                splitType = SplitType.EQUAL_SELECTED
            )
        }

        assertEquals("Should have 3 splits for selected members", 3, splits.size)
        splits.forEach { split ->
            assertEquals(
                "Each selected member should owe $100",
                expectedSharePerMember,
                split.shareAmount,
                0.01
            )
        }

        val totalSplit = splits.sumOf { it.shareAmount }
        assertEquals("Total splits should equal transaction amount", totalAmount, totalSplit, 0.01)
    }

    @Test
    fun `test CUSTOM split calculation`() {
        val totalAmount = 300.0
        val customSplits = mapOf(
            1L to 150.0,  // Alice
            2L to 100.0,  // Bob
            3L to 50.0    // Charlie
        )

        val splits = customSplits.map { (memberId, amount) ->
            TransactionSplit(
                memberId = memberId,
                shareAmount = amount,
                splitType = SplitType.CUSTOM
            )
        }

        assertEquals("Should have 3 custom splits", 3, splits.size)
        assertEquals("Alice should owe $150", 150.0, splits[0].shareAmount, 0.01)
        assertEquals("Bob should owe $100", 100.0, splits[1].shareAmount, 0.01)
        assertEquals("Charlie should owe $50", 50.0, splits[2].shareAmount, 0.01)

        val totalSplit = splits.sumOf { it.shareAmount }
        assertEquals("Total splits should equal transaction amount", totalAmount, totalSplit, 0.01)
    }

    @Test
    fun `test PERCENT split calculation`() {
        val totalAmount = 300.0
        val percentSplits = mapOf(
            1L to 50.0,  // Alice - 50%
            2L to 30.0,  // Bob - 30%
            3L to 20.0   // Charlie - 20%
        )

        val splits = percentSplits.map { (memberId, percent) ->
            TransactionSplit(
                memberId = memberId,
                shareAmount = (totalAmount * percent) / 100.0,
                splitType = SplitType.PERCENT
            )
        }

        assertEquals("Should have 3 percent splits", 3, splits.size)
        assertEquals("Alice should owe $150 (50%)", 150.0, splits[0].shareAmount, 0.01)
        assertEquals("Bob should owe $90 (30%)", 90.0, splits[1].shareAmount, 0.01)
        assertEquals("Charlie should owe $60 (20%)", 60.0, splits[2].shareAmount, 0.01)

        val totalSplit = splits.sumOf { it.shareAmount }
        assertEquals("Total splits should equal transaction amount", totalAmount, totalSplit, 0.01)
    }

    // ============================================
    // MEMBER BALANCE CALCULATION TESTS
    // ============================================

    @Test
    fun `test single EQUAL transaction balance`() {
        // Alice pays $300, split equally among 3 members
        val transactions = listOf(
            TransactionData(
                id = 1L,
                tripId = 1L,
                description = "Dinner",
                totalAmount = 300.0,
                payerId = 1L, // Alice
                splitType = SplitType.EQUAL
            )
        )

        val splits = listOf(
            TransactionSplit(transactionId = 1L, memberId = 1L, shareAmount = 100.0),
            TransactionSplit(transactionId = 1L, memberId = 2L, shareAmount = 100.0),
            TransactionSplit(transactionId = 1L, memberId = 3L, shareAmount = 100.0)
        )

        val balances = calculateMemberBalances(transactions, splits, testMembers.take(3))

        val alice = balances.find { it.memberId == 1L }!!
        assertEquals("Alice paid $300", 300.0, alice.totalPaid, 0.01)
        assertEquals("Alice owes $100", 100.0, alice.totalShare, 0.01)
        assertEquals("Alice should get back $200", 200.0, alice.netBalance, 0.01)

        val bob = balances.find { it.memberId == 2L }!!
        assertEquals("Bob paid $0", 0.0, bob.totalPaid, 0.01)
        assertEquals("Bob owes $100", 100.0, bob.totalShare, 0.01)
        assertEquals("Bob owes $100", -100.0, bob.netBalance, 0.01)
    }

    @Test
    fun `test multiple transactions balance`() {
        // Transaction 1: Alice pays $300, EQUAL split (3 members)
        // Transaction 2: Bob pays $150, EQUAL split (3 members)
        val transactions = listOf(
            TransactionData(
                id = 1L, tripId = 1L, description = "Dinner",
                totalAmount = 300.0, payerId = 1L, splitType = SplitType.EQUAL
            ),
            TransactionData(
                id = 2L, tripId = 1L, description = "Taxi",
                totalAmount = 150.0, payerId = 2L, splitType = SplitType.EQUAL
            )
        )

        val splits = listOf(
            // Transaction 1 splits
            TransactionSplit(transactionId = 1L, memberId = 1L, shareAmount = 100.0),
            TransactionSplit(transactionId = 1L, memberId = 2L, shareAmount = 100.0),
            TransactionSplit(transactionId = 1L, memberId = 3L, shareAmount = 100.0),
            // Transaction 2 splits
            TransactionSplit(transactionId = 2L, memberId = 1L, shareAmount = 50.0),
            TransactionSplit(transactionId = 2L, memberId = 2L, shareAmount = 50.0),
            TransactionSplit(transactionId = 2L, memberId = 3L, shareAmount = 50.0)
        )

        val balances = calculateMemberBalances(transactions, splits, testMembers.take(3))

        val alice = balances.find { it.memberId == 1L }!!
        assertEquals("Alice paid $300", 300.0, alice.totalPaid, 0.01)
        assertEquals("Alice owes $150 total", 150.0, alice.totalShare, 0.01)
        assertEquals("Alice should get back $150", 150.0, alice.netBalance, 0.01)

        val bob = balances.find { it.memberId == 2L }!!
        assertEquals("Bob paid $150", 150.0, bob.totalPaid, 0.01)
        assertEquals("Bob owes $150", 150.0, bob.totalShare, 0.01)
        assertEquals("Bob is settled", 0.0, bob.netBalance, 0.01)

        val charlie = balances.find { it.memberId == 3L }!!
        assertEquals("Charlie paid $0", 0.0, charlie.totalPaid, 0.01)
        assertEquals("Charlie owes $150", 150.0, charlie.totalShare, 0.01)
        assertEquals("Charlie owes $150", -150.0, charlie.netBalance, 0.01)
    }

    @Test
    fun `test EQUAL_SELECTED balance calculation`() {
        // Alice pays $200, split among only Alice, Bob, Charlie (not David & Eve)
        val transactions = listOf(
            TransactionData(
                id = 1L, tripId = 1L, description = "Lunch",
                totalAmount = 200.0, payerId = 1L, splitType = SplitType.EQUAL_SELECTED
            )
        )

        val splits = listOf(
            TransactionSplit(transactionId = 1L, memberId = 1L, shareAmount = 66.67),
            TransactionSplit(transactionId = 1L, memberId = 2L, shareAmount = 66.67),
            TransactionSplit(transactionId = 1L, memberId = 3L, shareAmount = 66.66)
        )

        val balances = calculateMemberBalances(transactions, splits, testMembers)

        val alice = balances.find { it.memberId == 1L }!!
        assertEquals("Alice paid $200", 200.0, alice.totalPaid, 0.01)
        assertEquals("Alice owes ~$66.67", 66.67, alice.totalShare, 0.01)
        assertEquals("Alice should get back ~$133.33", 133.33, alice.netBalance, 0.01)

        val david = balances.find { it.memberId == 4L }!!
        assertEquals("David paid $0", 0.0, david.totalPaid, 0.01)
        assertEquals("David owes $0 (not included)", 0.0, david.totalShare, 0.01)
        assertEquals("David net is $0", 0.0, david.netBalance, 0.01)
    }

    @Test
    fun `test CUSTOM split balance calculation`() {
        val transactions = listOf(
            TransactionData(
                id = 1L, tripId = 1L, description = "Groceries",
                totalAmount = 300.0, payerId = 2L, splitType = SplitType.CUSTOM
            )
        )

        val splits = listOf(
            TransactionSplit(transactionId = 1L, memberId = 1L, shareAmount = 150.0),
            TransactionSplit(transactionId = 1L, memberId = 2L, shareAmount = 100.0),
            TransactionSplit(transactionId = 1L, memberId = 3L, shareAmount = 50.0)
        )

        val balances = calculateMemberBalances(transactions, splits, testMembers.take(3))

        val alice = balances.find { it.memberId == 1L }!!
        assertEquals("Alice owes Bob $150", -150.0, alice.netBalance, 0.01)

        val bob = balances.find { it.memberId == 2L }!!
        assertEquals("Bob paid $300, owes $100", 200.0, bob.netBalance, 0.01)

        val charlie = balances.find { it.memberId == 3L }!!
        assertEquals("Charlie owes Bob $50", -50.0, charlie.netBalance, 0.01)
    }

    // ============================================
    // EDGE CASES AND ERROR SCENARIOS
    // ============================================

    @Test
    fun `test single member trip`() {
        val singleMember = listOf(testMembers[0])
        val transactions = listOf(
            TransactionData(
                id = 1L, tripId = 1L, description = "Solo expense",
                totalAmount = 100.0, payerId = 1L, splitType = SplitType.EQUAL
            )
        )

        val splits = listOf(
            TransactionSplit(transactionId = 1L, memberId = 1L, shareAmount = 100.0)
        )

        val balances = calculateMemberBalances(transactions, splits, singleMember)

        val alice = balances.find { it.memberId == 1L }!!
        assertEquals("Alice paid and owes same amount", 0.0, alice.netBalance, 0.01)
    }

    @Test
    fun `test unequal split with remainder`() {
        // $100 split among 3 members = $33.33, $33.33, $33.34
        val totalAmount = 100.0
        val members = 3
        val baseAmount = 33.33
        val lastAmount = 33.34

        val splits = listOf(
            TransactionSplit(transactionId = 1L, memberId = 1L, shareAmount = baseAmount),
            TransactionSplit(transactionId = 1L, memberId = 2L, shareAmount = baseAmount),
            TransactionSplit(transactionId = 1L, memberId = 3L, shareAmount = lastAmount)
        )

        val totalSplit = splits.sumOf { it.shareAmount }
        assertTrue(
            "Total should be within 1 cent of original",
            abs(totalSplit - totalAmount) < 0.01
        )
    }

    @Test
    fun `test zero amount handling`() {
        val result = isSplitValid(
            splitType = SplitType.CUSTOM,
            totalAmount = 0.0,
            selectedMembers = setOf(1L),
            customSplits = mapOf(1L to 0.0)
        )
        // Should validate based on your business rules
        // Current implementation doesn't check for positive amounts
    }

    @Test
    fun `test negative balance means user owes money`() {
        val transactions = listOf(
            TransactionData(
                id = 1L, tripId = 1L, description = "Test",
                totalAmount = 300.0, payerId = 1L, splitType = SplitType.EQUAL
            )
        )

        val splits = listOf(
            TransactionSplit(transactionId = 1L, memberId = 1L, shareAmount = 100.0),
            TransactionSplit(transactionId = 1L, memberId = 2L, shareAmount = 100.0),
            TransactionSplit(transactionId = 1L, memberId = 3L, shareAmount = 100.0)
        )

        val balances = calculateMemberBalances(transactions, splits, testMembers.take(3))

        val bob = balances.find { it.memberId == 2L }!!
        assertTrue("Negative balance means owes money", bob.netBalance < 0)
        assertEquals("Bob owes $100", -100.0, bob.netBalance, 0.01)
    }

    @Test
    fun `test positive balance means user gets money back`() {
        val transactions = listOf(
            TransactionData(
                id = 1L, tripId = 1L, description = "Test",
                totalAmount = 300.0, payerId = 1L, splitType = SplitType.EQUAL
            )
        )

        val splits = listOf(
            TransactionSplit(transactionId = 1L, memberId = 1L, shareAmount = 100.0),
            TransactionSplit(transactionId = 1L, memberId = 2L, shareAmount = 100.0),
            TransactionSplit(transactionId = 1L, memberId = 3L, shareAmount = 100.0)
        )

        val balances = calculateMemberBalances(transactions, splits, testMembers.take(3))

        val alice = balances.find { it.memberId == 1L }!!
        assertTrue("Positive balance means gets money back", alice.netBalance > 0)
        assertEquals("Alice gets back $200", 200.0, alice.netBalance, 0.01)
    }

    @Test
    fun `test all balances sum to zero`() {
        val transactions = listOf(
            TransactionData(
                id = 1L, tripId = 1L, description = "Test",
                totalAmount = 300.0, payerId = 1L, splitType = SplitType.EQUAL
            )
        )

        val splits = listOf(
            TransactionSplit(transactionId = 1L, memberId = 1L, shareAmount = 60.0),
            TransactionSplit(transactionId = 1L, memberId = 2L, shareAmount = 60.0),
            TransactionSplit(transactionId = 1L, memberId = 3L, shareAmount = 60.0),
            TransactionSplit(transactionId = 1L, memberId = 4L, shareAmount = 60.0),
            TransactionSplit(transactionId = 1L, memberId = 5L, shareAmount = 60.0)
        )

        val balances = calculateMemberBalances(transactions, splits, testMembers)

        val totalBalance = balances.sumOf { it.netBalance }
        assertEquals(
            "All balances should sum to zero (conservation of money)",
            0.0,
            totalBalance,
            0.01
        )
    }

    // ============================================
    // HELPER FUNCTIONS FOR TESTING
    // ============================================

    private fun calculateMemberBalances(
        transactions: List<TransactionData>,
        splits: List<TransactionSplit>,
        members: List<MemberData>
    ): List<MemberBalance> {
        return members.map { member ->
            val totalPaid = transactions
                .filter { it.payerId == member.id }
                .sumOf { it.totalAmount }

            val totalShare = splits
                .filter { it.memberId == member.id }
                .sumOf { it.shareAmount }

            val netBalance = totalPaid - totalShare

            val transactionCount = (transactions.filter { it.payerId == member.id }.map { it.id } +
                    splits.filter { it.memberId == member.id }.map { it.transactionId })
                .distinct()
                .size

            val timesPaid = transactions.count { it.payerId == member.id }

            MemberBalance(
                memberId = member.id,
                memberName = member.name,
                memberEmail = member.email,
                totalPaid = totalPaid,
                totalShare = totalShare,
                netBalance = netBalance,
                transactionCount = transactionCount,
                timesPaid = timesPaid
            )
        }
    }
}