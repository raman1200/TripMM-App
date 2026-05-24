package com.raman.verma.tripmmapp.presentation.ui.screens.home.add_trip

import android.util.Patterns
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.raman.verma.tripmmapp.data.models.MemberData
import com.raman.verma.tripmmapp.data.models.TripData
import com.raman.verma.tripmmapp.data.models.TripWithMembers
import com.raman.verma.tripmmapp.presentation.ui.screens.home.TripViewModel
import com.raman.verma.tripmmapp.presentation.ui.theme.TripExpenseColors
import com.raman.verma.tripmmapp.presentation.ui.theme.TripMMAppTheme
import com.raman.verma.tripmmapp.presentation.ui.theme.diagonalGradient
import com.raman.verma.tripmmapp.utils.formatDate

// Form validation state for individual fields
data class FieldErrors(
    val tripNameError: String? = null,
    val memberErrors: Map<Long, MemberFieldErrors> = emptyMap()
)

data class MemberFieldErrors(
    val nameError: String? = null,
    val emailError: String? = null,
    val phoneError: String? = null
)

data class TripFormState(
    val tripName: String = "",
    val startDate: Long = System.currentTimeMillis(),
    val endDate: Long? = null,
    val hasEndDate: Boolean = false,
    val members: List<MemberData> = listOf(
        MemberData(name = "", email = "", phone = "", tripId = 0)
    ),
    val fieldErrors: FieldErrors = FieldErrors(),
    val expandedMemberIndex: Int = 0,
    val isLoading: Boolean = false
)

@Preview(showBackground = true)
@Composable
fun PreviewAddTripScreen() {
    TripMMAppTheme {
        AddTripScreen()
    }
}

