package com.grameenlight.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.grameenlight.data.local.entity.Complaint
import com.grameenlight.domain.RepairStatus
import com.grameenlight.ui.common.AppGradient
import com.grameenlight.ui.common.GlassCard

@Composable
fun AdminScreen(padding: PaddingValues, viewModel: AdminViewModel = hiltViewModel()) {
    val complaints by viewModel.complaints.collectAsState()
    var filter by remember { mutableStateOf<RepairStatus?>(null) }
    var search by remember { mutableStateOf("") }
    val visible = complaints.filter {
        (filter == null || it.status == filter) &&
            (search.isBlank() || it.complaintId.contains(search, true) || it.poleNumber.contains(search, true))
    }

    AppGradient {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Panchayat Admin", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimary)
            }
            item {
                GlassCard(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Search complaint or pole") },
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = filter == null,
                                    onClick = { filter = null },
                                    label = { Text("All", maxLines = 1) }
                                )
                            }

                            items(RepairStatus.entries.take(3)) { status ->
                                FilterChip(
                                    selected = filter == status,
                                    onClick = { filter = status },
                                    label = { Text(status.label, maxLines = 1) }
                                )
                            }
                        }
                    }
                }
            }
            items(visible) { complaint ->
                AdminComplaintCard(complaint, viewModel::update)
            }
        }
    }
}

@Composable
private fun AdminComplaintCard(
    complaint: Complaint,
    onUpdate: (String, RepairStatus, String?) -> Unit
) {

    GlassCard(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(complaint.complaintId, style = MaterialTheme.typography.titleLarge)
            Text("Pole ${complaint.poleNumber} • ${complaint.issue.label} • ${complaint.status.label}")

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        onUpdate(
                            complaint.complaintId,
                            RepairStatus.Assigned,
                            "Technician Team"
                        )
                    }
                ) {
                    Text("Assign")
                }

                Button(
                    onClick = {
                        onUpdate(
                            complaint.complaintId,
                            RepairStatus.InProgress,
                            "Technician Team"
                        )
                    }
                ) {
                    Text("Start")
                }

                Button(
                    onClick = {
                        onUpdate(
                            complaint.complaintId,
                            RepairStatus.Fixed,
                            "Technician Team"
                        )
                    }
                ) {
                    Text("Fixed")
                }
            }
        }
    }
}
