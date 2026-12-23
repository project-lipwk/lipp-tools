package com.lipp.tools.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.lipp.tools.util.AppScanner
import com.lipp.tools.util.InstalledApp
import com.lipp.tools.util.Prefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val iconCache = mutableMapOf<String, Bitmap>()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameLibraryScreen() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var library by remember { mutableStateOf(prefs.libraryPackages) }
    var allApps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    var showSheet by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var ready by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val apps = withContext(Dispatchers.IO) { AppScanner.scanAll(ctx) }
        allApps = apps
        library = prefs.libraryPackages
        val pkgs = (library + apps.take(40).map { it.packageName }).toSet()
        withContext(Dispatchers.IO) {
            pkgs.forEach { pkg ->
                if (!iconCache.containsKey(pkg)) {
                    loadAppIcon(ctx, pkg, 128)?.let { iconCache[pkg] = it }
                }
            }
        }
        ready = true
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopHeader()

        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp)).background(LippCard).padding(16.dp)) {
            Text("GAME GENIE", color = LippDim, fontSize = 10.sp, letterSpacing = 1.sp)
            Text("Lipp Tools", color = LippText, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text("V 1.0", color = LippBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text("Token", color = LippDim, fontSize = 11.sp)
            Text("Unlimited", color = LippText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF2A2A31))) {
                Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)).background(LippBlue))
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Game Library", color = LippText, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Row(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF1C1C22))
                .clickable { showSheet = true }
                .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Add, null, tint = LippText, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add Game", color = LippText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(10.dp))

        val libraryApps = remember(library, allApps) {
            allApps.filter { library.contains(it.packageName) }
        }

        if (libraryApps.isEmpty() && allApps.isNotEmpty()) {
            Column(Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Belum ada game di library", color = LippDim, fontSize = 13.sp)
                Spacer(Modifier.height(6.dp))
                Text("Tap \"Add Game\" untuk menambahkan aplikasi", color = LippDim, fontSize = 11.sp)
            }
        } else if (!ready) {
            Column(Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = LippBlue, modifier = Modifier.size(24.dp))
            }
        } else {
            libraryApps.forEach { app ->
                key(app.packageName) {
                    LibraryRow(ctx, app, prefs) {
                        launchApp(ctx, app.packageName)
                        prefs.addPlayTime(app.packageName, 1)
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false; library = prefs.libraryPackages },
            containerColor = Color(0xFF14141A),
            sheetState = sheetState,
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Text("Add Apps", color = LippText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFF1C1C22)).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, null, tint = LippDim, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    BasicTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier.weight(1f), singleLine = true,
                        textStyle = TextStyle(color = LippText, fontSize = 14.sp),
                        decorationBox = { inner ->
                            if (search.isEmpty()) Text("Search Application", color = LippDim, fontSize = 14.sp)
                            inner()
                        }
                    )
                }
                Spacer(Modifier.height(12.dp))

                val filtered = remember(search, allApps) {
                    if (search.isEmpty()) allApps
                    else allApps.filter {
                        it.name.contains(search, true) || it.packageName.contains(search, true)
                    }
                }

                LaunchedEffect(filtered) {
                    withContext(Dispatchers.IO) {
                        filtered.forEach { pkg ->
                            if (!iconCache.containsKey(pkg.packageName)) {
                                loadAppIcon(ctx, pkg.packageName, 96)?.let { iconCache[pkg.packageName] = it }
                            }
                        }
                    }
                    ready = !ready
                    ready = !ready
                }

                Column(Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState())) {
                    filtered.forEach { app ->
                        key(app.packageName) {
                            SheetRow(ctx, app, library.contains(app.packageName)) {
                                prefs.toggleLibrary(app.packageName)
                                library = prefs.libraryPackages
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

private fun launchApp(ctx: Context, pkg: String) {
    try {
        val i = ctx.packageManager.getLaunchIntentForPackage(pkg) ?: return
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        ctx.startActivity(i)
    } catch (_: Exception) {}
}

private fun loadAppIcon(ctx: Context, pkg: String, sizePx: Int): Bitmap? {
    return try {
        val pm = ctx.packageManager
        val d = pm.getApplicationIcon(pkg)
        when (d) {
            is android.graphics.drawable.AdaptiveIconDrawable -> d.toBitmap(sizePx, sizePx)
            is android.graphics.drawable.BitmapDrawable -> d.bitmap
            else -> d.toBitmap(sizePx, sizePx)
        }
    } catch (_: Exception) { null }
}

@Composable
fun LibraryRow(ctx: Context, app: InstalledApp, prefs: Prefs, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
        .clip(RoundedCornerShape(14.dp)).background(LippCard).clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        AppIcon(ctx, app.packageName, 48)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(app.name, color = LippText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("Play time: ${prefs.playTimeMinutes(app.packageName)}m", color = LippDim, fontSize = 10.sp)
        }
        Icon(Icons.Default.ChevronRight, null, tint = LippDim)
    }
}

@Composable
fun SheetRow(ctx: Context, app: InstalledApp, inLibrary: Boolean, onToggle: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        AppIcon(ctx, app.packageName, 44)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(app.name, color = LippText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("Play time: ${Prefs(ctx).playTimeMinutes(app.packageName)}m", color = LippDim, fontSize = 10.sp)
        }
        Box(Modifier.size(30.dp).clip(RoundedCornerShape(8.dp))
            .background(if (inLibrary) LippBlue.copy(0.18f) else Color.Transparent)
            .border(1.5.dp, if (inLibrary) LippBlue else LippDim, RoundedCornerShape(8.dp))
            .clickable(onClick = onToggle), contentAlignment = Alignment.Center) {
            Icon(if (inLibrary) Icons.Default.Check else Icons.Default.Add, null,
                tint = if (inLibrary) LippBlue else LippDim, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun AppIcon(ctx: Context, pkg: String, size: Int) {
    // Baca cache langsung (no remember key) → selalu update kalau cache berubah
    val bmp = iconCache[pkg] ?: run {
        val loaded = loadAppIcon(ctx, pkg, size * 3)
        if (loaded != null) iconCache[pkg] = loaded
        loaded
    }
    Box(Modifier.size(size.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF2A2A33)),
        contentAlignment = Alignment.Center) {
        if (bmp != null) {
            Image(bmp.asImageBitmap(), null, modifier = Modifier.size(size.dp).clip(RoundedCornerShape(10.dp)))
        } else {
            // Fallback: huruf awal package — BUKAN Icons.Default.Android
            Text(
                pkg.firstOrNull()?.uppercase() ?: "?",
                color = LippBlue,
                fontSize = (size * 0.45).sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}
