package com.lipp.tools.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun LoadingOverlay(
    visible: Boolean,
    onComplete: () -> Unit
) {
    if (!visible) return

    var progress by remember { mutableStateOf(0) }
    var done by remember { mutableStateOf(false) }

    LaunchedEffect(visible) {
        progress = 0
        done = false
        while (progress < 100) {
            delay(15)
            progress = (progress + 2).coerceAtMost(100)
        }
        done = true
        delay(600)
        onComplete()
    }

    val animated by animateFloatAsState(
        targetValue = progress / 100f,
        animationSpec = tween(80), label = "progress"
    )

    Box(
        Modifier.fillMaxSize().background(Color(0xCC000000)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(160.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    val inset = 8.dp.toPx() / 2
                    val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                    // background ring
                    drawArc(
                        color = Color(0x33FFFFFF),
                        startAngle = 0f, sweepAngle = 360f, useCenter = false,
                        topLeft = Offset(inset, inset), size = arcSize, style = stroke
                    )
                    // progress arc (mulai dari atas, searah jarum jam)
                    drawArc(
                        color = Color(0xFF00E5A0),
                        startAngle = -90f,
                        sweepAngle = 360f * animated,
                        useCenter = false,
                        topLeft = Offset(inset, inset), size = arcSize, style = stroke
                    )
                }
                Text("$progress%", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(20.dp))
            if (done) {
                Text("✓ SUKSES", color = Color(0xFF00E5A0), fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            } else {
                Text("Memproses...", color = Color(0xFFB0B3C0), fontSize = 13.sp)
            }
        }
    }
}
