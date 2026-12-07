package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KeyboardPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextCorrectionScreen(prefs: KeyboardPreferences, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var suggestions by remember { mutableStateOf(true) }
    var autocorrect by remember { mutableStateOf(true) }
    var autoCap by remember { mutableStateOf(true) }
    var doubleSpacePeriod by remember { mutableStateOf(true) }

    LaunchedEffect(key1 = true) {
        suggestions = prefs.suggestionsEnabledFlow.first()
        autocorrect = prefs.autocorrectEnabledFlow.first()
        autoCap = prefs.autoCapitalizeFlow.first()
        doubleSpacePeriod = prefs.doubleSpacePeriodFlow.first()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Text Correction & Suggestions") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Assistance & Predictions", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Show suggestion strip", fontWeight = FontWeight.SemiBold)
                    Text("Display suggested words above keyboard", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = suggestions, onCheckedChange = { suggestions = it; scope.launch { prefs.setSuggestionsEnabled(it) } })
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Auto-correction", fontWeight = FontWeight.SemiBold)
                    Text("Correct misspelled words on space", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = autocorrect, onCheckedChange = { autocorrect = it; scope.launch { prefs.setAutocorrectEnabled(it) } })
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Auto-capitalization", fontWeight = FontWeight.SemiBold)
                    Text("Capitalize first letter of sentences", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = autoCap, onCheckedChange = { autoCap = it; scope.launch { prefs.setAutoCapitalize(it) } })
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Double-space period", fontWeight = FontWeight.SemiBold)
                    Text("Insert period with double space", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = doubleSpacePeriod, onCheckedChange = { doubleSpacePeriod = it; scope.launch { prefs.setDoubleSpacePeriod(it) } })
            }
        }
    }
}
