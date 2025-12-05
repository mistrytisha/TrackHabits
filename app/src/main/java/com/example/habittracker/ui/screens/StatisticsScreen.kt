package com.example.habittracker.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habittracker.ui.screens.data.Completion
import com.example.habittracker.ui.screens.data.Habit
import com.example.habittracker.ui.screens.data.HabitViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    onNavigateBack: () -> Unit,
    viewModel: HabitViewModel = viewModel()
) {
    val habits by viewModel.habits.collectAsState()
    val monthlyCompletions by viewModel.monthlyCompletions.collectAsState()
    val completedToday by viewModel.completedTodayCount.collectAsState()
    var selectedHabitId by remember { mutableStateOf<Long?>(null) }
    val reviewStreak = remember(monthlyCompletions) { monthlyReviewStreak(monthlyCompletions) }
    val selectedHabit = remember(selectedHabitId, habits) {
        habits.firstOrNull { it.id == selectedHabitId }
    }
    val selectedHabitCompletions by selectedHabitId?.let { habitId ->
        viewModel.getAllCompletions(habitId).collectAsState(initial = emptyList())
    } ?: remember { mutableStateOf(emptyList<Completion>()) }
    val selectedHabitStartDate = remember(selectedHabit) {
        selectedHabit?.createdDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    }
    val screenScrollState = rememberScrollState()

    val maxPossibleCompletions = (habits.size * 30).coerceAtLeast(1)
    val progressTarget = monthlyCompletions.size.toFloat() / maxPossibleCompletions.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 800),
        label = "monthlyProgress"
    )

    val topStreak = bestMonthlyStreak(habits, monthlyCompletions)

    LaunchedEffect(habits) {
        if (selectedHabitId == null && habits.isNotEmpty()) {
            selectedHabitId = habits.first().id
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Statistics",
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
                .verticalScroll(screenScrollState)
                .background(Color(0xFFF5F5FA))
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Past month",
                                fontSize = 14.sp,
                                color = Color(0xFF6B7280)
                            )
                            Text(
                                text = "${monthlyCompletions.size} tasks completed",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1F2937)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Completed today: $completedToday",
                                fontSize = 13.sp,
                                color = Color(0xFF6B7280)
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(120.dp)
                        ) {
                            CircularProgressIndicator(
                                progress = animatedProgress,
                                modifier = Modifier
                                    .size(120.dp)
                                    .clip(CircleShape),
                                color = Color(0xFF6366F1),
                                trackColor = Color(0xFFE0E0F0),
                                strokeWidth = 10.dp
                            )
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "${(animatedProgress * 100).toInt()}%",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1F2937),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "monthly win",
                                    fontSize = 12.sp,
                                    color = Color(0xFF6B7280),
                                    textAlign = TextAlign.Center,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Streak calendar
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Past month",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1F2937)
                            )
                            Text(
                                text = "Streak calendar",
                                fontSize = 13.sp,
                                color = Color(0xFF6B7280)
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.CalendarToday,
                            contentDescription = null,
                            tint = Color(0xFF6366F1)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        habits.forEach { habit ->
                            FilterChipItem(
                                label = habit.title,
                                selected = selectedHabitId == habit.id,
                                onClick = { selectedHabitId = habit.id }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    StreakCalendar(
                        completions = selectedHabitCompletions,
                        startDate = selectedHabitStartDate,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Best Streaks",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1F2937)
                        )
                        Icon(
                            imageVector = Icons.Filled.CalendarToday,
                            contentDescription = null,
                            tint = Color(0xFF6366F1)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (topStreak != null) {
                        StreakRow(
                            habit = topStreak.first,
                            streak = topStreak.second
                        )
                    } else {
                        Text(
                            text = "Complete a habit to start building streaks this month.",
                            fontSize = 14.sp,
                            color = Color(0xFF6B7280)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Highlights",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1F2937)
                        )
                        Icon(
                            imageVector = Icons.Filled.BarChart,
                            contentDescription = null,
                            tint = Color(0xFF6366F1)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HighlightCard(
                            title = "Habits tracked",
                            value = habits.size.toString(),
                            color = Color(0xFF6366F1),
                            modifier = Modifier.weight(1f)
                        )
                        HighlightCard(
                            title = "Avg/day",
                            value = String.format("%.1f", monthlyCompletions.size / 30f),
                            color = Color(0xFFFF8C42),
                            modifier = Modifier.weight(1f)
                        )
                        HighlightCard(
                            title = "Best streak",
                            value = (topStreak?.second ?: 0).toString(),
                            color = Color(0xFF10B981),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

private fun bestMonthlyStreak(
    habits: List<Habit>,
    completions: List<Completion>
): Pair<Habit, Int>? {
    val cutoff = LocalDate.now().minusDays(29)
    val completionsByHabit = completions
        .mapNotNull { completion ->
            val habitDate = runCatching { LocalDate.parse(completion.date) }.getOrNull()
            if (habitDate != null && habitDate >= cutoff) {
                completion.habitId to habitDate
            } else {
                null
            }
        }
        .groupBy({ it.first }, { it.second })

    var bestHabit: Habit? = null
    var bestStreak = 0

    habits.forEach { habit ->
        val dates = completionsByHabit[habit.id] ?: emptyList()
        val streak = calculateBestStreak(dates)
        if (streak > bestStreak) {
            bestStreak = streak
            bestHabit = habit
        }
    }

    return if (bestHabit != null) bestHabit!! to bestStreak else null
}

private fun calculateBestStreak(dates: List<LocalDate>): Int {
    if (dates.isEmpty()) return 0
    val sorted = dates.sortedDescending()
    var best = 1
    var current = 1

    for (i in 1 until sorted.size) {
        val previous = sorted[i - 1]
        val currentDate = sorted[i]
        if (previous.minusDays(1) == currentDate) {
            current++
            if (current > best) best = current
        } else {
            current = 1
        }
    }
    return best
}

private fun monthlyReviewStreak(completions: List<Completion>): Int {
    if (completions.isEmpty()) return 0
    val dates = completions.mapNotNull { runCatching { LocalDate.parse(it.date) }.getOrNull() }
        .filter { it >= LocalDate.now().minusDays(29) }
        .distinct()
        .sortedDescending()
    if (dates.isEmpty()) return 0
    var best = 1
    var current = 1
    for (i in 1 until dates.size) {
        val prev = dates[i - 1]
        val curr = dates[i]
        if (prev.minusDays(1) == curr) {
            current++
            if (current > best) best = current
        } else {
            current = 1
        }
    }
    return best
}

@Composable
private fun StreakRow(habit: Habit, streak: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF5F5FA))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFEEEEF8)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = habit.icon, fontSize = 22.sp)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = habit.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF1F2937)
            )
            Text(
                text = "$streak day streak in the last month",
                fontSize = 13.sp,
                color = Color(0xFF6B7280)
            )
        }
        Icon(
            imageVector = Icons.Filled.Bolt,
            contentDescription = null,
            tint = Color(0xFFFF8C42)
        )
    }
}

