package com.example.app

import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ExpenseScreen(vm: ExpenseViewModel) {

    val list by vm.list.collectAsState()

    var text by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Food") }
    var amountText by remember { mutableStateOf("") } // ✅ NEW

    Column(modifier = Modifier.padding(16.dp)) {

        // 📝 TITLE
        TextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Title") }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 📂 CATEGORY
        TextField(
            value = category,
            onValueChange = { category = it },
            label = { Text("Category") }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 💰 AMOUNT
        TextField(
            value = amountText,
            onValueChange = { amountText = it },
            label = { Text("Amount") }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = {
            val amount = amountText.toDoubleOrNull()

            if (text.isNotBlank() && amount != null) {
                vm.add(text, category, amount) // ✅ FIXED
                text = ""
                amountText = ""
            }
        }) {
            Text("Add")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 📋 LIST
        list.forEach {
            Text("${it.title} - ${it.category} - $${it.amount}")
        }
    }
}