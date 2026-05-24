package com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail

import android.util.Log
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.raman.verma.tripmmapp.data.models.MemberData
import com.raman.verma.tripmmapp.data.models.TripData
import com.raman.verma.tripmmapp.data.models.TripWithMembers
import com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.bottom_sheet.AddTransactionBottomSheet
import com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.tabs.MembersTabScreen
import com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.tabs.OverviewTabScreen
import com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.tabs.TransactionTabScreen
import com.raman.verma.tripmmapp.presentation.ui.theme.TripExpenseColors
import com.raman.verma.tripmmapp.presentation.ui.theme.TripMMAppTheme
import com.raman.verma.tripmmapp.presentation.ui.theme.diagonalGradient
import com.raman.verma.tripmmapp.utils.formatDate
import kotlinx.coroutines.launch

// Helper Classes
data class TabItem(val title: String, val icon: ImageVector)
data class CategorySpending(val name: String, val amount: Int, val percent: Int, val color: Color)

fun getDaysLeft(endAt: Long) = System.currentTimeMillis() - endAt

@Preview(showBackground = true)
@Composable
private fun TripDetailScreenPreview() {
    val tenDaysMillis = 10L * 24 * 60 * 60 * 1000
    TripMMAppTheme {
        TripDetailScreen(
            tripWithMembers = TripWithMembers(
                trip = TripData(
                    id = 0,
                    name = "Trip 1",
                    status = "ongoing",
                    createdAt = System.currentTimeMillis(),
                    endAt = System.currentTimeMillis() + tenDaysMillis
                ),
                members = List(5) {
                    MemberData(
                        name = "Member $it",
                        email = "",
                        phone = "",
                        tripId = 0
                    )
                }
            )
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TripDetailScreen(
    transactionViewModel: TransactionViewModel = hiltViewModel<TransactionViewModel>(),
    tripWithMembers: TripWithMembers,
    onBackClick: () -> Unit = {},
    onShareClick: () -> Unit = {},
    onNavigateToSettlements: () -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme
    val trip = tripWithMembers.trip
    val members = tripWithMembers.members

    LaunchedEffect(trip.id) {
        transactionViewModel.setTripId(trip.id)
    }

    var showAddTransactionBottomSheet by remember { mutableStateOf(false) }
    val tabs = listOf(
        TabItem("Overview", Icons.Default.PieChart),
        TabItem("Transactions", Icons.Default.Receipt),
        TabItem("Members", Icons.Default.People),
//        TabItem("Analytics", Icons.AutoMirrored.Filled.TrendingUp)
    )
    val pagerState = rememberPagerState { tabs.size }
    val scope = rememberCoroutineScope()
    val selectedTab = pagerState.currentPage
    val context = LocalContext.current

    Scaffold(
        containerColor = colorScheme.surface,
        floatingActionButton = {
            if (selectedTab == 1)
                FloatingActionButton(
                    onClick = { showAddTransactionBottomSheet = true },
                    containerColor = colorScheme.primary,//TripExpenseColors.Purple600,
                    contentColor = colorScheme.onPrimary,//Color.White,
                    elevation = FloatingActionButtonDefaults.elevation(8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Expense")
                }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    bottom = paddingValues.calculateBottomPadding(),
                    start = paddingValues.calculateStartPadding(LayoutDirection.Ltr),
                    end = paddingValues.calculateEndPadding(LayoutDirection.Ltr)
                )
        ) {
            // Header with gradient
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(diagonalGradient)
                ) {
                    Column(
                        modifier = Modifier.statusBarsPadding(),
                    ) {
                        // Top Action Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onBackClick) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = TripExpenseColors.Emerald400.copy(alpha = 0.9f),
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Text(
                                        text = trip.status.replaceFirstChar { it.uppercase() },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White,
                                        modifier = Modifier.padding(
                                            horizontal = 12.dp,
                                            vertical = 6.dp
                                        )
                                    )
                                }

                                IconButton(onClick = onShareClick) {
                                    Icon(
                                        Icons.Default.Share,
                                        contentDescription = "Share",
                                        tint = Color.White
                                    )
                                }
                                IconButton(onClick = { }) {
                                    Icon(
                                        Icons.Default.MoreVert,
                                        contentDescription = "More",
                                        tint = Color.White
                                    )
                                }
                            }
                        }

                        // Trip Name Section
                        AnimatedVisibility(
                            visible = true,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Text(
                                    text = trip.name,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    lineHeight = 28.sp,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                // Trip Info Chips
                                FlowRow(
                                    modifier = Modifier.padding(top = 6.dp, bottom = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TripInfoChip(
                                        icon = Icons.Default.CalendarToday,
                                        text = "${formatDate(trip.createdAt)} - ${
                                            if (trip.endAt == 0L) "∞" else formatDate(trip.endAt)
                                        }"
                                    )
                                    TripInfoChip(
                                        icon = Icons.Default.People,
                                        text = "${members.size} Members"
                                    )
                                }
                            }
                        }

                        // Tab Row
                        PrimaryScrollableTabRow(
                            selectedTabIndex = selectedTab,
                            containerColor = Color.Transparent,
                            contentColor = Color.White,
                            edgePadding = 0.dp,
                            indicator = { },
                            divider = { },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            tabs.forEachIndexed { index, tab ->
                                Tab(
                                    selected = selectedTab == index,
                                    onClick = {
                                        scope.launch {
                                            pagerState.animateScrollToPage(index)
                                        }
                                    },
                                    modifier = Modifier
                                        .padding(end = 4.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selectedTab == index) Color.White
                                            else Color.Transparent
                                        )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .animateContentSize()
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            tab.icon,
                                            contentDescription = tab.title,
                                            modifier = Modifier.size(16.dp),
                                            tint = if (selectedTab == index)
                                                TripExpenseColors.Purple700
                                            else Color.White.copy(alpha = 0.8f)
                                        )

                                        Text(
                                            text = tab.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (selectedTab == index)
                                                TripExpenseColors.Purple700
                                            else Color.White.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize(),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalAlignment = Alignment.Top
            ) { page ->

                when (page) {
                    0 -> {
                        OverviewTabScreen(
                            members = members,
                            viewModel = transactionViewModel,
                            onNavigateToTransactions = {
                                scope.launch {
                                    pagerState.animateScrollToPage(1)
                                }
                            },
                            onAddTransactionClick = {
                                showAddTransactionBottomSheet = true
                            },
                            onNavigateToSettlements = {
                                Toast.makeText(context, "This feature is under development...", Toast.LENGTH_SHORT).show()
                            },
                            onNavigateToMembers = {
                                scope.launch {
                                    pagerState.animateScrollToPage(2)
                                }
                            }
                        )
                    }

                    1 -> {
                        TransactionTabScreen(
                            tripId = trip.id,
                            members = members,
                            transactionViewModel = transactionViewModel
                        )
                    }

                    2 -> {
                        MembersTabScreen(
                            tripId = trip.id,
                            members = members,
                            transactionViewModel = transactionViewModel
                        )
                    }
//
//                    3 -> {
//                        AnalyticsTab(trip)
//                    }
                }
            }
        }

        if (showAddTransactionBottomSheet) {
            AddTransactionBottomSheet(
                members = members,
                onDismiss = { showAddTransactionBottomSheet = false },
                onAddTransaction = { desc, amount, payerId, splitType, customSplits ->
                    Log.i("CustomSplits", customSplits.toString())
                    transactionViewModel.addTransaction(
                        tripWithMembers = tripWithMembers,
                        description = desc,
                        totalAmount = amount,
                        payerId = payerId,
                        splitType = splitType,
                        customSplits = customSplits
                    )
                }
            )
        }
    }
}

@Composable
fun TripInfoChip(icon: ImageVector, text: String) {
    Surface(
        color = Color.White.copy(alpha = 0.1f),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = Color.White
            )
            Text(
                text = text,
                fontSize = 12.sp,
                color = Color.White
            )
        }
    }
}


@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String,
    gradient: Brush
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient)
                .padding(16.dp)
        ) {
            Column {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = value,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun TransactionItem(emoji: String, name: String, person: String, amount: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                color = TripExpenseColors.Gray50,
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(emoji, fontSize = 20.sp)
                }
            }
            Column {
                Text(
                    name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TripExpenseColors.Gray800
                )
                Text(
                    person,
                    fontSize = 12.sp,
                    color = TripExpenseColors.Gray500
                )
            }
        }
        Text(
            amount,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = TripExpenseColors.Gray800
        )
    }
}


@Composable
fun CategoryProgressBar(category: CategorySpending) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                category.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TripExpenseColors.Gray700
            )
            Text(
                "$${category.amount} (${category.percent}%)",
                fontSize = 13.sp,
                color = TripExpenseColors.Gray600
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { category.percent / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp)),
            color = category.color,
            trackColor = TripExpenseColors.Gray100,
        )
    }
}

fun getMemberNameById(id: Long) {

}