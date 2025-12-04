package com.example.habittracker.ui.screens.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

class HabitViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: HabitRepository by lazy {
        val database = HabitDatabase.getDatabase(getApplication())
        HabitRepository(database.habitDao())
    }

    val habits: StateFlow<List<Habit>> = repository.getAllHabits()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _completedTodaySet = MutableStateFlow<Set<Long>>(emptySet())

    val completedTodayCount: StateFlow<Int> = _completedTodaySet.map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val monthlyCompletions: StateFlow<List<Completion>> =
        repository.getCompletionsSince(LocalDate.now().minusDays(29).toString())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Load completed habits for today
        viewModelScope.launch {
            habits.collect { habitList ->
                val completed = mutableSetOf<Long>()
                habitList.forEach { habit ->
                    if (repository.isCompletedToday(habit.id)) {
                        completed.add(habit.id)
                    }
                }
                _completedTodaySet.value = completed
            }
        }
    }

    fun addHabit(title: String, icon: String, category: String, endDate: String) {
        viewModelScope.launch {
            repository.insertHabit(
                Habit(
                    title = title,
                    icon = icon,
                    category = category,
                    endDate = endDate
                )
            )
        }
    }

    fun toggleHabitCompletion(habitId: Long) {
        viewModelScope.launch {
            repository.toggleCompletion(habitId)

            val isCompleted = repository.isCompletedToday(habitId)
            _completedTodaySet.value = if (isCompleted) {
                _completedTodaySet.value + habitId
            } else {
                _completedTodaySet.value - habitId
            }
        }
    }

    fun isHabitCompletedToday(habitId: Long): Boolean {
        return _completedTodaySet.value.contains(habitId)
    }

    fun getHabitById(habitId: Long): Flow<Habit?> {
        return repository.getHabitById(habitId)
    }

    fun getLast14Completions(habitId: Long): Flow<List<Completion>> {
        return repository.getLast14Completions(habitId)
    }

    fun getAllCompletions(habitId: Long): Flow<List<Completion>> {
        return repository.getAllCompletions(habitId)
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
        }
    }

    fun updateHabit(habit: Habit) {
        viewModelScope.launch {
            repository.updateHabit(habit)
        }
    }
}
