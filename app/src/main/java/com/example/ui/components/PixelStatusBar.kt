package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PixelStatusBar(
    settingsState: DayDreamSettingsState,
    modifier: Modifier = Modifier,
    onStatusBarClicked: () -> Unit = {}
) {
    val currentTime = remember {
        val sdf = if (settingsState.showClockSeconds) {
            SimpleDateFormat("h:mm:ss", Locale.getDefault())
        } else {
            SimpleDateFormat("h:mm", Locale.getDefault())
        }
        sdf.format(Date())
    }

    val amPm = remember {
        SimpleDateFormat("a", Locale.getDefault()).format(Date())
    }

    val dateStr = remember {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
    }

    val customPurple = Color(0xFFA855F7)
    val iconTint = if (settingsState.coloredStatusBarIcons) {
        settingsState.monetPalette.primary
    } else {
        customPurple
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onStatusBarClicked() }
    ) {
        // Battery Bar Option (Evolution X / DerpFest top edge battery line)
        if (settingsState.showBatteryBar) {
            val infiniteTransition = rememberInfiniteTransition(label = "battery_bar")
            val animatedRainbowOffset by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1000f,
                animationSpec = infiniteRepeatable(
                    animation = tween(4000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "rainbow_anim"
            )

            val barBrush = if (settingsState.batteryBarRainbow) {
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFF007F),
                        Color(0xFF7928CA),
                        Color(0xFF0070F3),
                        Color(0xFF00DFD8),
                        Color(0xFFFF007F)
                    ),
                    start = Offset(animatedRainbowOffset, 0f),
                    end = Offset(animatedRainbowOffset + 500f, 0f)
                )
            } else {
                Brush.horizontalGradient(
                    listOf(settingsState.monetPalette.primary, settingsState.monetPalette.secondary)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Color.Black.copy(alpha = 0.35f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(settingsState.batteryLevel / 100f)
                        .fillMaxHeight()
                        .background(barBrush)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // LEFT SECTION
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                // DayDream / Custom Logo if position is Left
                if (settingsState.statusLogo != StatusLogo.NONE && settingsState.statusLogoPosition == "Left") {
                    StatusLogoIcon(
                        logo = settingsState.statusLogo,
                        tint = iconTint,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                }

                // Clock if LEFT
                if (settingsState.clockPosition == ClockPosition.LEFT) {
                    ClockDisplay(
                        time = currentTime,
                        amPm = if (settingsState.showClockAmPm) amPm else null,
                        date = if (settingsState.showClockDate) dateStr else null,
                        tint = iconTint,
                        chipStyle = settingsState.clockChipStyle,
                        fontStyle = settingsState.clockFontStyle
                    )
                }

                // Network Traffic Indicator (Crisp, no blurry alpha box)
                if (settingsState.showNetworkTraffic) {
                    NetworkTrafficWidget(
                        downSpeed = settingsState.networkDownloadSpeed,
                        upSpeed = settingsState.networkUploadSpeed,
                        tint = iconTint,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }

            // CENTER SECTION (Pixel 6 Center Punch-Hole Camera Cutout)
            Box(
                modifier = Modifier
                    .size(width = 38.dp, height = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                if (settingsState.clockPosition == ClockPosition.CENTER) {
                    ClockDisplay(
                        time = currentTime,
                        amPm = if (settingsState.showClockAmPm) amPm else null,
                        date = null,
                        tint = iconTint,
                        chipStyle = settingsState.clockChipStyle,
                        fontStyle = settingsState.clockFontStyle
                    )
                } else {
                    // Pixel 6 Front Camera Punch Hole
                    Box(
                        modifier = Modifier
                            .size(13.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF080611))
                    ) {
                        // Subtle camera lens reflection ring
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .align(Alignment.Center)
                                .clip(CircleShape)
                                .background(Color(0xFF1E293B))
                        )
                    }
                }
            }

            // RIGHT SECTION
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                // VoLTE / VoWiFi crisp outlined badges (blur eliminated)
                if (settingsState.showVoWiFi) {
                    Box(
                        modifier = Modifier
                            .border(width = 1.dp, color = iconTint.copy(alpha = 0.7f), shape = RoundedCornerShape(2.dp))
                            .padding(horizontal = 3.dp, vertical = 0.5.dp)
                    ) {
                        Text(
                            text = "VoWiFi",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = iconTint
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }

                if (settingsState.showVoLTE) {
                    Box(
                        modifier = Modifier
                            .border(width = 1.dp, color = iconTint.copy(alpha = 0.7f), shape = RoundedCornerShape(2.dp))
                            .padding(horizontal = 3.dp, vertical = 0.5.dp)
                    ) {
                        Text(
                            text = "VoLTE",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = iconTint
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }

                // Wi-Fi icon
                Icon(
                    imageVector = Icons.Default.Wifi,
                    contentDescription = "Wi-Fi Connected",
                    tint = iconTint,
                    modifier = Modifier.size(15.dp)
                )

                Spacer(modifier = Modifier.width(4.dp))

                // Network Generation (4G / 5G / LTE)
                val netLabel = if (settingsState.use4gInsteadOfLte) "4G" else "5G"
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = netLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = iconTint
                    )
                    if (settingsState.showDataActivityArrows) {
                        Column(
                            modifier = Modifier.padding(start = 1.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "▲",
                                fontSize = 6.sp,
                                lineHeight = 6.sp,
                                color = if (settingsState.coloredStatusBarIcons) Color(0xFF10B981) else iconTint
                            )
                            Text(
                                text = "▼",
                                fontSize = 6.sp,
                                lineHeight = 6.sp,
                                color = if (settingsState.coloredStatusBarIcons) Color(0xFF38BDF8) else iconTint
                            )
                        }
                    }
                }

                // Android 17 / Pixel Privacy Indicator Dot (Camera / Mic active)
                if (settingsState.showPrivacyIndicators) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981))
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Custom Battery Renderer (Sharp vector & integer-aligned canvas)
                BatteryView(
                    style = settingsState.batteryStyle,
                    percentMode = settingsState.batteryPercent,
                    level = settingsState.batteryLevel,
                    isCharging = settingsState.isCharging,
                    tint = iconTint
                )

                // DayDream / Custom Logo if position is Right
                if (settingsState.statusLogo != StatusLogo.NONE && settingsState.statusLogoPosition == "Right") {
                    Spacer(modifier = Modifier.width(4.dp))
                    StatusLogoIcon(
                        logo = settingsState.statusLogo,
                        tint = iconTint
                    )
                }

                // Clock if RIGHT
                if (settingsState.clockPosition == ClockPosition.RIGHT) {
                    Spacer(modifier = Modifier.width(6.dp))
                    ClockDisplay(
                        time = currentTime,
                        amPm = if (settingsState.showClockAmPm) amPm else null,
                        date = null,
                        tint = iconTint,
                        chipStyle = settingsState.clockChipStyle,
                        fontStyle = settingsState.clockFontStyle
                    )
                }
            }
        }
    }
}

