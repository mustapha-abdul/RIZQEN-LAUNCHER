package com.rizqen.city

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import android.content.Context
import kotlin.math.*
import kotlin.random.Random

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        setContentView(DriftView(this))
    }
}

private class DriftView(ctx: Context) : View(ctx) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val prefs = ctx.getSharedPreferences("rizqen_drift", Context.MODE_PRIVATE)
    private val gold = Color.rgb(242, 183, 91)
    private val dark = Color.rgb(10, 14, 22)
    private var screen = 0
    private var x = 0f; private var y = 0f; private var angle = -Math.PI.toFloat()/2
    private var speed = 0f; private var score = 0f; private var best = prefs.getInt("best", 0)
    private var seconds = 90f; private var last = System.nanoTime()
    private var gas = false; private var brake = false; private var left = false; private var right = false; private var handbrake = false
    private var drift = 0f; private var skid = mutableListOf<Pair<Float,Float>>()
    private var flash = 0f
    private val carColor = Color.rgb(226, 69, 58)

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val now = System.nanoTime()
        val dt = ((now-last)/1e9f).coerceIn(0f, .04f); last = now
        if (screen == 1) update(dt)
        c.drawColor(dark)
        if (screen == 0) menu(c) else if (screen == 1) game(c) else result(c)
        postInvalidateOnAnimation()
    }

    private fun text(c:Canvas, s:String, px:Float, py:Float, size:Float, color:Int=Color.WHITE, center:Boolean=false, bold:Boolean=true) {
        paint.color=color; paint.textSize=size; paint.typeface=Typeface.create("sans-serif", if(bold) Typeface.BOLD else Typeface.NORMAL)
        paint.textAlign=if(center) Paint.Align.CENTER else Paint.Align.LEFT; c.drawText(s,px,py,paint); paint.textAlign=Paint.Align.LEFT
    }
    private fun round(c:Canvas, l:Float,t:Float,r:Float,b:Float,color:Int,rad:Float=18f) {
        paint.color=color; c.drawRoundRect(l,t,r,b,rad,rad,paint)
    }
    private fun menu(c:Canvas) {
        val w=width.toFloat(); val h=height.toFloat()
        paint.shader=LinearGradient(0f,0f,w,h,Color.rgb(25,38,57),dark,Shader.TileMode.CLAMP); c.drawRect(0f,0f,w,h,paint); paint.shader=null
        text(c,"RIZQEN",w*.08f,h*.25f,22f,gold)
        text(c,"DRIFT",w*.08f,h*.48f,72f,Color.WHITE)
        text(c,"OWN THE CORNER.",w*.085f,h*.58f,18f,Color.LTGRAY)
        round(c,w*.08f,h*.70f,w*.42f,h*.86f,gold,18f)
        text(c,"START DRIFTING",w*.25f,h*.80f,20f,dark,true)
        text(c,"BEST  $best",w*.92f,h*.15f,17f,gold,true)
        text(c,"FIRST PLAYABLE • TOP-DOWN DRIFT PROTOTYPE",w*.5f,h*.95f,12f,Color.LTGRAY,true,false)
    }

    private fun update(dt:Float) {
        seconds -= dt
        if (seconds <= 0f) { finish(); return }
        if (gas) speed = (speed + 260f*dt).coerceAtMost(430f)
        else speed = (speed - (if(brake) 420f else 90f)*dt).coerceAtLeast(0f)
        if (brake) speed = (speed - 170f*dt).coerceAtLeast(0f)
        val steer = (if(right) 1f else 0f) - (if(left) 1f else 0f)
        val grip = if(handbrake) 2.5f else 4.5f
        angle += steer * (0.65f + speed/430f) * dt * (if(handbrake) 2.2f else 1f)
        val targetDrift = if(handbrake && abs(steer)>.1f && speed>100f) 1f else 0f
        drift += (targetDrift-drift)*dt*3f
        val lateral = sin(angle) * speed * dt * drift * .55f
        x += cos(angle)*speed*dt - lateral
        y += sin(angle)*speed*dt + lateral
        val cx=width*.5f; val cy=height*.49f
        val rx=width*.34f; val ry=height*.29f
        val nx=(x-cx)/rx; val ny=(y-cy)/ry
        val radius=sqrt(nx*nx+ny*ny)
        if(radius>1.23f) { x=cx+nx/radius*rx*1.22f; y=cy+ny/radius*ry*1.22f; speed*=.82f; flash=.15f }
        if(radius in .70f..1.12f && drift>.12f && speed>100f) score += (speed*drift*dt*.10f)
        if(drift>.2f && speed>90f && Random.nextFloat()<.5f) { skid.add(Pair(x,y)); if(skid.size>240) skid.removeAt(0) }
        if(skid.size>0 && speed<20f) skid.clear()
        flash=(flash-dt).coerceAtLeast(0f)
    }

    private fun game(c:Canvas) {
        val w=width.toFloat(); val h=height.toFloat(); val cx=w*.5f; val cy=h*.49f
        // Night-time practice ground
        paint.color=Color.rgb(25,34,39); c.drawRect(0f,0f,w,h,paint)
        paint.color=Color.rgb(38,48,52); c.drawCircle(cx,cy,min(w,h)*.38f,paint)
        paint.color=Color.rgb(21,29,34); c.drawCircle(cx,cy,min(w,h)*.235f,paint)
        paint.color=Color.rgb(100,107,104); paint.style=Paint.Style.STROKE; paint.strokeWidth=7f
        c.drawOval(RectF(cx-w*.34f,cy-h*.29f,cx+w*.34f,cy+h*.29f),paint)
        paint.color=Color.rgb(210,177,112); paint.strokeWidth=2f; paint.pathEffect=DashPathEffect(floatArrayOf(18f,18f),0f)
        c.drawOval(RectF(cx-w*.29f,cy-h*.245f,cx+w*.29f,cy+h*.245f),paint); paint.pathEffect=null; paint.style=Paint.Style.FILL
        // skid marks
        paint.color=Color.argb(110,5,7,9); paint.strokeWidth=5f
        for(i in 1 until skid.size) c.drawLine(skid[i-1].first,skid[i-1].second,skid[i].first,skid[i].second,paint)
        // simple paddock details
        for(i in 0..9) { val a=i*PI/5; val ox=cx+cos(a).toFloat()*w*.39f; val oy=cy+sin(a).toFloat()*h*.34f; round(c,ox-8,oy-8,ox+8,oy+8,Color.rgb(222,143,65),4f) }
        // car body
        c.save(); c.rotate(angle*180f/PI.toFloat(),x,y)
        round(c,x-27,y-14,x+27,y+14,Color.BLACK,7f)
        round(c,x-24,y-12,x+24,y+12,carColor,6f)
        round(c,x-9,y-10,x+13,y+10,Color.rgb(44,69,82),4f)
        paint.color=Color.WHITE; c.drawRect(x+15,y-9,x+22,y-5,paint); c.drawRect(x+15,y+5,x+22,y+9,paint)
        paint.color=gold; c.drawRect(x-24,y-9,x-20,y-5,paint); c.drawRect(x-24,y+5,x-20,y+9,paint)
        c.restore()
        // HUD
        round(c,18f,14f,230f,76f,Color.argb(210,8,13,20),14f)
        text(c,"SCORE  ${score.toInt()}",34f,42f,19f,gold)
        text(c,"TIME  ${seconds.toInt()}s    SPEED  ${(speed*.42f).toInt()} km/h",34f,64f,13f,Color.WHITE)
        round(c,w-160,16f,w-18,54f,Color.argb(190,8,13,20),12f)
        text(c,"DRIFT  ${(drift*100).toInt()}%",w-89,39f,15f,if(drift>.2f) gold else Color.WHITE,true)
        // touch controls
        val by=h-82f
        control(c,70f,by,"◀",left); control(c,158f,by,"▶",right)
        control(c,w-205f,by,"BRAKE",brake); control(c,w-105f,by,"GAS",gas)
        round(c,w*.5f-53,h-54,w*.5f+53,h-12,if(handbrake) gold else Color.rgb(67,77,87),12f)
        text(c,"HANDBRAKE",w*.5f,h-27,12f,Color.WHITE,true)
        if(flash>0) { paint.color=Color.argb((flash*500).toInt().coerceIn(0,80),255,70,50); c.drawRect(0f,0f,w,h,paint) }
    }
    private fun control(c:Canvas,cx:Float,cy:Float,label:String,active:Boolean) {
        paint.color=if(active) gold else Color.argb(190,42,54,67); c.drawCircle(cx,cy,36f,paint)
        text(c,label,cx,cy+6f,if(label.length>2) 11f else 25f,Color.WHITE,true)
    }
    private fun result(c:Canvas) {
        val w=width.toFloat(); val h=height.toFloat()
        paint.shader=LinearGradient(0f,0f,w,h,Color.rgb(29,43,60),dark,Shader.TileMode.CLAMP); c.drawRect(0f,0f,w,h,paint); paint.shader=null
        text(c,"SESSION COMPLETE",w*.5f,h*.28f,23f,Color.LTGRAY,true)
        text(c,score.toInt().toString(),w*.5f,h*.49f,72f,gold,true)
        text(c,"DRIFT POINTS",w*.5f,h*.56f,15f,Color.WHITE,true)
        round(c,w*.30f,h*.68f,w*.70f,h*.84f,gold,16f); text(c,"DRIVE AGAIN",w*.5f,h*.78f,20f,dark,true)
    }
    private fun finish() { screen=2; val s=score.toInt(); if(s>best){best=s;prefs.edit().putInt("best",best).apply()} }

    override fun onTouchEvent(e:MotionEvent):Boolean {
        val w=width.toFloat(); val h=height.toFloat()
        if(screen==0 && e.action==MotionEvent.ACTION_UP) { if(e.x<w*.5f && e.y>h*.62f) { x=w*.5f; y=h*.49f-h*.245f; angle=0f; speed=0f; score=0f; seconds=90f; drift=0f; skid.clear(); screen=1 }; return true }
        if(screen==2 && e.action==MotionEvent.ACTION_UP) { screen=0; return true }
        if(screen!=1) return true
        val bx=e.x; val by=e.y
        fun set(v:Boolean) {
            left=v && bx<w*.25f && by>h-145f
            right=v && bx in (w*.25f)..(w*.49f) && by>h-145f
            brake=v && bx in (w*.49f)..(w*.69f) && by>h-145f
            gas=v && bx>w*.69f && by>h-145f
            handbrake=v && bx in (w*.5f-65)..(w*.5f+65) && by>h-65f
        }
        when(e.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> set(true)
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { left=false;right=false;brake=false;gas=false;handbrake=false }
        }
        return true
    }
}