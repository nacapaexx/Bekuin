package com.bekubeku.pimpim.ui.common

import android.graphics.Color as AndroidColor
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.bekubeku.pimpim.ui.theme.IceBluePrimary
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun BarChartView(modifier: Modifier = Modifier, barEntries: List<BarEntry>) {

    // 1. Generate Labels
    val labels = remember {
        val list = mutableListOf<String>()
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("EEE", Locale.getDefault())
        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            list.add(dateFormat.format(calendar.time))
        }
        list
    }

    AndroidView(
        // ✅ FIX 1: Force a default height if the parent doesn't provide one
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp),
        factory = { context ->
            BarChart(context).apply {
                // ✅ FIX 2: Explicitly set LayoutParams so the View knows how to size itself
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )

                description.isEnabled = false
                legend.isEnabled = false
                setTouchEnabled(false)
                setScaleEnabled(false)
                setDrawGridBackground(false)

                // Add some padding so labels aren't cut off
                setExtraOffsets(10f, 0f, 10f, 10f)

                axisRight.isEnabled = false
                axisLeft.apply {
                    axisMinimum = 0f
                    textColor = AndroidColor.BLACK
                    setDrawGridLines(true)
                }

                xAxis.apply {
                    position = XAxis.XAxisPosition.BOTTOM
                    setDrawGridLines(false)
                    textColor = AndroidColor.BLACK
                    textSize = 10f
                    granularity = 1f
                    isGranularityEnabled = true
                    valueFormatter = IndexAxisValueFormatter(labels)
                }
            }
        },
        update = { chart ->
            if (barEntries.isNotEmpty()) {
                val dataSet = BarDataSet(barEntries, "Penjualan").apply {
                    color = IceBluePrimary.toArgb()
                    valueTextColor = AndroidColor.BLACK
                    setDrawValues(false)
                }

                val barData = BarData(dataSet)
                barData.barWidth = 0.5f
                chart.data = barData

                // ✅ FIX 3: Reset zoom and fit bars
                chart.fitScreen()
                chart.xAxis.labelCount = labels.size

                // Ensure axis range is correct
                chart.xAxis.axisMinimum = -0.5f
                chart.xAxis.axisMaximum = labels.size.toFloat() - 0.5f

                chart.notifyDataSetChanged()
                chart.invalidate()
                chart.animateY(1000)
            } else {
                chart.clear()
            }
        }
    )
}