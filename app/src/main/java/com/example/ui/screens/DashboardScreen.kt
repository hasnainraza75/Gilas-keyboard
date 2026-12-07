package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class DashboardItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(onNavigate: (String) -> Unit) {
    val items = listOf(
        DashboardItem("Test Typing", "Try keyboard live", Icons.Default.Keyboard, "test_typing"),
        DashboardItem("Theme Store", "Choose liquid glass themes", Icons.Default.Palette, "theme_store"),
        DashboardItem("Customization", "Blur, transparency & sizing", Icons.Default.Tune, "customization"),
        DashboardItem("Languages", "English & Urdu layout", Icons.Default.Language, "languages"),
        DashboardItem("Translation", "Urdu & English translation", Icons.Default.Translate, "translation"),
        DashboardItem("Text Correction", "Autocorrect & dictionary", Icons.Default.AutoFixHigh, "text_correction"),
        DashboardItem("Clipboard", "Saved clips & snippets", Icons.Default.ContentPaste, "clipboard"),
        DashboardItem("Enable Keyboard", "System input settings", Icons.Default.Settings, "enable_keyboard"),
        DashboardItem("About & Privacy", "Version 1.0 & info", Icons.Default.Info, "about")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Glass Keyboard Hub", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items) { item ->
                DashboardCard(item = item, onClick = { onNavigate(item.route) })
            }
        }
    }
}

@Composable
fun DashboardCard(item: DashboardItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(item.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            Column {
                Text(text = item.title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(text = item.subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
