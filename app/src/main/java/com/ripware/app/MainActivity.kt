package com.ripware.app

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.*
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { App() }
    }
}

val KEYS = listOf("RIPWARE-FREE-2026", "RIPWARE-DRAG-777", "RIPWARE-VIP-9999")

@Composable
fun CardBox(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(Color(0xFF171722), RoundedCornerShape(18.dp)).padding(18.dp),
        content = content
    )
    Spacer(Modifier.height(14.dp))
}

@Composable
fun App() {
    val context = LocalContext.current
    var key by remember { mutableStateOf("") }
    var unlocked by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var injected by remember { mutableStateOf(false) }
    var crosshair by remember { mutableStateOf(false) }
    var drag by remember { mutableFloatStateOf(70f) }

    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val mem = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
    val totalRam = mem.totalMem / 1073741824f
    val usedRam = (mem.totalMem - mem.availMem) / 1073741824f
    val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val battery = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) ?: 0
    val temp = (batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
    val storage = StatFs(Environment.getDataDirectory().path)
    val freeGb = storage.availableBytes / 1073741824f

    Column(
        Modifier.fillMaxSize().background(Color(0xFF0B0B12))
            .verticalScroll(rememberScrollState()).padding(20.dp)
    ) {
        Text("RIPWARE", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        Text("Android optimizer • No DPI • No Scale", color = Color.Gray)
        Spacer(Modifier.height(20.dp))

        if (!unlocked) {
            CardBox {
                Text("🔑 Masukkan Key", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(key, { key = it.uppercase() }, label = { Text("Key") },
                    modifier = Modifier.fillMaxWidth())
                if (error.isNotEmpty()) Text(error, color = Color.Red)
                Spacer(Modifier.height(12.dp))
                Button(onClick = {
                    if (key.trim() in KEYS) unlocked = true else error = "Key salah!"
                }, Modifier.fillMaxWidth()) { Text("Unlock") }
            }
            return@Column
        }

        CardBox {
            Text("✅ Key Valid", color = Color(0xFF00E676), fontWeight = FontWeight.Bold)
            Text(if (injected) "LAST SCORE 97/100" else "LAST SCORE --/100",
                color = Color(0xFF00E676), fontSize = 26.sp, fontWeight = FontWeight.Bold)
        }
        CardBox {
            Text("RAM  ${"%.1f".format(totalRam)}GB", color = Color.White, fontSize = 22.sp)
            Text("${"%.1f".format(usedRam)}GB used", color = Color.Gray)
            LinearProgressIndicator(progress = { usedRam / totalRam }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            Text("Battery $battery% • ${temp}°C", color = Color.White)
            Text("Storage bebas ${"%.1f".format(freeGb)}GB", color = Color.White)
            Text("CPU ${Build.HARDWARE}", color = Color.Gray)
        }
        CardBox {
            Text("Drag Ringan: ${drag.toInt()}", color = Color.White, fontSize = 18.sp)
            Slider(drag, { drag = it }, valueRange = 0f..100f)
            Text("Umum: ${(drag + 25).toInt().coerceAtMost(200)}", color = Color.White)
            Text("Red Dot: ${(drag + 15).toInt().coerceAtMost(200)}", color = Color.White)
            Text("2x: ${(drag + 5).toInt().coerceAtMost(200)}  •  4x: ${drag.toInt()}", color = Color.White)
            Text("Tombol Tembak: ${(45 - drag / 5).toInt()}%", color = Color.White)
            Text("DPI: TIDAK DIUBAH ✓", color = Color(0xFF00E676))
        }
        CardBox {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Crosshair Drag", color = Color.White, fontSize = 18.sp)
                Switch(crosshair, {
                    crosshair = it
                    if (it && !Settings.canDrawOverlays(context)) {
                        context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + context.packageName)))
                    } else if (it) context.startService(Intent(context, CrosshairService::class.java))
                    else context.stopService(Intent(context, CrosshairService::class.java))
                })
            }
        }
        Button(onClick = {
            context.cacheDir.deleteRecursively()
            injected = true
        }, Modifier.fillMaxWidth().height(58.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B3A24))) {
            Text(if (injected) "✅ Inject RIPWARE Aktif" else "Inject RIPWARE", fontSize = 18.sp)
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = {
            injected = false
            crosshair = false
            context.stopService(Intent(context, CrosshairService::class.java))
        }, Modifier.fillMaxWidth().height(58.dp)) {
            Text("↩ Revert / Restore Defaults")
        }
        Spacer(Modifier.height(16.dp))
        Text("🗑 Bloat   ⚙ Display   🖱 Mouse   🎮 Game", color = Color.Gray)
        Text("About • License RIPWARE • v1.0", color = Color.Gray)
    }
}
