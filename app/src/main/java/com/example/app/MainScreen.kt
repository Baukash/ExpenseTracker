package com.example.app

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.data.CategoryEntity
import com.example.domain.Expense
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color

@Composable
fun MainScreen(
    expenseVM: ExpenseViewModel = hiltViewModel(),
    categoryVM: CategoryViewModel = hiltViewModel()
) {

    val expenses by expenseVM.list.collectAsState()
    val categories by categoryVM.categories.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<Expense?>(null) }

    var newCategory by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    Box(modifier = Modifier.fillMaxSize()) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            // 💰 TOTAL
            val total = expenses.sumOf { it.amount }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Text(
                    text = "Total: $${"%.2f".format(total)}",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ➕ ADD CATEGORY
            Row {
                TextField(
                    value = newCategory,
                    onValueChange = { newCategory = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("New category") }
                )

                IconButton(onClick = {
                    if (newCategory.isNotBlank()) {
                        categoryVM.add(newCategory)
                        newCategory = ""
                    }
                }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 📂 CATEGORY FILTER
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {

                CategoryChip(
                    name = "All",
                    selected = selectedCategory == "All",
                    onClick = {
                        selectedCategory = "All"
                        expenseVM.setCategory("All")
                    },
                    onDelete = null
                )

                categories.forEach { category ->
                    CategoryChip(
                        name = category.name,
                        selected = selectedCategory == category.name,
                        onClick = {
                            selectedCategory = category.name
                            expenseVM.setCategory(category.name)
                        },
                        onDelete = {
                            categoryVM.delete(category)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 📋 EXPENSE LIST
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(expenses.size) { index ->
                    val expense = expenses[index]

                    ExpenseItem(
                        expense = expense,
                        onDelete = { expenseVM.delete(expense) },
                        onEdit = { editingExpense = expense }
                    )
                }
            }
        }

        // ➕ FLOAT BUTTON
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
        }
    }

    // ➕ ADD EXPENSE DIALOG
    if (showAddDialog) {
        AddExpenseDialog(
            categories = categories,
            onDismiss = { showAddDialog = false },
            onAdd = { title, category, amount ->
                expenseVM.add(title, category, amount)
                showAddDialog = false
            }
        )
    }

    // ✏️ EDIT EXPENSE DIALOG
    editingExpense?.let { expense ->
        EditExpenseDialog(
            expense = expense,
            categories = categories,
            onDismiss = { editingExpense = null },
            onSave = {
                expenseVM.update(it)
                editingExpense = null
            }
        )
    }
}

@Composable
fun AddExpenseDialog(
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onAdd: (String, String, Double) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = {
                val amount = amountText.toDoubleOrNull()
                if (title.isNotBlank() && selectedCategory.isNotBlank() && amount != null) {
                    onAdd(title, selectedCategory, amount)
                }
            }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = { Text("Add Expense") },
        text = {
            Column {

                TextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("Title") }
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    placeholder = { Text("Amount") }
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box {
                    Button(onClick = { expanded = true }) {
                        Text(
                            if (selectedCategory.isEmpty())
                                "Select Category"
                            else selectedCategory
                        )
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        categories.forEach {
                            DropdownMenuItem(
                                text = { Text(it.name) },
                                onClick = {
                                    selectedCategory = it.name
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    )
}

@Composable
fun EditExpenseDialog(
    expense: Expense,
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (Expense) -> Unit
) {
    var title by remember { mutableStateOf(expense.title) }
    var amountText by remember { mutableStateOf(expense.amount.toString()) }
    var selectedCategory by remember { mutableStateOf(expense.category) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = {
                val amount = amountText.toDoubleOrNull()
                if (amount != null) {
                    onSave(
                        expense.copy(
                            title = title,
                            amount = amount,
                            category = selectedCategory
                        )
                    )
                }
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = { Text("Edit Expense") },
        text = {
            Column {

                TextField(
                    value = title,
                    onValueChange = { title = it }
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = amountText,
                    onValueChange = { amountText = it }
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box {
                    Button(onClick = { expanded = true }) {
                        Text(selectedCategory)
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        categories.forEach {
                            DropdownMenuItem(
                                text = { Text(it.name) },
                                onClick = {
                                    selectedCategory = it.name
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    )
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryChip(
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
    onDelete: (() -> Unit)?
) {
    Card(
        modifier = Modifier
            .padding(end = 8.dp)
            .height(40.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected)
                MaterialTheme.colorScheme.primary
            else
                MaterialTheme.colorScheme.surfaceVariant
        ),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                color = if (selected)
                    MaterialTheme.colorScheme.onPrimary
                else
                    MaterialTheme.colorScheme.onSurface
            )

            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                }
            }
        }
    }
}