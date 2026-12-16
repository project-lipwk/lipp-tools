package com.lipp.tools.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lipp.tools.R

@Composable
fun GlassModifier(shape: RoundedCornerShape = RoundedCornerShape(16.dp)): Modifier =
    Modifier.clip(shape)
        .background(
            Brush.verticalGradient(
                listOf(Color(0x22FFFFFF), Color(0x0AFFFFFF), Color(0x05FFFFFF))
            )
        )
        .border(1.dp, LippGlassBorder, shape)
        .background(Color(0xCC14161C))

@Composable
fun TopHeader() {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_lipp_logo),
            contentDescription = "Lipp Tools Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp))
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Lipp Tools", color = LippText, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text("V.1.0 | 20261215", color = LippDim, fontSize = 11.sp)
        }
        Box(
            Modifier.clip(RoundedCornerShape(50))
                .background(Brush.verticalGradient(listOf(Color(0x44FFFFFF), Color(0x11FFFFFF))))
                .border(1.dp, LippGlassBorder, RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) { Text("ID", color = LippText, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun TweakCard(
    title: String, desc: String, icon: ImageVector,
    checked: Boolean, onChecked: (Boolean) -> Unit
) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(Color(0x22FFFFFF), Color(0x05FFFFFF))))
            .border(1.dp, LippGlassBorder, RoundedCornerShape(16.dp))
            .background(Color(0xCC16181F))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(LippBlue.copy(0.16f)),
                contentAlignment = Alignment.Center
            ) { Icon(icon, null, tint = LippBlue, modifier = Modifier.size(22.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = LippBlue, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(desc, color = LippDim, fontSize = 11.sp, lineHeight = 15.sp)
            }
            Spacer(Modifier.width(10.dp))
            Switch(
                checked = checked, onCheckedChange = onChecked,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White, checkedTrackColor = LippBlue,
                    uncheckedTrackColor = Color(0xFF2A2A31), uncheckedThumbColor = LippBlue
                )
            )
        }
    }
}

@Composable
fun InfoRow(label: String, value: String, icon: ImageVector) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(Color(0x18FFFFFF), Color(0x04FFFFFF))))
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(12.dp))
            .background(Color(0xCC14161C))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = LippBlue, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(label, color = LippBlue, fontSize = 10.sp)
            Text(value, color = LippText, fontSize = 13.sp)
        }
    }
}
