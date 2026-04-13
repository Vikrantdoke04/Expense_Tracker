package com.example.expensetracker.data

data class Expense(
    val id: String = System.currentTimeMillis().toString(),
    val amount: Double = 0.0,
    val category: String = "",
    val note: String = "",
    val date: Long = System.currentTimeMillis()
)