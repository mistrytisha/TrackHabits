package com.example.habittracker.ui.screens.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY id DESC")
    fun getAllHabits(): Flow<List<Habit>>

    @Query("SELECT * FROM habits WHERE id = :habitId")
    fun getHabitById(habitId: Long): Flow<Habit?>

    @Insert
    suspend fun insertHabit(habit: Habit): Long

    @Update
    suspend fun updateHabit(habit: Habit)

    @Delete
    suspend fun deleteHabit(habit: Habit)

    @Query("SELECT * FROM completions WHERE habitId = :habitId AND date = :date")
    suspend fun getCompletion(habitId: Long, date: String): Completion?

    @Query("SELECT * FROM completions WHERE habitId = :habitId ORDER BY date DESC LIMIT 14")
    fun getLast14Completions(habitId: Long): Flow<List<Completion>>

    @Insert
    suspend fun insertCompletion(completion: Completion)

    @Query("DELETE FROM completions WHERE habitId = :habitId AND date = :date")
    suspend fun deleteCompletion(habitId: Long, date: String)

    @Query("SELECT * FROM completions WHERE habitId = :habitId ORDER BY date DESC")
    fun getAllCompletions(habitId: Long): Flow<List<Completion>>

    @Query("DELETE FROM completions WHERE habitId = :habitId")
    suspend fun deleteAllCompletionsForHabit(habitId: Long)

    @Query("SELECT * FROM completions WHERE date >= :fromDate ORDER BY date DESC")
    fun getCompletionsSince(fromDate: String): Flow<List<Completion>>
}