@Composable
fun AddTripScreen(
    onNavigateBack: () -> Unit = {},
    tripViewModel: TripViewModel = hiltViewModel<TripViewModel>(),
) {
    var formState by remember { mutableStateOf(TripFormState()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var datePickerType by remember { mutableStateOf("start") }
    val keyboardController = LocalSoftwareKeyboardController.current

    // Function to create trip data from form state
    fun createTripData(): TripData {

        return TripData(
            id = 0, // Auto-generated by Room
            name = formState.tripName.trim(),
            createdAt = formState.startDate,
            endAt = if (formState.hasEndDate) formState.endDate ?: 0 else 0,
            status = "ongoing"
        )
    }

    // Members are already in the correct format
    fun getCleanMembers(): List<MemberData> {
        return formState.members.map { member ->
            member.copy(
                name = member.name.trim(),
                email = member.email.trim(),
                phone = member.phone.trim(),
                tripId = 0 // Will be set after trip is created
            )
        }
    }

    Scaffold(
        topBar = {
            AddTripTopBar(
                onNavigateBack = onNavigateBack,
                onSave = {
                    // Validate and save trip
                    val validatedState = validateForm(formState)
                    formState = validatedState

                    if (isFormValid(validatedState)) {
                        formState = formState.copy(isLoading = true)
                        keyboardController?.hide()

                        // Create trip and members data
                        val tripData = createTripData()
                        val memberDataList = getCleanMembers()

                        // Call the callback to save data
                        tripViewModel.addTripWithMembers(TripWithMembers(tripData, memberDataList))
                        onNavigateBack()
                    }
                },
                isValid = isFormValid(formState) && !formState.isLoading,
                isLoading = formState.isLoading
            )
        },
//        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Trip Details Section
            item {
                TripDetailsSection(
                    formState = formState,
                    onFormStateChange = { formState = it },
                    onShowDatePicker = { type ->
                        datePickerType = type
                        showDatePicker = true
                    }
                )
            }

            // Members Section Header
            item {
                MembersSectionHeader(
                    memberCount = formState.members.size,
                    onAddMember = {
                        val newMemberIndex = formState.members.size
                        formState = formState.copy(
                            members = formState.members + MemberData(
                                name = "",
                                email = "",
                                phone = "",
                                tripId = 0
                            ),
                            expandedMemberIndex = newMemberIndex
                        )
                    }
                )
            }

            // Members List
            itemsIndexed(
                items = formState.members,
                key = { index, _ -> index }
            ) { index, member ->
                val memberErrors = formState.fieldErrors.memberErrors[member.id]
                val isExpanded = formState.expandedMemberIndex == index

                MemberCard(
                    member = member,
                    index = index,
                    canRemove = formState.members.size > 1,
                    memberErrors = memberErrors,
                    isExpanded = isExpanded,
                    onExpandClick = {
                        formState = formState.copy(
                            expandedMemberIndex = if (isExpanded) -1 else index
                        )
                    },
                    onMemberChange = { updatedMember ->
                        val updatedMembers = formState.members.toMutableList()
                        updatedMembers[index] = updatedMember

                        // Clear errors for this member when they make changes
                        val clearedErrors = formState.fieldErrors.memberErrors.toMutableMap()
                        clearedErrors.remove(updatedMember.id)

                        formState = formState.copy(
                            members = updatedMembers,
                            fieldErrors = formState.fieldErrors.copy(
                                memberErrors = clearedErrors
                            )
                        )
                    },
                    onRemoveMember = {
                        val updatedMembers = formState.members.toMutableList()
                        val removedMember = updatedMembers.removeAt(index)

                        // Remove errors for removed member
                        val clearedErrors = formState.fieldErrors.memberErrors.toMutableMap()
                        clearedErrors.remove(removedMember.id)

                        // Adjust expanded index if needed
                        val newExpandedIndex = when {
                            updatedMembers.isEmpty() -> -1 // No cards left
                            formState.expandedMemberIndex == index -> (index - 1).coerceAtLeast(0)
                            formState.expandedMemberIndex > index -> formState.expandedMemberIndex - 1
                            else -> formState.expandedMemberIndex
                        }

                        formState = formState.copy(
                            members = updatedMembers,
                            expandedMemberIndex = newExpandedIndex.coerceAtMost(updatedMembers.size - 1),
                            fieldErrors = formState.fieldErrors.copy(
                                memberErrors = clearedErrors
                            )
                        )
                    },
                    modifier = Modifier.animateItem(
                        fadeInSpec = tween(300),
                        fadeOutSpec = tween(300),
                        placementSpec = tween(300)
                    )
                )
            }

            // Bottom spacing for FAB
            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }

    // Date Picker Dialog
    if (showDatePicker) {
        DatePickerDialog(
            onDateSelected = { selectedDate ->
                formState = when (datePickerType) {
                    "start" -> formState.copy(startDate = selectedDate)
                    "end" -> formState.copy(endDate = selectedDate)
                    else -> formState
                }
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
            initialDate = when (datePickerType) {
                "start" -> formState.startDate
                "end" -> formState.endDate
                else -> null
            },
            title = if (datePickerType == "start") "Select Start Date" else "Select End Date"
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTripTopBar(
    onNavigateBack: () -> Unit,
    onSave: () -> Unit,
    isValid: Boolean,
    isLoading: Boolean
) {
    TopAppBar(
        title = {
            Text(
                text = "New Trip",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        },
        navigationIcon = {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
        },
        actions = {
            Button(
                onClick = onSave,
                enabled = isValid,
                modifier = Modifier.padding(end = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = TripExpenseColors.Purple600,
                    disabledContainerColor = TripExpenseColors.Gray200,
                    disabledContentColor = TripExpenseColors.Purple600
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Create Trip")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White
        ),
        modifier = Modifier.background(diagonalGradient)
    )
}

@Composable
private fun TripDetailsSection(
    formState: TripFormState,
    onFormStateChange: (TripFormState) -> Unit,
    onShowDatePicker: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.DateRange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Trip Details",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Trip Name
            OutlinedTextField(
                value = formState.tripName,
                onValueChange = { name ->
                    onFormStateChange(
                        formState.copy(
                            tripName = name,
                            fieldErrors = formState.fieldErrors.copy(
                                tripNameError = null
                            )
                        )
                    )
                },
                label = { Text("Trip Name") },
                placeholder = { Text("Enter trip name") },
                isError = formState.fieldErrors.tripNameError != null,
                supportingText = formState.fieldErrors.tripNameError?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )

            // Date Selection
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Start Date
                OutlinedCard(
                    onClick = { onShowDatePicker("start") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Start Date",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatDate(formState.startDate),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // End Date Toggle
                OutlinedCard(
                    onClick = {
                        if (formState.hasEndDate) {
                            onFormStateChange(
                                formState.copy(
                                    hasEndDate = false,
                                    endDate = null
                                )
                            )
                        } else {
                            onFormStateChange(formState.copy(hasEndDate = true))
                            onShowDatePicker("end")
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = if (formState.hasEndDate)
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (formState.hasEndDate) Icons.Default.Schedule else Icons.Default.AllInclusive,
                            contentDescription = null,
                            tint = if (formState.hasEndDate)
                                MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (formState.hasEndDate) "End Date" else "Open-ended",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (formState.hasEndDate) {
                                formState.endDate?.let { formatDate(it) } ?: "Select"
                            } else "No end date",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = if (formState.hasEndDate)
                                MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MembersSectionHeader(
    memberCount: Int,
    onAddMember: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Group,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = "Members",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "$memberCount",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        OutlinedButton(
            onClick = onAddMember,
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.PersonAdd,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add Member")
        }
    }
}

@Composable
private fun MemberCard(
    member: MemberData,
    index: Int,
    canRemove: Boolean,
    memberErrors: MemberFieldErrors?,
    isExpanded: Boolean,
    onExpandClick: () -> Unit,
    onMemberChange: (MemberData) -> Unit,
    onRemoveMember: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = tween(
                    durationMillis = 300,
                    easing = LinearOutSlowInEasing
                )
            )
            .padding(4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isExpanded) 6.dp else 2.dp
        ),
        border = if (isExpanded) BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
        ) else null
    ) {
        Column {
            // Member Header - Always Visible
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onExpandClick() }
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Member Avatar
                    MemberIndexAvatar(index = index + 1)

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Member ${index + 1}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            color = if (isExpanded)
                                MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface
                        )

                        // Show member name preview when collapsed
                        if (!isExpanded && member.name.isNotBlank()) {
                            Text(
                                text = member.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Show validation status when collapsed
                        if (!isExpanded) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val hasErrors = memberErrors != null
                                val isComplete = member.name.isNotBlank()

                                when {
                                    hasErrors -> {
                                        Icon(
                                            imageVector = Icons.Default.ErrorOutline,
                                            contentDescription = "Has errors",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Needs attention",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }

                                    isComplete -> {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Complete",
                                            tint = Color(0xFF4CAF50),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Complete",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF4CAF50)
                                        )
                                    }

                                    else -> {
                                        Icon(
                                            imageVector = Icons.Default.RadioButtonUnchecked,
                                            contentDescription = "Incomplete",
                                            tint = MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Incomplete",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        }

                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Remove button
                    if (canRemove) {
                        IconButton(
                            onClick = onRemoveMember,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Remove member",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Expand/Collapse button
                    IconButton(
                        onClick = onExpandClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                            tint = if (isExpanded)
                                MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Expandable Content
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(
                    animationSpec = tween(300, easing = LinearOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(300)),
                exit = shrinkVertically(
                    animationSpec = tween(300, easing = LinearOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(150))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    // Divider
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                        thickness = 1.dp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Member Form Fields
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        // Name Field
                        OutlinedTextField(
                            value = member.name,
                            onValueChange = { name ->
                                onMemberChange(member.copy(name = name))
                            },
                            label = { Text("Full Name *") },
                            placeholder = { Text("Enter full name") },
                            isError = memberErrors?.nameError != null,
                            supportingText = memberErrors?.nameError?.let { { Text(it) } },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            )
                        )

                        // Email and Phone Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Email Field
                            OutlinedTextField(
                                value = member.email,
                                onValueChange = { email ->
                                    onMemberChange(member.copy(email = email))
                                },
                                label = { Text("Email") },
                                placeholder = { Text("email@example.com") },
                                isError = memberErrors?.emailError != null,
                                supportingText = memberErrors?.emailError?.let { { Text(it) } },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Next
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(
                                        alpha = 0.5f
                                    )
                                )
                            )

                            // Phone Field
                            OutlinedTextField(
                                value = member.phone,
                                onValueChange = { phone ->
                                    onMemberChange(member.copy(phone = phone))
                                },
                                label = { Text("Phone") },
                                placeholder = { Text("+1234567890") },
                                isError = memberErrors?.phoneError != null,
                                supportingText = memberErrors?.phoneError?.let { { Text(it) } },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Phone,
                                    imeAction = ImeAction.Done
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(
                                        alpha = 0.5f
                                    )
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberIndexAvatar(index: Int) {
    Surface(
        shape = CircleShape,
        color = Color.Transparent,
        modifier = Modifier
            .size(40.dp)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.tertiary
                    )
                ),
                shape = CircleShape
            )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = index.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerDialog(
    onDateSelected: (Long) -> Unit,
    onDismiss: () -> Unit,
    initialDate: Long?,
    title: String
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate ?: System.currentTimeMillis()
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { selectedDate ->
                        onDateSelected(selectedDate)
                    }
                }
            ) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(
            state = datePickerState,
            title = {
                Text(
                    text = title,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        )
    }
}

// Validation Functions
private fun validateForm(formState: TripFormState): TripFormState {
    val tripNameError = when {
        formState.tripName.isBlank() -> "Trip name is required"
        formState.tripName.length < 3 -> "Trip name must be at least 3 characters"
        formState.tripName.length > 50 -> "Trip name must be less than 50 characters"
        else -> null
    }

    val memberErrors = mutableMapOf<Long, MemberFieldErrors>()

    formState.members.forEach { member ->
        val nameError = when {
            member.name.isBlank() -> "Name is required"
            member.name.length < 2 -> "Name must be at least 2 characters"
            member.name.length > 30 -> "Name must be less than 30 characters"
            else -> null
        }

        val emailError = if (member.email.isNotBlank() && !isValidEmail(member.email)) {
            "Invalid email format"
        } else null

        val phoneError = if (member.phone.isNotBlank() && !isValidPhone(member.phone)) {
            "Invalid phone format"
        } else null

        if (nameError != null || emailError != null || phoneError != null) {
            memberErrors[member.id] = MemberFieldErrors(
                nameError = nameError,
                emailError = emailError,
                phoneError = phoneError
            )
        }
    }

    return formState.copy(
        fieldErrors = FieldErrors(
            tripNameError = tripNameError,
            memberErrors = memberErrors
        )
    )
}

private fun isFormValid(formState: TripFormState): Boolean {
    // Check trip validation
    if (formState.fieldErrors.tripNameError != null) return false
    if (formState.tripName.isBlank()) return false

    // Check if end date validation passes (if applicable)
    if (formState.hasEndDate && formState.endDate != null) {
        if (formState.endDate <= formState.startDate) return false
    }

    // Check members validation
    if (formState.members.isEmpty()) return false
    if (formState.fieldErrors.memberErrors.isNotEmpty()) return false

    return formState.members.all { member ->
        member.name.isNotBlank()
    }
}

private fun isValidEmail(email: String): Boolean {
    return Patterns.EMAIL_ADDRESS.matcher(email).matches()
}

private fun isValidPhone(phone: String): Boolean {
    val cleanPhone = phone.replace(Regex("[^0-9+]"), "")
    return when {
        cleanPhone.startsWith("+") -> cleanPhone.length in 11..15
        else -> cleanPhone.length in 10..12
    }
}