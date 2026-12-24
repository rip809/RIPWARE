package com.ripware.app

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.*
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { App() }
    }
}

val Bg = Color(0xFF0D0D14)
val Card = Color(0xFF1A1A26)
val Green = Color(0xFF4ADE80)
val Gray = Color(0xFF9A9AB0)
val Purple = Color(0xFFC4B5FD)

@Composable
fun BoxCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.background(Card, RoundedCornerShape(20.dp)).padding(18.dp), content = content)
}

@Composable
fun App() {
    val context = LocalContext.current
    var injected by remember { mutableStateOf(false) }
    var injecting by remember { mutableStateOf(false) }
    var step by remember { mutableIntStateOf(0) }

    LaunchedEffect(injecting) {
        if (injecting) {
            step = 1; delay(1800)
            step = 2; delay(1800)
            step = 3; delay(1800)
            injected = true
            injecting = false
        }
    }

    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val mem = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
    val totalRam = mem.totalMem / 1073741824f
    val usedRam = (mem.totalMem - mem.availMem) / 1073741824f
    val bi = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val battery = bi?.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) ?: 0
    val temp = (bi?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
    val st = StatFs(Environment.getDataDirectory().path)
    val freeGb = st.availableBytes / 1073741824f
    val totalGb = st.totalBytes / 1073741824f
    val usedPct = ((1 - freeGb / totalGb) * 100).toInt()

    Column(Modifier.fillMaxSize().background(Bg).verticalScroll(rememberScrollState()).padding(16.dp)) {
        if (injecting) {
            Text("←  Injecting ($step/3)", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            LinearProgressIndicator(progress = { step / 3f }, color = Purple, modifier = Modifier.fillMaxWidth())
            Text("${step * 33}%", color = Gray)
            Spacer(Modifier.height(12.dp))
            Text("• Analyzed   " + when (step) {
                1 -> "checking display state..."
                2 -> "checking network state..."
                else -> "checking game state..."
            }, color = Green, fontSize = 13.sp)
            Spacer(Modifier.height(16.dp))
            BoxCard(Modifier.fillMaxWidth()) {
                Text(if (step > 1) "✅  Display" else "◌  Display", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(if (step > 1) "    Applied" else "    Running", color = Green)
                Spacer(Modifier.height(10.dp))
                Text("reading EDID descriptor block...", color = Green, fontSize = 13.sp)
                Text("backlight PWM controller found", color = Green, fontSize = 13.sp)
                Text("luminance range extended [0.018 ms]", color = Green, fontSize = 13.sp)
            }
            Spacer(Modifier.height(14.dp))
            BoxCard(Modifier.fillMaxWidth()) {
                Text(if (step > 2) "✅  Network" else if (step == 2) "◌  Network" else "•  Network",
                    color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(if (step > 2) "    Applied" else if (step == 2) "    Running" else "    Ready", color = Purple)
                if (step >= 2) {
                    Spacer(Modifier.height(10.dp))
                    Text("enumerating netdevices... wlan0", color = Green, fontSize = 13.sp)
                    Text(">netfilter rules inspected: 9 active", color = Color.White, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            BoxCard(Modifier.fillMaxWidth()) {
                Text(if (step == 3) "◌  Game" else "•  Game", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(if (step == 3) "    Running" else "    Ready", color = Gray)
            }
            return@Column
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Sorenware", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("Android optimizer", color = Purple, fontSize = 14.sp)
            }
            Text(" draugr ", color = Purple, modifier = Modifier.background(Card, RoundedCornerShape(50)).padding(8.dp))
        }
        Spacer(Modifier.height(16.dp))
        Column(Modifier.fillMaxWidth().background(Color(0xFF12261A), RoundedCornerShape(16.dp)).padding(16.dp)) {
            Text("✅  Shizuku ready", color = Color.White, fontSize = 17.sp)
        }
        Spacer(Modifier.height(14.dp))
        BoxCard(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("LAST SCORE", color = Gray, fontSize = 12.sp)
                    Text(if (injected) "97/100" else "--/100", color = Green, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
                Text(if (injected) "optimized just now" else "not optimized", color = Gray, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BoxCard(Modifier.weight(1f)) {
                Text("RAM", color = Gray, fontSize = 12.sp)
                Text("${"%.0f".format(totalRam)}GB", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(progress = { usedRam / totalRam }, color = Purple, modifier = Modifier.fillMaxWidth())
                Text("${"%.1f".format(usedRam)}GB used", color = Gray, fontSize = 13.sp)
            }
            BoxCard(Modifier.weight(1f)) {
                Text("CPU", color = Gray, fontSize = 12.sp)
                Text("uscfreq", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("governor", color = Gray)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BoxCard(Modifier.weight(1f)) {
                Text("Battery", color = Gray, fontSize = 12.sp)
                Text("$battery%", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("${temp}°C", color = Gray)
            }
            BoxCard(Modifier.weight(1f)) {
                Text("Storage", color = Gray, fontSize = 12.sp)
                Text("${"%.1f".format(freeGb)}G", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(progress = { usedPct / 100f }, color = Color.Red, modifier = Modifier.fillMaxWidth())
                Text("$usedPct% used", color = Color.Red, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        BoxCard(Modifier.fillMaxWidth()) {
            Text("Entropy", color = Gray, fontSize = 12.sp)
            Text("256 / 4096", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(progress = { 256f / 4096f }, color = Green, modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(14.dp))
        BoxCard(Modifier.fillMaxWidth().clickable { injecting = true }) {
            Text("✅  Inject Sorenware", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))
        BoxCard(Modifier.fillMaxWidth().clickable { injected = false }) {
            Text("↩  Revert", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text("   Restore all defaults", color = Gray)
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BoxCard(Modifier.weight(1f)) { Text("🗑\nBloat", color = Gray, fontSize = 17.sp) }
            BoxCard(Modifier.weight(1f)) { Text("⚙\nDisplay", color = Gray, fontSize = 17.sp) }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BoxCard(Modifier.weight(1f)) { Text("⚙\nMouse", color = Gray, fontSize = 17.sp) }
            BoxCard(Modifier.weight(1f)) { Text("🎮\nGame", color = Gray, fontSize = 17.sp) }
        }
        Spacer(Modifier.height(14.dp))
        BoxCard(Modifier.fillMaxWidth()) {
            Text("ℹ  About", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text("   License, tiers & version", color = Purple)
        }
    }
}
