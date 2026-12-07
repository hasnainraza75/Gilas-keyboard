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
fun LanguageSettingsScreen(prefs: KeyboardPreferences, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var currentLang by remember { mutableStateOf("en") }

    LaunchedEffect(key1 = true) {
        currentLang = prefs.currentLanguageFlow.first()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Languages & Layouts") },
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
            Text("Active Keyboard Layout", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("English (US)", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text("QWERTY standard layout", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                RadioButton(selected = currentLang == "en", onClick = {
                    currentLang = "en"
                    scope.launch { prefs.setCurrentLanguage("en") }
                })
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Urdu (اردو)", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text("Phonetic right-to-left layout", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                RadioButton(selected = currentLang == "ur", onClick = {
                    currentLang = "ur"
                    scope.launch { prefs.setCurrentLanguage("ur") }
                })
            }
        }
    }
}
