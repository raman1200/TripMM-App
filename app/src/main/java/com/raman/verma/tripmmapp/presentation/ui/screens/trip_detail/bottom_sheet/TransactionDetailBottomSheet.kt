package com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.bottom_sheet

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallSplit
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PeopleAlt
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raman.verma.tripmmapp.data.models.MemberData
import com.raman.verma.tripmmapp.data.models.TransactionData
import com.raman.verma.tripmmapp.data.models.TransactionSplit
import com.raman.verma.tripmmapp.data.models.TransactionWithSplits
import com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.common.getCategoryIcon
import com.raman.verma.tripmmapp.utils.formatCurrency
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.absoluteValue

// ─── Avatar accent colors (purely decorative, not semantic) ───────────────────
private val AvatarColors = listOf(
    Color(0xFF6C7EF7), Color(0xFF2ED47A), Color(0xFFF5A623),
    Color(0xFFFF6B9D), Color(0xFF54C5EB), Color(0xFFAF7EF7)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailBottomSheet(
    transactionWithSplits: TransactionWithSplits,
    members: List<MemberData>,
    onDismiss: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 14.dp, bottom = 8.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
            )
        },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        tonalElevation = 0.dp,
    ) {
        TransactionDetailContent(
            data = transactionWithSplits,
            members = members,
            onEdit = onEdit,
            onDelete = onDelete,
        )
    }
}

// ─── Content ───────────────────────────────────────────────────────────────────

@Composable
private fun TransactionDetailContent(
    data: TransactionWithSplits,
    members: List<MemberData>,
    onEdit: (() -> Unit)?,
    onDelete: (() -> Unit)?,
) {
    val tx = data.transaction
    val payerName = members.find { it.id == data.transaction.payerId }?.name ?:"Unknown"

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {

        // ── Hero header ──────────────────────────────────────────────────────
        item {
            HeroHeader(tx = tx, payerName = payerName)
        }

        // ── Meta strip ──────────────────────────────────────────────────────
        item {
            MetaStrip(tx = tx)
            Spacer(Modifier.height(20.dp))
        }

        // ── Section label ────────────────────────────────────────────────────
        item {
            SectionLabel(
                icon = Icons.Rounded.PeopleAlt,
                title = "Split Breakdown",
                subtitle = "${data.splits.size} people"
            )
            Spacer(Modifier.height(12.dp))
        }

        // ── Split rows ───────────────────────────────────────────────────────
        itemsIndexed(data.splits) { index, split ->
            val memberName = members.find { it.id == split.memberId }?.name ?: "Unknown"
            SplitRow(
                split = split,
                totalAmount = tx.totalAmount,
                memberName = memberName,
                isPayer = split.memberId == tx.payerId,
                colorIndex = index,
            )
            if (index < data.splits.lastIndex) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }

//        // ── Total summary ────────────────────────────────────────────────────
//        item {
//            Spacer(Modifier.height(20.dp))
//            TotalSummaryCard(tx = tx, splits = data.splits)
//            Spacer(Modifier.height(24.dp))
//        }

        // ── Action buttons ───────────────────────────────────────────────────
        if (onEdit != null || onDelete != null) {
            item {
                Spacer(Modifier.height(24.dp))
                ActionRow(onEdit = onEdit, onDelete = onDelete)
            }
        }
    }
}

// ─── Hero Header ──────────────────────────────────────────────────────────────

@Composable
private fun HeroHeader(tx: TransactionData, payerName: String) {
    val primary = MaterialTheme.colorScheme.primary

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(primary.copy(alpha = 0.10f), Color.Transparent),
                        center = Offset(size.width / 2, 0f),
                        radius = size.width * 0.7f
                    ),
                    radius = size.width * 0.7f,
                    center = Offset(size.width / 2, 0f)
                )
            }
            .padding(horizontal = 24.dp)
            .padding(top = 8.dp, bottom = 20.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {

            // Category icon circle
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getCategoryIcon(tx.description),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            // Description
            Text(
                text = tx.description,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                letterSpacing = (-0.3).sp,
                style = MaterialTheme.typography.headlineSmall,
            )

            Spacer(Modifier.height(8.dp))

            // Amount — hero element
            Text(
                text = formatCurrency(tx.totalAmount),
                color = MaterialTheme.colorScheme.primary,
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-1).sp,
            )

            Spacer(Modifier.height(10.dp))

            // Payer badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Icon(
                    Icons.Rounded.AccountCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Paid by ",
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f),
                    fontSize = 13.sp,
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = payerName,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

