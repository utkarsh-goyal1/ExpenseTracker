package com.example.expensetracker.ui

import com.example.expensetracker.data.Expense

data class ExpenseState(
    val expenses: List<Expense> = emptyList(),
    val monthlyTotal: Double = 0.0,
    val isLoading: Boolean = false,
    val error: String? = null
)

