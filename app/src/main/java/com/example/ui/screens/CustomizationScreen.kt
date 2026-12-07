package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import kotlinx.coroutines.runBlocking

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomizationScreen(prefs: KeyboardPreferences, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()

    var transparency by remember { mutableFloatStateOf(0.75f) }
    var blurIntensity by remember { mutableFloatStateOf(15f) }
    var keyOpacity by remember { mutableFloatStateOf(0.85f) }
    var soundEnabled by remember { mutableStateOf(true) }
    var vibrationEnabled by remember { mutableStateOf(true) }
    var keyboardHeight by remember { mutableIntStateOf(250) }
    var fontSize by remember { mutableFloatStateOf(18f) }

    LaunchedEffect(key1 = true) {
        transparency = prefs.transparencyFlow.first()
        blurIntensity = prefs.blurIntensityFlow.first()
        keyOpacity = prefs.keyOpacityFlow.first()
        soundEnabled = prefs.soundEnabledFlow.first()
        vibrationEnabled = prefs.vibrationEnabledFlow.first()
        keyboardHeight = prefs.keyboardHeightFlow.first()
        fontSize = prefs.fontSizeFlow.first()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Keyboard Customization") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("Liquid Glass Appearance", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 16.sp)

            // Transparency
            Column {
                Text("Transparency: ${(transparency * 100).toInt()}%")
                Slider(
                    value = transparency,
                    onValueChange = { transparency = it; scope.launch { prefs.setTransparency(it) } },
                    valueRange = 0.4f..1f
                )
            }

            // Key Opacity
            Column {
                Text("Key Opacity: ${(keyOpacity * 100).toInt()}%")
                Slider(
                    value = keyOpacity,
                    onValueChange = { keyOpacity = it; scope.launch { prefs.setKeyOpacity(it) } },
                    valueRange = 0.3f..1f
                )
            }

            // Blur Intensity
            Column {
                Text("Blur Intensity: ${blurIntensity.toInt()}px")
                Slider(
                    value = blurIntensity,
                    onValueChange = { blurIntensity = it; scope.launch { prefs.setBlurIntensity(it) } },
                    valueRange = 0f..30f
                )
            }

            // Keyboard Height
            Column {
                Text("Keyboard Height: $keyboardHeight dp")
                Slider(
                    value = keyboardHeight.toFloat(),
                    onValueChange = { keyboardHeight = it.toInt(); scope.launch { prefs.setKeyboardHeight(it.toInt()) } },
                    valueRange = 200f..350f
                )
            }

            // Font Size
            Column {
                Text("Key Font Size: ${fontSize.toInt()} sp")
                Slider(
                    value = fontSize,
                    onValueChange = { fontSize = it; scope.launch { prefs.setFontSize(it) } },
                    valueRange = 14f..26f
                )
            }

            Divider()

            Text("Feedback & Haptics", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 16.sp)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Key Sound")
                Switch(checked = soundEnabled, onCheckedChange = { soundEnabled = it; scope.launch { prefs.setSoundEnabled(it) } })
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Key Vibration (Haptics)")
                Switch(checked = vibrationEnabled, onCheckedChange = { vibrationEnabled = it; scope.launch { prefs.setVibrationEnabled(it) } })
            }
        }
    }
}
