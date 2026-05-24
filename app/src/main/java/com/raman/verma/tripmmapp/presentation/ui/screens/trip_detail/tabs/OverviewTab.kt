@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.tabs

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.raman.verma.tripmmapp.data.models.MemberBalance
import com.raman.verma.tripmmapp.data.models.MemberData
import com.raman.verma.tripmmapp.data.models.TransactionWithSplits
import com.raman.verma.tripmmapp.data.models.TripStats
import com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.OverviewUiState
import com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.TransactionViewModel
import com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.common.TransactionListItem
import com.raman.verma.tripmmapp.presentation.ui.theme.TripMMAppTheme
import com.raman.verma.tripmmapp.utils.formatCurrency
import com.raman.verma.tripmmapp.utils.formatRelativeTime
import kotlin.math.abs

@Preview(showBackground = true, showSystemUi = true,)
@Preview(
    backgroundColor = 0xFF282828, uiMode = Configuration.UI_MODE_NIGHT_YES,
    showSystemUi = true, showBackground = true
)
@Composable
private fun OverviewContentPreview() {
    TripMMAppTheme {
//        OverviewContent(
//            tripStats = DummyData.provideFakeTripStats(),
//            memberBalances = DummyData.provideFakeMemberBalances(),
//            recentTransactions = DummyData.provideRecentTransactions(),
//            onNavigateToTransactions = {},
//            onNavigateToSettlements = {},
//            onNavigateToMembers = {},
//        )
    }
}

data class StatUi(
    val title: String,
    val value: String,
    val subtitle: String,
    val icon: ImageVector,
    val containerColor: Color,
    val contentColor: Color
)

@Composable
fun OverviewTabScreen(
    members: List<MemberData>,
    viewModel: TransactionViewModel = hiltViewModel(),
    onAddTransactionClick: () -> Unit = {},
    onNavigateToTransactions: () -> Unit = {},
    onNavigateToSettlements: () -> Unit = {},
    onNavigateToMembers: () -> Unit = {}
) {

    val overviewUiState by viewModel.overviewUiState.collectAsStateWithLifecycle()

    OverviewContent(
        overviewUiState = overviewUiState,
        members = members,
        onAddTransactionClick = onAddTransactionClick,
        onNavigateToTransactions = onNavigateToTransactions,
        onNavigateToSettlements = onNavigateToSettlements,
        onNavigateToMembers = onNavigateToMembers
    )
}

