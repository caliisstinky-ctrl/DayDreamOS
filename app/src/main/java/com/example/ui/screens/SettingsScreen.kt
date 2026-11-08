package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DayDreamSettingsState
import com.example.ui.components.PixelStatusBar
import com.example.viewmodel.DayDreamViewModel

@Composable
fun SettingsScreen(
    settingsState: DayDreamSettingsState,
    viewModel: DayDreamViewModel,
    initialTab: Int = 0,
    onBack: () -> Unit,
    onReplayBootAnimation: () -> Unit,
    onAndroid17Clicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    // Main Tab in Settings: 0 = Phone Settings, 1 = DayDream Space (DerpFest tab)
    var selectedMainTab by remember { mutableStateOf(initialTab) }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
            ) {
                PixelStatusBar(settingsState = settingsState)

                // Top Settings Header with Search & Back
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    // Search settings bar
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = if (selectedMainTab == 0) "Search settings" else "Search DayDream mods...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    // Profile Avatar
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(settingsState.monetPalette.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "P6",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // ==============================================================
                // DERPFEST STYLE MAIN TAB BAR IN SETTINGS APP
                // Tabs: [ Phone Settings | DayDream Space ]
                // ==============================================================
                TabRow(
                    selectedTabIndex = selectedMainTab,
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = settingsState.monetPalette.primary,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedMainTab]),
                            color = settingsState.monetPalette.primary
                        )
                    }
                ) {
                    Tab(
                        selected = selectedMainTab == 0,
                        onClick = {
                            viewModel.triggerVibration(context, 15)
                            selectedMainTab = 0
                        },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Phone Settings",
                                    fontSize = 13.sp,
                                    fontWeight = if (selectedMainTab == 0) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    )

                    Tab(
                        selected = selectedMainTab == 1,
                        onClick = {
                            viewModel.triggerVibration(context, 15)
                            selectedMainTab = 1
                        },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (selectedMainTab == 1) settingsState.monetPalette.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "DayDream Space",
                                    fontSize = 13.sp,
                                    fontWeight = if (selectedMainTab == 1) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        AnimatedContent(
            targetState = selectedMainTab,
            transitionSpec = {
                fadeIn() + slideInHorizontally { if (targetState == 1) it else -it } togetherWith
                        fadeOut() + slideOutHorizontally { if (targetState == 1) -it else it }
            },
            label = "settings_tab_switch",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { tabIndex ->
            if (tabIndex == 0) {
                // TAB 0: Clean Stock Android 17 Pixel Settings with DerpSpace Gateway
                PhoneSettingsTab(
                    settingsState = settingsState,
                    onOpenDayDreamSpace = {
                        viewModel.triggerVibration(context)
                        selectedMainTab = 1
                    },
                    onAndroid17Clicked = onAndroid17Clicked
                )
            } else {
                // TAB 1: DerpFest Style "DayDream Space" Customization Lounge!
                DayDreamModsContent(
                    viewModel = viewModel,
                    settingsState = settingsState,
                    context = context,
                    onReplayBootAnimation = onReplayBootAnimation,
                    onLaunchEasterEgg = onAndroid17Clicked,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun PhoneSettingsTab(
    settingsState: DayDreamSettingsState,
    onOpenDayDreamSpace: () -> Unit,
    onAndroid17Clicked: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "System Settings",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )
        }

        // FEATURED PROMINENT DAYDREAM SPACE CARD (DerpFest Style)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onOpenDayDreamSpace() },
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = settingsState.monetPalette.primary.copy(alpha = 0.12f)
                ),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.horizontalGradient(
                        listOf(settingsState.monetPalette.primary, settingsState.monetPalette.secondary)
                    ),
                    width = 1.5.dp
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(settingsState.monetPalette.primary, settingsState.monetPalette.accent)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "DayDream Space",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "DayDream Space",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = settingsState.monetPalette.primary
                            ) {
                                Text(
                                    text = "DERPFEST MODS",
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = "Status bar, Monet theming, DerpFest QS, Lockscreen UDFPS, Dream Island & Tensor tweaks",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Open Space",
                        tint = settingsState.monetPalette.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        // Standard Pixel Settings Groups
        item {
            SettingsCategoryCard(
                items = listOf(
                    SettingsItemData(
                        icon = Icons.Default.Wifi,
                        title = "Network & internet",
                        subtitle = "Wi-Fi 6E, Mobile 5G, Hotspot, SIMs"
                    ),
                    SettingsItemData(
                        icon = Icons.Default.Devices,
                        title = "Connected devices",
                        subtitle = "Bluetooth, Pixel Buds Pro, Fast Pair"
                    ),
                    SettingsItemData(
                        icon = Icons.Default.Apps,
                        title = "Apps",
                        subtitle = "Default apps, permissions, app clone"
                    ),
                    SettingsItemData(
                        icon = Icons.Default.Notifications,
                        title = "Notifications",
                        subtitle = "Notification history, conversations, bubbles"
                    )
                )
            )
        }

        item {
            SettingsCategoryCard(
                items = listOf(
                    SettingsItemData(
                        icon = Icons.Default.BatteryChargingFull,
                        title = "Battery",
                        subtitle = "${settingsState.batteryLevel}% • Fast charging (30W Tensor adapter)"
                    ),
                    SettingsItemData(
                        icon = Icons.Default.Storage,
                        title = "Storage",
                        subtitle = "42% used • 54 GB of 128 GB (Unlimited Photos active)"
                    ),
                    SettingsItemData(
                        icon = Icons.Default.VolumeUp,
                        title = "Sound & vibration",
                        subtitle = "Volume, Pixel Haptics, DayDream SoundFX"
                    ),
                    SettingsItemData(
                        icon = Icons.Default.BrightnessMedium,
                        title = "Display",
                        subtitle = "Smooth Display 90Hz, Dark theme, Night Light"
                    ),
                    SettingsItemData(
                        icon = Icons.Default.Palette,
                        title = "Wallpaper & style",
                        subtitle = "Monet color palette, Squircle themed icons"
                    )
                )
            )
        }

        item {
            SettingsCategoryCard(
                items = listOf(
                    SettingsItemData(
                        icon = Icons.Default.Security,
                        title = "Security & privacy",
                        subtitle = "Google Tensor Titan M2, In-display fingerprint unlock"
                    ),
                    SettingsItemData(
                        icon = Icons.Default.TouchApp,
                        title = "System & Gestures",
                        subtitle = "Gestures, Backup, Multiple users"
                    )
                )
            )
        }

        // About Phone
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAndroid17Clicked() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = "Pixel 6",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "About Google Pixel 6",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Android 17 • DayDreamOS 7.2 DreamWeaver (Official)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Device: oriole • Google Tensor G1 • Kernel 5.10-DayDream",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "💡 Tip: Tap 3 times to open Android 17 Easter Egg",
                            fontSize = 10.sp,
                            color = settingsState.monetPalette.primary.copy(alpha = 0.8f)
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Details",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

data class SettingsItemData(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val onClick: () -> Unit = {}
)

@Composable
fun SettingsCategoryCard(
    items: List<SettingsItemData>
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            items.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { item.onClick() }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Go",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (index < items.size - 1) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 70.dp, end = 16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}
