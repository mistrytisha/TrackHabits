package com.example.habittracker.data

import java.util.*

data class Habit(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String,
    val targetFrequency: Int, // How many times per week
    val completedDates: List<String> = emptyList() // List of dates in YYYY-MM-DD format
)