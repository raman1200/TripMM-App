package com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.tabs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raman.verma.tripmmapp.data.models.MemberData
import com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.StatCard
import com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.TransactionItem
import com.raman.verma.tripmmapp.presentation.ui.theme.TripExpenseColors

@Composable
fun OverviewTab(members: List<MemberData>) {
    OverviewContent(members)
}

@Composable
private fun OverviewContent(members: List<MemberData>) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Quick Stats Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                title = "Total Spent",
                value = "$4,287",
                subtitle = "+$450 this week",
                gradient = Brush.linearGradient(
                    colors = listOf(TripExpenseColors.Purple600, TripExpenseColors.Purple700)
                )
            )
            StatCard(
                modifier = Modifier.weight(1f),
                title = "Per Person",
                value = "$1,429",
                subtitle = "${members.size} members",
                gradient = Brush.linearGradient(
                    colors = listOf(TripExpenseColors.Blue600, TripExpenseColors.Blue700)
                )
            )
        }

        // Budget Progress Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Budget Progress",
                        fontWeight = FontWeight.SemiBold,
                        color = TripExpenseColors.Gray800
                    )
                    Text("71%", fontSize = 14.sp, color = TripExpenseColors.Gray500)
                }

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = { 0.71f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = TripExpenseColors.Emerald500,
                    trackColor = TripExpenseColors.Gray100,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "$4,287 of $6,000",
                        fontSize = 12.sp,
                        color = TripExpenseColors.Gray500
                    )
                    Text(
                        "$1,713 left",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = TripExpenseColors.Emerald600
                    )
                }
            }
        }

        // Recent Transactions
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Recent Transactions",
                        fontWeight = FontWeight.SemiBold,
                        color = TripExpenseColors.Gray800
                    )
                    TextButton(onClick = { }) {
                        Text("See All", color = TripExpenseColors.Purple600)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                listOf(
                    Triple("🏨", "Hotel Booking", "$450"),
                    Triple("🍽️", "Dinner at La Scala", "$127"),
                    Triple("🚂", "Train Tickets", "$89")
                ).forEachIndexed { index, (emoji, name, amount) ->
                    TransactionItem(emoji, name, members[0].name, amount)
                    if (index < 2) Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}
