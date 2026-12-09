package com.codm.neon
import android.app.ActivityManager
import android.content.Context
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import java.security.MessageDigest
import kotlin.math.roundToInt

private val G=Color(0xFFFFC857); private val A=Color(0xFFFF8C1A); private val B=Color(0xFF080A0D); private val P=Color(0xFF17191F); private val M=Color(0xFF9BA3AE)
class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{PinGate(this){DragonDashboard(::launchGame,::showHud,::stopHud,::metrics)}}}
 private fun launchGame(){if(!Settings.canDrawOverlays(this)){startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName")));Toast.makeText(this,"Enable overlay permission, then press Launch again",Toast.LENGTH_LONG).show();return};startService(Intent(this,NeonOverlayService::class.java));val i=packageManager.getLaunchIntentForPackage("com.activision.callofduty.shooter");if(i!=null)startActivity(i)else Toast.makeText(this,"COD Mobile Global not installed",Toast.LENGTH_LONG).show()}
 private fun showHud(){if(!Settings.canDrawOverlays(this))startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName")))else startService(Intent(this,NeonOverlayService::class.java))}
 private fun stopHud(){stopService(Intent(this,NeonOverlayService::class.java))}
 private fun metrics():DeviceMetrics{val b=(getSystemService(BATTERY_SERVICE) as BatteryManager).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0,100);val hz=(getSystemService(WINDOW_SERVICE) as WindowManager).defaultDisplay.refreshRate.roundToInt();val a=getSystemService(ACTIVITY_SERVICE) as ActivityManager;val m=ActivityManager.MemoryInfo();a.getMemoryInfo(m);val ram=(((m.totalMem-m.availMem).toDouble()/m.totalMem)*100).roundToInt().coerceIn(0,100);val t=if(android.os.Build.VERSION.SDK_INT>=29){when(getSystemService(android.os.PowerManager::class.java).currentThermalStatus){0->"NORMAL";1->"LIGHT";2->"MODERATE";3->"SEVERE";4->"CRITICAL";5->"EMERGENCY";else->"UNKNOWN"}}else "N/A";return DeviceMetrics(hz,b,ram,t)}
}
data class DeviceMetrics(val hz:Int,val battery:Int,val ram:Int,val thermal:String)
private fun pinHash(p:String)=MessageDigest.getInstance("SHA-256").digest(("DRAGON-CORE:"+p).toByteArray()).joinToString(""){"%02x".format(it)}
@Composable private fun PinGate(ctx: Context, body: @Composable () -> Unit) {
 val prefs = ctx.getSharedPreferences("dragon_pin", Context.MODE_PRIVATE)
 var saved by remember { mutableStateOf(prefs.getString("hash", null)) }
 var pin by remember { mutableStateOf("") }
 var err by remember { mutableStateOf("") }
 if (saved != "OK") {
  Surface(Modifier.fillMaxSize(), color = B) {
   Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
    DragonLogo(116)
    Text(if (saved == null) "SET PRIVATE PIN" else "DRAGON CORE LOCK", color = G, fontSize = 24.sp, fontWeight = FontWeight.Black)
    Text(if (saved == null) "Create a 4–8 digit PIN" else "Enter PIN to unlock", color = M)
    OutlinedTextField(pin, { pin = it.filter(Char::isDigit).take(8) }, label = { Text("PIN") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), singleLine = true)
    Text(err, color = A)
    Button(onClick = {
     if (saved == null && pin.length in 4..8) {
      prefs.edit().putString("hash", pinHash(pin)).apply()
      saved = "OK"; pin = ""; err = ""
     } else if (pinHash(pin) == saved) {
      saved = "OK"; pin = ""; err = ""
     } else { err = "PIN must be 4–8 digits or is incorrect" }
    }, colors = ButtonDefaults.buttonColors(containerColor = G)) {
     Text(if (saved == null) "SAVE PIN" else "UNLOCK", color = B, fontWeight = FontWeight.Bold)
    }
   }
  }
 } else { body() }
}
@Composable fun DragonDashboard(launch:()->Unit,showHud:()->Unit,stopHud:()->Unit,read:()->DeviceMetrics){var profile by remember{mutableStateOf(true)};var focus by remember{mutableStateOf(true)};var touch by remember{mutableFloatStateOf(.8f)};var target by remember{mutableIntStateOf(120)};var timer by remember{mutableStateOf(false)};var secs by remember{mutableIntStateOf(0)};var live by remember{mutableStateOf(DeviceMetrics(0,0,0,"READING"))};LaunchedEffect(Unit){while(true){live=read();delay(1000)}};LaunchedEffect(timer){while(timer){delay(1000);secs++}};val rot=rememberInfiniteTransition(label="dragon").animateFloat(0f,360f,infiniteRepeatable(tween(3800,easing=LinearEasing),RepeatMode.Restart),label="spin").value
Column(Modifier.fillMaxSize().background(B).verticalScroll(rememberScrollState()).padding(18.dp)){Row(verticalAlignment=Alignment.CenterVertically){DragonLogo(60);Spacer(Modifier.width(12.dp));Column{Text("CODM DRAGON PRO",color=G,fontSize=22.sp,fontWeight=FontWeight.Black);Text("AI GAMING COMPANION • GLOBAL",color=A,fontSize=10.sp,fontWeight=FontWeight.Bold)}}
Card(Modifier.padding(top=18.dp),colors=CardDefaults.cardColors(containerColor=P),border=BorderStroke(1.dp,G.copy(alpha=.7f)),shape=RoundedCornerShape(24.dp)){Column(Modifier.fillMaxWidth().padding(18.dp),horizontalAlignment=Alignment.CenterHorizontally){Text("DRAGON AI CORE",color=G,fontWeight=FontWeight.Black);Orb(rot);Text("PLAY SMART. STAY STABLE.",color=Color.White,fontSize=23.sp,fontWeight=FontWeight.Black);Text("COD MOBILE GLOBAL • COMPANION",color=M,fontSize=10.sp);Button(launch,Modifier.fillMaxWidth().height(56.dp),colors=ButtonDefaults.buttonColors(containerColor=G)){Text("▶ LAUNCH COD MOBILE + HUD",color=B,fontWeight=FontWeight.Black)};OutlinedButton(showHud,Modifier.fillMaxWidth(),border=BorderStroke(1.dp,A)){Text("SHOW FLOATING DRAGON HUD",color=G)};OutlinedButton(stopHud,Modifier.fillMaxWidth(),border=BorderStroke(1.dp,M)){Text("STOP FLOATING HUD",color=M)}}}
Spacer(Modifier.height(18.dp));Text("LIVE DEVICE TELEMETRY",color=G,fontSize=18.sp,fontWeight=FontWeight.Black);Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){Metric("DISPLAY Hz","${live.hz}",G);Metric("BATTERY","${live.battery}%",A);Metric("RAM LOAD","${live.ram}%",G)};Wide("THERMAL STATUS",live.thermal,A);Wide("GAME FPS","Not available to normal companion apps",M);Wide("FPS PRESET","${target} • game-controlled",G)
Text("PERFORMANCE CONTROLS",color=G,fontSize=18.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(top=18.dp));Toggle("Performance Profile","Local companion preference",profile){profile=it};Toggle("Game Focus","Focus reminder",focus){focus=it}
Card(colors=CardDefaults.cardColors(containerColor=P)){Column(Modifier.padding(16.dp)){Text("TOUCH PROFILE",color=G,fontWeight=FontWeight.Bold);Text("Companion-only preset; doesn't alter CODM input",color=M,fontSize=11.sp);Slider(touch,{touch=it},colors=SliderDefaults.colors(thumbColor=G,activeTrackColor=A));Text("Preset: ${(touch*100).roundToInt()}%",color=G)}}
Card(colors=CardDefaults.cardColors(containerColor=P)){Column(Modifier.padding(16.dp)){Text("FPS TARGET PRESET",color=G,fontWeight=FontWeight.Bold);Text("Set real FPS inside CODM settings",color=M,fontSize=11.sp);Row{listOf(60,90,120,144).forEach{OutlinedButton({target=it},border=BorderStroke(1.dp,G)){Text("$it",color=G)}}}}}
Card(colors=CardDefaults.cardColors(containerColor=P)){Column(Modifier.padding(16.dp)){Text("SESSION TIMER • ${secs}s",color=G,fontWeight=FontWeight.Bold);Button({timer=!timer},colors=ButtonDefaults.buttonColors(containerColor=G)){Text(if(timer)"PAUSE" else "START TIMER",color=B)}}}
Text("DRAGON AI MODULES",color=G,fontSize=18.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(top=18.dp));listOf("Device metrics • refresh rate / battery / RAM / thermal","Network stability tips • Wi-Fi and mobile data","Thermal cooldown and stability guide","COD Mobile Global quick launcher + overlay","Draggable floating HUD • tap to reopen","FPS presets • 60 / 90 / 120 / 144 reminder","Touch preset • companion-side only","Private PIN lock • local app access").forEach{Module(it)}
Text("REAL DEVICE METRICS • NO FAKE GAME FPS",color=G,fontSize=11.sp,fontWeight=FontWeight.Bold);Text("Android companion apps cannot read CODM internal FPS, recoil, aim, bullet speed or game memory. Display Hz is your screen refresh rate, not game FPS. No game injection or anti-cheat bypass.",color=M,fontSize=11.sp)}
}
@Composable private fun DragonLogo(n:Int){Box(Modifier.size(n.dp).background(Brush.linearGradient(listOf(G,A,Color(0xFF6B3600))),RoundedCornerShape(16.dp)),contentAlignment=Alignment.Center){Text("🐉",fontSize=(n*.48).sp)}}
@Composable private fun Orb(r:Float){Canvas(Modifier.size(170.dp).graphicsLayer{rotationY=r;rotationZ=r*.15f}){val q=size.minDimension*.34f;drawCircle(Color(0x33FFC857),q*1.55f,center);drawCircle(G,q,center,style=androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx()));drawArc(A,r%360,145f,false,androidx.compose.ui.geometry.Offset(center.x-q*1.35f,center.y-q*1.35f),androidx.compose.ui.geometry.Size(q*2.7f,q*2.7f),style=androidx.compose.ui.graphics.drawscope.Stroke(5.dp.toPx()));drawCircle(Color.White,q*.12f,center)}}
@Composable private fun RowScope.Metric(t:String,v:String,c:Color){Column(Modifier.weight(1f).background(P,RoundedCornerShape(12.dp)).padding(10.dp)){Text(t,color=c,fontSize=10.sp);Text(v,color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold)}}
@Composable private fun Wide(t:String,v:String,c:Color){Column(Modifier.fillMaxWidth().padding(vertical=4.dp).background(P,RoundedCornerShape(12.dp)).padding(12.dp)){Text(t,color=c,fontSize=10.sp);Text(v,color=Color.White,fontSize=15.sp,fontWeight=FontWeight.Bold)}}
@Composable private fun Module(s:String){Card(Modifier.fillMaxWidth().padding(vertical=5.dp),colors=CardDefaults.cardColors(containerColor=P)){Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Text("🐉",fontSize=20.sp);Spacer(Modifier.width(12.dp));Text(s,color=Color.White,fontWeight=FontWeight.Bold)}}}
@Composable private fun Toggle(t:String,d:String,on:Boolean,change:(Boolean)->Unit){Card(Modifier.fillMaxWidth().padding(vertical=5.dp),colors=CardDefaults.cardColors(containerColor=P)){Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(t,color=Color.White,fontWeight=FontWeight.Bold);Text(d,color=M,fontSize=11.sp)};Switch(on,change,colors=SwitchDefaults.colors(checkedThumbColor=B,checkedTrackColor=G))}}}
