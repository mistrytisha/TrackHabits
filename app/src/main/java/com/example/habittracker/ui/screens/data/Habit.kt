package com.example.habittracker.ui.screens.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate


@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val icon: String,
    val category: String,
    val createdDate: String = LocalDate.now().toString(),
    @ColumnInfo(defaultValue = "")
    val endDate: String = "",
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalCompletions: Int = 0
)

@Entity(tableName = "completions")
data class Completion(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val habitId: Long,
    val date: String = LocalDate.now().toString()
)


