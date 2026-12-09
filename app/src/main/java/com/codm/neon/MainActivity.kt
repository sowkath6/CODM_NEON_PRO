package com.codm.neon

import android.app.ActivityManager
import android.content.Intent
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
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
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { NeonDashboard(::launchGame,::showHud,::stopHud,::metrics) } }
 private fun launchGame() {
  if(!Settings.canDrawOverlays(this)){startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName")));Toast.makeText(this,"Allow overlay permission, then press Launch again",Toast.LENGTH_LONG).show();return}
  startService(Intent(this,NeonOverlayService::class.java))
  val i=packageManager.getLaunchIntentForPackage("com.activision.callofduty.shooter")
  if(i!=null)startActivity(i) else Toast.makeText(this,"COD Mobile Global not installed",Toast.LENGTH_LONG).show()
 }
 private fun showHud(){if(!Settings.canDrawOverlays(this))startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName")))else startService(Intent(this,NeonOverlayService::class.java))}
 private fun stopHud(){stopService(Intent(this,NeonOverlayService::class.java))}
 private fun metrics():DeviceMetrics {
  val b=(getSystemService(BATTERY_SERVICE) as BatteryManager).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0,100)
  val hz=(getSystemService(WINDOW_SERVICE) as WindowManager).defaultDisplay.refreshRate.roundToInt()
  val a=getSystemService(ACTIVITY_SERVICE) as ActivityManager;val m=ActivityManager.MemoryInfo();a.getMemoryInfo(m)
  val ram=(((m.totalMem-m.availMem).toDouble()/m.totalMem)*100).roundToInt().coerceIn(0,100)
  val t=if(android.os.Build.VERSION.SDK_INT>=29){when(getSystemService(android.os.PowerManager::class.java).currentThermalStatus){0->"NORMAL";1->"LIGHT";2->"MODERATE";3->"SEVERE";4->"CRITICAL";5->"EMERGENCY";else->"UNKNOWN"}}else "N/A"
  return DeviceMetrics(hz,b,ram,t)
 }
}
data class DeviceMetrics(val hz:Int,val battery:Int,val ram:Int,val thermal:String)

