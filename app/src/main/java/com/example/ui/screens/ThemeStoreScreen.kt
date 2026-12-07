package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KeyboardPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

data class KeyboardThemeItem(val name: String, val colors: List<Color>)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeStoreScreen(prefs: KeyboardPreferences, onBack: () -> Unit) {
    val themes = listOf(
        KeyboardThemeItem("Frost Glass", listOf(Color.White, Color(0xFFE0E5EC))),
        KeyboardThemeItem("Obsidian Glass", listOf(Color(0xFF1A1A2E), Color(0xFF16213E))),
        KeyboardThemeItem("Rose Quartz", listOf(Color(0xFF2C1628), Color(0xFF4A154B))),
        KeyboardThemeItem("Emerald Glow", listOf(Color(0xFF0F2027), Color(0xFF203A43)))
    )

    var currentTheme by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(key1 = true) {
        currentTheme = prefs.currentThemeFlow.first()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Theme Store") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Check, contentDescription = "Back") // or arrow back
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            itemsIndexed(themes) { index, theme ->
                val isSelected = currentTheme == index
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clickable {
                            currentTheme = index
                            scope.launch {
                                prefs.setCurrentTheme(index)
                            }
                        }
                        .border(if (isSelected) 3.dp else 0.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(theme.colors))
                            .padding(16.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(theme.name, fontWeight = FontWeight.Bold, color = if (index == 0) Color.DarkGray else Color.White)
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}
