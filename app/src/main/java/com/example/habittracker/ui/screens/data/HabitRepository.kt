package com.example.habittracker.ui.screens.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class HabitRepository(private val habitDao: HabitDao) {

    fun getAllHabits(): Flow<List<Habit>> = habitDao.getAllHabits()

    fun getHabitById(habitId: Long): Flow<Habit?> = habitDao.getHabitById(habitId)

    suspend fun insertHabit(habit: Habit): Long = habitDao.insertHabit(habit)

    suspend fun updateHabit(habit: Habit) = habitDao.updateHabit(habit)

    suspend fun deleteHabit(habit: Habit) {
        habitDao.deleteAllCompletionsForHabit(habit.id)
        habitDao.deleteHabit(habit)
    }

    suspend fun toggleCompletion(habitId: Long) {
        val today = LocalDate.now().toString()
        val completion = habitDao.getCompletion(habitId, today)

        if (completion != null) {
            habitDao.deleteCompletion(habitId, today)
        } else {
            habitDao.insertCompletion(Completion(habitId = habitId, date = today))
        }

        updateHabitStats(habitId)
    }

    suspend fun isCompletedToday(habitId: Long): Boolean {
        val today = LocalDate.now().toString()
        return habitDao.getCompletion(habitId, today) != null
    }

    private suspend fun updateHabitStats(habitId: Long) {
        val habit = habitDao.getHabitById(habitId).first() ?: return
        val allCompletions = habitDao.getAllCompletions(habitId).first()

        // Calculate current streak
        var currentStreak = 0
        var checkDate = LocalDate.now()
        val completionDates = allCompletions.map { LocalDate.parse(it.date) }.sortedDescending()

        for (date in completionDates) {
            if (date == checkDate || date == checkDate.minusDays(1)) {
                currentStreak++
                checkDate = date.minusDays(1)
            } else {
                break
            }
        }

        // Calculate best streak
        var bestStreak = 0
        var tempStreak = 0
        var previousDate: LocalDate? = null

        for (date in completionDates) {
            if (previousDate == null || ChronoUnit.DAYS.between(date, previousDate) == 1L) {
                tempStreak++
                bestStreak = maxOf(bestStreak, tempStreak)
            } else {
                tempStreak = 1
            }
            previousDate = date
        }

        // Update habit
        habitDao.updateHabit(
            habit.copy(
                currentStreak = currentStreak,
                bestStreak = maxOf(bestStreak, currentStreak),
                totalCompletions = allCompletions.size
            )
        )
    }

    fun getLast14Completions(habitId: Long): Flow<List<Completion>> =
        habitDao.getLast14Completions(habitId)

    fun getAllCompletions(habitId: Long): Flow<List<Completion>> =
        habitDao.getAllCompletions(habitId)

    fun getCompletionsSince(fromDate: String): Flow<List<Completion>> =
        habitDao.getCompletionsSince(fromDate)
}
