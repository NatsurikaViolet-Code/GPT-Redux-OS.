package com.redux.os

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.provider.Settings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.viewinterop.AndroidView
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private val Night = Color(0xFF080D1B)
private val Glass = Color(0xE91A2540)
private val Cyan = Color(0xFF55C8FF)
private val Violet = Color(0xFFB18CFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8,13,27)
        window.navigationBarColor = android.graphics.Color.rgb(8,13,27)
        setContent { ReduxOS() }
    }
}

private fun hashPassword(password: String, salt: ByteArray): String {
    val spec = PBEKeySpec(password.toCharArray(), salt, 120000, 256)
    val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    return bytes.joinToString("") { "%02x".format(it) }
}
private fun online(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}
private fun playTone() {
    try { ToneGenerator(AudioManager.STREAM_SYSTEM, 65).startTone(ToneGenerator.TONE_PROP_ACK, 110) } catch (_: Exception) {}
}
private fun ramInfo(context: Context): Pair<Long, Long> {
    val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val info = ActivityManager.MemoryInfo()
    manager.getMemoryInfo(info)
    return Pair((info.totalMem / 1048576L), (info.availMem / 1048576L))
}

@Composable
private fun ReduxOS() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("redux_profile", Context.MODE_PRIVATE) }
    var account by remember { mutableStateOf(prefs.getString("account", "") ?: "") }
    var locked by remember { mutableStateOf(account.isNotBlank()) }
    var loggedIn by remember { mutableStateOf(account.isBlank()) }
    var password by remember { mutableStateOf("") }
    var newName by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var active by remember { mutableStateOf("Home") }
    var start by remember { mutableStateOf(false) }
    var wallpaper by remember { mutableIntStateOf(prefs.getInt("wallpaper", 0)) }
    var language by remember { mutableStateOf(prefs.getString("language", "English") ?: "English") }
    var terminalInput by remember { mutableStateOf("") }
    var browserUrl by remember { mutableStateOf("https://www.google.com") }
    var codeText by remember { mutableStateOf("// GPT-Redux local code workspace") }
    var codeStatus by remember { mutableStateOf("Not saved") }
    var terminalOutput by remember { mutableStateOf("Redux Terminal 0.2\\nType help to see available demo commands.") }
    val ram = remember { ramInfo(context) }
    val isOnline = remember { online(context) }
    val backgrounds = listOf(
        listOf(Color(0xFF071326), Color(0xFF142B50), Color(0xFF351B5C)),
        listOf(Color(0xFF061D27), Color(0xFF07536A), Color(0xFF241B48)),
        listOf(Color(0xFF190D2D), Color(0xFF51206F), Color(0xFF091A3B))
    )
    val apps = listOf("Files", "Settings", "Terminal", "Browser", "System Monitor", "App Center", "Code Studio")

    MaterialTheme(colorScheme = darkColorScheme(primary = Cyan, background = Night, surface = Glass)) {
        Box(Modifier.fillMaxSize().background(Brush.linearGradient(backgrounds[wallpaper]))) {
            if (account.isBlank()) {
                Column(Modifier.align(Alignment.Center).widthIn(max = 430.dp).fillMaxWidth(0.88f)
                    .background(Glass, RoundedCornerShape(26.dp)).padding(26.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("GPT-REDUX OS", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black)
                    Text("Create your local account", color = Cyan)
                    Spacer(Modifier.height(18.dp))
                    OutlinedTextField(newName, { newName = it }, label = { Text("Username") }, singleLine = true)
                    OutlinedTextField(newPassword, { newPassword = it }, label = { Text("Password (min. 6 characters)") }, singleLine = true)
                    if (error.isNotBlank()) Text(error, color = Color(0xFFFF8A8A))
                    Button(onClick = {
                        if (newName.isBlank() || newPassword.length < 6) error = "Enter a username and password with at least 6 characters."
                        else {
                            val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
                            prefs.edit().putString("account", newName.trim()).putString("salt", salt.joinToString("") { b -> "%02x".format(b) })
                                .putString("password_hash", hashPassword(newPassword, salt)).apply()
                            account = newName.trim(); loggedIn = true; playTone()
                        }
                    }) { Text("Create GPT-Redux account") }
                    Text("Account is stored locally on this device.", color = Color.LightGray, fontSize = 11.sp)
                }
            } else if (!loggedIn || locked) {
                Column(Modifier.align(Alignment.Center).widthIn(max = 390.dp).fillMaxWidth(.85f)
                    .background(Glass, RoundedCornerShape(26.dp)).padding(26.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Lock, null, tint = Violet, modifier = Modifier.size(42.dp))
                    Text("Redux Lock Screen", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text(account, color = Cyan)
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(password, { password = it }, label = { Text("Password") }, singleLine = true)
                    if (error.isNotBlank()) Text(error, color = Color(0xFFFF8A8A))
                    Button(onClick = {
                        val saltHex = prefs.getString("salt", "") ?: ""
                        val salt = saltHex.chunked(2).mapNotNull { it.toIntOrNull(16)?.toByte() }.toByteArray()
                        if (hashPassword(password, salt) == prefs.getString("password_hash", "")) {
                            loggedIn = true; locked = false; password = ""; error = ""; playTone()
                        } else error = "Incorrect password"
                    }) { Text("Unlock") }
                }
            } else {
                Column(Modifier.fillMaxSize().padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("GPT", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
                        Text("-REDUX", color = Violet, fontSize = 26.sp, fontWeight = FontWeight.Black)
                        Spacer(Modifier.width(12.dp))
                        Text("ANDROID DESKTOP 0.2", color = Color.LightGray, fontSize = 10.sp)
                        Spacer(Modifier.weight(1f))
                        Text(if (isOnline) "● ONLINE" else "● OFFLINE", color = if (isOnline) Color(0xFF6FE6A8) else Color(0xFFFFC36B), fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(if (language == "Indonesia") "Selamat datang, $account" else "Welcome, $account", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    Text("Your Android desktop workspace", color = Color(0xFFCAD7EA))
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        apps.take(5).forEach { app ->
                            Column(Modifier.weight(1f).background(Glass, RoundedCornerShape(16.dp))
                                .clickable { active = app; start = false; playTone() }.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(when(app) {
                                    "Files" -> Icons.Default.Folder
                                    "Settings" -> Icons.Default.Settings
                                    "Terminal" -> Icons.Default.Terminal
                                    "Browser" -> Icons.Default.Language
                                    else -> Icons.Default.Memory
                                }, app, tint = Cyan, modifier = Modifier.size(28.dp))
                                Text(app, color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    if (active != "Home") {
                        Column(Modifier.fillMaxWidth(.82f).weight(1f, fill = false)
                            .background(Glass, RoundedCornerShape(18.dp)).padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(active, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Spacer(Modifier.weight(1f))
                                Text("×", color = Color.White, modifier = Modifier.clickable { active = "Home" }.padding(6.dp))
                            }
                            HorizontalDivider(color = Color.White.copy(alpha = .15f))
                            Spacer(Modifier.height(10.dp))
                            when (active) {
                                "Settings" -> {
                                    Text("Personalization", color = Cyan)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        backgrounds.indices.forEach { i ->
                                            Button(onClick = { wallpaper = i; prefs.edit().putInt("wallpaper", i).apply() }) { Text("Wallpaper ${i+1}") }
                                        }
                                    }
                                    Text("Language", color = Cyan)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("English", "Indonesia").forEach { l -> FilterChip(selected = language == l, onClick = { language = l; prefs.edit().putString("language", l).apply() }, label = { Text(l) }) }
                                    }
                                    Text("Account: $account", color = Color.White)
                                    Button(onClick = { locked = true; loggedIn = false; playTone() }) { Text("Lock screen") }
                                    Button(onClick = { context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }) { Text("Android Settings") }
                                    Text("Restart / power off require Android system permission and are not exposed to ordinary apps.", color = Color.LightGray, fontSize = 11.sp)
                                }
                                "System Monitor" -> {
                                    Text("Device memory (real Android report)", color = Cyan)
                                    Text("Total RAM: ${ram.first} MB", color = Color.White)
                                    Text("Available RAM: ${ram.second} MB", color = Color.White)
                                    Text("CPU cores: ${Runtime.getRuntime().availableProcessors()}", color = Color.White)
                                    Text("CPU: ${Build.HARDWARE} / ${Build.SOC_MODEL}", color = Color.White)
                                    Text("GPU: graphics renderer details are not exposed by this basic monitor.", color = Color.LightGray, fontSize = 11.sp)
                                }
                                "Terminal" -> {
                                    Text(terminalOutput, color = Color(0xFF9FE6B5), fontSize = 12.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        BasicTextField(terminalInput, { terminalInput = it }, Modifier.weight(1f).background(Color(0xFF10182A), RoundedCornerShape(8.dp)).padding(10.dp), textStyle = androidx.compose.ui.text.TextStyle(color = Color.White))
                                        Button(onClick = {
                                            val cmd = terminalInput.trim()
                                            val result = when (cmd) {
                                                "help" -> "help, date, whoami, pwd, ls, clear"
                                                "date" -> java.util.Date().toString()
                                                "whoami" -> "app_${android.os.Process.myUid()}"
                                                "pwd" -> context.filesDir.absolutePath
                                                "ls" -> context.filesDir.list()?.joinToString("\\n") ?: "(empty)"
                                                "clear" -> ""
                                                "" -> terminalOutput
                                                else -> "Command not available in safe demo terminal: $cmd"
                                            }
                                            terminalOutput = if (cmd == "clear") "" else "$terminalOutput\\n$ $cmd\\n$result"
                                            terminalInput = ""
                                        }) { Text("Run") }
                                    }
                                    Text("Restricted app terminal; not a root shell or full Linux distribution.", color = Color.LightGray, fontSize = 10.sp)
                                }
                                "Browser" -> {
                                    OutlinedTextField(browserUrl, { browserUrl = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Web address") })
                                    Button(onClick = { if (!browserUrl.startsWith("http")) browserUrl = "https://" + browserUrl }) { Text("Go") }
                                    AndroidView(factory = { ctx -> WebView(ctx).apply {
                                        settings.javaScriptEnabled = true
                                        settings.domStorageEnabled = true
                                        webViewClient = WebViewClient()
                                        loadUrl(browserUrl)
                                    } }, update = { view -> if (view.url != browserUrl) view.loadUrl(browserUrl) }, modifier = Modifier.fillMaxWidth().height(260.dp))
                                    Text("Embedded Android WebView browser.", color = Color.LightGray, fontSize = 10.sp)
                                }
                                "Files" -> {
                                    Text("App storage folder", color = Cyan)
                                    Text(context.filesDir.absolutePath, color = Color.White, fontSize = 11.sp)
                                    Button(onClick = { context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))) }) { Text("App storage & uninstall settings") }
                                    Text("Android controls access to shared folders and app removal.", color = Color.LightGray, fontSize = 11.sp)
                                }
                                "App Center" -> Text("App Center is a placeholder in v0.2. Install Android apps through the Play Store or your device's package installer.", color = Color.White)
                                "Code Studio" -> {
                                    Text("Local code editor (text only)", color = Cyan)
                                    OutlinedTextField(codeText, { codeText = it; codeStatus = "Unsaved changes" }, modifier = Modifier.fillMaxWidth().height(190.dp), label = { Text("Code") })
                                    Button(onClick = {
                                        try {
                                            context.openFileOutput("workspace.txt", Context.MODE_PRIVATE).use { it.write(codeText.toByteArray()) }
                                            codeStatus = "Saved to app storage/workspace.txt"
                                        } catch (e: Exception) { codeStatus = "Save failed" }
                                    }) { Text("Save locally") }
                                    Text(codeStatus, color = Color.LightGray, fontSize = 10.sp)
                                    Text("Running code requires a separate runtime/compiler.", color = Color.LightGray, fontSize = 10.sp)
                                }
                            }
                        }
                    } else {
                        Spacer(Modifier.weight(1f))
                        Text("Tip: connect a Bluetooth/USB keyboard and mouse for a PC-like experience.", color = Color.LightGray, fontSize = 12.sp)
                        Spacer(Modifier.height(48.dp))
                    }
                }
                if (start) {
                    Column(Modifier.align(Alignment.BottomStart).padding(start = 18.dp, bottom = 76.dp)
                        .width(220.dp).background(Glass, RoundedCornerShape(18.dp)).padding(12.dp)) {
                        Text("Redux Menu", color = Color.White, fontWeight = FontWeight.Bold)
                        apps.forEach { app -> Text(app, color = Color.White, modifier = Modifier.fillMaxWidth().clickable { active = app; start = false }.padding(8.dp)) }
                        Text("Lock", color = Violet, modifier = Modifier.clickable { locked = true; loggedIn = false; start = false }.padding(8.dp))
                    }
                }
                Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(10.dp)
                    .background(Color(0xEF101A30), RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { start = !start; playTone() }) { Icon(Icons.Default.Apps, "Start", tint = Cyan) }
                    Text("GPT-Redux", color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text(active, color = Color(0xFFCAD7EA), fontSize = 12.sp)
                    Spacer(Modifier.width(12.dp))
                    Text(if (isOnline) "Online" else "Offline", color = if (isOnline) Color(0xFF6FE6A8) else Color(0xFFFFC36B), fontSize = 11.sp)
                    Spacer(Modifier.width(12.dp))
                    IconButton(onClick = { locked = true; loggedIn = false; playTone() }) { Icon(Icons.Default.Lock, "Lock", tint = Violet) }
                }
            }
        }
    }
}
