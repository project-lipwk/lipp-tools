package com.lipp.tools.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetAddress
@Composable
fun NetworkScreen(nav: NavController) {
    var ping by remember { mutableStateOf("—") }
    var ip by remember { mutableStateOf("—") }
    var loading by remember { mutableStateOf(false) }
    LaunchedEffect(loading) {
        if (!loading) return@LaunchedEffect
        ping = withContext(Dispatchers.IO) { try { val s = System.nanoTime(); InetAddress.getByName("1.1.1.1").isReachable(2000); "${(System.nanoTime()-s)/1_000_000} ms" } catch (e: Exception) { "fail" } }
        ip = withContext(Dispatchers.IO) { try { InetAddress.getLocalHost().hostAddress ?: "—" } catch (e: Exception) { "—" } }
        loading = false
    }
    Column(Modifier.fillMaxSize().background(LippDark).verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("NETWORK", color = LippRed, fontSize = 12.sp, letterSpacing = 3.sp)
        Spacer(Modifier.height(16.dp))
        StatCard("PING 1.1.1.1", ping)
        StatCard("LOCAL IP", ip)
        Spacer(Modifier.height(12.dp))
        Button(onClick = { loading = true }, colors = ButtonDefaults.buttonColors(containerColor = LippRed)) { Text("TEST") }
        Spacer(Modifier.height(8.dp))
        Button(onClick = { nav.popBackStack() }, colors = ButtonDefaults.buttonColors(containerColor = LippSurface)) { Text("BACK", color = LippText) }
    }
}