// ─── Meta Strip ───────────────────────────────────────────────────────────────

@Composable
private fun MetaStrip(tx: TransactionData) {
    val date = remember(tx.createdAt) {
        SimpleDateFormat("MMM dd, yyyy  •  hh:mm a", Locale.getDefault())
            .format(Date(tx.createdAt))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        MetaChip(
            icon = Icons.Rounded.CalendarToday,
            label = date,
            modifier = Modifier.weight(1f)
        )
        MetaChip(
            icon = Icons.AutoMirrored.Rounded.CallSplit,
            label = tx.splitType.name.lowercase()
                .replaceFirstChar { it.uppercase() } + " split",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MetaChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(7.dp))
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

// ─── Section Label ────────────────────────────────────────────────────────────

@Composable
private fun SectionLabel(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 20.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.titleSmall,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = subtitle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun SplitRow(
    split: TransactionSplit,
    memberName: String,
    totalAmount: Double,
    isPayer: Boolean,
    colorIndex: Int,
) {
    val avatarColor = AvatarColors[colorIndex % AvatarColors.size]
    val sharePercent = if (totalAmount > 0) (split.shareAmount / totalAmount * 100).toInt() else 0
    val tertiary = MaterialTheme.colorScheme.tertiary
    val error = MaterialTheme.colorScheme.error

    val barAnim by animateFloatAsState(
        targetValue = (split.shareAmount / totalAmount).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "bar"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {

            // Avatar
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(avatarColor.copy(alpha = 0.15f))
                    .border(1.5.dp, avatarColor.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = memberName.first().uppercase(),
                    color = avatarColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(Modifier.width(12.dp))

            // Name + payer badge
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = memberName,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleSmall,
                    )
                    if (isPayer) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.tertiaryContainer)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Paid",
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                            )
                        }
                    }
                }
                Text(
                    text = "$sharePercent% of total",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            // Amount
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatCurrency(split.shareAmount),
                    color = if (isPayer) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = if (isPayer) "lent" else "owes",
                    color = if (isPayer) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f)
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }

        // Progress bar
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(barAnim)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(avatarColor.copy(alpha = 0.8f), avatarColor)
                        )
                    )
            )
        }
    }
}

@Composable
private fun TotalSummaryCard(tx: TransactionData, splits: List<TransactionSplit>) {
    val totalSplit = splits.sumOf { it.shareAmount }
    val diff = (tx.totalAmount - totalSplit).absoluteValue
    val isBalanced = diff < 0.01
    val borderColor = if (isBalanced)
        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)
    else
        MaterialTheme.colorScheme.error.copy(alpha = 0.35f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Total amount",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                formatCurrency(tx.totalAmount),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleSmall,
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Sum of splits",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                formatCurrency(totalSplit),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleSmall,
            )
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (isBalanced) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = if (isBalanced) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isBalanced) "Balanced" else "Unbalanced",
                    color = if (isBalanced) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            if (!isBalanced) {
                Text(
                    text = "Δ ${formatCurrency(diff)}",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

// ─── Action Row ───────────────────────────────────────────────────────────────

@Composable
private fun ActionRow(
    onEdit: (() -> Unit)?,
    onDelete: (() -> Unit)?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (onEdit != null) {
            OutlinedButton(
                onClick = onEdit,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "Edit",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        if (onDelete != null) {
            OutlinedButton(
                onClick = onDelete,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "Delete",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}