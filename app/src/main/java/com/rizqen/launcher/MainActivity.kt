package com.rizqen.launcher

import android.app.WallpaperManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import android.widget.ImageView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

private val Gold = Color(0xFFD8BC83)
private val Muted = Color(0xFFB8BAC2)
private val Glass = Color(0xFF17191F).copy(alpha = 0.72f)

data class LaunchableApp(val label: String, val packageName: String, val icon: Drawable)

class MainActivity : ComponentActivity() {
    private var installedApps by mutableStateOf<List<LaunchableApp>>(emptyList())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
        window.setBackgroundDrawableResource(android.R.color.transparent)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        refreshApps()
        setContent {
            MaterialTheme {
                RizqenHome(
                    apps = installedApps,
                    onOpenApp = ::openApp,
                    onRefreshApps = ::refreshApps
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::packageManager.isInitializedCompat()) refreshApps()
    }

    private fun refreshApps() {
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        installedApps = packageManager.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                LaunchableApp(info.loadLabel(packageManager).toString(), pkg, info.loadIcon(packageManager))
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
    }

    private fun openApp(app: LaunchableApp) {
        packageManager.getLaunchIntentForPackage(app.packageName)?.let {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(it)
        }
    }
}

@Composable
private fun RizqenHome(
    apps: List<LaunchableApp>,
    onOpenApp: (LaunchableApp) -> Unit,
    onRefreshApps: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("rizqen_launcher", 0) }
    var search by remember { mutableStateOf("") }
    var settingsOpen by remember { mutableStateOf(false) }
    var columns by remember { mutableIntStateOf(prefs.getInt("columns", 4)) }
    var iconSize by remember { mutableFloatStateOf(prefs.getFloat("icon_size", 54f)) }
    var labelsVisible by remember { mutableStateOf(prefs.getBoolean("labels", true)) }
    var roundIcons by remember { mutableStateOf(prefs.getBoolean("round_icons", false)) }
    var appDrawerOpen by remember { mutableStateOf(false) }

    val wallpaperPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bitmap = android.graphics.BitmapFactory.decodeStream(stream)
                    WallpaperManager.getInstance(context).setBitmap(bitmap)
                    bitmap.recycle()
                }
            }
        }
    }

    val currentTime by produceState(initialValue = Date()) {
        while (true) { value = Date(); delay(1000) }
    }
    val clock = SimpleDateFormat("HH:mm", Locale.getDefault()).format(currentTime)
    val date = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(currentTime)
    val visibleApps = remember(apps, search, appDrawerOpen) {
        if (search.isBlank()) apps else apps.filter { it.label.contains(search, true) }
    }

    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0x9910141D), Color(0xBB090A0D), Color(0x991B1710))))) {
        Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
            Spacer(Modifier.height(62.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("RIZQEN", color = Gold, fontSize = 12.sp, letterSpacing = 4.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(5.dp))
                    Text(clock, color = Color.White, fontSize = 58.sp, fontWeight = FontWeight.Light, letterSpacing = (-2).sp)
                    Text(date, color = Muted, fontSize = 13.sp)
                }
                IconButton(onClick = { settingsOpen = true }, modifier = Modifier.size(48.dp).clip(CircleShape).background(Glass)) {
                    Icon(Icons.Default.Settings, "Launcher settings", tint = Gold)
                }
            }
            Spacer(Modifier.height(24.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Glass).padding(horizontal = 14.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, null, tint = Gold)
                Spacer(Modifier.width(10.dp))
                TextField(
                    value = search, onValueChange = { search = it },
                    placeholder = { Text(if (appDrawerOpen) "Find any app" else "Search your apps", color = Muted) },
                    singleLine = true, modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Gold
                    )
                )
            }
            Spacer(Modifier.height(22.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (appDrawerOpen) "APP DRAWER" else "YOUR APPS", color = Gold, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("${visibleApps.size} apps", color = Muted, fontSize = 11.sp)
            }
            Spacer(Modifier.height(12.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns.coerceIn(3, 6)),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(visibleApps, key = { it.packageName }) { app ->
                    AppTile(app, iconSize, labelsVisible, roundIcons) { onOpenApp(app) }
                }
            }
            Surface(color = Glass, shape = RoundedCornerShape(28.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 22.dp)) {
                Row(Modifier.padding(vertical = 13.dp, horizontal = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    DockAction("HOME", !appDrawerOpen) { appDrawerOpen = false; search = "" }
                    DockAction("ALL APPS", appDrawerOpen) { appDrawerOpen = true; search = "" }
                    DockAction("REFRESH", false, onRefreshApps)
                    DockAction("WALLPAPER", false) { wallpaperPicker.launch("image/*") }
                }
            }
        }
    }

    if (settingsOpen) {
        AlertDialog(
            onDismissRequest = { settingsOpen = false },
            containerColor = Color(0xFF17191F),
            title = { Text("Personalise RIZQEN", color = Gold, fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Home screen layout", color = Color.White)
                    Text("Apps per row: $columns", color = Muted)
                    Slider(value = columns.toFloat(), onValueChange = { columns = it.toInt().coerceIn(3, 6); prefs.edit().putInt("columns", columns).apply() }, valueRange = 3f..6f, steps = 2)
                    Text("Icon size: ${iconSize.toInt()} dp", color = Muted)
                    Slider(value = iconSize, onValueChange = { iconSize = it; prefs.edit().putFloat("icon_size", it).apply() }, valueRange = 42f..72f)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Show app names", color = Color.White, modifier = Modifier.weight(1f))
                        Switch(checked = labelsVisible, onCheckedChange = { labelsVisible = it; prefs.edit().putBoolean("labels", it).apply() })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Circular icon frames", color = Color.White, modifier = Modifier.weight(1f))
                        Switch(checked = roundIcons, onCheckedChange = { roundIcons = it; prefs.edit().putBoolean("round_icons", it).apply() })
                    }
                    OutlinedButton(onClick = { wallpaperPicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Image, null); Spacer(Modifier.width(8.dp)); Text("Choose phone wallpaper")
                    }
                }
            },
            confirmButton = { TextButton(onClick = { settingsOpen = false }) { Text("DONE", color = Gold) } }
        )
    }
}

@Composable
private fun DockAction(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        label, color = if (selected) Gold else Muted, fontSize = 9.sp,
        letterSpacing = 1.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 10.dp)
    )
}

@Composable
private fun AppTile(app: LaunchableApp, iconSize: Float, showLabel: Boolean, round: Boolean, onClick: () -> Unit) {
    Column(Modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(vertical = 6.dp, horizontal = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(iconSize.dp).clip(if (round) CircleShape else RoundedCornerShape(19.dp)).background(Color.White.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { ImageView(it).apply { scaleType = ImageView.ScaleType.FIT_CENTER } },
                update = { it.setImageDrawable(app.icon) },
                modifier = Modifier.size((iconSize * 0.66f).dp)
            )
        }
        if (showLabel) {
            Spacer(Modifier.height(6.dp))
            Text(app.label, color = Color.White.copy(alpha = 0.94f), fontSize = 10.sp, textAlign = TextAlign.Center, maxLines = 1)
        }
    }
}
