package com.example.app

import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.*
import com.example.domain.Expense

@Composable
fun ExpensePieChart(expenses: List<Expense>) {

    val grouped = expenses.groupBy { it.category }
        .mapValues { entry ->
            entry.value.sumOf { it.amount }.toFloat()
        }

    AndroidView(
        factory = { context ->
            PieChart(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    600
                )
            }
        },
        update = { chart ->

            val entries = grouped.map {
                PieEntry(it.value, it.key)
            }

            val dataSet = PieDataSet(entries, "Expenses")

            val data = PieData(dataSet)
            chart.data = data
            chart.invalidate()
        }
    )
}