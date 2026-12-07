package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.ClipboardRepository
import com.example.data.KeyboardPreferences
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private lateinit var prefs: KeyboardPreferences
    private lateinit var clipboardRepo: ClipboardRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = KeyboardPreferences(applicationContext)
        clipboardRepo = ClipboardRepository(applicationContext)

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = "splash") {
                        composable("splash") {
                            SplashScreen(onNavigateToMain = {
                                navController.navigate("welcome") {
                                    popUpTo("splash") { inclusive = true }
                                }
                            })
                        }
                        composable("welcome") {
                            WelcomeScreen(onGetStarted = {
                                navController.navigate("enable_keyboard") {
                                    popUpTo("welcome") { inclusive = true }
                                }
                            })
                        }
                        composable("enable_keyboard") {
                            EnableKeyboardScreen(onNext = {
                                navController.navigate("select_default")
                            })
                        }
                        composable("select_default") {
                            SelectDefaultKeyboardScreen(onFinishSetup = {
                                navController.navigate("dashboard") {
                                    popUpTo("enable_keyboard") { inclusive = true }
                                }
                            })
                        }
                        composable("dashboard") {
                            DashboardScreen(onNavigate = { route ->
                                navController.navigate(route)
                            })
                        }
                        composable("theme_store") {
                            ThemeStoreScreen(prefs = prefs, onBack = { navController.popBackStack() })
                        }
                        composable("customization") {
                            CustomizationScreen(prefs = prefs, onBack = { navController.popBackStack() })
                        }
                        composable("languages") {
                            LanguageSettingsScreen(prefs = prefs, onBack = { navController.popBackStack() })
                        }
                        composable("translation") {
                            TranslationSettingsScreen(onBack = { navController.popBackStack() })
                        }
                        composable("text_correction") {
                            TextCorrectionScreen(prefs = prefs, onBack = { navController.popBackStack() })
                        }
                        composable("clipboard") {
                            ClipboardScreen(clipboardRepo = clipboardRepo, onBack = { navController.popBackStack() })
                        }
                        composable("about") {
                            AboutScreen(onBack = { navController.popBackStack() })
                        }
                        composable("test_typing") {
                            TestTypingScreen(onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
