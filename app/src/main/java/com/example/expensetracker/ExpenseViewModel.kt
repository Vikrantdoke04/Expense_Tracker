package com.example.expensetracker

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.expensetracker.data.Expense
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Calendar

class ExpenseViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = app.getSharedPreferences("expenses_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _expenses = MutableLiveData<List<Expense>>(loadExpenses())
    val expenses: LiveData<List<Expense>> = _expenses

    private val _currentMonth = MutableLiveData(Calendar.getInstance())
    val currentMonth: LiveData<Calendar> = _currentMonth

    fun addExpense(expense: Expense) {
        val list = _expenses.value!!.toMutableList()
        list.add(0, expense)
        _expenses.value = list
        saveExpenses(list)
    }

    fun deleteExpense(expense: Expense) {
        val list = _expenses.value!!.toMutableList()
        list.remove(expense)
        _expenses.value = list
        saveExpenses(list)
    }

    fun goToPreviousMonth() {
        val cal = _currentMonth.value!!.clone() as Calendar
        cal.add(Calendar.MONTH, -1)
        _currentMonth.value = cal
    }

    fun goToNextMonth() {
        val cal = _currentMonth.value!!.clone() as Calendar
        cal.add(Calendar.MONTH, 1)
        _currentMonth.value = cal
    }

    fun getMonthExpenses(): List<Expense> {
        val cal = _currentMonth.value!!
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH)
        return _expenses.value!!.filter {
            val c = Calendar.getInstance()
            c.timeInMillis = it.date
            c.get(Calendar.YEAR) == year && c.get(Calendar.MONTH) == month
        }
    }

    private fun saveExpenses(list: List<Expense>) {
        prefs.edit().putString("expenses", gson.toJson(list)).apply()
    }

    private fun loadExpenses(): List<Expense> {
        val json = prefs.getString("expenses", null) ?: return emptyList()
        val type = object : TypeToken<List<Expense>>() {}.type
        return gson.fromJson(json, type)
    }
}