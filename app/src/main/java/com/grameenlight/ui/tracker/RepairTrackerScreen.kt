package com.grameenlight.ui.tracker

import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsProperties.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.grameenlight.data.local.entity.Complaint
import com.grameenlight.domain.RepairStatus
import com.grameenlight.ui.common.AppGradient
import com.grameenlight.ui.common.GlassCard
import com.grameenlight.ui.dashboard.DashboardViewModel
import com.grameenlight.utils.DateFormatter

@Composable
fun RepairTrackerScreen(
    padding: PaddingValues,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    var search by remember { mutableStateOf("") }

    val filteredComplaints = state.complaints.filter {
        it.complaintId.contains(search, ignoreCase = true) ||
                it.poleNumber.contains(search, ignoreCase = true)
    }

    AppGradient {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item{
                Box(
                    modifier = Modifier
                        .fillMaxWidth() // green header
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Repair Tracker",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            }
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Search complaint or pole")
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
            }
            items(filteredComplaints) { complaint ->
                TrackerCard(complaint)
            }

            if (state.complaints.isEmpty()) {
                item {
                    GlassCard(Modifier.fillMaxWidth()) {
                        Text("No complaints yet.")
                    }
                }
            }
        }
    }
}
@Composable
private fun TrackerCard(complaint: Complaint) {
    GlassCard(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(complaint.complaintId, style = MaterialTheme.typography.titleLarge)
            Text("Pole ${complaint.poleNumber} • ${DateFormatter.format(complaint.reportDate)}")
            Text("Current status: ${complaint.status.label}", color = MaterialTheme.colorScheme.primary)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                RepairStatus.entries.forEach { status ->
                    val active = status.ordinal <= complaint.status.ordinal
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline)
                        )
                        Text(status.label, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
