package com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LocalActivity
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.raman.verma.tripmmapp.data.models.SplitType
import com.raman.verma.tripmmapp.data.models.TransactionWithSplits
import com.raman.verma.tripmmapp.utils.formatCurrency
import com.raman.verma.tripmmapp.utils.formatTime

@Composable
fun TransactionListItem(transactionWithSplits: TransactionWithSplits, payerName:String, onClick: (TransactionWithSplits) -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    val transaction = transactionWithSplits.transaction
    val splitDescription = when (transaction.splitType) {
        SplitType.EQUAL_SELECTED -> "Equally (selected)"
        SplitType.EQUAL -> "Split equally"
        SplitType.CUSTOM -> "Custom split"
        SplitType.PERCENT -> "Split by %"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .clickable {
                onClick(transactionWithSplits)
            }
            .padding(6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colorScheme.secondaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = getCategoryIcon(transaction.description),
                        contentDescription = null,
                        tint = colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = transaction.description,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = formatTime(transaction.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "Paid by ${payerName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Column (
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = formatCurrency(transaction.totalAmount),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )
            Text(
                splitDescription,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )
        }
    }
}

// Helper function to get category icon based on description
fun getCategoryIcon(description: String): ImageVector {
    return when {
        description.contains("hotel", ignoreCase = true) -> Icons.Rounded.Hotel
        description.contains("food", ignoreCase = true) ||
                description.contains("dinner", ignoreCase = true) ||
                description.contains("lunch", ignoreCase = true) ||
                description.contains("restaurant", ignoreCase = true) -> Icons.Rounded.Restaurant
        description.contains("transport", ignoreCase = true) ||
                description.contains("taxi", ignoreCase = true) ||
                description.contains("uber", ignoreCase = true) -> Icons.Rounded.DirectionsCar
        description.contains("flight", ignoreCase = true) ||
                description.contains("plane", ignoreCase = true) -> Icons.Rounded.Flight
        description.contains("train", ignoreCase = true) -> Icons.Rounded.Train
        description.contains("shopping", ignoreCase = true) -> Icons.Rounded.ShoppingBag
        description.contains("activity", ignoreCase = true) ||
                description.contains("tour", ignoreCase = true) -> Icons.Rounded.LocalActivity
        else -> Icons.Rounded.Receipt
    }
}
