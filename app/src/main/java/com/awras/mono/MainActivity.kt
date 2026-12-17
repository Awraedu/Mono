package com.awras.mono

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.runtime.saveable.rememberSaveable
import com.awras.mono.core.model.Tool
import com.awras.mono.features.home.HomeScreen
import com.awras.mono.features.library.ToolLibraryScreen
import com.awras.mono.features.settings.SettingsScreen
import com.awras.mono.features.splash.SplashScreen
import com.awras.mono.ui.theme.DatumTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var themeMode by rememberSaveable { mutableIntStateOf(0) } // 0 = System, 1 = Dark, 2 = Light
            var hapticsEnabled by rememberSaveable { mutableStateOf(true) }
            var cornerRadiusDp by rememberSaveable { mutableIntStateOf(20) }

            DatumTheme(
                themeMode = themeMode,
                hapticsEnabled = hapticsEnabled,
                cornerRadiusDp = cornerRadiusDp,
            ) {
                var showSplash by remember { mutableStateOf(true) }
                var currentScreen by remember { mutableStateOf("home") }
                var activeTool by remember { mutableStateOf<Tool?>(null) }

                if (showSplash) {
                    SplashScreen { showSplash = false }
                } else {
                    // Handle Back press for tool, settings, and library screen navigation
                    if (activeTool != null) {
                        BackHandler {
                            activeTool = null
                        }
                    } else if (currentScreen == "library" || currentScreen == "settings") {
                        BackHandler {
                            currentScreen = "home"
                        }
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        // Base Main Screens (Home, Library & Settings)
                        AnimatedContent(
                            targetState = currentScreen,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                            },
                            label = "MainScreenTransition",
                        ) { screen ->
                            when (screen) {
                                "home" -> HomeScreen(
                                    onExploreClick = { currentScreen = "library" },
                                    onSettingsClick = { currentScreen = "settings" },
                                    onToolClick = { activeTool = it }
                                )
                                "library" -> ToolLibraryScreen(
                                    onBackClick = { currentScreen = "home" },
                                    onToolClick = { activeTool = it }
                                )
                                "settings" -> SettingsScreen(
                                    themeMode = themeMode,
                                    onThemeModeChange = { themeMode = it },
                                    hapticsEnabled = hapticsEnabled,
                                    onHapticsEnabledChange = { hapticsEnabled = it },
                                    cornerRadiusDp = cornerRadiusDp,
                                    onCornerRadiusDpChange = { cornerRadiusDp = it },
                                    onBackClick = { currentScreen = "home" }
                                )
                            }
                        }

                        // Active Tool Fullscreen Overlay (Horizontal Side Slide)
                        AnimatedVisibility(
                            visible = activeTool != null,
                            enter = slideInHorizontally(
                                initialOffsetX = { fullWidth -> fullWidth },
                                animationSpec = tween(300)
                            ) + fadeIn(animationSpec = tween(300)),
                            exit = slideOutHorizontally(
                                targetOffsetX = { fullWidth -> fullWidth },
                                animationSpec = tween(250)
                            ) + fadeOut(animationSpec = tween(250)),
                        ) {
                            activeTool?.let { tool ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(MaterialTheme.colorScheme.background)
                                ) {
                                    tool.content { activeTool = null }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
