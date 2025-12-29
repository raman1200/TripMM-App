package com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raman.verma.tripmmapp.data.models.TripData
import com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.CategoryProgressBar
import com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.CategorySpending
import com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.StatCard
import com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.getDaysLeft
import com.raman.verma.tripmmapp.presentation.ui.theme.TripExpenseColors

@Composable
fun AnalyticsTab(trip: TripData) {
    AnalyticsContent(trip)
}

@Composable
private fun AnalyticsContent(trip: TripData) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Spending by Category
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Spending by Category",
                    fontWeight = FontWeight.SemiBold,
                    color = TripExpenseColors.Gray800,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                listOf(
                    CategorySpending("Accommodation", 1850, 43, TripExpenseColors.Purple600),
                    CategorySpending("Food & Dining", 1120, 26, TripExpenseColors.Blue600),
                    CategorySpending("Transportation", 890, 21, TripExpenseColors.Emerald500),
                    CategorySpending("Activities", 427, 10, TripExpenseColors.Orange500)
                ).forEach { category ->
                    CategoryProgressBar(category)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }

        // Daily Stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                title = "Daily Average",
                value = "$98",
                subtitle = "Per day spending",
                gradient = Brush.linearGradient(
                    colors = listOf(TripExpenseColors.Emerald500, Color(0xFF14B8A6))
                )
            )
            StatCard(
                modifier = Modifier.weight(1f),
                title = "Days Left",
                value = getDaysLeft(trip.endAt).toString(),
                subtitle = "Until trip ends",
                gradient = Brush.linearGradient(
                    colors = listOf(TripExpenseColors.Orange500, Color(0xFFEF4444))
                )
            )
        }

        // Spending Trend
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Spending Trend",
                    fontWeight = FontWeight.SemiBold,
                    color = TripExpenseColors.Gray800,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    listOf(45, 62, 38, 71, 55, 68, 49).forEachIndexed { index, height ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(32.dp)
                                    .height((height * 1.6).dp)
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                TripExpenseColors.Purple600,
                                                TripExpenseColors.Purple600
                                            )
                                        )
                                    )
                            )
                            Text(
                                listOf("M", "T", "W", "T", "F", "S", "S")[index],
                                fontSize = 11.sp,
                                color = TripExpenseColors.Gray500
                            )
                        }
                    }
                }
            }
        }
    }
}
