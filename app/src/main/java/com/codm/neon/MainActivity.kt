package com.codm.neon

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { NeonDashboard(onLaunch={ launchCodm() }, onOverlay={ enableOverlay() }) } }
 private fun launchCodm() { val i=packageManager.getLaunchIntentForPackage("com.activision.callofduty.shooter"); if(i!=null) startActivity(i) else Toast.makeText(this,"COD Mobile Global not found. Install official game first.",Toast.LENGTH_LONG).show() }
 private fun enableOverlay() { if(!Settings.canDrawOverlays(this)) startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName"))) else startService(Intent(this,NeonOverlayService::class.java)) }
}

@Composable
fun NeonDashboard(onLaunch:()->Unit, onOverlay:()->Unit) {
 val purple = Color(0xFFB52BFF)
 val cyan = Color(0xFF00D9FF)
 val bg = Color(0xFF070817)
 val card = Color(0xFF15152C)

 var performance by remember { mutableStateOf(true) }
 var focus by remember { mutableStateOf(true) }
 var session by remember { mutableStateOf(false) }
 var touch by remember { mutableFloatStateOf(.75f) }
 var fps by remember { mutableIntStateOf(120) }
 var seconds by remember { mutableIntStateOf(0) }

 val glow = rememberInfiniteTransition(label="glow")
 val alpha by glow.animateFloat(.45f,1f,infiniteRepeatable(tween(1300),RepeatMode.Reverse),label="alpha")
 val rotation by glow.animateFloat(0f,360f,infiniteRepeatable(tween(5200,easing=LinearEasing),RepeatMode.Restart),label="rotation")

 LaunchedEffect(session) {
  while(session) {
   delay(1000)
   seconds++
  }
 }

 Column(
  Modifier.fillMaxSize()
   .background(bg)
   .verticalScroll(rememberScrollState())
   .padding(18.dp)
 ) {
  Row(verticalAlignment=Alignment.CenterVertically) {
   Box(
    Modifier.size(50.dp)
     .background(
      Brush.linearGradient(listOf(purple,cyan)),
      RoundedCornerShape(14.dp)
     ),
    contentAlignment=Alignment.Center
   ) {
    Text("N", color=Color.White,
     fontSize=30.sp,fontWeight=FontWeight.Black)
   }

   Spacer(Modifier.width(12.dp))

   Column {
    Text("CODM NEON PRO",
     color=Color.White,fontSize=22.sp,
     fontWeight=FontWeight.Black)
    Text("GAMING PERFORMANCE SUITE",
     color=cyan,fontSize=10.sp)
   }
  }

  Spacer(Modifier.height(12.dp))
  Box(Modifier.fillMaxWidth().height(150.dp),contentAlignment=Alignment.Center) { NeonOrbitalHud(rotation,purple,cyan) }
  Button(onClick=onLaunch,modifier=Modifier.fillMaxWidth().height(58.dp),colors=ButtonDefaults.buttonColors(containerColor=purple),shape=RoundedCornerShape(16.dp)) { Text("▶  LAUNCH CALL OF DUTY: MOBILE",fontWeight=FontWeight.ExtraBold) }
  OutlinedButton(onClick=onOverlay,modifier=Modifier.fillMaxWidth().height(48.dp),border=BorderStroke(1.dp,cyan),shape=RoundedCornerShape(15.dp)) { Text("◉ ENABLE FLOATING NEON HUD",color=cyan,fontWeight=FontWeight.Bold) }
  Spacer(Modifier.height(18.dp))

  Column(
   Modifier.fillMaxWidth()
    .border(1.dp,purple.copy(alpha=alpha),
     RoundedCornerShape(22.dp))
    .background(
     Brush.linearGradient(listOf(
      Color(0xFF261044),
      Color(0xFF101B38),
      card
     )),
     RoundedCornerShape(22.dp)
    )
    .padding(20.dp)
  ) {
   Text("3D NEON HUD • GLOBAL GAME COMPANION",
    color=cyan,fontWeight=FontWeight.Bold)

   Spacer(Modifier.height(12.dp))

   Text("PLAY SMOOTH.\nSTAY IN CONTROL.",
    color=Color.White,fontSize=28.sp,
    fontWeight=FontWeight.ExtraBold)

   Spacer(Modifier.height(18.dp))

   Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
    Metric("FPS TARGET","$fps",purple)
    Metric("TOUCH","${(touch*100).toInt()}%",cyan)
    Metric("SESSION",if(session)"ON" else "OFF",purple)
   }

   Spacer(Modifier.height(18.dp))

   Button(
    onClick={session=!session},
    modifier=Modifier.fillMaxWidth(),
    colors=ButtonDefaults.buttonColors(
     containerColor=purple
    )
   ) {
    Text(if(session)"STOP SESSION" else "START SESSION")
   }

   Text("Session timer: ${seconds}s",
    color=cyan,fontSize=12.sp)
  }

  Spacer(Modifier.height(22.dp))

  Text("PERFORMANCE CONTROLS",
   color=Color.White,fontSize=18.sp,
   fontWeight=FontWeight.Bold)

  Spacer(Modifier.height(10.dp))

  ToggleCard("Performance Profile",
   "Local preference switch",performance) {
   performance=it
  }

  ToggleCard("Game Focus",
   "Focus reminder",focus) {
   focus=it
  }

  Spacer(Modifier.height(12.dp))

  Card(colors=CardDefaults.cardColors(
   containerColor=card
  )) {
   Column(Modifier.padding(16.dp)) {
    Text("Touch Profile",
     color=Color.White,fontWeight=FontWeight.Bold)
    Text("App-side UI setting only",
     color=Color.LightGray,fontSize=11.sp)

    Slider(
     value=touch,
     onValueChange={touch=it},
     colors=SliderDefaults.colors(
      thumbColor=cyan,
      activeTrackColor=purple
     )
    )
   }
  }

  Spacer(Modifier.height(12.dp))

  Card(colors=CardDefaults.cardColors(
   containerColor=card
  )) {
   Column(Modifier.padding(16.dp)) {
    Text("FPS TARGET",
     color=Color.White,fontWeight=FontWeight.Bold)

    Text("Reminder preset; actual FPS is game-controlled",
     color=Color.LightGray,fontSize=11.sp)

    Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
     listOf(60,90,120,144).forEach {
      OutlinedButton(onClick={fps=it}) {
       Text("$it",color=cyan)
      }
     }
    }
   }
  }

  Spacer(Modifier.height(20.dp))

  Text("LIVE MODULES",
   color=Color.White,fontSize=18.sp,
   fontWeight=FontWeight.Bold)

  listOf(
   "Performance Monitor",
   "Network Stability Guide",
   "Thermal Stability",
   "WireGuard Setup Guide"
  ).forEach {
   Card(
    Modifier.fillMaxWidth().padding(vertical=5.dp),
    colors=CardDefaults.cardColors(containerColor=card)
   ) {
    Row(Modifier.padding(16.dp)) {
     Text("✦",color=purple,fontSize=22.sp)
     Spacer(Modifier.width(12.dp))
     Text(it,color=Color.White,
      fontWeight=FontWeight.Bold)
    }
   }
  }

  Spacer(Modifier.height(20.dp))

  Text("SAFE GAMING COMPANION",
   color=cyan,fontSize=11.sp)

  Text(
   "No game injection or cheat. This app does not change walking speed, bullet speed, fire rate, recoil or aim. FPS values are target presets, not live game measurements.",
   color=Color.LightGray,fontSize=11.sp
  )
 }
}

