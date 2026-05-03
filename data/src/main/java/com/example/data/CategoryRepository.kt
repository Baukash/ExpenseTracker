package com.example.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CategoryRepository @Inject constructor(
    private val dao: CategoryDao
) {
    fun getAll(): Flow<List<CategoryEntity>> = dao.getAll()

    suspend fun add(name: String) {
        dao.insert(CategoryEntity(name = name))
    }

    suspend fun delete(category: CategoryEntity) {
        dao.delete(category)
    }
}