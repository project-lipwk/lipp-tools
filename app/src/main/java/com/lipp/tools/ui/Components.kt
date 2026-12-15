package com.lipp.tools.ui
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lipp.tools.R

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
            Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF232329))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) { Text("ID", color = LippText, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun TweakCard(title: String, desc: String, icon: ImageVector, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
        .clip(RoundedCornerShape(16.dp)).background(LippCard).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(LippRed.copy(0.12f)),
                contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = LippRed, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = LippRed, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(desc, color = LippDim, fontSize = 11.sp, lineHeight = 15.sp)
            }
            Spacer(Modifier.width(10.dp))
            Switch(checked = checked, onCheckedChange = onChecked,
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White,
                    checkedTrackColor = LippRed, uncheckedTrackColor = Color(0xFF2A2A31),
                    uncheckedThumbColor = LippRed))
        }
    }
}

@Composable
fun RedSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>,
              onChange: (Float) -> Unit, valueText: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(label, color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Slider(value = value, onValueChange = onChange, valueRange = range,
            colors = SliderDefaults.colors(thumbColor = LippRed, activeTrackColor = LippRed,
                inactiveTrackColor = Color(0xFF2A2A31)))
        if (valueText.isNotEmpty()) Text(valueText, color = LippDim, fontSize = 11.sp)
    }
}

@Composable
fun InfoRow(label: String, value: String, icon: ImageVector) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)
        .clip(RoundedCornerShape(10.dp)).background(Color(0xFF1A1416))
        .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = LippRed, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(label, color = LippRed, fontSize = 10.sp)
            Text(value, color = LippText, fontSize = 13.sp)
        }
    }
}