@Composable
fun ClockDisplay(
    time: String,
    amPm: String?,
    date: String?,
    tint: Color,
    chipStyle: ClockChipStyle = ClockChipStyle.NONE,
    fontStyle: ClockFontStyle = ClockFontStyle.OUTFIT
) {
    val fontFamily = when (fontStyle) {
        ClockFontStyle.DIGITAL -> FontFamily.Monospace
        ClockFontStyle.SPACE_MONO -> FontFamily.Monospace
        ClockFontStyle.STOCK -> FontFamily.Default
        ClockFontStyle.OUTFIT -> FontFamily.SansSerif
    }

    val chipModifier = when (chipStyle) {
        ClockChipStyle.NONE -> Modifier
        ClockChipStyle.SOLID_PILL -> Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(tint.copy(alpha = 0.18f))
            .padding(horizontal = 7.dp, vertical = 2.dp)
        ClockChipStyle.ACCENT_BORDER -> Modifier
            .border(1.dp, tint.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp)
    }

    Row(
        modifier = chipModifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (date != null) {
            Text(
                text = date,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = fontFamily,
                color = tint.copy(alpha = 0.85f),
                modifier = Modifier.padding(end = 4.dp)
            )
        }
        Text(
            text = time,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = fontFamily,
            color = tint
        )
        if (amPm != null) {
            Text(
                text = " $amPm",
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = fontFamily,
                color = tint.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun NetworkTrafficWidget(
    downSpeed: String,
    upSpeed: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    // Sharp stacked indicator with crisp typography and zero blurry alpha bleed
    Column(
        modifier = modifier
            .padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "↓ $downSpeed",
            fontSize = 7.5.sp,
            fontWeight = FontWeight.Bold,
            color = tint,
            lineHeight = 8.sp
        )
        Text(
            text = "↑ $upSpeed",
            fontSize = 7.5.sp,
            fontWeight = FontWeight.Bold,
            color = tint.copy(alpha = 0.85f),
            lineHeight = 8.sp
        )
    }
}

@Composable
fun StatusLogoIcon(
    logo: StatusLogo,
    tint: Color,
    modifier: Modifier = Modifier
) {
    when (logo) {
        StatusLogo.DAYDREAM -> {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "DayDream Star",
                tint = tint,
                modifier = modifier.size(14.dp)
            )
        }
        StatusLogo.APPLE -> {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Apple Heart",
                tint = tint,
                modifier = modifier.size(13.dp)
            )
        }
        StatusLogo.PACMAN -> {
            Icon(
                imageVector = Icons.Default.SportsEsports,
                contentDescription = "Pacman Gaming",
                tint = tint,
                modifier = modifier.size(14.dp)
            )
        }
        StatusLogo.ANDROID_BOT -> {
            Icon(
                imageVector = Icons.Default.Android,
                contentDescription = "Android Bot",
                tint = tint,
                modifier = modifier.size(14.dp)
            )
        }
        StatusLogo.GHOST -> {
            Icon(
                imageVector = Icons.Default.Psychology,
                contentDescription = "Ghost Psy",
                tint = tint,
                modifier = modifier.size(14.dp)
            )
        }
        StatusLogo.LIGHTNING -> {
            Icon(
                imageVector = Icons.Default.Bolt,
                contentDescription = "Lightning",
                tint = Color(0xFFFBBF24),
                modifier = modifier.size(14.dp)
            )
        }
        StatusLogo.NONE -> {}
    }
}

@Composable
fun BatteryView(
    style: BatteryStyle,
    percentMode: BatteryPercentMode,
    level: Int,
    isCharging: Boolean,
    tint: Color
) {
    if (style == BatteryStyle.HIDDEN) return

    val batteryFillColor = when {
        isCharging -> Color(0xFF10B981)
        level <= 15 -> Color(0xFFEF4444)
        level <= 30 -> Color(0xFFF59E0B)
        else -> tint
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        // Percentage Next To Icon
        if (percentMode == BatteryPercentMode.NEXT_TO_ICON || style == BatteryStyle.BIG_TEXT) {
            Text(
                text = "$level%",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = tint,
                modifier = Modifier.padding(end = 4.dp)
            )
        }

        if (style != BatteryStyle.BIG_TEXT) {
            when (style) {
                BatteryStyle.PORTRAIT -> {
                    // Crisp Android Portrait Battery (snapped to integer-aligned geometry)
                    Box(
                        modifier = Modifier
                            .width(11.dp)
                            .height(18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 1.5.dp.toPx()
                            val capWidth = size.width * 0.44f
                            val capHeight = 2.dp.toPx()
                            val bodyTop = capHeight
                            val bodyHeight = size.height - capHeight

                            // Battery Terminal Cap
                            drawRoundRect(
                                color = tint,
                                topLeft = Offset((size.width - capWidth) / 2f, 0f),
                                size = Size(capWidth, capHeight),
                                cornerRadius = CornerRadius(1.dp.toPx())
                            )

                            // Battery Body Outline
                            drawRoundRect(
                                color = tint,
                                topLeft = Offset(0f, bodyTop),
                                size = Size(size.width, bodyHeight),
                                cornerRadius = CornerRadius(2.dp.toPx()),
                                style = Stroke(strokeWidth)
                            )

                            // Inner Level Fill (integer-aligned, no blurry fractional pixel bleed)
                            val innerWidth = size.width - (strokeWidth * 2)
                            val innerMaxHeight = bodyHeight - (strokeWidth * 2)
                            val fillHeight = innerMaxHeight * (level / 100f)
                            val fillTop = bodyTop + strokeWidth + (innerMaxHeight - fillHeight)

                            if (fillHeight > 0f) {
                                drawRoundRect(
                                    color = batteryFillColor,
                                    topLeft = Offset(strokeWidth, fillTop),
                                    size = Size(innerWidth, fillHeight),
                                    cornerRadius = CornerRadius(1.dp.toPx())
                                )
                            }
                        }

                        if (isCharging) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "Charging",
                                tint = Color.White,
                                modifier = Modifier.size(11.dp)
                            )
                        } else if (percentMode == BatteryPercentMode.INSIDE_ICON) {
                            Text(
                                text = "$level",
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (level > 45) Color.Black else Color.White
                            )
                        }
                    }
                }

                BatteryStyle.LANDSCAPE -> {
                    // Crisp Landscape battery pill
                    Box(
                        modifier = Modifier
                            .width(20.dp)
                            .height(11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 1.5.dp.toPx()
                            val capWidth = 2.dp.toPx()
                            val capHeight = size.height * 0.44f
                            val bodyWidth = size.width - capWidth

                            // Outline
                            drawRoundRect(
                                color = tint,
                                topLeft = Offset(0f, 0f),
                                size = Size(bodyWidth, size.height),
                                cornerRadius = CornerRadius(2.dp.toPx()),
                                style = Stroke(strokeWidth)
                            )

                            // Terminal Cap
                            drawRoundRect(
                                color = tint,
                                topLeft = Offset(bodyWidth, (size.height - capHeight) / 2f),
                                size = Size(capWidth, capHeight),
                                cornerRadius = CornerRadius(1.dp.toPx())
                            )

                            // Fill
                            val innerWidth = (bodyWidth - strokeWidth * 2) * (level / 100f)
                            val innerHeight = size.height - strokeWidth * 2
                            if (innerWidth > 0f) {
                                drawRoundRect(
                                    color = batteryFillColor,
                                    topLeft = Offset(strokeWidth, strokeWidth),
                                    size = Size(innerWidth, innerHeight),
                                    cornerRadius = CornerRadius(1.dp.toPx())
                                )
                            }
                        }

                        if (isCharging) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "Charging",
                                tint = Color.White,
                                modifier = Modifier.size(9.dp)
                            )
                        }
                    }
                }

                BatteryStyle.CIRCLE -> {
                    // Crisp Continuous Circle Battery
                    Box(
                        modifier = Modifier.size(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 1.75.dp.toPx()
                            // Crisp Background track
                            drawCircle(
                                color = tint.copy(alpha = 0.3f),
                                style = Stroke(strokeWidth)
                            )

                            // Progress arc
                            val sweepAngle = 360f * (level / 100f)
                            drawArc(
                                color = batteryFillColor,
                                startAngle = -90f,
                                sweepAngle = sweepAngle,
                                useCenter = false,
                                style = Stroke(strokeWidth, cap = StrokeCap.Round)
                            )
                        }

                        if (isCharging) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "Charging",
                                tint = batteryFillColor,
                                modifier = Modifier.size(10.dp)
                            )
                        } else if (percentMode == BatteryPercentMode.INSIDE_ICON) {
                            Text(
                                text = "$level",
                                fontSize = 6.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = tint
                            )
                        }
                    }
                }

                BatteryStyle.DOTTED_CIRCLE -> {
                    // DerpFest / Evolution X authentic Segmented Dotted Circle
                    Box(
                        modifier = Modifier.size(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 1.8.dp.toPx()
                            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(5.5f, 4.5f), 0f)

                            // Background dashed track
                            drawCircle(
                                color = tint.copy(alpha = 0.25f),
                                style = Stroke(width = strokeWidth, pathEffect = dashEffect)
                            )

                            // Progress dashed arc
                            val sweepAngle = 360f * (level / 100f)
                            drawArc(
                                color = batteryFillColor,
                                startAngle = -90f,
                                sweepAngle = sweepAngle,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, pathEffect = dashEffect)
                            )
                        }

                        if (isCharging) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "Charging",
                                tint = batteryFillColor,
                                modifier = Modifier.size(10.dp)
                            )
                        } else if (percentMode == BatteryPercentMode.INSIDE_ICON) {
                            Text(
                                text = "$level",
                                fontSize = 6.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = tint
                            )
                        }
                    }
                }

                BatteryStyle.IOS_CAPSULE -> {
                    // Crisp iOS capsule with solid border and inner fill
                    Box(
                        modifier = Modifier
                            .width(23.dp)
                            .height(12.dp)
                            .border(1.dp, tint.copy(alpha = 0.75f), RoundedCornerShape(6.dp))
                            .padding(1.5.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(level / 100f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(4.dp))
                                .background(batteryFillColor)
                        )
                        if (isCharging) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "Charging",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(9.dp)
                                    .align(Alignment.Center)
                            )
                        } else if (percentMode == BatteryPercentMode.INSIDE_ICON) {
                            Text(
                                text = "$level%",
                                fontSize = 6.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }

                else -> {}
            }
        }
    }
}