@Composable
private fun HighlightCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val partitionShape = RoundedCornerShape(12.dp)
    Card(
        modifier = modifier.border(1.dp, color.copy(alpha = 0.2f), partitionShape),
        shape = partitionShape,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                maxLines = 1,
                textAlign = TextAlign.Center,
                fontSize = 12.sp,
                color = Color(0xFF6B7280)
            )
            Text(
                text = value,
                maxLines = 1,
                textAlign = TextAlign.Center,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun FilterChipItem(label: String, selected: Boolean, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) Color(0xFFEEF2FF) else Color.White)
    ) {
        Text(
            text = label,
            color = if (selected) Color(0xFF6366F1) else Color(0xFF4B5563),
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
        )
    }
}

@Composable
private fun StreakCalendar(
    completions: List<Completion>,
    startDate: LocalDate?,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val startOfMonth = today.withDayOfMonth(1)
    val endOfMonth = today.withDayOfMonth(today.lengthOfMonth())
    val days = remember(startOfMonth) {
        val list = mutableListOf<LocalDate>()
        var current = startOfMonth
        while (!current.isAfter(endOfMonth)) {
            list.add(current)
            current = current.plusDays(1)
        }
        list
    }
    val completionCounts = remember(completions, startDate, startOfMonth) {
        completions
            .mapNotNull { runCatching { LocalDate.parse(it.date) }.getOrNull() }
            .filter { date ->
                !date.isBefore(startOfMonth) &&
                        !date.isAfter(endOfMonth) &&
                        (startDate == null || !date.isBefore(startDate))
            }
            .groupingBy { it }
            .eachCount()
    }
    val maxCount = remember(completions, startOfMonth, startDate) {
        completionCounts.values.maxOrNull() ?: 0
    }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("d") }
    val monthFormatter = remember { DateTimeFormatter.ofPattern("MMM") }

    fun colorFor(day: LocalDate): Color {
        val count = completionCounts[day] ?: 0
        if (count == 0 || maxCount == 0) return Color.Transparent
        val fraction = (count.toFloat() / maxCount.toFloat()).coerceIn(0f, 1f)
        // Ensure any completed day is visibly filled; heatmap darkens with more completions.
        return lerp(Color(0xFFD5DBFF), Color(0xFF6366F1), if (fraction == 0f) 0.4f else fraction)
    }

    Column(modifier = modifier) {
        Text(
            text = "${days.first().format(monthFormatter)} - ${days.last().format(monthFormatter)}",
            fontSize = 12.sp,
            color = Color(0xFF6B7280)
        )
        Spacer(modifier = Modifier.height(8.dp))
        days.chunked(7).forEach { week ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                week.forEach { day ->
                    val boxColor = colorFor(day)
                    val hasCompletion = (completionCounts[day] ?: 0) > 0
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(boxColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day.format(dateFormatter),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (hasCompletion) Color.White else Color(0xFF4B5563)
                            )
                        }
                    }
                }
            }
        }
    }
}
