package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SimpleBarChart(
    data: List<Pair<String, Float>>,
    color: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    val maxVal = if (data.isEmpty()) 1f else data.maxOf { it.second }.coerceAtLeast(10f)

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            val width = size.width
            val height = size.height
            val spacing = 20f
            val cardCount = data.size
            val barWidth = (width - (spacing * (cardCount + 1))) / cardCount

            // Draw horizontal light scale lines
            for (i in 0..3) {
                val y = height - (height * (i / 3f))
                drawLine(
                    color = Color.LightGray.copy(alpha = 0.4f),
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Draw bars
            data.forEachIndexed { index, pair ->
                val x = spacing + (index * (barWidth + spacing))
                val barHeight = (pair.second / maxVal) * (height - 10f)
                val roundedTop = height - barHeight

                drawRect(
                    color = color.copy(alpha = 0.85f),
                    topLeft = Offset(x, roundedTop),
                    size = Size(barWidth, barHeight)
                )

                // Optional border accent
                drawRect(
                    color = color,
                    topLeft = Offset(x, roundedTop),
                    size = Size(barWidth, barHeight),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }

        // Draw labels below
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            data.forEach { pair ->
                Text(
                    text = pair.first,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.width(36.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun RevenueVsExpensesLineChart(
    revenueData: List<Float>, // 7 values
    expenseData: List<Float>,  // 7 values
    days: List<String>,
    modifier: Modifier = Modifier
) {
    val maxRevenue = revenueData.maxOrNull() ?: 0f
    val maxExpense = expenseData.maxOrNull() ?: 0f
    val overallMax = maxOf(maxRevenue, maxExpense).coerceAtLeast(10f)

    val primaryColor = MaterialTheme.colorScheme.primary
    val expenseColor = Color(0xFFD32F2F)

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            val width = size.width
            val height = size.height
            val pointsCount = days.size
            val stepX = width / (pointsCount - 1).coerceAtLeast(1)

            // Grid lines
            for (i in 0..4) {
                val y = height - (height * (i / 4f))
                drawLine(
                    color = Color.LightGray.copy(alpha = 0.3f),
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1f
                )
            }

            // Draw line for Revenue
            if (revenueData.size >= 2) {
                val revPath = Path()
                revenueData.forEachIndexed { i, value ->
                    val x = i * stepX
                    val y = height - ((value / overallMax) * (height - 15f))
                    if (i == 0) revPath.moveTo(x, y) else revPath.lineTo(x, y)
                    drawCircle(color = primaryColor, radius = 4.dp.toPx(), center = Offset(x, y))
                }
                drawPath(
                    path = revPath,
                    color = primaryColor,
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            // Draw line for Expenses
            if (expenseData.size >= 2) {
                val expPath = Path()
                expenseData.forEachIndexed { i, value ->
                    val x = i * stepX
                    val y = height - ((value / overallMax) * (height - 15f))
                    if (i == 0) expPath.moveTo(x, y) else expPath.lineTo(x, y)
                    drawCircle(color = expenseColor, radius = 4.dp.toPx(), center = Offset(x, y))
                }
                drawPath(
                    path = expPath,
                    color = expenseColor,
                    style = Stroke(width = 3.dp.toPx())
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            days.forEach { dayName ->
                Text(
                    text = dayName,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }

        // Legend
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(modifier = Modifier.size(10.dp)) {
                drawCircle(color = primaryColor, radius = size.minDimension / 2)
            }
            Text(
                "Sales Income",
                fontSize = 10.sp,
                modifier = Modifier.padding(start = 4.dp, end = 16.dp),
                fontWeight = FontWeight.Bold,
                color = primaryColor
            )

            Canvas(modifier = Modifier.size(10.dp)) {
                drawCircle(color = expenseColor, radius = size.minDimension / 2)
            }
            Text(
                "Expenses",
                fontSize = 10.sp,
                modifier = Modifier.padding(start = 4.dp),
                fontWeight = FontWeight.Bold,
                color = expenseColor
            )
        }
    }
}

// Custom size element extension
private fun Modifier.size(dp: androidx.compose.ui.unit.Dp) = this.height(dp).width(dp)
