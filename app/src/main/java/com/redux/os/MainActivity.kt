package com.redux.os

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF081225)
private val Panel = Color(0xE6192945)
private val Blue = Color(0xFF3B82F6)
private val Purple = Color(0xFF8B5CF6)
private val SoftWhite = Color(0xFFEAF1FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (
            android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
                or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            )
        setContent {
            MaterialTheme {
                ReduxDesktop()
            }
        }
    }
}

private data class DesktopApp(
    val title: String,
    val icon: ImageVector,
    val description: String
)

@Composable
private fun ReduxDesktop() {
    val apps = listOf(
        DesktopApp("Files", Icons.Default.Folder, "File manager prototype"),
        DesktopApp("Settings", Icons.Default.Settings, "System settings prototype"),
        DesktopApp("Terminal", Icons.Default.Terminal, "Command console prototype")
    )
    var activeWindow by remember { mutableStateOf("Welcome") }
    var startMenuOpen by remember { mutableStateOf(false) }

    BackHandler(enabled = startMenuOpen || activeWindow != "Welcome") {
        if (startMenuOpen) startMenuOpen = false else activeWindow = "Welcome"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Navy, Color(0xFF142B52), Color(0xFF241B4B))
                )
            )
            .padding(18.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("GPT-REDUX", color = SoftWhite, fontSize = 20.sp, fontWeight = FontWeight.Black)
                Text("ANDROID DESKTOP EDITION  •  v0.1", color = Color(0xFF9FB5D8), fontSize = 11.sp)
            }

            Spacer(Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                apps.forEach { app ->
                    DesktopShortcut(app = app, onClick = { activeWindow = app.title })
                }
            }

            Spacer(Modifier.height(18.dp))

            Text("Your workspace", color = Color(0xFFB7C8E5), fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))

            if (activeWindow == "Welcome") {
                WelcomeWindow()
            } else {
                AppWindow(
                    title = activeWindow,
                    description = apps.firstOrNull { it.title == activeWindow }?.description
                        ?: "Redux system window",
                    onClose = { activeWindow = "Welcome" }
                )
            }
        }

        if (startMenuOpen) {
            StartMenu(
                apps = apps,
                modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 66.dp),
                onSelect = {
                    activeWindow = it
                    startMenuOpen = false
                }
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Panel, RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .background(Brush.horizontalGradient(listOf(Blue, Purple)), RoundedCornerShape(12.dp))
                    .clickable { startMenuOpen = !startMenuOpen }
                    .padding(horizontal = 13.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Apps, contentDescription = "Start", tint = Color.White)
                Spacer(Modifier.width(7.dp))
                Text("Start", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Text(activeWindow, color = SoftWhite, fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.Wifi, contentDescription = "Network", tint = Color(0xFFB9C9E8), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text("Redux OS", color = SoftWhite, fontSize = 12.sp)
        }
    }
}

@Composable
private fun DesktopShortcut(app: DesktopApp, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(82.dp)
            .background(Color(0x332D4B79), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(app.icon, contentDescription = app.title, tint = Color(0xFFB9C9FF), modifier = Modifier.size(30.dp))
        Spacer(Modifier.height(7.dp))
        Text(app.title, color = SoftWhite, fontSize = 12.sp)
    }
}

@Composable
private fun WelcomeWindow() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(Modifier.padding(24.dp)) {
            Text("Welcome to GPT-Redux OS", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "A PC-inspired Android desktop shell. Open an app from the desktop or Start menu.",
                color = Color(0xFFB8C8E4),
                fontSize = 14.sp
            )
            Spacer(Modifier.height(18.dp))
            Text("Prototype features", color = Color(0xFF93B4FF), fontWeight = FontWeight.Bold)
            Text("• Landscape desktop workspace", color = SoftWhite, fontSize = 13.sp)
            Text("• Desktop shortcuts and Start menu", color = SoftWhite, fontSize = 13.sp)
            Text("• Basic app window switching", color = SoftWhite, fontSize = 13.sp)
            Text("• Touch-friendly taskbar", color = SoftWhite, fontSize = 13.sp)
        }
    }
}

@Composable
private fun AppWindow(title: String, description: String, onClose: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text(
                    "Close",
                    color = Color(0xFFFFB4C0),
                    modifier = Modifier
                        .background(Color(0x332D1728), RoundedCornerShape(9.dp))
                        .clickable(onClick = onClose)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(description, color = Color(0xFFB8C8E4), fontSize = 14.sp)
            Spacer(Modifier.height(10.dp))
            Text("This module is a UI prototype in v0.1.", color = SoftWhite, fontSize = 13.sp)
        }
    }
}

@Composable
private fun StartMenu(
    apps: List<DesktopApp>,
    modifier: Modifier = Modifier,
    onSelect: (String) -> Unit
) {
    Card(
        modifier = modifier.width(250.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xF21A2B49))
    ) {
        Column(Modifier.padding(14.dp)) {
            Text("GPT-Redux Launcher", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(10.dp))
            apps.forEach { app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(app.title) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(app.icon, contentDescription = app.title, tint = Color(0xFFB9C9FF))
                    Spacer(Modifier.width(10.dp))
                    Text(app.title, color = SoftWhite, fontSize = 14.sp)
                }
            }
        }
    }
}