@Composable
private fun OverviewContent(
    overviewUiState: OverviewUiState,
    members: List<MemberData>,
    onAddTransactionClick: () -> Unit = {},
    onNavigateToTransactions: () -> Unit,
    onNavigateToSettlements: () -> Unit,
    onNavigateToMembers: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    val tripStats = overviewUiState.tripStats
    val memberBalances = overviewUiState.memberBalances
    val recentTransactions = overviewUiState.recentTransactions

    if(overviewUiState.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            LoadingIndicator()
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colorScheme.background)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Stats
            if (tripStats != null) {
                TripStatsSection(tripStats = tripStats)
            }

            //Quick Actions
            QuickActionsCard(
                onAddTransactionClick = onAddTransactionClick,
                onNavigateToSettlements = onNavigateToSettlements,
                onNavigateToMembers = onNavigateToMembers
            )

            // Budget Progress
            if (tripStats != null && tripStats.budgetLimit > 0) {
                BudgetProgressCard(tripStats = tripStats)
            }

            // Member Balances Summary
            MemberBalancesSummaryCard(
                memberBalances = memberBalances,
                onViewAll = onNavigateToMembers
            )

            // Recent Transactions
            RecentTransactionsCard(
                members = members,
                transactionWithSplits = recentTransactions,
                onViewAll = onNavigateToTransactions
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TripStatsSection(tripStats: TripStats) {
    val colorScheme = MaterialTheme.colorScheme

    val stats = listOf(
        StatUi(
            "Total Spent",
            formatCurrency(tripStats.totalSpent),
            "${tripStats.transactionCount} transactions",
            Icons.Rounded.AccountBalanceWallet,
            colorScheme.primaryContainer,
            colorScheme.onPrimaryContainer
        ),
        StatUi(
            "Per Person",
            formatCurrency(tripStats.perPersonAverage),
            "${tripStats.activeMemberCount} members",
            Icons.Rounded.People,
            colorScheme.secondaryContainer,
            colorScheme.onSecondaryContainer
        ),
        StatUi(
            "Unsettled",
            formatCurrency(tripStats.totalUnsettled),
            "${tripStats.unsettledCount} payments",
            Icons.Rounded.SwapHoriz,
            colorScheme.tertiaryContainer,
            colorScheme.onTertiaryContainer
        ),
        StatUi(
            "Last Activity",
            formatRelativeTime(tripStats.lastTransactionDate),
            tripStats.mostRecentDescription,
            Icons.Rounded.Schedule,
            colorScheme.surfaceVariant,
            colorScheme.onSurfaceVariant
        )
    )

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 2
    ) {
        stats.forEach { stat ->
            StatCard(
                modifier = Modifier.weight(1f),
                title = stat.title,
                value = stat.value,
                subtitle = stat.subtitle,
                icon = stat.icon,
                containerColor = stat.containerColor,
                contentColor = stat.contentColor
            )
        }
    }

}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp,
            pressedElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = contentColor.copy(alpha = 0.8f)
            )

            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor.copy(alpha = 0.7f)
            )

            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BudgetProgressCard(tripStats: TripStats) {
    val colorScheme = MaterialTheme.colorScheme
    val progress = (tripStats.totalSpent / tripStats.budgetLimit).toFloat().coerceIn(0f, 1f)
    val remaining = tripStats.budgetLimit - tripStats.totalSpent
    val isOverBudget = remaining < 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Budget Progress",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = if (isOverBudget) "Over budget!" else "On track",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isOverBudget) colorScheme.error else colorScheme.primary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isOverBudget)
                        colorScheme.errorContainer
                    else
                        colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isOverBudget)
                            colorScheme.onErrorContainer
                        else
                            colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = if (isOverBudget) colorScheme.error else colorScheme.primary,
                trackColor = colorScheme.surfaceVariant,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${formatCurrency(tripStats.totalSpent)} of ${formatCurrency(tripStats.budgetLimit)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (isOverBudget)
                        "${formatCurrency(abs(remaining))} over"
                    else
                        "${formatCurrency(remaining)} left",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isOverBudget) colorScheme.error else colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun MemberBalancesSummaryCard(
    memberBalances: List<MemberBalance>,
    onViewAll: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val topOwersPayers = memberBalances
        .sortedByDescending { abs(it.netBalance) }
        .take(3)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Member Balances",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "${memberBalances.size} members",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                TextButton(onClick = onViewAll) {
                    Text("View All")
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(horizontal = 6.dp)) {
                if (topOwersPayers.isEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    EmptyStateMessage("No balances yet")
                } else {
                    Spacer(modifier = Modifier.height(16.dp))

                    topOwersPayers.forEachIndexed { index, balance ->
                        MemberBalanceItem(balance = balance)
                        if (index < topOwersPayers.size - 1) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberBalanceItem(balance: MemberBalance) {
    val colorScheme = MaterialTheme.colorScheme
    val isPositive = balance.netBalance > 0
    val isSettled = balance.netBalance == 0.0

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                shape = CircleShape,
                color = when {
                    isSettled -> colorScheme.tertiaryContainer
                    isPositive -> colorScheme.primaryContainer
                    else -> colorScheme.errorContainer
                },
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = balance.memberName.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isSettled -> colorScheme.onTertiaryContainer
                            isPositive -> colorScheme.onPrimaryContainer
                            else -> colorScheme.onErrorContainer
                        }
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = balance.memberName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        isSettled -> "Settled up"
                        isPositive -> "Gets back"
                        else -> "Owes"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            text = when {
                isSettled -> formatCurrency(0.0)
                else -> formatCurrency(abs(balance.netBalance))
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = when {
                isSettled -> colorScheme.tertiary
                isPositive -> colorScheme.primary
                else -> colorScheme.error
            }
        )
    }
}

@Composable
private fun RecentTransactionsCard(
    transactionWithSplits: List<TransactionWithSplits>,
    onViewAll: () -> Unit,
    members: List<MemberData>
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Recent Transactions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "Last ${transactionWithSplits.size} entries",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                TextButton(onClick = onViewAll) {
                    Text("View All")
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(horizontal = 6.dp)) {
                if (transactionWithSplits.isEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    EmptyStateMessage("No transactions yet")
                } else {
                    Spacer(modifier = Modifier.height(16.dp))

                    transactionWithSplits.forEachIndexed { index, it ->
                        val transaction = it.transaction
                        val payerName = members.find { it.id == transaction.payerId }?.name ?: "Unknown"

                        TransactionListItem(it, payerName, onClick = {})
                        if (index < transactionWithSplits.size - 1) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun QuickActionsCard(
    onAddTransactionClick: () -> Unit,
    onNavigateToSettlements: () -> Unit,
    onNavigateToMembers: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Quick Actions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Add,
                    label = "Add\nExpense",
                    onClick = onAddTransactionClick
                )

                QuickActionButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.AccountBalance,
                    label = "Settle\nUp",
                    onClick = onNavigateToSettlements
                )

                QuickActionButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Group,
                    label = "Manage\nMembers",
                    onClick = onNavigateToMembers
                )
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = colorScheme.primaryContainer,
        contentColor = colorScheme.onPrimaryContainer
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun EmptyStateMessage(message: String) {
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        }
    }
}