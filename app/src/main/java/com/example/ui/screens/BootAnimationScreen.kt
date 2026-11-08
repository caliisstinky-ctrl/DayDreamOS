package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DayDreamSettingsState
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BootAnimationScreen(
    settingsState: DayDreamSettingsState,
    onBootFinished: () -> Unit
) {
    // Timer to automatically boot into system after 5.5s
    LaunchedEffect(Unit) {
        delay(5500)
        onBootFinished()
    }

    // Breathing pulse animation
    val infiniteTransition = rememberInfiniteTransition(label = "boot_loop")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val auraAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_alpha"
    )

    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -300f,
        targetValue = 800f,
        animationSpec = infiniteRepeatable(
            animation = tween(3500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    // Progress animation
    val bootProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        bootProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(5000, easing = FastOutSlowInEasing)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF080611),
                        Color(0xFF100C22),
                        Color(0xFF171233),
                        Color(0xFF0C091A)
                    )
                )
            )
            .clickable { onBootFinished() }, // Tap to skip boot screen
        contentAlignment = Alignment.Center
    ) {
        // Floating Calm Particles / Cosmic dust
        Canvas(modifier = Modifier.fillMaxSize()) {
            val particleCount = 40
            for (i in 0 until particleCount) {
                val angle = (i * 360f / particleCount) + (shimmerOffset * 0.05f * (i % 3 + 1))
                val radius = 90.dp.toPx() + ((i * 17) % 180).dp.toPx()
                val x = center.x + radius * cos(Math.toRadians(angle.toDouble())).toFloat()
                val y = center.y + radius * sin(Math.toRadians(angle.toDouble())).toFloat()
                val alpha = (0.2f + 0.5f * sin(Math.toRadians((angle * 2).toDouble())).toFloat()).coerceIn(0.1f, 0.8f)

                drawCircle(
                    color = if (i % 2 == 0) Color(0xFFC4B5FD).copy(alpha = alpha) else Color(0xFF67E8F9).copy(alpha = alpha),
                    radius = (1.5f + (i % 3)).dp.toPx(),
                    center = Offset(x, y)
                )
            }

            // Central peaceful aura ring
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF9C88FF).copy(alpha = auraAlpha * 0.45f),
                        Color(0xFF6366F1).copy(alpha = auraAlpha * 0.2f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = 210.dp.toPx() * pulseScale
                ),
                radius = 210.dp.toPx() * pulseScale,
                center = center
            )

            // Outer delicate orbit lines
            drawCircle(
                color = Color(0xFFA78BFA).copy(alpha = 0.18f),
                radius = 160.dp.toPx(),
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )
        }

        // Center Content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            // Calm glowing logo
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .scale(pulseScale),
                contentAlignment = Alignment.Center
            ) {
                // Soft glow background
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF9C88FF).copy(alpha = 0.5f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // DayDreamOS Logo Image
                Image(
                    painter = painterResource(id = R.drawable.daydream_logo),
                    contentDescription = "DayDreamOS Logo",
                    modifier = Modifier
                        .size(105.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Main ROM Title: "DayDreamOS"
            Text(
                text = "DayDreamOS",
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = Color(0xFFF5F3FF),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Calming subtitle
            Text(
                text = "Aesthetic Tranquility • Android 17",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp,
                color = Color(0xFFC4B5FD).copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = "Google Pixel 6 • Tensor G1 Edition",
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 0.5.sp,
                color = Color(0xFF94A3B8),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(44.dp))

            // Soft glowing progress bar
            Box(
                modifier = Modifier
                    .width(180.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White.copy(alpha = 0.12f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(bootProgress.value)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF818CF8),
                                    Color(0xFFC084FC),
                                    Color(0xFF38BDF8)
                                )
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (bootProgress.value < 0.35f) "Starting Tensor Core..."
                else if (bootProgress.value < 0.7f) "Initializing DayDream SystemUI..."
                else "Awakening DayDreamOS...",
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFFA5B4FC).copy(alpha = 0.75f)
            )
        }

        // Bottom skip badge
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.08f),
                modifier = Modifier.clickable { onBootFinished() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tap screen to enter DayDreamOS",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
