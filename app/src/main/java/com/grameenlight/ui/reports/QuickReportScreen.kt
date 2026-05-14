package com.grameenlight.ui.reports

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.grameenlight.domain.LightStatus
import java.util.Locale




@Composable
fun QuickReportScreen(
    padding: PaddingValues,
              initialPoleId: String?,
              viewModel: ReportViewModel = hiltViewModel()
) {
    val poles by viewModel.poles.collectAsState()
    val state by viewModel.state.collectAsState()

    var selectedPole by remember { mutableStateOf(initialPoleId) }
    var search by remember { mutableStateOf("") }

    val filteredPoles = poles
        .distinctBy { it.poleNumber }
        .filter {
            search.isBlank() || it.poleNumber.contains(search, ignoreCase = true)
        }

    fun parseVoiceCommand(text: String): Pair<String?, LightStatus?> {
        val lower = text.lowercase().trim()

        val pole = poles.firstOrNull { pole ->
            val full = pole.poleNumber.lowercase()
            val short = full.replace("gl-", "")
            lower.contains(full) || Regex("\\b$short\\b").containsMatchIn(lower)
        } ?: return Pair(null, null)

        // FUSED / NOT WORKING
        val fusedWords = listOf(
            // English
            "not working",
            "dead",
            "fused",
            "fuse",
            "broken",
            "damaged",
            "light off",
            "not glowing",
            "not on",

            // Kannada script
            "ಹೋಗಿದೆ",
            "ಫ್ಯೂಸ್",
            "ಫ್ಯೂಸ್ ಆಗಿದೆ",
            "ಕೆಟ್ಟಿದೆ",
            "ಬೆಳಗುತ್ತಿಲ್ಲ",
            "ಕೆಲಸ ಮಾಡುತ್ತಿಲ್ಲ",
            "ಲೈಟ್ ಹೋಗಿದೆ",
            "ಲೈಟ್ ಕೆಟ್ಟಿದೆ",
            "ಆಫ್ ಇದೆ",

            // Kannada transliterated
            "hogide",
            "fuse agide",
            "kettide",
            "belaguttilla",
            "kelasa maduttilla",
            "light hogide",
            "light kettide",

            // Hindi script
            "खराब",
            "खराब है",
            "फ्यूज",
            "फ्यूज है",
            "फ्यूज हो गया",
            "बंद है",
            "काम नहीं कर रहा",
            "नहीं जल रहा",
            "लाइट खराब है",

            // Hindi transliterated
            "kharab",
            "kharab hai",
            "fuse ho gaya",
            "band hai",
            "kaam nahi kar raha",
            "nahi jal raha"
        )

        val workingWords = listOf(
            // English
            "working",
            "ok",
            "fine",
            "good",
            "running",
            "light on",

            // Kannada script
            "ಸರಿ",
            "ಸರಿ ಇದೆ",
            "ಕೆಲಸ ಮಾಡುತ್ತಿದೆ",
            "ಬೆಳಗುತ್ತಿದೆ",
            "ಒಳ್ಳೆಯದು",
            "ಲೈಟ್ ಕೆಲಸ ಮಾಡುತ್ತಿದೆ",

            // Kannada transliterated
            "sari",
            "sari ide",
            "kelasa maduttide",
            "belaguttide",
            "olledu",

            // Hindi script
            "ठीक",
            "ठीक है",
            "काम कर रहा",
            "काम कर रहा है",
            "चल रहा",
            "चल रहा है",
            "लाइट ठीक है",

            // Hindi transliterated
            "theek",
            "theek hai",
            "kaam kar raha",
            "chal raha"
        )

        val burningWords = listOf(
            // English
            "burning in day",
            "day burning",
            "light on in day",
            "daytime on",

            // Kannada script
            "ಹಗಲಲ್ಲಿ ಬೆಳಗುತ್ತಿದೆ",
            "ಹಗಲು ಹೊತ್ತಿದೆ",
            "ದಿನದಲ್ಲಿ ಹೊತ್ತಿದೆ",
            "ಹಗಲು ಲೈಟ್ ಆನ್",

            // Kannada transliterated
            "hagalli belaguttide",
            "hagalu hottide",
            "dinadalli hottide",
            "hagalu light on",

            // Hindi script
            "दिन में जल रहा",
            "दिन में जल रहा है",
            "दिन में चालू है",
            "दिन में लाइट ऑन है",

            // Hindi transliterated
            "din mein jal raha",
            "din me jal raha",
            "din mein chalu hai",
            "din me light on"
        )
        val isFused = fusedWords.any { lower.contains(it) }
        val isWorking = workingWords.any { lower.contains(it) }
        val isBurning = burningWords.any { lower.contains(it) }

        val matchedCount = listOf(isFused, isWorking, isBurning).count { it }

        if (matchedCount != 1) {
            return Pair(null, null)
        }

        val status = when {
            isFused -> LightStatus.Fused
            isBurning -> LightStatus.BurningInDay
            isWorking -> LightStatus.Working
            else -> null
        }

        return Pair(pole.poleId, status)
    }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?: ""

            val parsed = parseVoiceCommand(spokenText)

            if (parsed.first != null && parsed.second != null) {
                selectedPole = parsed.first
                viewModel.submit(parsed.first!!, parsed.second!!)
            } else {
                // ignore invalid/random speech
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Quick Report",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            label = { Text("Search streetlight pole") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredPoles) { pole ->
                OutlinedButton(
                    onClick = {
                        selectedPole = pole.poleId
                        search = pole.poleNumber
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(pole.poleNumber)
                }
            }
        }

        Text("Reporting for ${selectedPole ?: "Voice / Select a pole"}")

        ReportButton(
            label = "Working",
            status = LightStatus.Working,
            icon = Icons.Default.CheckCircle
        ) { issue ->
            selectedPole?.let { viewModel.submit(it, issue) }
        }

        ReportButton(
            label = "Fused",
            status = LightStatus.Fused,
            icon = Icons.Default.ReportProblem
        ) { issue ->
            selectedPole?.let { viewModel.submit(it, issue) }
        }

        ReportButton(
            label = "Burning in Day",
            status = LightStatus.BurningInDay,
            icon = Icons.Default.LightMode
        ) { issue ->
            selectedPole?.let { viewModel.submit(it, issue) }
        }

        ElevatedButton(
            onClick = {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                    putExtra(
                        RecognizerIntent.EXTRA_PROMPT,
                        "Speak pole number and issue clearly"
                    )

                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 5000)
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 5000)
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 7000)


                }
                voiceLauncher.launch(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Mic, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Voice Report")
        }

        state.message?.let {
            Text(it)
        }

        state.error?.let {
            Text(it)
        }
    }

}

@Composable
private fun ReportButton(
    label: String,
    status: LightStatus,
    icon: ImageVector,
    onClick: (LightStatus) -> Unit
) {
    Button(
        onClick = { onClick(status) },
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(icon, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(label)
    }
}