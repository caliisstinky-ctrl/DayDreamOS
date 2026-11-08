package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.components.PixelStatusBar
import com.example.viewmodel.DayDreamViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDreamModsScreen(
    viewModel: DayDreamViewModel,
    settingsState: DayDreamSettingsState,
    onBack: () -> Unit,
    onReplayBootAnimation: () -> Unit,
    onLaunchEasterEgg: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
            ) {
                PixelStatusBar(settingsState = settingsState)

                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = settingsState.monetPalette.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "DayDream Space",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "DerpFest & Evolution X Lounge",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                viewModel.triggerVibration(context)
                                onReplayBootAnimation()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayCircle,
                                contentDescription = "Boot Animation",
                                tint = settingsState.monetPalette.primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        DayDreamModsContent(
            viewModel = viewModel,
            settingsState = settingsState,
            context = context,
            onReplayBootAnimation = onReplayBootAnimation,
            onLaunchEasterEgg = onLaunchEasterEgg,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        )
    }
}

@Composable
fun DayDreamModsContent(
    viewModel: DayDreamViewModel,
    settingsState: DayDreamSettingsState,
    context: Context = LocalContext.current,
    onReplayBootAnimation: () -> Unit,
    onLaunchEasterEgg: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategoryIndex by remember { mutableStateOf(0) }

    val categories = listOf(
        ModCategory("Status Bar", Icons.Default.VerticalAlignTop),
        ModCategory("Quick Settings", Icons.Default.GridView),
        ModCategory("Themes & Monet", Icons.Default.Palette),
        ModCategory("Lock Screen", Icons.Default.ScreenLockPortrait),
        ModCategory("Gestures & Keys", Icons.Default.TouchApp),
        ModCategory("Dream Island", Icons.Default.SmartDisplay),
        ModCategory("DayDream Lab", Icons.Default.Science),
        ModCategory("About ROM", Icons.Default.Info)
    )

    Column(modifier = modifier) {
        // Horizontal Category Chips (DerpSpace style)
        ScrollableTabRow(
            selectedTabIndex = selectedCategoryIndex,
            edgePadding = 16.dp,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = settingsState.monetPalette.primary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedCategoryIndex]),
                    color = settingsState.monetPalette.primary
                )
            }
        ) {
            categories.forEachIndexed { index, cat ->
                Tab(
                    selected = selectedCategoryIndex == index,
                    onClick = {
                        viewModel.triggerVibration(context, 15)
                        selectedCategoryIndex = index
                    },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = cat.icon,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = cat.title, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(10.dp))
                // Live Interactive System Preview Card
                LiveSystemUiPreviewCard(
                    settingsState = settingsState,
                    context = context,
                    viewModel = viewModel
                )
            }

            when (selectedCategoryIndex) {
                0 -> {
                    // STATUS BAR CUSTOMIZATIONS
                    item {
                        SectionHeader(title = "Clock & Date Settings", icon = Icons.Default.AccessTime)
                    }
                    item {
                        ModCard {
                            Text(
                                text = "Clock Position",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SingleChoiceRow(
                                options = ClockPosition.values().map { it.label },
                                selectedIndex = ClockPosition.values().indexOf(settingsState.clockPosition),
                                onSelect = {
                                    viewModel.triggerVibration(context)
                                    viewModel.updateClockPosition(ClockPosition.values()[it])
                                }
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Clock Pill Chip Style (DerpFest / EvoX)",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SingleChoiceRow(
                                options = ClockChipStyle.values().map { it.label },
                                selectedIndex = ClockChipStyle.values().indexOf(settingsState.clockChipStyle),
                                onSelect = {
                                    viewModel.triggerVibration(context)
                                    viewModel.updateClockChipStyle(ClockChipStyle.values()[it])
                                }
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Clock Font Typography",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SingleChoiceRow(
                                options = ClockFontStyle.values().map { it.label },
                                selectedIndex = ClockFontStyle.values().indexOf(settingsState.clockFontStyle),
                                onSelect = {
                                    viewModel.triggerVibration(context)
                                    viewModel.updateClockFontStyle(ClockFontStyle.values()[it])
                                }
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            SwitchOptionRow(
                                title = "Show Clock Seconds",
                                subtitle = "Display real-time seconds in status bar",
                                checked = settingsState.showClockSeconds,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleClockSeconds()
                                }
                            )

                            SwitchOptionRow(
                                title = "Show AM / PM Indicator",
                                subtitle = "Small morning/evening meridian label",
                                checked = settingsState.showClockAmPm,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleClockAmPm()
                                }
                            )

                            SwitchOptionRow(
                                title = "Show Date in Status Bar",
                                subtitle = "Shows current day and month next to clock",
                                checked = settingsState.showClockDate,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleClockDate()
                                }
                            )
                        }
                    }

                    item {
                        SectionHeader(title = "Battery Customization", icon = Icons.Default.BatteryChargingFull)
                    }
                    item {
                        ModCard {
                            Text(
                                text = "Battery Icon Style",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SingleChoiceRow(
                                options = BatteryStyle.values().map { it.label },
                                selectedIndex = BatteryStyle.values().indexOf(settingsState.batteryStyle),
                                onSelect = {
                                    viewModel.triggerVibration(context)
                                    viewModel.updateBatteryStyle(BatteryStyle.values()[it])
                                }
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Battery Percentage Location",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SingleChoiceRow(
                                options = BatteryPercentMode.values().map { it.label },
                                selectedIndex = BatteryPercentMode.values().indexOf(settingsState.batteryPercent),
                                onSelect = {
                                    viewModel.triggerVibration(context)
                                    viewModel.updateBatteryPercent(BatteryPercentMode.values()[it])
                                }
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            SwitchOptionRow(
                                title = "Battery Bar on Top Edge",
                                subtitle = "DerpFest continuous glowing battery line along screen top",
                                checked = settingsState.showBatteryBar,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleBatteryBar()
                                }
                            )

                            if (settingsState.showBatteryBar) {
                                SwitchOptionRow(
                                    title = "Rainbow Gradient Battery Bar",
                                    subtitle = "Flowing animated RGB rainbow gradient",
                                    checked = settingsState.batteryBarRainbow,
                                    onCheckedChange = {
                                        viewModel.triggerVibration(context)
                                        viewModel.toggleBatteryBarRainbow()
                                    }
                                )
                            }
                        }
                    }

                    item {
                        SectionHeader(title = "Network, Logos & Indicators", icon = Icons.Default.Wifi)
                    }
                    item {
                        ModCard {
                            Text(
                                text = "Status Bar Custom Logo",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SingleChoiceRow(
                                options = StatusLogo.values().map { it.label },
                                selectedIndex = StatusLogo.values().indexOf(settingsState.statusLogo),
                                onSelect = {
                                    viewModel.triggerVibration(context)
                                    viewModel.updateStatusLogo(StatusLogo.values()[it])
                                }
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            SwitchOptionRow(
                                title = "Network Traffic Monitor",
                                subtitle = "Shows live download/upload speeds in status bar",
                                checked = settingsState.showNetworkTraffic,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleNetworkTraffic()
                                }
                            )

                            SwitchOptionRow(
                                title = "Data Activity Arrows (▲▼)",
                                subtitle = "Show network activity transfer arrows next to 5G",
                                checked = settingsState.showDataActivityArrows,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleDataActivityArrows()
                                }
                            )

                            SwitchOptionRow(
                                title = "VoLTE HD Icon",
                                subtitle = "Show Voice over LTE badge in status bar",
                                checked = settingsState.showVoLTE,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleVoLTE()
                                }
                            )

                            SwitchOptionRow(
                                title = "VoWiFi Icon",
                                subtitle = "Show Voice over Wi-Fi badge in status bar",
                                checked = settingsState.showVoWiFi,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleVoWiFi()
                                }
                            )

                            SwitchOptionRow(
                                title = "Use 4G Instead of LTE",
                                subtitle = "Shows 4G icon on cellular connection instead of 5G/LTE",
                                checked = settingsState.use4gInsteadOfLte,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleUse4gInsteadOfLte()
                                }
                            )

                            SwitchOptionRow(
                                title = "Privacy Indicator Dot",
                                subtitle = "Show green/orange dot for active camera/mic (Android 17)",
                                checked = settingsState.showPrivacyIndicators,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleShowPrivacyIndicators()
                                }
                            )

                            SwitchOptionRow(
                                title = "Colored Status Bar Icons",
                                subtitle = "Apply Monet theme accent to all status bar indicators",
                                checked = settingsState.coloredStatusBarIcons,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleColoredStatusBarIcons()
                                }
                            )
                        }
                    }
                }

                1 -> {
                    // QUICK SETTINGS
                    item {
                        SectionHeader(title = "Quick Settings Grid & Shapes", icon = Icons.Default.GridView)
                    }
                    item {
                        ModCard {
                            Text(
                                text = "QS Tile Shape Style",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SingleChoiceRow(
                                options = QsTileShape.values().map { it.label },
                                selectedIndex = QsTileShape.values().indexOf(settingsState.qsTileShape),
                                onSelect = {
                                    viewModel.triggerVibration(context)
                                    viewModel.updateQsTileShape(QsTileShape.values()[it])
                                }
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Quick Settings Columns",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SingleChoiceRow(
                                options = listOf("2 Columns", "3 Columns", "4 Columns"),
                                selectedIndex = settingsState.qsColumns - 2,
                                onSelect = {
                                    viewModel.triggerVibration(context)
                                    viewModel.updateQsColumns(it + 2)
                                }
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Brightness Slider Style",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SingleChoiceRow(
                                options = BrightnessSliderStyle.values().map { it.label },
                                selectedIndex = BrightnessSliderStyle.values().indexOf(settingsState.brightnessSliderStyle),
                                onSelect = {
                                    viewModel.triggerVibration(context)
                                    viewModel.updateBrightnessSliderStyle(BrightnessSliderStyle.values()[it])
                                }
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Brightness Slider Position",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SingleChoiceRow(
                                options = listOf("Top", "Bottom"),
                                selectedIndex = if (settingsState.brightnessSliderPosition == "Top") 0 else 1,
                                onSelect = {
                                    viewModel.triggerVibration(context)
                                    viewModel.updateBrightnessSliderPosition(if (it == 0) "Top" else "Bottom")
                                }
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            SwitchOptionRow(
                                title = "Show Data Usage in QS Footer",
                                subtitle = "Daily & monthly Tensor 5G cellular usage metrics",
                                checked = settingsState.showDataUsageInQS,
                                onCheckedChange = { viewModel.triggerVibration(context) }
                            )
                        }
                    }
                }

                2 -> {
                    // THEMES & MONET
                    item {
                        SectionHeader(title = "Monet Palette Engine", icon = Icons.Default.Palette)
                    }
                    item {
                        ModCard {
                            Text(
                                text = "Select Monet Color Preset",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                MonetPalette.values().forEach { palette ->
                                    val isSelected = settingsState.monetPalette == palette
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (isSelected) palette.primary.copy(alpha = 0.15f)
                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                            )
                                            .clickable {
                                                viewModel.triggerVibration(context)
                                                viewModel.updateMonetPalette(palette)
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(palette.primary)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(palette.secondary)
                                        )
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Text(
                                            text = palette.label,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 14.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = "Selected",
                                                tint = palette.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            SwitchOptionRow(
                                title = "Squircle Adaptive Material You Icons",
                                subtitle = "DerpFest dynamic Monet tinted adaptive squircle icons",
                                checked = settingsState.adaptiveThemedIcons,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleAdaptiveThemedIcons()
                                }
                            )

                            SwitchOptionRow(
                                title = "Pitch Black (Pure AMOLED #000000)",
                                subtitle = "True black dark theme tuned for Pixel 6 OLED panel",
                                checked = settingsState.pitchBlackTheme,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.togglePitchBlack()
                                }
                            )
                        }
                    }

                    item {
                        SectionHeader(title = "Fonts & Icon Shapes", icon = Icons.Default.TextFields)
                    }
                    item {
                        ModCard {
                            Text(
                                text = "System Typography Font",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SingleChoiceRow(
                                options = SystemFont.values().map { it.label },
                                selectedIndex = SystemFont.values().indexOf(settingsState.systemFont),
                                onSelect = {
                                    viewModel.triggerVibration(context)
                                    viewModel.updateSystemFont(SystemFont.values()[it])
                                }
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "App Icon Shapes (Default: Squircle)",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SingleChoiceRow(
                                options = IconShape.values().map { it.label },
                                selectedIndex = IconShape.values().indexOf(settingsState.iconShape),
                                onSelect = {
                                    viewModel.triggerVibration(context)
                                    viewModel.updateIconShape(IconShape.values()[it])
                                }
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "System UI Corner Radius: ${settingsState.uiCornerRadius}dp",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Slider(
                                value = settingsState.uiCornerRadius.toFloat(),
                                onValueChange = {
                                    viewModel.updateUiCornerRadius(it.toInt())
                                },
                                valueRange = 6f..28f,
                                steps = 5,
                                colors = SliderDefaults.colors(
                                    thumbColor = settingsState.monetPalette.primary,
                                    activeTrackColor = settingsState.monetPalette.primary
                                )
                            )
                        }
                    }
                }

                3 -> {
                    // LOCK SCREEN & UDFPS
                    item {
                        SectionHeader(title = "Lock Screen Clock Styles", icon = Icons.Default.LockClock)
                    }
                    item {
                        ModCard {
                            Text(
                                text = "Lock Screen Clock Layout",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SingleChoiceRow(
                                options = LockClockStyle.values().map { it.label },
                                selectedIndex = LockClockStyle.values().indexOf(settingsState.lockClockStyle),
                                onSelect = {
                                    viewModel.triggerVibration(context)
                                    viewModel.updateLockClockStyle(LockClockStyle.values()[it])
                                }
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            SwitchOptionRow(
                                title = "Depth Wallpaper Clock Effect",
                                subtitle = "3D depth layering against celestial wallpaper (Android 17)",
                                checked = settingsState.depthWallpaperClock,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleDepthWallpaperClock()
                                }
                            )

                            SwitchOptionRow(
                                title = "Lock Screen Weather Widget",
                                subtitle = "Real-time temperature and climate conditions",
                                checked = settingsState.lockScreenWeather,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleLockScreenWeather()
                                }
                            )

                            SwitchOptionRow(
                                title = "Double Tap to Sleep",
                                subtitle = "Tap twice on empty lockscreen area to turn display off",
                                checked = settingsState.doubleTapToSleep,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleDoubleTapToSleep()
                                }
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Left Lock Screen Shortcut",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SingleChoiceRow(
                                options = LockscreenShortcut.values().map { it.label },
                                selectedIndex = LockscreenShortcut.values().indexOf(settingsState.leftLockShortcut),
                                onSelect = {
                                    viewModel.triggerVibration(context)
                                    viewModel.updateLeftLockShortcut(LockscreenShortcut.values()[it])
                                }
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Right Lock Screen Shortcut",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SingleChoiceRow(
                                options = LockscreenShortcut.values().map { it.label },
                                selectedIndex = LockscreenShortcut.values().indexOf(settingsState.rightLockShortcut),
                                onSelect = {
                                    viewModel.triggerVibration(context)
                                    viewModel.updateRightLockShortcut(LockscreenShortcut.values()[it])
                                }
                            )
                        }
                    }

                    item {
                        SectionHeader(title = "Pixel 6 In-Display Fingerprint (UDFPS)", icon = Icons.Default.Fingerprint)
                    }
                    item {
                        UdfpsCustomizerCard(
                            settingsState = settingsState,
                            viewModel = viewModel,
                            context = context
                        )
                    }
                }

                4 -> {
                    // GESTURES & HARDWARE
                    item {
                        SectionHeader(title = "Navigation Bar & Hardware Keys", icon = Icons.Default.TouchApp)
                    }
                    item {
                        ModCard {
                            Text(
                                text = "Gesture Navigation Bar Pill Length",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SingleChoiceRow(
                                options = GesturePillLength.values().map { it.label },
                                selectedIndex = GesturePillLength.values().indexOf(settingsState.gesturePillLength),
                                onSelect = {
                                    viewModel.triggerVibration(context)
                                    viewModel.updateGesturePillLength(GesturePillLength.values()[it])
                                }
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            SwitchOptionRow(
                                title = "Advanced Power Menu",
                                subtitle = "Adds Recovery, Fastboot, and SystemUI restart to power dialog",
                                checked = settingsState.advancedPowerMenu,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleAdvancedPowerMenu()
                                }
                            )

                            SwitchOptionRow(
                                title = "Volume Rocker Skip Tracks",
                                subtitle = "Long-press volume up/down to seek music while screen is off",
                                checked = settingsState.volumeSkipTracks,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleVolumeSkipTracks()
                                }
                            )

                            SwitchOptionRow(
                                title = "Long Press Power for Torch",
                                subtitle = "Turns on dual LED flash when screen is locked",
                                checked = settingsState.torchLongPressPower,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleTorchLongPressPower()
                                }
                            )

                            SwitchOptionRow(
                                title = "Three-Finger Swipe Screenshot",
                                subtitle = "Quick capture gesture with instant markup",
                                checked = settingsState.threeFingerScreenshot,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleThreeFingerScreenshot()
                                }
                            )
                        }
                    }
                }

                5 -> {
                    // DREAM ISLAND & NOTIFICATIONS
                    item {
                        SectionHeader(title = "Dream Island & Edge Lighting", icon = Icons.Default.SmartDisplay)
                    }
                    item {
                        ModCard {
                            SwitchOptionRow(
                                title = "Enable Dream Island",
                                subtitle = "Dynamic smart pill around Pixel 6 camera hole punch",
                                checked = settingsState.dreamIslandEnabled,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleDreamIsland()
                                }
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            SwitchOptionRow(
                                title = "Edge Lighting on Notifications",
                                subtitle = "Radiant neon aura around phone bezel when notifications arrive",
                                checked = settingsState.edgeLightingEnabled,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleEdgeLighting()
                                }
                            )

                            if (settingsState.edgeLightingEnabled) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Edge Lighting Color",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                SingleChoiceRow(
                                    options = EdgeLightingColor.values().map { it.label },
                                    selectedIndex = EdgeLightingColor.values().indexOf(settingsState.edgeLightingColor),
                                    onSelect = {
                                        viewModel.triggerVibration(context)
                                        viewModel.updateEdgeLightingColor(EdgeLightingColor.values()[it])
                                    }
                                )
                            }
                        }
                    }
                }

                6 -> {
                    // DAYDREAM LAB (PIXEL 6 & TENSOR G1 EXCLUSIVES)
                    item {
                        SectionHeader(title = "Pixel 6 & Tensor G1 Tweaks", icon = Icons.Default.Science)
                    }
                    item {
                        ModCard {
                            SwitchOptionRow(
                                title = "Unlimited Google Photos Backup",
                                subtitle = "Spoofs Pixel XL storage tier for lifetime original quality photos",
                                checked = settingsState.spoofGooglePhotosUnlimited,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleSpoofGooglePhotos()
                                }
                            )

                            SwitchOptionRow(
                                title = "Unlock High FPS in Games",
                                subtitle = "Force 90Hz & 120Hz unlock in Genshin, PUBG, Call of Duty",
                                checked = settingsState.unlockHighFpsGaming,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleUnlockHighFps()
                                }
                            )

                            SwitchOptionRow(
                                title = "360Hz Extreme Touch Sampling",
                                subtitle = "Overclocks Pixel 6 touch controller for zero gaming latency",
                                checked = settingsState.extremeTouchPolling,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleExtremeTouch()
                                }
                            )

                            SwitchOptionRow(
                                title = "Tensor AI Clear Calling Magic",
                                subtitle = "Enhanced TPU speech isolation neural model",
                                checked = settingsState.tensorAiCallingEnhancer,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleTensorAiCalling()
                                }
                            )

                            SwitchOptionRow(
                                title = "Real-Time FPS & CPU Overlay",
                                subtitle = "Floating 90Hz performance HUD on Home Screen",
                                checked = settingsState.showFpsCounter,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.toggleFpsCounter()
                                }
                            )

                            SwitchOptionRow(
                                title = "Pocket Mode Sensor Guard",
                                subtitle = "Uses Pixel 6 proximity sensor to prevent pocket dialing",
                                checked = settingsState.pocketMode,
                                onCheckedChange = {
                                    viewModel.triggerVibration(context)
                                    viewModel.togglePocketMode()
                                }
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Google Tensor G1 Performance Profile",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            TensorProfile.values().forEach { profile ->
                                val isSelected = settingsState.tensorProfile == profile
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) settingsState.monetPalette.primary.copy(alpha = 0.15f)
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                        )
                                        .clickable {
                                            viewModel.triggerVibration(context)
                                            viewModel.updateTensorProfile(profile)
                                        }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            viewModel.triggerVibration(context)
                                            viewModel.updateTensorProfile(profile)
                                        },
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = settingsState.monetPalette.primary
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = profile.label,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = profile.description,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }
                    }
                }

                7 -> {
                    // ABOUT ROM & REPLAY BOOT ANIMATION
                    item {
                        SectionHeader(title = "DayDreamOS Information", icon = Icons.Default.Info)
                    }
                    item {
                        ModCard {
                            Text(
                                text = "DayDreamOS 7.2 • DreamWeaver",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = settingsState.monetPalette.primary
                            )
                            Text(
                                text = "Built for Google Pixel 6 (oriole) • Android 17",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            InfoRow("Maintainer", "DayDream Team (Official)")
                            InfoRow("Kernel", "5.10.205-DayDream-Netlink+")
                            InfoRow("SELinux", "Enforcing")
                            InfoRow("Build ID", "DDOS-20261108-ORIOLE-OFFICIAL")
                            InfoRow("Security Patch", "November 5, 2026")

                            Spacer(modifier = Modifier.height(16.dp))

                            // Calming Boot Animation Button
                            Button(
                                onClick = {
                                    viewModel.triggerVibration(context)
                                    onReplayBootAnimation()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = settingsState.monetPalette.primary
                                )
                            ) {
                                Icon(imageVector = Icons.Default.PlayCircle, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Play Calming Boot Animation", fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Easter egg launcher
                            OutlinedButton(
                                onClick = {
                                    viewModel.triggerVibration(context)
                                    onLaunchEasterEgg()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Celebration, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Launch Android 17 Easter Egg")
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Pixel 6 ROM Flashing Hub & Package Exporter
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = settingsState.monetPalette.primary.copy(alpha = 0.1f)
                                ),
                                border = CardDefaults.outlinedCardBorder().copy(
                                    brush = Brush.horizontalGradient(
                                        listOf(settingsState.monetPalette.primary, settingsState.monetPalette.secondary)
                                    ),
                                    width = 1.dp
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Terminal,
                                            contentDescription = null,
                                            tint = settingsState.monetPalette.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Pixel 6 ('oriole') Flashing Hub",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Spacer(modifier = Modifier.weight(1f))
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(0xFF10B981)
                                        ) {
                                            Text(
                                                text = "ZIP READY",
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = "Complete fastboot and recovery package prepared in /daydream_pixel6_rom_package.zip",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color.Black.copy(alpha = 0.6f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = "# Fastboot Flash Commands for Pixel 6:",
                                                fontSize = 10.sp,
                                                color = Color(0xFFC4B5FD),
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "fastboot flash boot_a boot.img\nfastboot flash init_boot_a init_boot.img\nfastboot --disable-verity flash vbmeta_a vbmeta.img\nfastboot reboot fastboot\nfastboot flash super super.img\nfastboot -w && fastboot reboot",
                                                fontSize = 10.sp,
                                                color = Color.White.copy(alpha = 0.85f),
                                                lineHeight = 14.sp
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Reset to defaults
                            TextButton(
                                onClick = {
                                    viewModel.triggerVibration(context)
                                    viewModel.resetToDefaults()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Reset All DayDream Mods to Defaults", color = Color(0xFFEF4444))
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

data class ModCategory(val title: String, val icon: ImageVector)

@Composable
fun LiveSystemUiPreviewCard(
    settingsState: DayDreamSettingsState,
    context: Context,
    viewModel: DayDreamViewModel
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(
                listOf(
                    settingsState.monetPalette.primary.copy(alpha = 0.5f),
                    settingsState.monetPalette.secondary.copy(alpha = 0.5f)
                )
            ),
            width = 1.dp
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Visibility,
                    contentDescription = null,
                    tint = settingsState.monetPalette.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "LIVE SYSTEM UI PREVIEW",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = settingsState.monetPalette.primary
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Pixel 6 (oriole)",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Live status bar simulator box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black)
                    .padding(vertical = 4.dp)
            ) {
                PixelStatusBar(settingsState = settingsState)
            }

            // Mini info strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(settingsState.monetPalette.primary.copy(alpha = 0.08f))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Theme: ${settingsState.monetPalette.label} • Battery: ${settingsState.batteryStyle.label} • Icons: ${settingsState.iconShape.label}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun UdfpsCustomizerCard(
    settingsState: DayDreamSettingsState,
    viewModel: DayDreamViewModel,
    context: Context
) {
    var isFingerprintPressed by remember { mutableStateOf(false) }
    var animationTriggered by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    val infiniteTransition = rememberInfiniteTransition(label = "udfps_idle")
    val idlePulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idle_pulse"
    )

    ModCard {
        Text(
            text = "Optical Sensor Icon Style",
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        SingleChoiceRow(
            options = UdfpsIcon.values().map { it.label },
            selectedIndex = UdfpsIcon.values().indexOf(settingsState.udfpsIcon),
            onSelect = {
                viewModel.triggerVibration(context)
                viewModel.updateUdfpsIcon(UdfpsIcon.values()[it])
            }
        )

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Unlock Light Animation Effect",
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        SingleChoiceRow(
            options = UdfpsAnimation.values().map { it.label },
            selectedIndex = UdfpsAnimation.values().indexOf(settingsState.udfpsAnimation),
            onSelect = {
                viewModel.triggerVibration(context)
                viewModel.updateUdfpsAnimation(UdfpsAnimation.values()[it])
            }
        )

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
        Spacer(modifier = Modifier.height(14.dp))

        // INTERACTIVE UDFPS TEST BENCH
        Text(
            text = "Interactive Optical Sensor Test",
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
        Text(
            text = "Press and hold the sensor below to test illumination & haptics:",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF090812)),
            contentAlignment = Alignment.Center
        ) {
            // Optical Sensor Target
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                isFingerprintPressed = true
                                animationTriggered = true
                                viewModel.triggerVibration(context, 45)
                                tryAwaitRelease()
                                isFingerprintPressed = false
                                coroutineScope.launch {
                                    delay(400)
                                    animationTriggered = false
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                // Glow effect when scanning
                if (isFingerprintPressed || animationTriggered) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF00FFCC),
                                    settingsState.monetPalette.primary,
                                    Color.Transparent
                                )
                            ),
                            radius = size.width * 0.95f
                        )
                    }
                }

                // Sensor border
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .border(
                            width = 2.dp,
                            color = if (isFingerprintPressed) Color(0xFF00FFCC)
                            else settingsState.monetPalette.primary.copy(alpha = 0.5f),
                            shape = CircleShape
                        )
                        .background(
                            if (isFingerprintPressed) Color(0xFF00FFCC).copy(alpha = 0.25f)
                            else Color.Transparent
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (settingsState.udfpsIcon) {
                            UdfpsIcon.DAYDREAM_SPARKLE -> Icons.Default.AutoAwesome
                            UdfpsIcon.CYBER_TARGET -> Icons.Default.FilterTiltShift
                            UdfpsIcon.NEON_FINGERPRINT -> Icons.Default.Fingerprint
                            UdfpsIcon.PIXEL_OPTICAL -> Icons.Default.LensBlur
                            UdfpsIcon.ARC_REACTOR -> Icons.Default.Stream
                        },
                        contentDescription = "Sensor",
                        tint = if (isFingerprintPressed) Color.White else settingsState.monetPalette.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Text(
                text = if (isFingerprintPressed) "Authenticating Google Tensor Titan M2..." else "Touch & Hold Sensor",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (isFingerprintPressed) Color(0xFF00FFCC) else Color.White.copy(alpha = 0.5f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
            )
        }
    }
}

@Composable
fun ModCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            content = content
        )
    }
}

@Composable
fun SectionHeader(title: String, icon: ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SingleChoiceRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        itemsIndexed(options) { index, option ->
            val isSelected = index == selectedIndex
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelect(index) }
            ) {
                Text(
                    text = option,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun SwitchOptionRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
