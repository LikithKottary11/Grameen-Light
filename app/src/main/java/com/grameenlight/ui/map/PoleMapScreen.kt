package com.grameenlight.ui.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.grameenlight.domain.LightStatus
import com.grameenlight.ui.dashboard.DashboardViewModel

@Composable
fun PoleMapScreen(
    padding: PaddingValues,
    onReportPole: (String) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var selectedPole by remember { mutableStateOf<String?>(null) }
    val center = state.poles.firstOrNull()?.let { LatLng(it.latitude, it.longitude) } ?: LatLng(12.9716, 77.5946)
    val camera = rememberCameraPositionState { position = CameraPosition.fromLatLngZoom(center, 15f) }

    Box(Modifier.fillMaxSize().padding(padding)) {
        GoogleMap(modifier = Modifier.fillMaxSize(), cameraPositionState = camera) {
            state.poles.forEach { pole ->
                Marker(
                    state = MarkerState(LatLng(pole.latitude, pole.longitude)),
                    title = pole.poleNumber,
                    snippet = "${pole.wardName} - ${pole.status.label}",
                    icon = BitmapDescriptorFactory.defaultMarker(pole.status.hue()),
                    onClick = {
                        selectedPole = pole.poleId
                        false
                    }
                )
            }
        }
        selectedPole?.let {
            Button(onClick = { onReportPole(it) }, modifier = Modifier.align(Alignment.BottomCenter).padding(18.dp)) {
                Text("Report this pole")
            }
        }
    }
}

private fun LightStatus.hue(): Float = when (this) {
    LightStatus.Working -> BitmapDescriptorFactory.HUE_GREEN
    LightStatus.Fused -> BitmapDescriptorFactory.HUE_RED
    LightStatus.BurningInDay -> BitmapDescriptorFactory.HUE_YELLOW
    LightStatus.UnderRepair -> BitmapDescriptorFactory.HUE_AZURE
}
