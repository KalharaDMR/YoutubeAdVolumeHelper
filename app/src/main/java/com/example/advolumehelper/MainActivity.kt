package com.example.advolumehelper

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.view.accessibility.AccessibilityManager
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.advolumehelper.ui.theme.AdVolumeHelperTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AdVolumeHelperTheme { HelperScreen(this) } }
    }
}

@Composable
private fun HelperScreen(context: Context) {
    val prefs = remember { context.getSharedPreferences(AdYouTubeService.PREFS, Context.MODE_PRIVATE) }
    var reduce by remember { mutableStateOf(prefs.getBoolean(AdYouTubeService.REDUCE, false)) }
    var skip by remember { mutableStateOf(prefs.getBoolean(AdYouTubeService.SKIP, false)) }
    var level by remember { mutableFloatStateOf(prefs.getInt(AdYouTubeService.LEVEL, 2).toFloat()) }
    var enabled by remember { mutableStateOf(isServiceEnabled(context)) }
    LaunchedEffect(Unit) {
        while (true) { enabled = isServiceEnabled(context); kotlinx.coroutines.delay(1000) }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {
        Text("YouTube Ad Helper", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        Text(if (enabled) "Service status: enabled" else "Service status: off — enable it in Android Settings below.")
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Lower volume during ads")
            Switch(checked = reduce, onCheckedChange = { reduce = it; prefs.edit().putBoolean(AdYouTubeService.REDUCE, it).apply() })
        }
        Text("Reduced media volume: ${level.toInt()} of ${AdYouTubeService.MAX_VOLUME}")
        Slider(value = level, onValueChange = { level = it }, onValueChangeFinished = { prefs.edit().putInt(AdYouTubeService.LEVEL, level.toInt()).apply() }, valueRange = 0f..AdYouTubeService.MAX_VOLUME.toFloat(), steps = AdYouTubeService.MAX_VOLUME - 1, enabled = reduce)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Automatically tap visible Skip ad button")
            Switch(checked = skip, onCheckedChange = { skip = it; prefs.edit().putBoolean(AdYouTubeService.SKIP, it).apply() })
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }) { Text("Open Accessibility Settings") }
        Spacer(Modifier.height(18.dp))
        Text("Setup: open Accessibility Settings, choose YouTube Ad Helper, and turn it on. You can leave each automatic feature off until you want to use it.")
        Spacer(Modifier.height(16.dp))
        Text("Privacy: the service reads visible accessibility labels from the official YouTube app to recognize ad indicators and an enabled Skip ad(s) button. It does not collect, store, or send UI text or viewing history. No network or extra runtime permissions are used.")
        Spacer(Modifier.height(12.dp))
        Text("Detection depends on YouTube’s visible labels and may miss ads or interface changes. Volume restoration occurs when an ad transition is detected; Android may stop the service or YouTube may expose incomplete labels.")
    }
}

private fun isServiceEnabled(context: Context): Boolean {
    val manager = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
    return manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        .any { it.resolveInfo.serviceInfo.packageName == context.packageName && it.resolveInfo.serviceInfo.name.endsWith("AdYouTubeService") }
}
