@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.tabs

import android.content.res.Configuration
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.raman.verma.tripmmapp.data.models.MemberData
import com.raman.verma.tripmmapp.data.models.SplitType
import com.raman.verma.tripmmapp.data.models.TransactionWithSplits
import com.raman.verma.tripmmapp.data.repository.impl.TransactionItem
import com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.TransactionViewModel
import com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.bottom_sheet.TransactionDetailBottomSheet
import com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.common.TransactionListItem
import com.raman.verma.tripmmapp.presentation.ui.theme.TripExpenseColors

@Preview(showBackground = true, showSystemUi = true,)
@Preview(
    backgroundColor = 0xFF282828, uiMode = Configuration.UI_MODE_NIGHT_YES,
    showSystemUi = true, showBackground = true
)
@Composable
private fun TransactionTabScreenPreview() {
//    val fakePagingItems = remember {
//        flowOf(
//            DummyData.provideTransactionPagingData(101L)
//        )
//    }.collectAsLazyPagingItems()
//
//    TripMMAppTheme() {
//        TransactionTabContent(
//            pagingItems = fakePagingItems,
//            members = DummyData.provideFakeMembers(),
//        )
//    }
}


@Composable
fun TransactionTabScreen(
    modifier: Modifier = Modifier,
    tripId: Long,
    transactionViewModel: TransactionViewModel,
    members: List<MemberData>
) {
    Log.i("TransactionTab", "TransactionTab composing with tripId: $tripId")
    val pagingItems = transactionViewModel.getAllTransaction.collectAsLazyPagingItems()


    // Add logging to track load states
    LaunchedEffect(pagingItems.loadState) {
        Log.i("TransactionTab", "=== Load State Changed ===")
        Log.i("TransactionTab", "Item count: ${pagingItems.itemCount}")
        Log.i("TransactionTab", "Refresh: ${pagingItems.loadState.refresh}")
        Log.i("TransactionTab", "Append: ${pagingItems.loadState.append}")
        Log.i("TransactionTab", "Prepend: ${pagingItems.loadState.prepend}")
    }

    TransactionTabContent(
        modifier = modifier,
        pagingItems = pagingItems,
        members = members,
        onClickDeleteAllTransaction = {
            transactionViewModel.clearTripTransactions(tripId)
        }
    )

}

