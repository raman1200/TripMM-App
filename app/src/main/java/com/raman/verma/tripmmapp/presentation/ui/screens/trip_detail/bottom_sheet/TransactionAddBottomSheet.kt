package com.raman.verma.tripmmapp.presentation.ui.screens.trip_detail.bottom_sheet

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raman.verma.tripmmapp.data.models.MemberData
import com.raman.verma.tripmmapp.data.models.SplitType
import com.raman.verma.tripmmapp.presentation.ui.theme.TripExpenseColors
import com.raman.verma.tripmmapp.presentation.ui.theme.TripMMAppTheme
import kotlinx.coroutines.delay
import kotlin.math.abs


@Preview(showBackground = true, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewAddTransactionBottomSheet() {
    TripMMAppTheme {
        val members = List(5) { index ->
            MemberData(
                id = index.toLong(),
                name = "Member $index",
                email = "member$index@example.com",
                phone = "",
                tripId = 0
            )
        }

        AddTransactionBottomSheet(
            members = members,
            onDismiss = {},
        )
    }
}
//data class CategoryItem(
//    val emoji: String,
//    val name: String,
//    val color: Color
//)

//    val categories = listOf(
//        CategoryItem("🍽️", "Food", TripExpenseColors.Purple100),
//        CategoryItem("🚗", "Transport", TripExpenseColors.Blue100),
//        CategoryItem("🏨", "Stay", TripExpenseColors.Emerald100),
//        CategoryItem("🎭", "Activities", TripExpenseColors.Purple100),
//        CategoryItem("🛍️", "Shopping", TripExpenseColors.Blue100),
//        CategoryItem("💊", "Health", TripExpenseColors.Emerald100),
//        CategoryItem("📱", "Other", TripExpenseColors.Gray200)
//    )
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun AddTransactionBottomSheet(
//    members: List<MemberData>,
//    onDismiss: () -> Unit = {},
//) {
//    var amount by remember { mutableStateOf("") }
//    var description by remember { mutableStateOf("") }
//    var selectedPayer by remember { mutableStateOf(members.firstOrNull()?.id ?: "") }
//    var showPayerMenu by remember { mutableStateOf(false) }
//    val sheetState = rememberModalBottomSheetState()
//
//    ModalBottomSheet(
//        onDismissRequest = onDismiss,
//        sheetState = sheetState,
//        containerColor = Color.White,
//        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
//        dragHandle = { DragHandle() }
//    ) {
//        Column(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(horizontal = 24.dp, vertical = 16.dp),
//            verticalArrangement = Arrangement.spacedBy(16.dp)
//        ) {
//            // Header with gradient accent
//            Column(
//                modifier = Modifier
//                    .fillMaxWidth()
//            ) {
//                Text(
//                    text = "Add Expense",
//                    fontSize = 24.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = TripExpenseColors.Gray800
//                )
//                Text(
//                    text = "Track your spending",
//                    fontSize = 14.sp,
//                    color = TripExpenseColors.Gray500,
//                    modifier = Modifier.padding(top = 2.dp)
//                )
//            }
//
//            Column(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .verticalScroll(rememberScrollState()),
//                verticalArrangement = Arrangement.spacedBy(24.dp)
//            ) {
//                // description section
//                Column {
//                    Text(
//                        text = "Description",
//                        fontSize = 13.sp,
//                        fontWeight = FontWeight.SemiBold,
//                        color = TripExpenseColors.Gray600,
//                        letterSpacing = 0.5.sp
//                    )
//                    Spacer(modifier = Modifier.height(8.dp))
//
//                    OutlinedTextField(
//                        value = description,
//                        onValueChange = { description = it },
//                        modifier = Modifier.fillMaxWidth(),
//                        placeholder = {
//                            Text(
//                                "What did you spend on?",
//                                color = TripExpenseColors.Gray400
//                            )
//                        },
//                        leadingIcon = {
//                            Icon(
//                                Icons.Default.Description,
//                                contentDescription = null,
//                                tint = TripExpenseColors.Gray400,
//                                modifier = Modifier.size(20.dp)
//                            )
//                        },
//                        textStyle = LocalTextStyle.current.copy(
//                            fontSize = 16.sp,
//                            color = TripExpenseColors.Gray800
//                        ),
//                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
//                        shape = RoundedCornerShape(16.dp),
//                        colors = OutlinedTextFieldDefaults.colors(
//                            focusedBorderColor = TripExpenseColors.Purple600,
//                            unfocusedBorderColor = TripExpenseColors.Gray200,
//                            focusedContainerColor = TripExpenseColors.Purple600.copy(alpha = 0.05f),
//                            unfocusedContainerColor = TripExpenseColors.Gray50
//                        )
//                    )
//                }
//                // Amount Input and Paid By
//                Row(
//                    horizontalArrangement = Arrangement.spacedBy(10.dp),
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    // Paid By Selection
//                    Column(
//                        modifier = Modifier.weight(1f)
//                    ) {
//                        Text(
//                            text = "Paid By",
//                            fontSize = 13.sp,
//                            fontWeight = FontWeight.SemiBold,
//                            color = TripExpenseColors.Gray600,
//                            letterSpacing = 0.5.sp
//                        )
//                        Spacer(modifier = Modifier.height(8.dp))
//
//                        Card(
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .clickable { showPayerMenu = !showPayerMenu },
//                            shape = RoundedCornerShape(16.dp),
//                            colors = CardDefaults.cardColors(
//                                containerColor = TripExpenseColors.Gray50
//                            ),
//                            border = BorderStroke(1.dp, TripExpenseColors.Gray200)
//                        ) {
//                            Row(
//                                modifier = Modifier
//                                    .fillMaxWidth()
//                                    .padding(16.dp),
//                                horizontalArrangement = Arrangement.SpaceBetween,
//                                verticalAlignment = Alignment.CenterVertically
//                            ) {
//                                Row(
//                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
//                                    verticalAlignment = Alignment.CenterVertically
//                                ) {
//                                    val selectedMember = members.find { it.id == selectedPayer }
//                                    Box(
//                                        modifier = Modifier
//                                            .size(40.dp)
//                                            .clip(CircleShape)
//                                            .background(
//                                                Brush.linearGradient(
//                                                    colors = listOf(
//                                                        TripExpenseColors.Purple600,
//                                                        TripExpenseColors.Blue700
//                                                    )
//                                                )
//                                            ),
//                                        contentAlignment = Alignment.Center
//                                    ) {
//                                        Text(
//                                            text = selectedMember?.name?.first()?.toString()
//                                                ?.uppercase() ?: "?",
//                                            fontSize = 18.sp,
//                                            fontWeight = FontWeight.Bold,
//                                            color = Color.White
//                                        )
//                                    }
//                                    Text(
//                                        text = selectedMember?.name ?: "Select payer",
//                                        fontSize = 16.sp,
//                                        fontWeight = FontWeight.Medium,
//                                        color = TripExpenseColors.Gray800
//                                    )
//                                }
//                                Icon(
//                                    Icons.Default.ExpandMore,
//                                    contentDescription = null,
//                                    tint = TripExpenseColors.Gray500,
//                                    modifier = Modifier.size(20.dp)
//                                )
//                            }
//                        }
//
//                        DropdownMenu(
//                            expanded = showPayerMenu,
//                            onDismissRequest = { showPayerMenu = false },
//                            modifier = Modifier
//                                .fillMaxWidth(0.5f)
//                                .background(Color.White, RoundedCornerShape(16.dp))
//                        ) {
//                            members.forEach { member ->
//                                DropdownMenuItem(
//                                    text = {
//                                        Row(
//                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
//                                            verticalAlignment = Alignment.CenterVertically
//                                        ) {
//                                            Box(
//                                                modifier = Modifier
//                                                    .size(32.dp)
//                                                    .clip(CircleShape)
//                                                    .background(
//                                                        Brush.linearGradient(
//                                                            colors = listOf(
//                                                                TripExpenseColors.Purple600,
//                                                                TripExpenseColors.Blue700
//                                                            )
//                                                        )
//                                                    ),
//                                                contentAlignment = Alignment.Center
//                                            ) {
//                                                Text(
//                                                    text = member.name.first().toString()
//                                                        .uppercase(),
//                                                    fontSize = 14.sp,
//                                                    fontWeight = FontWeight.Bold,
//                                                    color = Color.White
//                                                )
//                                            }
//                                            Text(
//                                                text = member.name,
//                                                fontSize = 15.sp,
//                                                color = TripExpenseColors.Gray800
//                                            )
//                                        }
//                                    },
//                                    onClick = {
//                                        selectedPayer = member.id
//                                        showPayerMenu = false
//                                    }
//                                )
//                            }
//                        }
//                    }
//                    // Amount Input - Featured
//                    Column(
//                        modifier = Modifier.weight(1f)
//                    ) {
//                        Text(
//                            text = "Amount",
//                            fontSize = 13.sp,
//                            fontWeight = FontWeight.SemiBold,
//                            color = TripExpenseColors.Gray600,
//                            letterSpacing = 0.5.sp
//                        )
//                        Spacer(modifier = Modifier.height(8.dp))
//                        OutlinedTextField(
//                            value = amount,
//                            onValueChange = {
//                                if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
//                                    amount = it
//                                }
//                            },
//                            modifier = Modifier.fillMaxWidth(),
//                            placeholder = { Text("0.00", color = TripExpenseColors.Gray400) },
//                            leadingIcon = {
//                                Text(
//                                    "₹",
//                                    fontSize = 24.sp,
//                                    fontWeight = FontWeight.Bold,
//                                    color = TripExpenseColors.Purple600
//                                )
//                            },
//                            textStyle = LocalTextStyle.current.copy(
//                                fontSize = 24.sp,
//                                fontWeight = FontWeight.Bold,
//                                color = TripExpenseColors.Gray800
//                            ),
//                            keyboardOptions = KeyboardOptions(
//                                keyboardType = KeyboardType.Decimal,
//                                imeAction = ImeAction.Done
//                            ),
//                            shape = RoundedCornerShape(16.dp),
//                            colors = OutlinedTextFieldDefaults.colors(
//                                focusedBorderColor = TripExpenseColors.Purple600,
//                                unfocusedBorderColor = TripExpenseColors.Gray200,
//                                focusedContainerColor = TripExpenseColors.Purple600.copy(alpha = 0.05f),
//                                unfocusedContainerColor = TripExpenseColors.Gray50
//                            ),
//                            singleLine = true
//                        )
//                    }
//                }
//                SplitSection(members = members)
//            }
//            // Action Buttons
//            HorizontalDivider()
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth(),
//                horizontalArrangement = Arrangement.spacedBy(12.dp)
//            ) {
//                OutlinedButton(
//                    onClick = onDismiss,
//                    modifier = Modifier
//                        .weight(1f)
//                        .height(56.dp),
//                    shape = RoundedCornerShape(16.dp),
//                    border = BorderStroke(1.5.dp, TripExpenseColors.Gray300),
//                    colors = ButtonDefaults.outlinedButtonColors(
//                        contentColor = TripExpenseColors.Gray700
//                    )
//                ) {
//                    Text(
//                        "Cancel",
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.SemiBold
//                    )
//                }
//
//                Button(
//                    onClick = {
//                        // todo : save the transaction in db
//                        onDismiss()
//                    },
//                    enabled = amount.isNotEmpty() && description.isNotEmpty(),
//                    modifier = Modifier
//                        .weight(1f)
//                        .height(56.dp),
//                    shape = RoundedCornerShape(16.dp),
//                    colors = ButtonDefaults.buttonColors(
//                        containerColor = TripExpenseColors.Purple600,
//                        contentColor = Color.White
//                    ),
//                    elevation = ButtonDefaults.buttonElevation(
//                        defaultElevation = 4.dp,
//                        pressedElevation = 8.dp
//                    )
//                ) {
//                    Text(
//                        "Add Expense",
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.Bold
//                    )
//                }
//            }
//        }
//    }
//}
@Composable
fun DragHandle() {
    Surface(
        modifier = Modifier.padding(vertical = 12.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 48.dp, height = 4.dp)
                .background(MaterialTheme.colorScheme.primary.copy(.4f))
        )
    }
}

fun isSplitValid(
    splitType: SplitType,
    totalAmount: Double,
    selectedMembers: Set<Long>,
    customSplits: Map<Long, Double>
): Boolean {
    return when (splitType) {
        SplitType.CUSTOM -> {
            selectedMembers.isNotEmpty() &&
                    customSplits.values.all { it > 0 } &&
                    abs(customSplits.values.sum() - totalAmount) < 0.01 // Use epsilon for double comparison
        }

        SplitType.PERCENT -> {
            selectedMembers.isNotEmpty() &&
                    customSplits.values.all { it >= 0 } &&
                    abs(customSplits.values.sum() - 100.0) < 0.01 // Use epsilon
        }

        SplitType.EQUAL_SELECTED -> selectedMembers.isNotEmpty() // ✅ Need to check members selected
        SplitType.EQUAL -> true
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionBottomSheet(
    members: List<MemberData>,
    onDismiss: () -> Unit = {},
    onAddTransaction: (String, Double, Long, SplitType, Map<Long, Double>) -> Unit = { _, _, _, _, _ -> }
) {
    val colorScheme = MaterialTheme.colorScheme
    var description by remember { mutableStateOf("") }
    var amount by remember { mutableDoubleStateOf(0.0) }
    var selectedPayer by remember { mutableLongStateOf(members.firstOrNull()?.id ?: -1L) }
    var showPayerMenu by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    var splitType by remember { mutableStateOf(SplitType.EQUAL) }
    var selectedMembers by remember { mutableStateOf<Set<Long>>(emptySet()) }
    val customSplits = remember { mutableStateMapOf<Long, Double>() }
    var isSplitVisible by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    val windowInfo = LocalWindowInfo.current
    val screenHeight = with(LocalDensity.current) { windowInfo.containerSize.height.toDp() }

    val isValid = description.isNotBlank() &&
            amount > 0 &&
            selectedPayer != -1L &&
            isSplitValid(splitType, amount, selectedMembers, customSplits)

    LaunchedEffect(isSplitVisible) {
        if (isSplitVisible) {
            delay(150)
            listState.animateScrollToItem(listState.layoutInfo.totalItemsCount - 1)
        }
    }

    ModalBottomSheet(
        sheetState = sheetState,
        onDismissRequest = onDismiss,
        containerColor = colorScheme.surfaceContainer,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { DragHandle() }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Column {
                Text(
                    "Add Expense",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.primary //TripExpenseColors.Gray800
                )
                Text(
                    "Record your transaction details",
                    fontSize = 14.sp,
                    color = colorScheme.secondary ///TripExpenseColors.Gray500
                )
                HorizontalDivider(
                    thickness = 1.dp,
                    color = colorScheme.outlineVariant, //TripExpenseColors.Gray200
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = screenHeight * 0.7f),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                item {
                    TransactionTextField(
                        modifier = Modifier.fillMaxWidth(),
                        label = "Description",
                        value = description,
                        onValueChange = { description = it },
                        leadingIcon = Icons.Default.Description,
                        placeholder = "What did you spend on?"
                    )
                }

                item {
                    TransactionTextField(
                        modifier = Modifier.fillMaxWidth(),
                        label = "Amount",
                        value = amount.toString(),
                        onValueChange = {
                            if (it.isNotEmpty() || it.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                                val typedValue = it.toDoubleOrNull() ?: 0.0
                                amount = typedValue

                                if (splitType == SplitType.CUSTOM || splitType == SplitType.EQUAL_SELECTED) {
                                    val equalAmount = if (selectedMembers.isNotEmpty()) {
                                        typedValue / selectedMembers.size
                                    } else 0.0
                                    selectedMembers.forEach { id ->
                                        customSplits[id] = equalAmount
                                    }
                                }

                                if (splitType == SplitType.PERCENT && selectedMembers.isNotEmpty()) {
                                    val equalPercent = 100.0 / selectedMembers.size
                                    selectedMembers.forEach { id ->
                                        customSplits[id] = equalPercent
                                    }
                                }
                            }
                        },
                        leadingSymbol = "₹",
                        keyboardType = KeyboardType.Decimal,
                        placeholder = "0.00"
                    )
                }

                item {
                    PayerSelector(
                        members = members,
                        selectedPayer = selectedPayer,
                        onPayerSelected = { selectedPayer = it },
                        showMenu = showPayerMenu,
                        onMenuToggle = { showPayerMenu = !showPayerMenu }
                    )
                }

                item {
                    SplitTypeSection(
                        members = members,
                        totalAmount = amount,
                        splitType = splitType,
                        onSplitTypeChange = { splitType = it },
                        selectedMembers = selectedMembers,
                        onMemberSelectionChange = { selectedMembers = it },
                        customSplits = customSplits,
                        onCustomSplitChange = { id, value ->
                            customSplits[id] = value
                        },
                        onVisibleChange = { visible ->
                            isSplitVisible = visible
                        }
                    )
                }
            }
            Column {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = TripExpenseColors.Gray200,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, TripExpenseColors.Gray300),
//                        colors = ButtonDefaults.outlinedButtonColors(
//                            contentColor = TripExpenseColors.Gray700
//                        )
                    ) {
                        Text("Cancel", fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            if (splitType == SplitType.EQUAL_SELECTED && selectedMembers.size == members.size)
                                splitType = SplitType.EQUAL

                            onAddTransaction(
                                description,
                                amount,
                                selectedPayer,
                                splitType,
                                customSplits
                            )
                            onDismiss()
                        },
                        enabled = isValid,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
//                        colors = ButtonDefaults.buttonColors(containerColor = TripExpenseColors.Purple600)
                    ) {
                        Text("Add Expense", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/** Transaction Input Field **/
@Composable
fun TransactionTextField(
    modifier: Modifier = Modifier,
    label: String = "",
    value: String,
    onValueChange: (String) -> Unit,
    leadingIcon: ImageVector? = null,
    leadingSymbol: String? = null,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val colorScheme = MaterialTheme.colorScheme
    Column {
        if (label.isNotEmpty()) {
            Text(
                label,
                fontSize = 13.sp,
                color = colorScheme.onSecondaryContainer, //TripExpenseColors.Gray600,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    placeholder,
                    color = colorScheme.onSurface /*TripExpenseColors.Gray400*/
                )
            },
            leadingIcon = {
                when {
                    leadingSymbol != null -> Text(
                        leadingSymbol,
                        color = colorScheme.primary,//TripExpenseColors.Purple600,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    leadingIcon != null -> Icon(
                        leadingIcon, null, tint = colorScheme.primary // TripExpenseColors.Gray400
                    )
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = ImeAction.Next
            ),
            shape = RoundedCornerShape(16.dp),
//            colors = OutlinedTextFieldDefaults.colors(
//                focusedBorderColor = TripExpenseColors.Purple600,
//                unfocusedBorderColor = TripExpenseColors.Gray200,
//                focusedContainerColor = TripExpenseColors.Purple600.copy(alpha = 0.05f),
//                unfocusedContainerColor = TripExpenseColors.Gray50
//            ),
            modifier = modifier
        )
    }
}

/** Payer Selection Section **/
@Composable
fun PayerSelector(
    members: List<MemberData>,
    selectedPayer: Long,
    onPayerSelected: (Long) -> Unit,
    showMenu: Boolean,
    onMenuToggle: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val density = LocalDensity.current
    Column {
        Text(
            "Paid By",
            fontSize = 13.sp,
            color = colorScheme.onSecondaryContainer, //TripExpenseColors.Gray600,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        val payer = members.find { it.id == selectedPayer }
        var cardWidth by remember { mutableStateOf(0.dp) }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    cardWidth = with(density) { coordinates.size.width.toDp() }
                }
                .clickable { onMenuToggle() },
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, colorScheme.outline /*TripExpenseColors.Gray200*/),
            colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerHigh /*TripExpenseColors.Gray50*/)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    payer?.name ?: "Select payer",
                    fontSize = 16.sp,
                    color = colorScheme.onSurface, //TripExpenseColors.Gray800,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    Icons.Default.ExpandMore,
                    null,
                    tint = colorScheme.outline/*TripExpenseColors.Gray500*/
                )
            }
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = onMenuToggle,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .width(cardWidth)
                .background(colorScheme.surfaceContainer, RoundedCornerShape(16.dp))
        ) {
            members.forEach { member ->
                DropdownMenuItem(
                    text = { Text(member.name) },
                    onClick = {
                        onPayerSelected(member.id)
                        onMenuToggle()
                    }
                )
            }
        }
    }
}

/** Split Section **/
@Composable
fun SplitTypeSection(
    members: List<MemberData>,
    totalAmount: Double,
    splitType: SplitType,
    onSplitTypeChange: (SplitType) -> Unit,
    selectedMembers: Set<Long>,
    onMemberSelectionChange: (Set<Long>) -> Unit,
    customSplits: MutableMap<Long, Double>,
    onCustomSplitChange: (Long, Double) -> Unit,
    onVisibleChange: (Boolean) -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme
    // Track if custom split is enabled
    val isCustomSplitEnabled = splitType != SplitType.EQUAL
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        // Header with Toggle Switch
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Custom Split Type",
                    fontSize = 13.sp,
                    color = colorScheme.primary,//TripExpenseColors.Gray600,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    if (isCustomSplitEnabled) "Custom split enabled" else "Split equally among all members",
                    fontSize = 11.sp,
                    color = colorScheme.secondary//TripExpenseColors.Gray500
                )
            }

            Switch(
                checked = isCustomSplitEnabled,
                onCheckedChange = { enabled ->
                    if (enabled) {
                        // When enabling, default to Equal Selected
                        onSplitTypeChange(SplitType.EQUAL_SELECTED)
                        // Pre-select all members
                        onMemberSelectionChange(members.map { it.id }.toSet())
                        // initially set equal amount for each member
                        val equalAmount = if (members.isNotEmpty()) {
                            totalAmount / members.size
                        } else 0.0
                        members.forEach { member ->
                            customSplits[member.id] = equalAmount
                        }
                    } else {
                        // When disabling, revert to Equal All
                        onSplitTypeChange(SplitType.EQUAL)
                        onMemberSelectionChange(emptySet())
                        customSplits.clear()
                    }
                },
//                colors = SwitchDefaults.colors(
//                    checkedThumbColor = Color.White,
//                    checkedTrackColor = TripExpenseColors.Purple600,
//                    uncheckedThumbColor = Color.White,
//                    uncheckedTrackColor = TripExpenseColors.Gray300
//                )
            )
        }

        // Custom Split Options
        AnimatedVisibility(
            visible = isCustomSplitEnabled,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column {
                Spacer(Modifier.height(12.dp))

                // Split Type Options
                Text(
                    "Split Method",
                    fontSize = 12.sp,
                    color = colorScheme.onSurface,//TripExpenseColors.Gray600,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SplitOptionChip(
                        label = "Equal Selected",
                        selected = splitType == SplitType.EQUAL_SELECTED,
                        onClick = {
                            onSplitTypeChange(SplitType.EQUAL_SELECTED)
                            val equalAmount = if (selectedMembers.isNotEmpty()) {
                                totalAmount / selectedMembers.size
                            } else 0.0
                            selectedMembers.forEach { id ->
                                customSplits[id] = equalAmount
                            }
                        }
                    )
                    SplitOptionChip(
                        label = "Percentage",
                        selected = splitType == SplitType.PERCENT,
                        onClick = {
                            onSplitTypeChange(SplitType.PERCENT)
                            // Initialize with equal percentages
                            val equalPercent = if (selectedMembers.isNotEmpty()) {
                                100.0 / selectedMembers.size
                            } else 0.0
                            selectedMembers.forEach { id ->
                                customSplits[id] = equalPercent
                            }
                        }
                    )
                    SplitOptionChip(
                        label = "Custom Amount",
                        selected = splitType == SplitType.CUSTOM,
                        onClick = {
                            onSplitTypeChange(SplitType.CUSTOM)
                            // Initialize with equal percentages
                            val equalAmount = if (selectedMembers.isNotEmpty()) {
                                totalAmount / selectedMembers.size
                            } else 0.0
                            selectedMembers.forEach { id ->
                                customSplits[id] = equalAmount
                            }
                        }
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Member Selection
                Text(
                    "Select Members",
                    fontSize = 12.sp,
                    color = colorScheme.onSurface, //TripExpenseColors.Gray600,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    members.forEach { member ->
                        val selected = selectedMembers.contains(member.id)
                        FilterChip(
                            selected = selected,
                            onClick = {
                                val newSelection = if (selected) {
                                    selectedMembers - member.id
                                } else {
                                    selectedMembers + member.id
                                }

                                onMemberSelectionChange(newSelection)

                                if (newSelection.isNotEmpty()) {
                                    val updatedSplits = mutableMapOf<Long, Double>()
                                    when (splitType) {
                                        SplitType.PERCENT -> {
                                            val equalPercent = 100.0 / newSelection.size
                                            newSelection.forEach { id ->
                                                updatedSplits[id] = equalPercent
                                            }
                                        }

                                        SplitType.CUSTOM, SplitType.EQUAL_SELECTED -> {
                                            if (totalAmount > 0) {
                                                val equalAmount = totalAmount / newSelection.size
                                                newSelection.forEach { id ->
                                                    updatedSplits[id] = equalAmount
                                                }
                                            }
                                        }

                                        else -> {}
                                    }
                                    customSplits.clear()
                                    customSplits.putAll(updatedSplits)
                                }
                            },
                            label = { Text(member.name.split(" ").first()) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colorScheme.primary,//TripExpenseColors.Purple600,
                                selectedLabelColor = colorScheme.onPrimary, //Color.White,
                                labelColor = colorScheme.onSurface//TripExpenseColors.Gray700
                            )
                        )
                    }
                }

                // Custom Amount/Percentage Inputs
                AnimatedVisibility(
                    visible = (splitType == SplitType.PERCENT || splitType == SplitType.CUSTOM) && selectedMembers.isNotEmpty(),
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    LaunchedEffect(isCustomSplitEnabled) {
                        onVisibleChange(isCustomSplitEnabled)
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 18.dp),
                        colors = CardDefaults.cardColors(containerColor = colorScheme.secondaryContainer/*TripExpenseColors.Gray50*/),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {

                            // Header Row: Title + Total
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (splitType == SplitType.PERCENT) "Split Percentage" else "Split Amount",
                                    fontSize = 14.sp,
                                    color = colorScheme.onSurface, //TripExpenseColors.Gray700,
                                    fontWeight = FontWeight.SemiBold
                                )

                                if (splitType == SplitType.PERCENT || splitType == SplitType.CUSTOM) {
                                    val total = customSplits.values.sum()
                                    Text(
                                        text = if (splitType == SplitType.PERCENT) "Total: ${
                                            String.format(
                                                "%.2f",
                                                total
                                            )
                                        } %" else "Total: ₹ ${String.format("%.2f", total)}  ",
                                        fontSize = 12.sp,
                                        color = if ((splitType == SplitType.PERCENT && total == 100.0) || (splitType == SplitType.CUSTOM && total == totalAmount)) colorScheme.primary else colorScheme.error,//TripExpenseColors.Purple600 else Color.Red,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(
                                color = colorScheme.outlineVariant, /*TripExpenseColors.Gray200*/
                                thickness = 1.dp,
                            )

                            // Inputs for each selected member
                            selectedMembers.forEach { id ->
                                val member = members.find { it.id == id }
                                member?.let {

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Member Name
                                        Text(
                                            text = member.name,
                                            fontSize = 14.sp,
                                            color = colorScheme.onSurface, //TripExpenseColors.Gray800,
                                            fontWeight = FontWeight.Normal,
                                            modifier = Modifier.weight(1f)
                                        )

                                        // Input Field
                                        TransactionTextField(
                                            modifier = Modifier.fillMaxWidth(.4f),
                                            value = customSplits[id]?.let {
                                                if (splitType == SplitType.PERCENT) {
                                                    String.format("%.2f", it)
                                                } else {
                                                    if (it == 0.0) "" else it.toString()
                                                }
                                            } ?: "",
                                            onValueChange = { input ->
                                                val value = input.toDoubleOrNull() ?: 0.0
                                                if ((splitType == SplitType.PERCENT && value in 0.0..100.0) || splitType == SplitType.CUSTOM || input.isEmpty()) {
                                                    onCustomSplitChange(id, value)
                                                }
                                            },
                                            leadingSymbol = if (splitType == SplitType.PERCENT) "%" else "₹",
                                            keyboardType = KeyboardType.Decimal,
                                            placeholder = "0.00"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Split Option Chip **/
@Composable
private fun SplitOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                label,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = colorScheme.primary,//TripExpenseColors.Purple600,
            selectedLabelColor = colorScheme.onPrimary, //Color.White,
            labelColor = colorScheme.onSurface//TripExpenseColors.Gray700,
        ),
        border = FilterChipDefaults.filterChipBorder(
            borderColor = if (selected) colorScheme.primary else colorScheme.onSurface,//TripExpenseColors.Purple600 else TripExpenseColors.Gray300,
            selectedBorderColor = colorScheme.primary, //TripExpenseColors.Purple600,
            borderWidth = 1.dp,
            enabled = true,
            selected = selected
        )
    )
}
