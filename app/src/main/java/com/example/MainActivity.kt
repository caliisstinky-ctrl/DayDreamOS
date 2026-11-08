package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.model.CurrentScreen
import com.example.ui.components.AdvancedPowerDialog
import com.example.ui.screens.*
import com.example.ui.theme.DayDreamOSTheme
import com.example.viewmodel.DayDreamViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: DayDreamViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Completely disable and hide the default Android OS system status bar
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController.hide(WindowInsetsCompat.Type.statusBars())

        setContent {
            val settingsState by viewModel.settingsState.collectAsState()
            val currentScreen by viewModel.currentScreen.collectAsState()
            val showPowerMenu by viewModel.showPowerMenu.collectAsState()
            val context = LocalContext.current

            // System Back Handler
            BackHandler(enabled = currentScreen != CurrentScreen.HOME) {
                if (!viewModel.navigateBack()) {
                    finish()
                }
            }

            DayDreamOSTheme(
                monetPalette = settingsState.monetPalette,
                pitchBlack = settingsState.pitchBlackTheme,
                darkTheme = settingsState.darkTheme,
                systemFont = settingsState.systemFont
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            fadeIn() + scaleIn(initialScale = 0.96f) togetherWith
                                    fadeOut() + scaleOut(targetScale = 0.96f)
                        },
                        label = "screen_transition"
                    ) { screen ->
                        when (screen) {
                            CurrentScreen.BOOT_ANIMATION -> {
                                BootAnimationScreen(
                                    settingsState = settingsState,
                                    onBootFinished = {
                                        viewModel.navigateTo(CurrentScreen.HOME)
                                    }
                                )
                            }

                            CurrentScreen.HOME -> {
                                HomeScreen(
                                    settingsState = settingsState,
                                    onOpenSettings = {
                                        viewModel.triggerVibration(context)
                                        viewModel.navigateTo(CurrentScreen.SETTINGS)
                                    },
                                    onOpenDayDreamMods = {
                                        viewModel.triggerVibration(context)
                                        viewModel.navigateTo(CurrentScreen.DAYDREAM_MODS)
                                    },
                                    onOpenQuickSettings = {
                                        viewModel.triggerVibration(context)
                                        viewModel.navigateTo(CurrentScreen.QUICK_SETTINGS)
                                    },
                                    onLockPhone = {
                                        viewModel.triggerVibration(context)
                                        viewModel.navigateTo(CurrentScreen.LOCKSCREEN)
                                    },
                                    onOpenPowerMenu = {
                                        viewModel.triggerVibration(context)
                                        viewModel.openPowerMenu()
                                    },
                                    onTogglePlayback = {
                                        viewModel.toggleIslandPlayback()
                                    }
                                )
                            }

                            CurrentScreen.SETTINGS -> {
                                SettingsScreen(
                                    settingsState = settingsState,
                                    viewModel = viewModel,
                                    initialTab = 0,
                                    onBack = { viewModel.navigateBack() },
                                    onReplayBootAnimation = {
                                        viewModel.navigateTo(CurrentScreen.BOOT_ANIMATION)
                                    },
                                    onAndroid17Clicked = {
                                        viewModel.triggerVibration(context)
                                        viewModel.onAndroid17Clicked()
                                    }
                                )
                            }

                            CurrentScreen.DAYDREAM_MODS -> {
                                SettingsScreen(
                                    settingsState = settingsState,
                                    viewModel = viewModel,
                                    initialTab = 1,
                                    onBack = { viewModel.navigateBack() },
                                    onReplayBootAnimation = {
                                        viewModel.navigateTo(CurrentScreen.BOOT_ANIMATION)
                                    },
                                    onAndroid17Clicked = {
                                        viewModel.triggerVibration(context)
                                        viewModel.onAndroid17Clicked()
                                    }
                                )
                            }

                            CurrentScreen.LOCKSCREEN -> {
                                LockScreenView(
                                    settingsState = settingsState,
                                    viewModel = viewModel,
                                    onUnlock = {
                                        viewModel.triggerVibration(context)
                                        viewModel.navigateTo(CurrentScreen.HOME)
                                    }
                                )
                            }

                            CurrentScreen.QUICK_SETTINGS -> {
                                QuickSettingsShade(
                                    settingsState = settingsState,
                                    viewModel = viewModel,
                                    onClose = { viewModel.navigateBack() },
                                    onOpenSettings = {
                                        viewModel.navigateTo(CurrentScreen.SETTINGS)
                                    },
                                    onOpenDayDreamMods = {
                                        viewModel.navigateTo(CurrentScreen.DAYDREAM_MODS)
                                    },
                                    onOpenPowerMenu = {
                                        viewModel.openPowerMenu()
                                    }
                                )
                            }

                            CurrentScreen.EASTER_EGG -> {
                                EasterEggScreen(
                                    settingsState = settingsState,
                                    onBack = { viewModel.navigateBack() }
                                )
                            }
                        }
                    }

                    // Advanced Power Menu Dialog
                    if (showPowerMenu) {
                        AdvancedPowerDialog(
                            settingsState = settingsState,
                            onDismiss = { viewModel.closePowerMenu() },
                            onRestart = { viewModel.restartSystem() },
                            onReplayBootAnimation = {
                                viewModel.closePowerMenu()
                                viewModel.navigateTo(CurrentScreen.BOOT_ANIMATION)
                            }
                        )
                    }
                }
            }
        }
    }
}