@Composable
private fun TransactionTabContent(
    modifier: Modifier = Modifier,
    pagingItems: LazyPagingItems<TransactionItem>,
    members: List<MemberData>,
    onClickDeleteAllTransaction: () -> Unit = {}
) {
    var selectedTransaction by remember { mutableStateOf<TransactionWithSplits?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        if (pagingItems.itemCount > 0) {
            item {
                TransactionTopBar(modifier = Modifier.fillMaxWidth(), onClearAll = onClickDeleteAllTransaction)
            }
        }

        // Handle refresh loading at the top
        if (pagingItems.loadState.refresh is LoadState.Loading) {
            item {
                Log.i("TransactionTab", "Showing refresh loading")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingIndicator()
                }
            }
        }
        items(
            count = pagingItems.itemCount,
            key = { index ->
                when (val item = pagingItems[index]) {
                    is TransactionItem.DateHeader -> "header_${item.date}_$index"
                    is TransactionItem.Transaction -> "group_${item.transactionWithSplits}_$index"
                    null -> "loading_$index"
                }
            }
        ) { index ->
            when (val item = pagingItems[index]) {
                is TransactionItem.DateHeader -> {
                    DateHeaderItem(date = item.date)
                }

                is TransactionItem.Transaction -> {
                    val payerName = members.find { it.id == item.transactionWithSplits.transaction.payerId }?.name ?: "Unknown"
                    TransactionListItem(item.transactionWithSplits, payerName, onClick = {
                        selectedTransaction = it
                    })
                }

                null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .background(Color.LightGray),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(30.dp))
                    }
                }
            }
        }

        // EMPTY STATE
        if (
            pagingItems.itemCount == 0 &&
            pagingItems.loadState.refresh is LoadState.NotLoading
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillParentMaxSize()
                        .padding(top = 80.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "No transactions yet",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "Add your first expense to get started",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            return@LazyColumn
        }


        // Show append loading at the bottom
        if (pagingItems.loadState.append is LoadState.Loading) {
            item {
                Log.i("TransactionTab", "Showing append loading")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingIndicator()
                }
            }
        }

        // Show append error
        if (pagingItems.loadState.append is LoadState.Error) {
            item {
                val error = (pagingItems.loadState.append as LoadState.Error).error
                Log.e("TransactionTab", "Append error: ${error.message}")
                Text(
                    text = "Error loading more: ${error.message}",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        // Handle refresh errors
        if (pagingItems.loadState.refresh is LoadState.Error) {
            item {
                val error = (pagingItems.loadState.refresh as LoadState.Error).error
                Log.e("TransactionTab", "Refresh error: ${error.message}")
                Text(
                    text = "Error loading transactions: ${error.message}",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        item {
            Spacer(Modifier.height(50.dp))
        }
    }

    if (selectedTransaction != null) {
        TransactionDetailBottomSheet(
            transactionWithSplits = selectedTransaction!!,
            members = members,
            onDismiss = { selectedTransaction = null },
            onEdit = {},
            onDelete = {}
        )
    }

}

@Composable
fun TransactionTopBar(
    modifier: Modifier = Modifier,
    onClearAll: () -> Unit = {}
) {
    var showMenu by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Payment History",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = { /* Search */ }) {
                Icon(
                    Icons.Outlined.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            IconButton(onClick = { /* Filter */ }) {
                Icon(
                    Icons.Outlined.FilterAlt,
                    contentDescription = "Filter",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            IconButton(onClick = { showMenu = true }) {
                Icon(
                    Icons.Outlined.MoreVert,
                    contentDescription = "More options",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            DropdownMenu(
                shape = MaterialTheme.shapes.large,
                expanded = showMenu,
                onDismissRequest = { showMenu = false }
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            "Clear all transactions",
                            color = MaterialTheme.colorScheme.error
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                    },
                    onClick = {
                        showMenu = false
                        showConfirmDialog = true
                    }
                )
            }
        }
    }
    // ── Confirmation Dialog ──
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = {
                Text(
                    text = "Clear All Transactions",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    )
                )
            },
            text = {
                Text(
                    text = "This will permanently delete every transaction. This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        onClearAll()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onError,
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(
                        text = "Delete All",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text(text = "Cancel")
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun DateHeaderItem(date: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(8.dp),
    ) {
        Text(
            text = date,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Composable
private fun TransactionDetailItem(
    transactionWithSplits: TransactionWithSplits,
    payerName: String
) {
    val colorScheme = MaterialTheme.colorScheme
    val transaction = transactionWithSplits.transaction
    val splitDescription = when (transaction.splitType) {
        SplitType.EQUAL_SELECTED -> "Equally (selected)"
        SplitType.EQUAL -> "Split equally"
        SplitType.CUSTOM -> "Custom split"
        SplitType.PERCENT -> "Split by %"
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                TripExpenseColors.Purple100,
                                TripExpenseColors.Blue100
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("🚂", fontSize = 24.sp)
            }
            Column {
                Text(
                    transaction.description,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurface //TripExpenseColors.Gray800
                )
                Text(
                    "Paid by $payerName",
                    fontSize = 12.sp,
                    color = colorScheme.onSurfaceVariant//TripExpenseColors.Gray500
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                "₹ ${transaction.totalAmount}",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface //TripExpenseColors.Gray800
            )
            Text(
                splitDescription,
                fontSize = 11.sp,
                color = colorScheme.onSurfaceVariant//TripExpenseColors.Gray500
            )
        }
    }
}