@Composable
fun RowScope.Metric(title:String,value:String,color:Color) {
 Column(
  Modifier.weight(1f)
   .background(Color(0x66000000),
    RoundedCornerShape(12.dp))
   .padding(10.dp)
 ) {
  Text(title,color=color,fontSize=10.sp)
  Text(value,color=Color.White,
   fontSize=19.sp,fontWeight=FontWeight.Bold)
 }
}

@Composable
fun ToggleCard(
 title:String,
 detail:String,
 checked:Boolean,
 change:(Boolean)->Unit
) {
 Card(
  Modifier.fillMaxWidth().padding(vertical=5.dp),
  colors=CardDefaults.cardColors(
   containerColor=Color(0xFF15152C)
  )
 ) {
  Row(
   Modifier.padding(16.dp),
   verticalAlignment=Alignment.CenterVertically
  ) {
   Column(Modifier.weight(1f)) {
    Text(title,color=Color.White,
     fontWeight=FontWeight.Bold)
    Text(detail,color=Color.LightGray,
     fontSize=11.sp)
   }
   Switch(checked=checked,onCheckedChange=change)
  }
 }
}

@Composable
fun NeonOrbitalHud(rotation:Float,purple:Color,cyan:Color) {
 Canvas(Modifier.size(142.dp).graphicsLayer { rotationY=rotation; rotationZ=rotation*.22f }) {
  val r=size.minDimension*.36f
  drawCircle(purple.copy(alpha=.13f),r*1.65f,center)
  drawCircle(purple.copy(alpha=.8f),r,center,style=androidx.compose.ui.graphics.drawscope.Stroke(width=3.dp.toPx()))
  drawArc(cyan,rotation%360,125f,false,androidx.compose.ui.geometry.Offset(center.x-r*1.35f,center.y-r*1.35f),androidx.compose.ui.geometry.Size(r*2.7f,r*2.7f),style=androidx.compose.ui.graphics.drawscope.Stroke(width=4.dp.toPx()))
  drawCircle(cyan,r*.15f,center)
 }
}