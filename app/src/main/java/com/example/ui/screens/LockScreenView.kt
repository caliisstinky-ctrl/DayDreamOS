package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.*
import com.example.ui.components.PixelStatusBar
import com.example.viewmodel.DayDreamViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LockScreenView(
    settingsState: DayDreamSettingsState,
    viewModel: DayDreamViewModel,
    onUnlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var isFingerprintHeld by remember { mutableStateOf(false) }
    var isUnlockedAnimation by remember { mutableStateOf(false) }

    val currentTime = remember {
        SimpleDateFormat("h:mm", Locale.getDefault()).format(Date())
    }
    val currentHours = remember {
        SimpleDateFormat("hh", Locale.getDefault()).format(Date())
    }
    val currentMinutes = remember {
        SimpleDateFormat("mm", Locale.getDefault()).format(Date())
    }
    val currentDate = remember {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
    }

    val infiniteTransition = rememberInfiniteTransition(label = "lock_idle")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        if (settingsState.doubleTapToSleep) {
                            viewModel.triggerVibration(context, 35)
                        }
                    }
                )
            }
    ) {
        // Pixel Wallpaper
        Image(
            painter = painterResource(id = R.drawable.daydream_wallpaper),
            contentDescription = "Wallpaper",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Dim overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.45f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.75f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Status bar on lockscreen
            PixelStatusBar(settingsState = settingsState)

            Spacer(modifier = Modifier.height(30.dp))

            // LOCK SCREEN CLOCK
            when (settingsState.lockClockStyle) {
                LockClockStyle.HYPER_DEPTH -> {
                    // Android 17 Hyper-Depth Dual Line (Big hours stacked on minutes)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = currentHours,
                            fontSize = 88.sp,
                            fontWeight = FontWeight.Bold,
                            color = settingsState.monetPalette.secondary.copy(alpha = 0.95f),
                            lineHeight = 84.sp,
                            letterSpacing = (-2).sp
                        )
                        Text(
                            text = currentMinutes,
                            fontSize = 88.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            lineHeight = 84.sp,
                            letterSpacing = (-2).sp
                        )
                    }
                }

                LockClockStyle.MINIMAL_VERTICAL -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$currentHours:$currentMinutes",
                            fontSize = 62.sp,
                            fontWeight = FontWeight.Light,
                            color = Color.White
                        )
                    }
                }

                LockClockStyle.BIG_ANALOG -> {
                    // Swiss Analog Clock
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.35f))
                            .border(2.dp, settingsState.monetPalette.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Hour hand
                            drawLine(
                                color = Color.White,
                                start = center,
                                end = Offset(center.x + 35f, center.y - 25f),
                                strokeWidth = 3.dp.toPx()
                            )
                            // Minute hand
                            drawLine(
                                color = settingsState.monetPalette.primary,
                                start = center,
                                end = Offset(center.x + 10f, center.y - 48f),
                                strokeWidth = 2.dp.toPx()
                            )
                            drawCircle(color = Color.White, radius = 4.dp.toPx())
                        }
                    }
                }

                LockClockStyle.CYBER_GLOW -> {
                    Text(
                        text = "$currentHours : $currentMinutes",
                        fontSize = 58.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF00FFCC),
                        letterSpacing = 2.sp
                    )
                }

                LockClockStyle.SERENE_TYPE -> {
                    Text(
                        text = currentTime,
                        fontSize = 68.sp,
                        fontWeight = FontWeight.Normal,
                        color = settingsState.monetPalette.primary,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Date & Weather Widget (Disabled by default per user request)
            if (settingsState.showClockDate || settingsState.lockScreenWeather) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.3f))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    if (settingsState.showClockDate) {
                        Text(
                            text = currentDate,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }

                    if (settingsState.lockScreenWeather) {
                        if (settingsState.showClockDate) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "• ", color = Color.White.copy(alpha = 0.6f))
                        }
                        Text(
                            text = "72°F ☀️",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFFBBF24)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Charging Info Pill
            if (settingsState.showChargingInfo) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.4f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "Charging",
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Charging rapidly • 30W Tensor Charging • 42 min until full",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // PIXEL 6 UNDER-DISPLAY OPTICAL FINGERPRINT SENSOR (UDFPS)
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                isFingerprintHeld = true
                                viewModel.triggerVibration(context, 45)
                                tryAwaitRelease()
                                isFingerprintHeld = false
                            },
                            onTap = {
                                // Instant unlock on tap or release
                                isUnlockedAnimation = true
                                viewModel.triggerVibration(context, 60)
                                coroutineScope.launch {
                                    delay(400)
                                    onUnlock()
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                // Optical flare / radiance animation when scanning
                if (isFingerprintHeld || isUnlockedAnimation) {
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

                // Sensor boundary
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .scale(if (isFingerprintHeld) 1.1f else pulseScale)
                        .clip(CircleShape)
                        .border(
                            width = 2.dp,
                            color = if (isFingerprintHeld) Color(0xFF00FFCC) else Color.White.copy(alpha = 0.6f),
                            shape = CircleShape
                        )
                        .background(
                            if (isFingerprintHeld) Color(0xFF00FFCC).copy(alpha = 0.35f)
                            else Color.Black.copy(alpha = 0.5f)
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
                        contentDescription = "Pixel 6 Fingerprint Sensor",
                        tint = if (isFingerprintHeld) Color.White else settingsState.monetPalette.primary,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isUnlockedAnimation) "DayDreamOS Unlocked!" else "Touch & Hold or Tap to Unlock",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (isUnlockedAnimation) Color(0xFF00FFCC) else Color.White.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Bottom lock screen shortcuts (Configured via DayDream Space)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LockShortcutIcon(
                    shortcut = settingsState.leftLockShortcut,
                    flashlightOn = settingsState.flashlightOn,
                    onClick = {
                        viewModel.triggerVibration(context)
                        when (settingsState.leftLockShortcut) {
                            LockscreenShortcut.FLASHLIGHT -> viewModel.toggleFlashlight()
                            LockscreenShortcut.CAMERA -> onUnlock()
                            LockscreenShortcut.DAYDREAM_MODS -> {
                                onUnlock()
                                viewModel.navigateTo(CurrentScreen.DAYDREAM_MODS)
                            }
                            LockscreenShortcut.WALLET, LockscreenShortcut.MUTE -> {}
                            LockscreenShortcut.NONE -> {}
                        }
                    }
                )

                LockShortcutIcon(
                    shortcut = settingsState.rightLockShortcut,
                    flashlightOn = settingsState.flashlightOn,
                    onClick = {
                        viewModel.triggerVibration(context)
                        when (settingsState.rightLockShortcut) {
                            LockscreenShortcut.FLASHLIGHT -> viewModel.toggleFlashlight()
                            LockscreenShortcut.CAMERA -> onUnlock()
                            LockscreenShortcut.DAYDREAM_MODS -> {
                                onUnlock()
                                viewModel.navigateTo(CurrentScreen.DAYDREAM_MODS)
                            }
                            LockscreenShortcut.WALLET, LockscreenShortcut.MUTE -> {}
                            LockscreenShortcut.NONE -> {}
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun LockShortcutIcon(
    shortcut: LockscreenShortcut,
    flashlightOn: Boolean,
    onClick: () -> Unit
) {
    if (shortcut == LockscreenShortcut.NONE) {
        Spacer(modifier = Modifier.size(46.dp))
        return
    }

    val icon = when (shortcut) {
        LockscreenShortcut.FLASHLIGHT -> if (flashlightOn) Icons.Default.FlashOn else Icons.Default.FlashOff
        LockscreenShortcut.CAMERA -> Icons.Default.PhotoCamera
        LockscreenShortcut.DAYDREAM_MODS -> Icons.Default.AutoAwesome
        LockscreenShortcut.WALLET -> Icons.Default.AccountBalanceWallet
        LockscreenShortcut.MUTE -> Icons.Default.VolumeOff
        LockscreenShortcut.NONE -> Icons.Default.Circle
    }

    val tint = when (shortcut) {
        LockscreenShortcut.FLASHLIGHT -> if (flashlightOn) Color(0xFFFBBF24) else Color.White
        LockscreenShortcut.DAYDREAM_MODS -> Color(0xFFA855F7)
        else -> Color.White
    }

    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f))
            .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = shortcut.label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}