@Composable fun NeonDashboard(launch:()->Unit,showHud:()->Unit,stopHud:()->Unit,read:()->DeviceMetrics){
 val p=Color(0xFFB52BFF);val c=Color(0xFF00D9FF);val bg=Color(0xFF070817);val card=Color(0xFF15152C)
 var perf by remember{mutableStateOf(true)};var focus by remember{mutableStateOf(true)};var hud by remember{mutableStateOf(true)}
 var touch by remember{mutableFloatStateOf(.75f)};var target by remember{mutableIntStateOf(120)};var timer by remember{mutableStateOf(false)};var secs by remember{mutableIntStateOf(0)}
 var live by remember{mutableStateOf(DeviceMetrics(0,0,0,"READING"))}
 LaunchedEffect(Unit){while(true){live=read();delay(1000)}}
 LaunchedEffect(timer){while(timer){delay(1000);secs++}}
 val anim=rememberInfiniteTransition(label="neon");val alpha by anim.animateFloat(.45f,1f,infiniteRepeatable(tween(1000),RepeatMode.Reverse),label="glow");val spin by anim.animateFloat(0f,360f,infiniteRepeatable(tween(5500,easing=LinearEasing),RepeatMode.Restart),label="spin")
 Column(Modifier.fillMaxSize().background(bg).verticalScroll(rememberScrollState()).padding(18.dp)){
  Row(verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(58.dp).background(Brush.linearGradient(listOf(p, c)),RoundedCornerShape(16.dp)),contentAlignment=Alignment.Center){Text("N",color=Color.White,fontSize=35.sp,fontWeight=FontWeight.Black)};Spacer(Modifier.width(12.dp));Column{Text("CODM NEON PRO",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Black);Text("LIVE GAME COMPANION • GLOBAL",color=c,fontSize=10.sp)}}
  Box(Modifier.fillMaxWidth().height(160.dp),contentAlignment=Alignment.Center){NeonOrbitalHud(spin,p,c)}
  Button(launch,Modifier.fillMaxWidth().height(58.dp),colors=ButtonDefaults.buttonColors(containerColor=p),shape=RoundedCornerShape(16.dp)){Text("▶ LAUNCH COD MOBILE + HUD",fontWeight=FontWeight.ExtraBold)}
  OutlinedButton(showHud,Modifier.fillMaxWidth().height(48.dp),border=BorderStroke(1.dp,c)){Text("◉ SHOW FLOATING NEON HUD",color=c)}
  OutlinedButton(stopHud,Modifier.fillMaxWidth().height(44.dp),border=BorderStroke(1.dp,p)){Text("✕ STOP FLOATING HUD",color=p)}
  Spacer(Modifier.height(18.dp))
  Column(Modifier.fillMaxWidth().border(1.dp,p.copy(alpha=alpha),RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(Color(0xFF261044),Color(0xFF101B38),card)),RoundedCornerShape(22.dp)).padding(18.dp)){
   Text("LIVE NEON HUD • DEVICE TELEMETRY",color=c,fontWeight=FontWeight.Bold);Text("PLAY SMOOTH.\\nSTAY IN CONTROL.",color=Color.White,fontSize=27.sp,fontWeight=FontWeight.ExtraBold)
   Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){Metric("DISPLAY Hz","\${live.hz}",p);Metric("BATTERY","\${live.battery}%",c);Metric("RAM LOAD","\${live.ram}%",p)}
   WideMetric("THERMAL STATUS",live.thermal,c);WideMetric("FPS TARGET PRESET","\${target} FPS • GAME-CONTROLLED",p)
   Button({timer=!timer},Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=p)){Text(if(timer)"STOP SESSION TIMER" else "START SESSION TIMER")}
   Text("Session timer: \${secs}s",color=c,fontSize=12.sp)
  }
  Spacer(Modifier.height(20.dp));Text("PERFORMANCE CONTROLS",color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold)
  Toggle("Performance Profile","Companion preference switch",perf){perf=it};Toggle("Game Focus","Focus reminder",focus){focus=it};Toggle("Floating HUD","HUD control",hud){hud=it;if(it)showHud()else stopHud()}
  Card(colors=CardDefaults.cardColors(containerColor=card)){Column(Modifier.padding(16.dp)){Text("TOUCH PROFILE",color=Color.White,fontWeight=FontWeight.Bold);Text("App-side preset only; not game input control",color=Color.LightGray,fontSize=11.sp);Slider(touch,{touch=it},colors=SliderDefaults.colors(thumbColor=c,activeTrackColor=p));Text("Touch preset: \${(touch*100).roundToInt()}%",color=c)}}
  Card(colors=CardDefaults.cardColors(containerColor=card)){Column(Modifier.padding(16.dp)){Text("FPS TARGET",color=Color.White,fontWeight=FontWeight.Bold);Text("Preset reminder — actual CODM FPS is not directly exposed to ordinary apps",color=Color.LightGray,fontSize=11.sp);Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){listOf(60,90,120,144).forEach{OutlinedButton({target=it}){Text("$it",color=c)}}}}}
  Spacer(Modifier.height(18.dp));Text("LIVE MODULES",color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold)
  listOf("Live device telemetry • Hz / battery / RAM / thermal","Network stability checklist","Thermal cooldown & stability guide","COD Mobile Global quick launch","Floating HUD bubble • tap to reopen app","Session timer & focus profile","FPS target presets • 60 / 90 / 120 / 144","Touch profile presets • companion-side only").forEach{Module(it,p)}
  Text("REAL METRICS, NO FAKE FPS",color=c,fontSize=11.sp,fontWeight=FontWeight.Bold)
  Text("Display Hz is phone refresh rate, not measured CODM FPS. Android does not expose live game FPS, aim, recoil, bullet speed or game memory to this companion. No game injection or cheat controls.",color=Color.LightGray,fontSize=11.sp)
 }
}
@Composable fun RowScope.Metric(title:String,value:String,color:Color){Column(Modifier.weight(1f).background(Color(0x66000000),RoundedCornerShape(12.dp)).padding(10.dp)){Text(title,color=color,fontSize=10.sp);Text(value,color=Color.White,fontSize=19.sp,fontWeight=FontWeight.Bold)}}
@Composable fun WideMetric(title:String,value:String,color:Color){Column(Modifier.fillMaxWidth().background(Color(0x66000000),RoundedCornerShape(12.dp)).padding(10.dp)){Text(title,color=color,fontSize=10.sp);Text(value,color=Color.White,fontSize=17.sp,fontWeight=FontWeight.Bold)}}
@Composable fun Module(label:String,color:Color){Card(Modifier.fillMaxWidth().padding(vertical=5.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFF15152C))){Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Text("✦",color=color,fontSize=22.sp);Spacer(Modifier.width(12.dp));Text(label,color=Color.White,fontWeight=FontWeight.Bold)}}}
@Composable fun Toggle(title:String,detail:String,checked:Boolean,change:(Boolean)->Unit){Card(Modifier.fillMaxWidth().padding(vertical=5.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFF15152C))){Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(title,color=Color.White,fontWeight=FontWeight.Bold);Text(detail,color=Color.LightGray,fontSize=11.sp)};Switch(checked,change)}}}
@Composable fun NeonOrbitalHud(rotation:Float,purple:Color,cyan:Color){Canvas(Modifier.size(155.dp).graphicsLayer{rotationY=rotation;rotationZ=rotation*.22f}){val r=size.minDimension*.36f;drawCircle(purple.copy(alpha=.12f),r*1.65f,center);drawCircle(purple.copy(alpha=.85f),r,center,style=androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx()));drawArc(cyan,rotation%360,125f,false,androidx.compose.ui.geometry.Offset(center.x-r*1.35f,center.y-r*1.35f),androidx.compose.ui.geometry.Size(r*2.7f,r*2.7f),style=androidx.compose.ui.graphics.drawscope.Stroke(4.dp.toPx()));drawCircle(cyan,r*.15f,center)}}
