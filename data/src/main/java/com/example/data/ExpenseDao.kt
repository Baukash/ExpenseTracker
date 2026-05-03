package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Query("SELECT * FROM expenseentity")
    fun getAll(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenseentity WHERE category = :category")
    fun getByCategory(category: String): Flow<List<ExpenseEntity>>

    @Insert
    suspend fun insert(expense: ExpenseEntity)

    @Delete
    suspend fun delete(expense: ExpenseEntity)

    @Update
    suspend fun update(expense: ExpenseEntity)
}

