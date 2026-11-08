package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.*
import com.example.ui.components.DreamIsland
import com.example.ui.components.PixelStatusBar
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    settingsState: DayDreamSettingsState,
    onOpenSettings: () -> Unit,
    onOpenDayDreamMods: () -> Unit,
    onOpenQuickSettings: () -> Unit,
    onLockPhone: () -> Unit,
    onOpenPowerMenu: () -> Unit,
    onTogglePlayback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentDate = remember {
        SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Pixel 6 DayDream Aesthetic Serene Wallpaper
        Image(
            painter = painterResource(id = R.drawable.daydream_wallpaper),
            contentDescription = "DayDreamOS Wallpaper",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle gradient overlay for readability and polish
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.25f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.55f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Pixel Status Bar (customized by DayDream Mods!)
            PixelStatusBar(
                settingsState = settingsState,
                onStatusBarClicked = onOpenQuickSettings
            )

            // Dream Island Dynamic Pill around punch hole
            DreamIsland(
                settingsState = settingsState,
                onTogglePlayback = onTogglePlayback
            )

            // Minimalist DayDream Header (Date/weather/fast-charge disabled per user request)
            DayDreamHeaderWidget(
                settingsState = settingsState,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .clickable { onOpenQuickSettings() }
            )

            // Real-Time Gaming FPS & CPU Overlay (Enabled via DayDream Lab)
            if (settingsState.showFpsCounter) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.8f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981)),
                    modifier = Modifier
                        .padding(end = 18.dp, top = 2.dp)
                        .align(Alignment.End)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${settingsState.fpsValue} FPS",
                            color = Color(0xFF10B981),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CPU: ${settingsState.cpuLoad}",
                            color = Color(0xFF38BDF8),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Quick Floating System Controls Bar (to easily trigger QS, Lock, Power)
            SystemControlsRow(
                onOpenQuickSettings = onOpenQuickSettings,
                onLockPhone = onLockPhone,
                onOpenPowerMenu = onOpenPowerMenu,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(22.dp))

            // App Icons Grid (Default: Squircle Adaptive Material You Icons!)
            AppGrid(
                settingsState = settingsState,
                onOpenSettings = onOpenSettings,
                onOpenDayDreamMods = onOpenDayDreamMods,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Pixel Google Search Bar
            PixelSearchBar(
                palette = settingsState.monetPalette,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Gesture Navigation Bar Pill
            GestureBarPill(
                length = settingsState.gesturePillLength,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
fun DayDreamHeaderWidget(
    settingsState: DayDreamSettingsState,
    modifier: Modifier = Modifier
) {
    if (settingsState.showClockDate || settingsState.lockScreenWeather) {
        Column(modifier = modifier) {
            if (settingsState.showClockDate) {
                val dateStr = remember { SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date()) }
                Text(
                    text = dateStr,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
            if (settingsState.lockScreenWeather) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.WbSunny,
                        contentDescription = "Weather",
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "72°F • Sunny",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.95f)
                    )
                }
            }
        }
    } else {
        // Ultra-clean minimal spacer when date and weather are disabled
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun SystemControlsRow(
    onOpenQuickSettings: () -> Unit,
    onLockPhone: () -> Unit,
    onOpenPowerMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Black.copy(alpha = 0.45f),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(
                listOf(Color.White.copy(alpha = 0.2f), Color.White.copy(alpha = 0.05f))
            ),
            width = 1.dp
        ),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpenQuickSettings() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Quick Settings",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Quick Settings",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onLockPhone() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Lock Screen",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Lock",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpenPowerMenu() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.PowerSettingsNew,
                    contentDescription = "Power Menu",
                    tint = Color(0xFFFF6B6B),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Power",
                    color = Color(0xFFFF6B6B),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun AppGrid(
    settingsState: DayDreamSettingsState,
    onOpenSettings: () -> Unit,
    onOpenDayDreamMods: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // Row 1: Core Apps including Settings and DayDream Mods!
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            AppIconItem(
                label = "Settings",
                icon = Icons.Default.Settings,
                settingsState = settingsState,
                onClick = onOpenSettings
            )

            // Direct shortcut to DayDream Mods!
            AppIconItem(
                label = "DayDream Mods",
                icon = Icons.Default.AutoAwesome,
                settingsState = settingsState,
                badge = "PRO",
                onClick = onOpenDayDreamMods
            )

            AppIconItem(
                label = "Photos",
                icon = Icons.Default.PhotoLibrary,
                settingsState = settingsState,
                badge = if (settingsState.spoofGooglePhotosUnlimited) "∞" else null,
                onClick = {}
            )

            AppIconItem(
                label = "Chrome",
                icon = Icons.Default.Language,
                settingsState = settingsState,
                onClick = {}
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Row 2: Dock Apps
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            AppIconItem(
                label = "Phone",
                icon = Icons.Default.Call,
                settingsState = settingsState,
                onClick = {}
            )

            AppIconItem(
                label = "Messages",
                icon = Icons.Default.ChatBubble,
                settingsState = settingsState,
                onClick = {}
            )

            AppIconItem(
                label = "Camera",
                icon = Icons.Default.PhotoCamera,
                settingsState = settingsState,
                onClick = {}
            )

            AppIconItem(
                label = "Play Store",
                icon = Icons.Default.Shop,
                settingsState = settingsState,
                onClick = {}
            )
        }
    }
}

@Composable
fun AppIconItem(
    label: String,
    icon: ImageVector,
    settingsState: DayDreamSettingsState,
    badge: String? = null,
    onClick: () -> Unit
) {
    // SQUIRCLE ADAPTIVE YOU ICONS
    val cornerRadius = when (settingsState.iconShape) {
        IconShape.SQUIRCLE -> 18.dp
        IconShape.CIRCLE -> 30.dp
        IconShape.ROUNDED_SQUARE -> 12.dp
        IconShape.TEARDROP -> 16.dp
        IconShape.HEXAGON -> 16.dp
    }

    val containerColor = if (settingsState.adaptiveThemedIcons) {
        // Material You Squircle Adaptive container with Monet tint
        settingsState.monetPalette.primary.copy(alpha = 0.24f)
    } else {
        Color(0xFF262335)
    }

    val iconTint = if (settingsState.adaptiveThemedIcons) {
        // Monochrome glyph tinted in primary Monet color
        settingsState.monetPalette.primary
    } else {
        Color.White
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(cornerRadius))
                .background(containerColor)
                .border(
                    width = 1.dp,
                    color = settingsState.monetPalette.primary.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(cornerRadius)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(28.dp)
            )

            if (badge != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(settingsState.monetPalette.primary)
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = badge,
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PixelSearchBar(
    palette: MonetPalette,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFF1E1A30).copy(alpha = 0.88f),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(
                listOf(palette.primary.copy(alpha = 0.4f), palette.secondary.copy(alpha = 0.2f))
            ),
            width = 1.dp
        ),
        modifier = modifier.height(50.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Google 'G' icon in Monet theme
            Text(
                text = "G",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.primary
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "Search or type URL...",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.weight(1f)
            )

            // Voice Search Mic
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Voice Search",
                tint = palette.secondary,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Google Lens
            Icon(
                imageVector = Icons.Default.CenterFocusWeak,
                contentDescription = "Google Lens",
                tint = palette.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun GestureBarPill(
    length: GesturePillLength,
    modifier: Modifier = Modifier
) {
    if (length == GesturePillLength.HIDDEN) return

    val pillWidth = when (length) {
        GesturePillLength.NORMAL -> 72.dp
        GesturePillLength.LONG -> 130.dp
        GesturePillLength.FULL_WIDTH -> 240.dp
        GesturePillLength.HIDDEN -> 0.dp
    }

    Box(
        modifier = modifier
            .width(pillWidth)
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Color.White.copy(alpha = 0.75f))
    )
}
