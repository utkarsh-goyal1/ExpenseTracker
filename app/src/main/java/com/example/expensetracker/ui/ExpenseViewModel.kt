package com.example.expensetracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.Expense
import com.example.expensetracker.data.ExpenseDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class ExpenseViewModel(private val expenseDao: ExpenseDao) : ViewModel() {
    
    private val calendar = Calendar.getInstance()
    
    private fun getCurrentMonthRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val startDate = cal.timeInMillis
        
        cal.add(Calendar.MONTH, 1)
        val endDate = cal.timeInMillis
        
        return Pair(startDate, endDate)
    }

    private val currentMonthRange = getCurrentMonthRange()
    private val startDate = currentMonthRange.first
    private val endDate = currentMonthRange.second

    val state: StateFlow<ExpenseState> = combine(
        expenseDao.getExpensesByMonth(startDate, endDate),
        expenseDao.getMonthlyTotal(startDate, endDate)
    ) { expenses, total ->
        ExpenseState(
            expenses = expenses,
            monthlyTotal = total ?: 0.0,
            isLoading = false,
            error = null
        )
    }.stateIn(
        scope = viewModelScope,
        started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
        initialValue = ExpenseState(isLoading = true)
    )
    
    fun handleEvent(event: ExpenseEvent) {
        when (event) {
            is ExpenseEvent.AddExpense -> addExpense(event.expense)
            is ExpenseEvent.DeleteExpense -> deleteExpense(event.expense)
            is ExpenseEvent.LoadExpenses -> {
            }
            is ExpenseEvent.ClearError -> {
            }
        }
    }
    
    private fun addExpense(expense: Expense) {
        viewModelScope.launch {
            try {
                expenseDao.insertExpense(expense)
            } catch (e: Exception) {
            }
        }
    }
    
    private fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            try {
                expenseDao.deleteExpense(expense)
            } catch (e: Exception) {
            }
        }
    }
}

