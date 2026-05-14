package com.grameenlight.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.grameenlight.ui.common.AppGradient
import com.grameenlight.ui.common.MetricCard
import com.grameenlight.ui.theme.IssueRed
import com.grameenlight.ui.theme.SunYellow
import com.grameenlight.ui.theme.VillageGreen

@Composable
fun DashboardScreen(
    padding: PaddingValues,
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    AppGradient {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Village Dashboard", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimary)
                        Text("Live streetlight health", color = MaterialTheme.colorScheme.tertiary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (darkTheme) Icons.Default.DarkMode else Icons.Default.LightMode, null, tint = MaterialTheme.colorScheme.tertiary)
                        Switch(checked = darkTheme, onCheckedChange = onDarkThemeChange)
                    }
                }
            }
            item { MetricCard("Total Streetlights", state.total.toString(), "Registered village poles", MaterialTheme.colorScheme.primary) }
            item { MetricCard("Working Lights", state.working.toString(), "Healthy and verified", VillageGreen) }
            item { MetricCard("Fused Lights", state.fused.toString(), "Need replacement", IssueRed) }
            item { MetricCard("Lights ON in Daytime", state.burningDay.toString(), "Energy waste alerts", SunYellow) }
            item { MetricCard(title = "Energy Saved This Month", value = "%.1f kWh".format(state.energySaved), subtitle = "Based on reported daytime burn hours", VillageGreen) }
        }
    }
}
