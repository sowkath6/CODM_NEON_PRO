package com.codm.neon
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import android.graphics.Color
import android.graphics.drawable.GradientDrawable

class NeonOverlayService:Service(){
 private var wm:WindowManager?=null
 private var bubble:TextView?=null
 override fun onCreate(){
  super.onCreate()
  wm=getSystemService(WINDOW_SERVICE) as WindowManager
  val v=TextView(this).apply{
   text="✦ NEON"; textSize=14f; setTextColor(Color.WHITE); gravity=Gravity.CENTER
   background=GradientDrawable().apply{shape=GradientDrawable.RECTANGLE;cornerRadius=48f;setColor(Color.rgb(150,35,245));setStroke(3,Color.CYAN)}
   setPadding(22,16,22,16)
   setOnClickListener{ val i=packageManager.getLaunchIntentForPackage(packageName);i?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);if(i!=null)startActivity(i) }
   setOnLongClickListener{stopSelf();true}
  }
  val params=WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT)
  params.gravity=Gravity.TOP or Gravity.END;params.x=18;params.y=220
  wm?.addView(v,params);bubble=v
 }
 override fun onDestroy(){if(bubble!=null)wm?.removeView(bubble);bubble=null;super.onDestroy()}
 override fun onBind(intent:Intent?):IBinder?=null
}