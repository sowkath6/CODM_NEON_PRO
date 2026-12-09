package com.codm.neon
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.os.Handler
import android.os.Looper
import android.os.BatteryManager
import android.view.Gravity
import android.view.WindowManager
import android.view.MotionEvent
import android.widget.TextView
import android.graphics.Color
import android.graphics.drawable.GradientDrawable

class NeonOverlayService:Service(){
 private var wm:WindowManager?=null
 private var bubble:TextView?=null
 private var params:WindowManager.LayoutParams?=null
 private val handler=Handler(Looper.getMainLooper())
 private val refresh=object:Runnable{override fun run(){
  val b=(getSystemService(BATTERY_SERVICE) as BatteryManager).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
  val hz=(wm?.defaultDisplay?.refreshRate?:60f).toInt()
  bubble?.text="✦ NEON HUD\nDISPLAY $hz Hz  •  BAT $b%"
  handler.postDelayed(this,1000)
 }}
 override fun onCreate(){
  super.onCreate()
  wm=getSystemService(WINDOW_SERVICE) as WindowManager
  val v=TextView(this).apply{
   text="✦ NEON HUD";textSize=12f;setTextColor(Color.WHITE);gravity=Gravity.CENTER
   background=GradientDrawable().apply{shape=GradientDrawable.RECTANGLE;cornerRadius=32f;setColor(Color.rgb(35,18,65));setStroke(3,Color.CYAN)}
   setPadding(18,14,18,14)
   setOnClickListener{val i=packageManager.getLaunchIntentForPackage(packageName);i?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);if(i!=null)startActivity(i)}
  }
  val lp=WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT)
  lp.gravity=Gravity.TOP or Gravity.END;lp.x=18;lp.y=220
  var sx=0f;var sy=0f;var ox=0;var oy=0
  v.setOnTouchListener{view,event->when(event.action){
   MotionEvent.ACTION_DOWN->{sx=event.rawX;sy=event.rawY;ox=lp.x;oy=lp.y;true}
   MotionEvent.ACTION_MOVE->{lp.x=ox+(sx-event.rawX).toInt();lp.y=oy+(event.rawY-sy).toInt();wm?.updateViewLayout(view,lp);true}
   MotionEvent.ACTION_UP->{if(kotlin.math.abs(event.rawX-sx)<12&&kotlin.math.abs(event.rawY-sy)<12)view.performClick();true}
   else->false}}
  wm?.addView(v,lp);bubble=v;params=lp;handler.post(refresh)
 }
 override fun onDestroy(){handler.removeCallbacks(refresh);if(bubble!=null)wm?.removeView(bubble);bubble=null;super.onDestroy()}
 override fun onBind(intent:Intent?):IBinder?=null
}