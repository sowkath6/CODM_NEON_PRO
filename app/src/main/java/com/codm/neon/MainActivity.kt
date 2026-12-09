package com.codm.neon
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import java.util.Locale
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
 private var dragonTts:TextToSpeech?=null
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);dragonTts=TextToSpeech(this){status->if(status==TextToSpeech.SUCCESS)dragonTts?.language=Locale("en","IN")};setContent{PinGate(this){DragonDashboard(::launchGame,::showHud,::stopHud,::metrics){dragonTts?.speak(it,TextToSpeech.QUEUE_FLUSH,null,"dragon_agent")}}}}
 override fun onDestroy(){dragonTts?.stop();dragonTts?.shutdown();dragonTts=null;super.onDestroy()}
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
@Composable fun DragonDashboard(launch:()->Unit,showHud:()->Unit,stopHud:()->Unit,read:()->DeviceMetrics,speak:(String)->Unit){
 var profile by remember{mutableStateOf(true)};var focus by remember{mutableStateOf(true)};var touch by remember{mutableFloatStateOf(.8f)};var target by remember{mutableIntStateOf(120)};var timer by remember{mutableStateOf(false)};var secs by remember{mutableIntStateOf(0)};var live by remember{mutableStateOf(DeviceMetrics(0,0,0,"READING"))};var agentMessage by remember{mutableStateOf("Dragon AI is standing by. Tap TALK or ask a question when you want help.")};var agentReady by remember{mutableStateOf(false)};var agentQuestion by remember{mutableStateOf("")}
 LaunchedEffect(Unit){while(true){live=read();delay(1000)}};LaunchedEffect(timer){while(timer){delay(1000);secs++}}
 val spin=rememberInfiniteTransition(label="dragon-agent");val rot by spin.animateFloat(0f,360f,infiniteRepeatable(tween(5000,easing=LinearEasing),RepeatMode.Restart),label="spin")
 Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF090B10),Color(0xFF15121B),Color(0xFF080A0D)))).verticalScroll(rememberScrollState()).padding(18.dp)){
 Row(verticalAlignment=Alignment.CenterVertically){DragonLogo(58);Spacer(Modifier.width(12.dp));Column{Text("DRAGON AI",color=G,fontSize=25.sp,fontWeight=FontWeight.Black);Text("PERSONAL GAMING AGENT • CODM GLOBAL",color=A,fontSize=10.sp,fontWeight=FontWeight.Bold)}}
 Card(Modifier.fillMaxWidth().padding(top=18.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFF17191F)),border=BorderStroke(1.dp,G.copy(alpha=.7f)),shape=RoundedCornerShape(28.dp)){Column(Modifier.fillMaxWidth().padding(18.dp),horizontalAlignment=Alignment.CenterHorizontally){
 Text("DRAGON • AI AGENT CORE",color=G,fontWeight=FontWeight.Black,fontSize=17.sp)
 Box(Modifier.size(210.dp),contentAlignment=Alignment.Center){Orb(rot);Text("D",color=G,fontSize=36.sp,fontWeight=FontWeight.Black,modifier=Modifier.graphicsLayer{rotationY=rot;rotationZ=rot*.1f})}
 Text("YOUR GAME. YOUR COMMAND.",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Black,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
 Text("On-demand voice coach • silent until you tap",color=M,fontSize=12.sp,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
 Card(Modifier.fillMaxWidth().padding(top=12.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFF0C1016)),border=BorderStroke(1.dp,A.copy(alpha=.5f))){Column(Modifier.padding(14.dp)){Text("DRAGON AGENT",color=G,fontWeight=FontWeight.Bold);Text(agentMessage,color=Color.White,fontSize=14.sp);Text("Voice only plays after your button press.",color=M,fontSize=10.sp)}}
 Button(onClick={agentReady=true;agentMessage="Ready to play? I can help you check phone performance, temperature, battery and network stability. You stay in control. Tap LAUNCH when you're ready.";speak("Ready to play? I can help you check phone performance, temperature, battery and network stability. You stay in control. Tap launch when you're ready.")},Modifier.fillMaxWidth().height(54.dp).padding(top=4.dp),colors=ButtonDefaults.buttonColors(containerColor=G),shape=RoundedCornerShape(18.dp)){Text("🎙 TALK TO DRAGON AI",color=B,fontWeight=FontWeight.Black)}
 OutlinedTextField(agentQuestion,{agentQuestion=it},Modifier.fillMaxWidth().padding(top=8.dp),label={Text("Ask Dragon AI — silent until SEND")},placeholder={Text("FPS, heat, ping, battery…")},singleLine=true,colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=G,unfocusedBorderColor=A,focusedLabelColor=G,unfocusedLabelColor=M))
 Button(onClick={if(agentQuestion.isNotBlank()){val q=agentQuestion.lowercase();val answer=when{q.contains("fps")->"True CODM live FPS is not exposed to companion apps. Check FPS inside the game; choose a stable in-game frame-rate setting and reduce graphics if it drops.";q.contains("heat")||q.contains("thermal")->"Phone thermal status: ${live.thermal}. If heat climbs, pause, remove the case, stop charging during play, and let the phone cool naturally.";q.contains("ping")||q.contains("lag")||q.contains("network")->"Use a stable Wi-Fi or strong mobile-data signal, stop background downloads, and compare ping inside CODM. This app cannot alter game servers or ping.";q.contains("battery")->"Battery level is ${live.battery}%. Lower brightness and avoid charging during a hot gaming session.";q.contains("recoil")||q.contains("aim")->"I can help tune legal in-game sensitivity and training routines, but cannot manipulate aim or recoil externally.";else->"I can help with phone refresh rate, RAM, battery, thermal state, network stability and safe CODM settings. Ask a specific question for a focused answer."};agentMessage=answer;speak(answer);agentQuestion=""}},Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=A),shape=RoundedCornerShape(16.dp)){Text("SEND • GET VOICE ANSWER",color=B,fontWeight=FontWeight.Black)}
 Button(launch,Modifier.fillMaxWidth().height(54.dp),colors=ButtonDefaults.buttonColors(containerColor=A),shape=RoundedCornerShape(18.dp)){Text("▶ LAUNCH COD MOBILE + LIVE HUD",color=B,fontWeight=FontWeight.Black)}
 OutlinedButton(showHud,Modifier.fillMaxWidth(),border=BorderStroke(1.dp,G),shape=RoundedCornerShape(18.dp)){Text("SHOW FLOATING DRAGON HUD",color=G)}
 OutlinedButton(stopHud,Modifier.fillMaxWidth(),border=BorderStroke(1.dp,M),shape=RoundedCornerShape(18.dp)){Text("STOP FLOATING HUD",color=M)}
 }}
 Spacer(Modifier.height(20.dp));Text("LIVE PHONE PERFORMANCE",color=G,fontSize=19.sp,fontWeight=FontWeight.Black);Text("Real device readings • updates every second",color=M,fontSize=11.sp)
 Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){Metric("REFRESH RATE","${live.hz} Hz",G);Metric("BATTERY","${live.battery}%",A);Metric("RAM LOAD","${live.ram}%",G)}
 Wide("THERMAL STATUS",live.thermal,A);Wide("CODM GAME FPS","Not exposed to companion apps",M);Wide("FPS TARGET","${target} • set actual FPS in CODM",G)
 Text("SMART GAMING TOOLS",color=G,fontSize=19.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(top=20.dp));Toggle("Performance profile","Local app preference only",profile){profile=it};Toggle("Game focus mode","Focus reminder",focus){focus=it}
 Card(Modifier.fillMaxWidth().padding(vertical=6.dp),colors=CardDefaults.cardColors(containerColor=P),shape=RoundedCornerShape(18.dp)){Column(Modifier.padding(16.dp)){Text("TOUCH PRESET",color=G,fontWeight=FontWeight.Bold);Text("Companion visual setting • does not change game touch input",color=M,fontSize=11.sp);Slider(touch,{touch=it},colors=SliderDefaults.colors(thumbColor=G,activeTrackColor=A));Text("Preset level ${(touch*100).roundToInt()}%",color=G)}}
 Card(Modifier.fillMaxWidth().padding(vertical=6.dp),colors=CardDefaults.cardColors(containerColor=P),shape=RoundedCornerShape(18.dp)){Column(Modifier.padding(16.dp)){Text("FPS TARGET PRESET",color=G,fontWeight=FontWeight.Bold);Text("Reminder only. CODM controls real FPS.",color=M,fontSize=11.sp);Row(horizontalArrangement=Arrangement.spacedBy(4.dp)){listOf(60,90,120,144).forEach{OutlinedButton({target=it},border=BorderStroke(1.dp,G)){Text("$it",color=G)}}}}}
 Card(Modifier.fillMaxWidth().padding(vertical=6.dp),colors=CardDefaults.cardColors(containerColor=P),shape=RoundedCornerShape(18.dp)){Column(Modifier.padding(16.dp)){Text("SESSION TIMER • ${secs}s",color=G,fontWeight=FontWeight.Bold);Button({timer=!timer},colors=ButtonDefaults.buttonColors(containerColor=G)){Text(if(timer)"PAUSE TIMER" else "START SESSION TIMER",color=B)}}}
 Text("AGENT CAPABILITIES",color=G,fontSize=19.sp,fontWeight=FontWeight.Black,modifier=Modifier.padding(top=18.dp));listOf("Live phone telemetry • refresh / battery / RAM / thermal","Performance coaching • phone-side readings","Network stability checklist and tips","COD Mobile Global launcher + floating HUD","Draggable overlay • tap to reopen app","Voice briefing on your request only","Private PIN lock • local access control").forEach{Module(it)}
 Text("HONEST METRICS • SAFE COMPANION",color=G,fontSize=11.sp,fontWeight=FontWeight.Bold);Text("The voice agent currently uses a built-in briefing, not a connected generative AI service. It stays silent until you tap TALK. Android apps cannot directly read CODM internal FPS or change recoil, aim, game speed or game memory. Display Hz is not measured game FPS.",color=M,fontSize=11.sp)
 }
}
@Composable private fun DragonLogo(n:Int){Box(Modifier.size(n.dp).background(Brush.linearGradient(listOf(G,A,Color(0xFF6B3600))),RoundedCornerShape(16.dp)),contentAlignment=Alignment.Center){Text("🐉",fontSize=(n*.48).sp)}}
@Composable private fun Orb(r:Float){Canvas(Modifier.size(170.dp).graphicsLayer{rotationY=r;rotationZ=r*.15f}){val q=size.minDimension*.34f;drawCircle(Color(0x33FFC857),q*1.55f,center);drawCircle(G,q,center,style=androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx()));drawArc(A,r%360,145f,false,androidx.compose.ui.geometry.Offset(center.x-q*1.35f,center.y-q*1.35f),androidx.compose.ui.geometry.Size(q*2.7f,q*2.7f),style=androidx.compose.ui.graphics.drawscope.Stroke(5.dp.toPx()));drawCircle(Color.White,q*.12f,center)}}
@Composable private fun RowScope.Metric(t:String,v:String,c:Color){Column(Modifier.weight(1f).background(P,RoundedCornerShape(12.dp)).padding(10.dp)){Text(t,color=c,fontSize=10.sp);Text(v,color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold)}}
@Composable private fun Wide(t:String,v:String,c:Color){Column(Modifier.fillMaxWidth().padding(vertical=4.dp).background(P,RoundedCornerShape(12.dp)).padding(12.dp)){Text(t,color=c,fontSize=10.sp);Text(v,color=Color.White,fontSize=15.sp,fontWeight=FontWeight.Bold)}}
@Composable private fun Module(s:String){Card(Modifier.fillMaxWidth().padding(vertical=5.dp),colors=CardDefaults.cardColors(containerColor=P)){Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Text("🐉",fontSize=20.sp);Spacer(Modifier.width(12.dp));Text(s,color=Color.White,fontWeight=FontWeight.Bold)}}}
@Composable private fun Toggle(t:String,d:String,on:Boolean,change:(Boolean)->Unit){Card(Modifier.fillMaxWidth().padding(vertical=5.dp),colors=CardDefaults.cardColors(containerColor=P)){Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(t,color=Color.White,fontWeight=FontWeight.Bold);Text(d,color=M,fontSize=11.sp)};Switch(on,change,colors=SwitchDefaults.colors(checkedThumbColor=B,checkedTrackColor=G))}}}
