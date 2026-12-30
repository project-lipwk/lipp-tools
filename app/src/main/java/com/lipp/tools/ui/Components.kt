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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lipp.tools.R
import com.lipp.tools.util.Prefs

fun Modifier.glassCard(shape: RoundedCornerShape = RoundedCornerShape(16.dp)): Modifier =
    this.clip(shape)
        .background(Color(0xFF14161C))
        .border(1.dp, Color(0x22FFFFFF), shape)

fun Modifier.glassSoft(shape: RoundedCornerShape = RoundedCornerShape(12.dp)): Modifier =
    this.clip(shape)
        .background(Color(0xFF14161C))
        .border(1.dp, Color(0x22FFFFFF), shape)

@Composable
fun TopHeader() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    val licenseId = prefs.licenseId.ifEmpty { "—" }

    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_lipp_logo),
            contentDescription = "Nova X Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp))
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Nova X", color = LippText, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text("V.1.1", color = LippDim, fontSize = 11.sp)
        }
        Box(
            Modifier.clip(RoundedCornerShape(50))
                .background(Color(0xFF1E2028))
                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text("ID: $licenseId", color = LippText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun TweakCard(
    title: String,
    checked: Boolean,
    onChecked: (Boolean) -> Unit
) {
    val cardBg = if (checked) Color(0xCC18212D) else Color(0xFF14161C)
    val borderCol = if (checked) LippBlue.copy(0.55f) else Color(0x22FFFFFF)
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .border(1.dp, borderCol, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = LippBlue, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f))
            Spacer(Modifier.width(10.dp))
            Switch(
                checked = checked,
                onCheckedChange = onChecked,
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
            .glassSoft()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(label, color = LippBlue, fontSize = 10.sp)
            Text(value, color = LippText, fontSize = 13.sp)
        }
    }
}

@Composable
fun ProfileBox(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp)
        .clip(RoundedCornerShape(16.dp)).background(Color(0xFF14161C)).padding(vertical = 4.dp),
        content = content)
}

@Composable
fun InfoRow2(label: String, value: String, sub: String? = null, mono: Boolean = false, valueColor: Color = LippText) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = LippDim, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Column(horizontalAlignment = Alignment.End) {
            Text(value, color = valueColor, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                fontFamily = if (mono) androidx.compose.ui.text.font.FontFamily.Monospace else null)
            if (sub != null) Text(sub, color = LippDim, fontSize = 10.sp)
        }
    }
}

@Composable
fun Divider2() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
}
