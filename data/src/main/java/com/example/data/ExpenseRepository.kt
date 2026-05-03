package com.example.data

import com.example.domain.Expense
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

fun ExpenseEntity.toDomain(): Expense {
    return Expense(
        id = id,
        title = title,
        amount = amount,
        category = category
    )
}

fun Expense.toEntity(): ExpenseEntity {
    return ExpenseEntity(
        id = id,
        title = title,
        amount = amount,
        category = category
    )
}


class ExpenseRepository @Inject constructor(
    private val dao: ExpenseDao
) {
    fun getAll(): Flow<List<Expense>> =
        dao.getAll().map { list ->
            list.map { it.toDomain() }
        }

    fun getByCategory(category: String): Flow<List<Expense>> =
        dao.getByCategory(category).map { list ->
            list.map { it.toDomain() }
        }

    suspend fun add(expense: Expense) =
        dao.insert(expense.toEntity())

    suspend fun delete(expense: Expense) =
        dao.delete(expense.toEntity())

    suspend fun update(expense: Expense) =
        dao.update(expense.toEntity())
}