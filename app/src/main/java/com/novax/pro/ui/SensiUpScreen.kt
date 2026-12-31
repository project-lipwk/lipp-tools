package com.novax.pro.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novax.pro.shizuku.AdbTweaks
import com.novax.pro.shizuku.ShizukuManager
import com.novax.pro.util.Prefs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ResPreset(val name: String, val w: Int, val h: Int, val dpi: Int)

@Composable
fun SensiUpScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TopHeader()
        Text("SensiUp", color = LippText, fontSize = 20.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp))
        Text("(Kosong — fitur dipindah ke Optimasi)", color = LippDim, fontSize = 12.sp)
    }
}

@Composable
fun GlassInfo(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(14.dp)).background(Color(0xFF14161C))
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = LippDim, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(value, color = LippText, fontSize = 13.sp, fontWeight = FontWeight.Bold,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
    }
}

@Composable
fun ResField(value: String, onValue: (String) -> Unit, suffix: String, mod: Modifier) {
    Row(
        mod.clip(RoundedCornerShape(10.dp)).background(Color(0xFF0E0E12)).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = value,
            onValueChange = { v -> onValue(v.filter { it.isDigit() }) },
            singleLine = true,
            textStyle = TextStyle(color = LippText, fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
            cursorBrush = SolidColor(LippBlue),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f)
        )
        Text(suffix, color = LippDim, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
