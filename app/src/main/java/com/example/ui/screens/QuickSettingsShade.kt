package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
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
import com.example.model.*
import com.example.ui.components.PixelStatusBar
import com.example.viewmodel.DayDreamViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun QuickSettingsShade(
    settingsState: DayDreamSettingsState,
    viewModel: DayDreamViewModel,
    onClose: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDayDreamMods: () -> Unit,
    onOpenPowerMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var brightnessValue by remember { mutableStateOf(0.78f) }

    val currentTime = remember {
        SimpleDateFormat("h:mm", Locale.getDefault()).format(Date())
    }
    val currentDate = remember {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0C0A17).copy(alpha = settingsState.qsTransparency))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Status bar at top
            PixelStatusBar(
                settingsState = settingsState,
                onStatusBarClicked = onClose
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header row
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = currentTime,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "$currentDate • Google Pixel 6",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Close shade button
                            IconButton(
                                onClick = {
                                    viewModel.triggerVibration(context)
                                    onClose()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowUp,
                                    contentDescription = "Close",
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                }

                // Brightness Slider (Top position)
                if (settingsState.brightnessSliderPosition == "Top") {
                    item {
                        BrightnessSliderCard(
                            value = brightnessValue,
                            onValueChange = { brightnessValue = it },
                            palette = settingsState.monetPalette,
                            style = settingsState.brightnessSliderStyle
                        )
                    }
                }

                // Quick Settings Tiles Grid
                item {
                    QsTilesGrid(
                        settingsState = settingsState,
                        viewModel = viewModel,
                        context = context,
                        onOpenDayDreamMods = onOpenDayDreamMods
                    )
                }

                // Brightness Slider (Bottom position)
                if (settingsState.brightnessSliderPosition == "Bottom") {
                    item {
                        BrightnessSliderCard(
                            value = brightnessValue,
                            onValueChange = { brightnessValue = it },
                            palette = settingsState.monetPalette,
                            style = settingsState.brightnessSliderStyle
                        )
                    }
                }

                // Active Notification Cards
                item {
                    Text(
                        text = "NOTIFICATIONS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.5f),
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                    )
                }

                item {
                    // DayDreamOS System Notification
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1A30)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(settingsState.monetPalette.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "DayDreamOS 7.2 • Tensor G1 Active",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Vanilla Dream official build • Unlimited Photos active",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }

                item {
                    // Media Player Notification
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1A30)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(settingsState.monetPalette.secondary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MusicNote,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = settingsState.islandSongTitle,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "${settingsState.islandArtist} • DayDream Soundscape",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.65f)
                                )
                            }
                            IconButton(onClick = { viewModel.toggleIslandPlayback() }) {
                                Icon(
                                    imageVector = if (settingsState.islandIsPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    tint = settingsState.monetPalette.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Quick Settings Footer with Power Menu & Settings buttons
            Surface(
                color = Color(0xFF141124),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Quick tile for DayDream Mods
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(settingsState.monetPalette.primary.copy(alpha = 0.15f))
                            .clickable {
                                viewModel.triggerVibration(context)
                                onOpenDayDreamMods()
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Mods",
                            tint = settingsState.monetPalette.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "DayDream Mods",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = settingsState.monetPalette.primary
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Settings Gear
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.1f))
                                .clickable {
                                    viewModel.triggerVibration(context)
                                    onOpenSettings()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Power Menu Button
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444).copy(alpha = 0.2f))
                                .clickable {
                                    viewModel.triggerVibration(context)
                                    onOpenPowerMenu()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PowerSettingsNew,
                                contentDescription = "Power",
                                tint = Color(0xFFFF6B6B),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BrightnessSliderCard(
    value: Float,
    onValueChange: (Float) -> Unit,
    palette: MonetPalette,
    style: BrightnessSliderStyle = BrightnessSliderStyle.STREAMLINED
) {
    when (style) {
        BrightnessSliderStyle.STREAMLINED -> {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF1E1A30),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.BrightnessLow,
                        contentDescription = "Brightness",
                        tint = palette.primary,
                        modifier = Modifier.size(20.dp)
                    )

                    Slider(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = palette.primary,
                            activeTrackColor = palette.primary,
                            inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                        )
                    )

                    Icon(
                        imageVector = Icons.Default.BrightnessHigh,
                        contentDescription = "High Brightness",
                        tint = palette.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        BrightnessSliderStyle.CYBERPUNK -> {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF0F0C1E),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, palette.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LUX",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.primary
                    )

                    Slider(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = palette.accent,
                            activeTrackColor = palette.primary,
                            inactiveTrackColor = palette.primary.copy(alpha = 0.2f)
                        )
                    )

                    Text(
                        text = "${(value * 100).toInt()}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.secondary
                    )
                }
            }
        }

        BrightnessSliderStyle.MINIMAL_THIN -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Brightness6,
                    contentDescription = "Brightness",
                    tint = palette.primary,
                    modifier = Modifier.size(18.dp)
                )

                Slider(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = palette.primary,
                        activeTrackColor = palette.primary,
                        inactiveTrackColor = Color.White.copy(alpha = 0.18f)
                    )
                )

                Text(
                    text = "${(value * 100).toInt()}%",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun QsTilesGrid(
    settingsState: DayDreamSettingsState,
    viewModel: DayDreamViewModel,
    context: Context,
    onOpenDayDreamMods: () -> Unit
) {
    val cornerRadius = when (settingsState.qsTileShape) {
        QsTileShape.MODERN_PILL -> 24.dp
        QsTileShape.GLASSMORPHIC -> 20.dp
        QsTileShape.SQUIRCLE -> 16.dp
        QsTileShape.CYBER_HEX -> 10.dp
        QsTileShape.MINIMAL_OUTLINE -> 14.dp
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Row 1
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QsTile(
                title = "Internet",
                subtitle = "Google Fiber 5G",
                icon = Icons.Default.Wifi,
                isActive = settingsState.wifiOn,
                activeColor = settingsState.monetPalette.primary,
                shape = RoundedCornerShape(cornerRadius),
                modifier = Modifier.weight(1f),
                onClick = {
                    viewModel.triggerVibration(context)
                    viewModel.toggleWifi()
                }
            )
            QsTile(
                title = "Bluetooth",
                subtitle = "Pixel Buds Pro",
                icon = Icons.Default.Bluetooth,
                isActive = settingsState.bluetoothOn,
                activeColor = settingsState.monetPalette.primary,
                shape = RoundedCornerShape(cornerRadius),
                modifier = Modifier.weight(1f),
                onClick = {
                    viewModel.triggerVibration(context)
                    viewModel.toggleBluetooth()
                }
            )
        }

        // Row 2
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // DayDream Mods Tile
            QsTile(
                title = "DayDream Mods",
                subtitle = "The Evolver",
                icon = Icons.Default.AutoAwesome,
                isActive = true,
                activeColor = settingsState.monetPalette.accent,
                shape = RoundedCornerShape(cornerRadius),
                modifier = Modifier.weight(1f),
                onClick = {
                    viewModel.triggerVibration(context)
                    onOpenDayDreamMods()
                }
            )
            QsTile(
                title = "Flashlight",
                subtitle = if (settingsState.flashlightOn) "On" else "Off",
                icon = if (settingsState.flashlightOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                isActive = settingsState.flashlightOn,
                activeColor = Color(0xFFFBBF24),
                shape = RoundedCornerShape(cornerRadius),
                modifier = Modifier.weight(1f),
                onClick = {
                    viewModel.triggerVibration(context)
                    viewModel.toggleFlashlight()
                }
            )
        }

        // Row 3
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QsTile(
                title = "Tensor Turbo",
                subtitle = settingsState.tensorProfile.label,
                icon = Icons.Default.Speed,
                isActive = settingsState.tensorProfile == TensorProfile.DAYDREAM_TURBO,
                activeColor = settingsState.monetPalette.primary,
                shape = RoundedCornerShape(cornerRadius),
                modifier = Modifier.weight(1f),
                onClick = {
                    viewModel.triggerVibration(context)
                    viewModel.updateTensorProfile(
                        if (settingsState.tensorProfile == TensorProfile.DAYDREAM_TURBO) TensorProfile.BALANCED
                        else TensorProfile.DAYDREAM_TURBO
                    )
                }
            )
            QsTile(
                title = "Auto-rotate",
                subtitle = if (settingsState.autoRotateOn) "On" else "Locked",
                icon = Icons.Default.ScreenRotation,
                isActive = settingsState.autoRotateOn,
                activeColor = settingsState.monetPalette.primary,
                shape = RoundedCornerShape(cornerRadius),
                modifier = Modifier.weight(1f),
                onClick = {
                    viewModel.triggerVibration(context)
                    viewModel.toggleAutoRotate()
                }
            )
        }
    }
}

@Composable
fun QsTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isActive: Boolean,
    activeColor: Color,
    shape: RoundedCornerShape,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = if (isActive) activeColor else Color(0xFF1E1A30)
    val contentColor = if (isActive) Color.White else Color.White.copy(alpha = 0.85f)

    Surface(
        shape = shape,
        color = bg,
        modifier = modifier
            .clip(shape)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isActive) Color.White.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = contentColor.copy(alpha = 0.75f),
                    maxLines = 1
                )
            }
        }
    }
}
