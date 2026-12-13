package com.redux.os

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  setContent { ReduxDesktop() }
 }
}
private val Navy=Color(0xFF071326)
private val Panel=Color(0xE8172945)
private val Blue=Color(0xFF42B8FF)
private val Purple=Color(0xFF9B82FF)

@Composable
private fun ReduxDesktop() {
 var startOpen by remember { mutableStateOf(false) }
 var activeApp by remember { mutableStateOf("Welcome") }
 var windowOpen by remember { mutableStateOf(true) }
 val apps=listOf("Files","Settings","Terminal")
 Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Navy,Color(0xFF142B50),Color(0xFF241B48))))) {
  Column(Modifier.fillMaxSize().padding(24.dp)) {
   Row(verticalAlignment=Alignment.CenterVertically) {
    Text("GPT",color=Color.White,fontSize=28.sp,fontWeight=FontWeight.Black)
    Text("-REDUX",color=Blue,fontSize=28.sp,fontWeight=FontWeight.Black)
    Spacer(Modifier.width(12.dp))
    Text("ANDROID DESKTOP",color=Color.LightGray,fontSize=11.sp,letterSpacing=2.sp)
   }
   Spacer(Modifier.height(28.dp))
   Text("Good day.",color=Color.White,fontSize=30.sp,fontWeight=FontWeight.Bold)
   Text("Your workspace is ready.",color=Color(0xFFB9C9E0),fontSize=14.sp)
   Spacer(Modifier.height(28.dp))
   Row(horizontalArrangement=Arrangement.spacedBy(18.dp)) {
    apps.forEach { app ->
     Column(Modifier.width(104.dp).background(Panel,RoundedCornerShape(18.dp))
      .clickable { activeApp=app; windowOpen=true }.padding(16.dp),
      horizontalAlignment=Alignment.CenterHorizontally) {
      Icon(when(app) {
       "Files" -> Icons.Default.Folder
       "Settings" -> Icons.Default.Settings
       else -> Icons.Default.Terminal
      },contentDescription=app,tint=Blue,modifier=Modifier.size(34.dp))
      Spacer(Modifier.height(8.dp))
      Text(app,color=Color.White,fontWeight=FontWeight.Medium)
     }
    }
   }
   Spacer(Modifier.height(24.dp))
   if(windowOpen) {
    Column(Modifier.fillMaxWidth(0.72f).background(Panel,RoundedCornerShape(20.dp)).padding(18.dp)) {
     Row(verticalAlignment=Alignment.CenterVertically) {
      Text(activeApp,color=Color.White,fontWeight=FontWeight.Bold,fontSize=18.sp)
      Spacer(Modifier.weight(1f))
      Text("×",color=Color.White,modifier=Modifier.clickable { windowOpen=false }.padding(8.dp))
     }
     HorizontalDivider(color=Color.White.copy(alpha=.15f))
     Spacer(Modifier.height(14.dp))
     Text(when(activeApp) {
      "Files" -> "File manager module is coming soon."
      "Settings" -> "Personalize your Redux desktop in a future update."
      "Terminal" -> "Terminal interface placeholder."
      else -> "Welcome to GPT-Redux OS. Android desktop-shell prototype."
     },color=Color(0xFFD8E5F8),fontSize=14.sp)
    }
   }
   Spacer(Modifier.weight(1f))
  }
  if(startOpen) {
   Column(Modifier.align(Alignment.BottomStart).padding(start=18.dp,bottom=76.dp)
    .width(230.dp).background(Panel,RoundedCornerShape(20.dp)).padding(16.dp)) {
    Text("Redux Menu",color=Color.White,fontWeight=FontWeight.Bold,fontSize=18.sp)
    apps.forEach { app ->
     Text(app,color=Color.White,modifier=Modifier.fillMaxWidth()
      .clickable { activeApp=app; windowOpen=true; startOpen=false }.padding(10.dp))
    }
   }
  }
  Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(12.dp)
   .background(Color(0xE6101D32),RoundedCornerShape(18.dp)).padding(horizontal=16.dp,vertical=10.dp),
   verticalAlignment=Alignment.CenterVertically) {
   IconButton(onClick={startOpen=!startOpen}) { Icon(Icons.Default.Apps,contentDescription="Start",tint=Blue) }
   Text("GPT-Redux",color=Color.White,fontWeight=FontWeight.Bold)
   Spacer(Modifier.weight(1f))
   Text(activeApp,color=Color(0xFFB9C9E0),fontSize=12.sp)
   Spacer(Modifier.width(18.dp))
   Box(Modifier.size(9.dp).background(Purple,RoundedCornerShape(50)))
   Spacer(Modifier.width(8.dp))
   Text("Android 13+",color=Color.LightGray,fontSize=11.sp)
  }
 }
}
