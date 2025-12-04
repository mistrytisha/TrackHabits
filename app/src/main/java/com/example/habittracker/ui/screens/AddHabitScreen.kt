package com.example.habittracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habittracker.ui.screens.data.HabitViewModel
import kotlinx.coroutines.flow.flowOf
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHabitScreen(
    onNavigateBack: () -> Unit,
    viewModel: HabitViewModel = viewModel(),
    habitId: Long? = null
) {
    val icons = listOf(
        "💡", "🏃", "🧘", "📚", "🥗",
        "😴", "🎯", "💊", "🚰", "🧹"
    )

    val existingHabitState = remember(habitId) {
        habitId?.let { viewModel.getHabitById(it) } ?: flowOf(null)
    }.collectAsState(initial = null)

    var habitTitle by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf(icons.first()) }
    var selectedCategory by remember { mutableStateOf("Health") }
    var selectedEndDate by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    LaunchedEffect(existingHabitState.value) {
        existingHabitState.value?.let { habit ->
            habitTitle = habit.title
            selectedIcon = habit.icon
            selectedCategory = habit.category
            selectedEndDate = habit.endDate
            if (habit.endDate.isNotBlank()) {
                runCatching {
                    val millis = LocalDate.parse(habit.endDate)
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli()
                    datePickerState.setSelection(millis)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (habitId != null) "Edit Habit" else "Add New Habit",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF6366F1)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF6366F1)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF5F5FA)
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5FA))
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Habit Title Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Habit Title",
                        fontSize = 16.sp,
                        color = Color(0xFF6366F1),
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    TextField(
                        value = habitTitle,
                        onValueChange = { habitTitle = it },
                        placeholder = {
                            Text(
                                text = "e.g., Drink 8 glasses of water",
                                color = Color(0xFFA5A5C7),
                                fontSize = 15.sp
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedContainerColor = Color(0xFFF5F5FA),
                            unfocusedContainerColor = Color(0xFFF5F5FA),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = Color(0xFF6366F1)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Choose Icon Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Choose Icon",
                        fontSize = 16.sp,
                        color = Color(0xFF6366F1),
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(5),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.height(200.dp),
                        userScrollEnabled = false
                    ) {
                        items(icons) { icon ->
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (icon == selectedIcon) Color(0xFF6366F1)
                                        else Color(0xFFF5F5FA)
                                    )
                                    .clickable { selectedIcon = icon },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = icon,
                                    fontSize = 28.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Category Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Category",
                        fontSize = 16.sp,
                        color = Color(0xFF6366F1),
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CategoryChip(
                                label = "Health",
                                isSelected = selectedCategory == "Health",
                                onClick = { selectedCategory = "Health" },
                                modifier = Modifier.weight(1f)
                            )
                            CategoryChip(
                                label = "Productivity",
                                isSelected = selectedCategory == "Productivity",
                                onClick = { selectedCategory = "Productivity" },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CategoryChip(
                                label = "Mindfulness",
                                isSelected = selectedCategory == "Mindfulness",
                                onClick = { selectedCategory = "Mindfulness" },
                                modifier = Modifier.weight(1f)
                            )
                            CategoryChip(
                                label = "Learning",
                                isSelected = selectedCategory == "Learning",
                                onClick = { selectedCategory = "Learning" },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // End Date Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "End Date",
                        fontSize = 16.sp,
                        color = Color(0xFF6366F1),
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (selectedEndDate.isNotBlank()) formatDateLabel(selectedEndDate) else "No date selected",
                                fontSize = 15.sp,
                                color = Color(0xFF1F2937),
                                fontWeight = FontWeight.Medium
                            )
                            if (selectedEndDate.isNotBlank()) {
                                Text(
                                    text = "Tap to change",
                                    fontSize = 12.sp,
                                    color = Color(0xFF6B7280)
                                )
                            }
                        }
                        TextButton(onClick = { showDatePicker = true }) {
                            Text(
                                text = "Choose",
                                color = Color(0xFF6366F1),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Save Button
            Button(
                onClick = {
                    if (habitTitle.isNotBlank()) {
                        val existingHabit = existingHabitState.value
                        val resolvedEndDate = if (selectedEndDate.isNotBlank()) selectedEndDate else LocalDate.now().toString()
                        if (habitId != null && existingHabit != null) {
                            viewModel.updateHabit(
                                existingHabit.copy(
                                    title = habitTitle,
                                    icon = selectedIcon,
                                    category = selectedCategory,
                                    endDate = resolvedEndDate
                                )
                            )
                        } else {
                            viewModel.addHabit(habitTitle, selectedIcon, selectedCategory, resolvedEndDate)
                        }
                        onNavigateBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (habitTitle.isNotBlank()) Color(0xFF6366F1) else Color(0xFFD1D5DB),
                    contentColor = if (habitTitle.isNotBlank()) Color.White else Color(0xFF6B7280)
                ),
                enabled = habitTitle.isNotBlank()
            ) {
                Text(
                    text = "Save Habit",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val selectedDate = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                            .toString()
                        selectedEndDate = selectedDate
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(text = "OK", color = Color(0xFF6366F1))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = "Cancel", color = Color(0xFF6B7280))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun formatDateLabel(dateString: String): String {
    return runCatching {
        LocalDate.parse(dateString).format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
    }.getOrElse { dateString }
}

@Composable
fun CategoryChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) Color(0xFF6366F1)
                else Color(0xFFF5F5FA)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = if (isSelected) Color.White else Color(0xFF6B7280)
        )
    }
}
