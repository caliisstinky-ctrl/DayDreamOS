package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DayDreamSettingsState
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun EasterEggScreen(
    settingsState: DayDreamSettingsState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var rotationAngle by remember { mutableStateOf(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "easter_spin")
    val autoAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auto_spin"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF2E1065),
                        Color(0xFF0F0728),
                        Color(0xFF060312)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    rotationAngle += dragAmount.x * 0.5f
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Starfield & Orbit canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val totalAngle = autoAngle + rotationAngle

            // Cosmic orbits
            for (r in listOf(120.dp.toPx(), 170.dp.toPx(), 220.dp.toPx())) {
                drawCircle(
                    color = Color(0xFFC084FC).copy(alpha = 0.2f),
                    radius = r,
                    style = Stroke(1.5.dp.toPx())
                )
            }

            // Orbiting planets
            for (i in 0..6) {
                val pAngle = totalAngle * (i + 1) * 0.35f + (i * 55f)
                val dist = 120.dp.toPx() + (i * 16).dp.toPx()
                val px = center.x + dist * cos(Math.toRadians(pAngle.toDouble())).toFloat()
                val py = center.y + dist * sin(Math.toRadians(pAngle.toDouble())).toFloat()

                drawCircle(
                    color = if (i % 2 == 0) Color(0xFF38BDF8) else Color(0xFFF472B6),
                    radius = (4 + i).dp.toPx(),
                    center = Offset(px, py)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            // Android 17 Core Disc
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                settingsState.monetPalette.primary,
                                Color(0xFF4C1D95),
                                Color(0xFF1E1B4B)
                            )
                        )
                    )
                    .clickable { rotationAngle += 45f },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = "17",
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        lineHeight = 72.sp
                    )
                    Text(
                        text = "VANILLA DREAM",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        color = Color(0xFFE9D5FF)
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            Text(
                text = "DayDreamOS 7.2",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Google Pixel 6 • Tensor G1 Edition\nCustom ROM for the Dreamers",
                fontSize = 14.sp,
                color = Color(0xFFC4B5FD),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            Button(
                onClick = onBack,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = settingsState.monetPalette.primary
                )
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Return to DayDreamOS", fontWeight = FontWeight.Bold)
            }
        }
    }
}
