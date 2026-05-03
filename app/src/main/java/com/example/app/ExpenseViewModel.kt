package com.example.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ExpenseRepository
import com.example.domain.Expense
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val repo: ExpenseRepository
) : ViewModel() {

    private val selectedCategory = MutableStateFlow("All")

    val list: StateFlow<List<Expense>> =
        selectedCategory.flatMapLatest { category ->
            if (category == "All") repo.getAll()
            else repo.getByCategory(category)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    fun setCategory(category: String) {
        selectedCategory.value = category
    }

    // ✅ UPDATED: now includes amount
    fun add(title: String, category: String, amount: Double) {
        viewModelScope.launch {
            repo.add(
                Expense(
                    id = 0,
                    title = title,
                    amount = amount,
                    category = category
                )
            )
        }
    }

    fun delete(expense: Expense) {
        viewModelScope.launch {
            repo.delete(expense)
        }
    }

    fun update(expense: Expense) {
        viewModelScope.launch {
            repo.update(expense)
        }
    }
}