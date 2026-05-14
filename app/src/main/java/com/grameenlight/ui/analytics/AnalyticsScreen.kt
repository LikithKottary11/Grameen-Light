package com.grameenlight.ui.analytics

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.grameenlight.data.local.entity.EnergyStats
import com.grameenlight.ui.common.AppGradient
import com.grameenlight.ui.common.GlassCard
import com.grameenlight.ui.common.MetricCard
import com.grameenlight.ui.dashboard.DashboardViewModel
import com.grameenlight.ui.theme.SunYellow
import com.grameenlight.ui.theme.VillageGreen

@Composable
fun AnalyticsScreen(padding: PaddingValues, viewModel: DashboardViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    val latest = state.stats.firstOrNull()
    AppGradient {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("Energy Savings", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimary) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

                    MetricCard(
                        title = "Daytime Issues",
                        value = state.burningDay.toString(),
                        subtitle = "Live reported issues",
                        color = SunYellow,
                        Modifier.weight(1f)
                    )

                    MetricCard(
                        title = "CO2 Reduction",
                        value = "%.1f kg".format(state.co2Reduction),
                        subtitle = "Live avoided emissions",
                        color = VillageGreen,
                        Modifier.weight(1f)
                    )
                }
            }
            item {
                GlassCard(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Monthly comparison", style = MaterialTheme.typography.titleLarge)
                        BarChart(state.stats)
                    }
                }
            }
            item {
                GlassCard(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Savings goal", style = MaterialTheme.typography.titleLarge)
                        ProgressRing((latest?.monthlyComparisonPercent ?: 0) / 100f)
                    }
                }
            }
        }
    }
}

@Composable
private fun BarChart(stats: List<EnergyStats>) {
    val color = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxWidth().height(180.dp)) {
        val max = (stats.maxOfOrNull { it.estimatedKwhSaved } ?: 1.0).toFloat()
        val barWidth = size.width / (stats.size.coerceAtLeast(1) * 2)
        stats.reversed().forEachIndexed { index, stat ->
            val barHeight = (stat.estimatedKwhSaved.toFloat() / max) * size.height
            val left = index * barWidth * 2 + barWidth / 2
            drawRoundRect(color, topLeft = Offset(left, size.height - barHeight), size = Size(barWidth, barHeight))
        }
    }
}

@Composable
private fun ProgressRing(progress: Float) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), label = "progress")
    val color = MaterialTheme.colorScheme.secondary
    Column {
        Canvas(Modifier.fillMaxWidth().height(160.dp)) {
            val stroke = 18.dp.toPx()
            drawArc(color.copy(alpha = 0.18f), -90f, 360f, false, style = Stroke(stroke, cap = StrokeCap.Round))
            drawArc(color, -90f, animated * 360f, false, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Text("${(animated * 100).toInt()}% better than last month", style = MaterialTheme.typography.titleMedium)
    }
}
