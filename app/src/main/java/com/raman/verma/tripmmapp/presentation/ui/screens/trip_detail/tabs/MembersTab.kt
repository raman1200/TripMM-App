package com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raman.verma.tripmmapp.data.models.MemberData
import com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.TransactionViewModel
import com.raman.verma.tripmmapp.presentation.ui.theme.TripExpenseColors
import kotlinx.coroutines.flow.collect
import kotlin.math.abs

@Composable
fun MembersTab(
    members: List<MemberData>,
    transactionViewModel: TransactionViewModel,
    tripId: Long
) {
    val memberBalances by transactionViewModel.memberBalances.collectAsState()

    LaunchedEffect(tripId) {
        transactionViewModel.loadMemberBalances(tripId)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        members.forEach { member ->
            val balance = memberBalances.find { it.memberId == member.id }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    // --- Header Row ---
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            TripExpenseColors.Purple600,
                                            Color(0xFFEC4899),
                                            TripExpenseColors.Blue600
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                member.name.first().toString(),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        // Member name/email
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                member.name,
                                fontWeight = FontWeight.SemiBold,
                                color = TripExpenseColors.Gray800
                            )
//                            Text(
//                                member.email,
//                                fontSize = 13.sp,
//                                color = TripExpenseColors.Gray500
//                            )
                            Text(
                                text = balance?.let { "Paid ${it.timesPaid} times" } ?: "",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = TripExpenseColors.Gray500,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        // --- Balance Summary ---
                        if (balance != null) {
                            val net = balance.netBalance
                            val formattedAmount = "₹%.2f".format(abs(net))
                            val balanceText =
                                if (net > 0) "Gets back $formattedAmount"
                                else if (net < 0) "Owes $formattedAmount"
                                else "Settled"

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "₹%.2f".format(balance.totalPaid),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TripExpenseColors.Gray800
                                )
                                Text(
                                    balanceText,
                                    fontSize = 12.sp,
                                    color = when {
                                        net > 0 -> TripExpenseColors.Red600
                                        net < 0 -> TripExpenseColors.Emerald600
                                        else -> TripExpenseColors.Gray500
                                    }
                                )
                            }
                        } else {
                            Text("No data", color = TripExpenseColors.Gray400)
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = TripExpenseColors.Gray100
                    )

                    // --- Bottom stats row ---
                    if (balance != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MemberStat("Total Paid", "₹%.2f".format(balance.totalPaid))
                            MemberStat("Total Share", "₹%.2f".format(balance.totalShare))
                            MemberStat(
                                "Transactions",
                                "${balance.transactionCount}"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberStat(label: String, value: String) {
    Column {
        Text(
            label,
            fontSize = 11.sp,
            color = TripExpenseColors.Gray500,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TripExpenseColors.Gray800
        )
    }
}
