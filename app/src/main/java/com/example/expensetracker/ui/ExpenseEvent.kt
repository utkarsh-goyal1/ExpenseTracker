package com.example.expensetracker.ui

import com.example.expensetracker.data.Expense

sealed class ExpenseEvent {
    data class AddExpense(val expense: Expense) : ExpenseEvent()
    data class DeleteExpense(val expense: Expense) : ExpenseEvent()
    data class LoadExpenses(val startDate: Long, val endDate: Long) : ExpenseEvent()
    object ClearError : ExpenseEvent()
}

