package com.raman.verma.tripmmapp.presentation.ui.screens.trip_dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CalendarViewWeek
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.raman.verma.tripmmapp.data.models.MemberData
import com.raman.verma.tripmmapp.presentation.ui.theme.TripMMAppTheme

// Filter data classes
data class ExpenseFilter(
    val dateRange: DateRange = DateRange.ALL_TIME,
    val category: ExpenseCategory? = null,
    val member: MemberData? = null,
    val amountRange: AmountRange = AmountRange.ALL,
    val sortBy: SortBy = SortBy.DATE_DESC
)

enum class DateRange(val label: String, val icon: ImageVector) {
    ALL_TIME("All Time", Icons.Default.DateRange),
    TODAY("Today", Icons.Default.Today),
    THIS_WEEK("This Week", Icons.Default.CalendarViewWeek),
    THIS_MONTH("This Month", Icons.Default.CalendarMonth),
    LAST_MONTH("Last Month", Icons.Default.CalendarToday),
    CUSTOM("Custom Range", Icons.Default.EditCalendar)
}

enum class ExpenseCategory(val label: String, val icon: ImageVector, val color: Color) {
    FOOD("Food & Dining", Icons.Default.Restaurant, Color(0xFFFF6B6B)),
    TRANSPORT("Transport", Icons.Default.DirectionsCar, Color(0xFF4ECDC4)),
    SHOPPING("Shopping", Icons.Default.ShoppingBag, Color(0xFF45B7D1)),
    ENTERTAINMENT("Entertainment", Icons.Default.Movie, Color(0xFF96CEB4)),
    BILLS("Bills & Utilities", Icons.Default.Receipt, Color(0xFFFECA57)),
    HEALTHCARE("Healthcare", Icons.Default.LocalHospital, Color(0xFFFF9FF3)),
    OTHER("Other", Icons.Default.Category, Color(0xFF95A5A6))
}

enum class AmountRange(val label: String, val min: Double? = null, val max: Double? = null) {
    ALL("All Amounts"),
    UNDER_100("Under ₹100", max = 100.0),
    RANGE_100_500("₹100 - ₹500", 100.0, 500.0),
    RANGE_500_1000("₹500 - ₹1000", 500.0, 1000.0),
    RANGE_1000_5000("₹1000 - ₹5000", 1000.0, 5000.0),
    ABOVE_5000("Above ₹5000", min = 5000.0)
}

enum class SortBy(val label: String, val icon: ImageVector) {
    DATE_DESC("Newest First", Icons.Default.ArrowDownward),
    DATE_ASC("Oldest First", Icons.Default.ArrowUpward),
    AMOUNT_DESC("Highest Amount", Icons.AutoMirrored.Filled.TrendingUp),
    AMOUNT_ASC("Lowest Amount", Icons.AutoMirrored.Filled.TrendingDown),
    MEMBER_NAME("Member Name", Icons.Default.SortByAlpha)
}

@Preview(showBackground = true)
@Composable
fun previewScreen() {
    TripMMAppTheme {
        EnhancedFilterBottomSheet(
            currentFilter = ExpenseFilter(),
            onFilterSelected = {},
            onDismiss = {}
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedFilterBottomSheet(
    currentFilter: ExpenseFilter,
    onFilterSelected: (ExpenseFilter) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bottomSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    var tempFilter by remember { mutableStateOf(currentFilter) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = bottomSheetState,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 32.dp, height = 4.dp)
                        .background(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(2.dp)
                        )
                )
            }
        }
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filter Expenses",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    TextButton(
                        onClick = {
                            tempFilter = ExpenseFilter()
                            onFilterSelected(tempFilter)
                        }
                    ) {
                        Text("Reset")
                    }
                }
            }

            // Date Range Filter
            item {
                FilterSection(
                    title = "Date Range",
                    icon = Icons.Default.DateRange
                ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(DateRange.entries.toTypedArray()) { dateRange ->
                            FilterChip(
                                selected = tempFilter.dateRange == dateRange,
                                onClick = {
                                    tempFilter = tempFilter.copy(dateRange = dateRange)
                                },
                                label = { Text(dateRange.label) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = dateRange.icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Category Filter
            item {
                FilterSection(
                    title = "Category",
                    icon = Icons.Default.Category
                ) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(200.dp)
                    ) {
                        item {
                            CategoryFilterCard(
                                category = null,
                                isSelected = tempFilter.category == null,
                                onClick = {
                                    tempFilter = tempFilter.copy(category = null)
                                }
                            )
                        }

                        items(ExpenseCategory.entries.toTypedArray()) { category ->
                            CategoryFilterCard(
                                category = category,
                                isSelected = tempFilter.category == category,
                                onClick = {
                                    tempFilter = tempFilter.copy(category = category)
                                }
                            )
                        }
                    }
                }
            }

            // Amount Range Filter
            item {
                FilterSection(
                    title = "Amount Range",
                    icon = Icons.Default.MonetizationOn
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AmountRange.values().forEach { range ->
                            FilterChip(
                                selected = tempFilter.amountRange == range,
                                onClick = {
                                    tempFilter = tempFilter.copy(amountRange = range)
                                },
                                label = { Text(range.label) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Sort By Filter
            item {
                FilterSection(
                    title = "Sort By",
                    icon = Icons.AutoMirrored.Filled.Sort
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SortBy.values().forEach { sortBy ->
                            FilterChip(
                                selected = tempFilter.sortBy == sortBy,
                                onClick = {
                                    tempFilter = tempFilter.copy(sortBy = sortBy)
                                },
                                label = { Text(sortBy.label) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = sortBy.icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Apply Button
            item {
                Button(
                    onClick = {
                        onFilterSelected(tempFilter)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Apply Filters",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            // Bottom padding
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun FilterSection(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        content()
    }
}

@Composable
private fun CategoryFilterCard(
    category: ExpenseCategory?,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        border = if (isSelected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        color = category?.color ?: MaterialTheme.colorScheme.outline,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = category?.icon ?: Icons.Default.Clear,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = category?.label ?: "All",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}