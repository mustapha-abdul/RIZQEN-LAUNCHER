package com.rizqen.city

import android.app.Activity
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.Typeface
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.*

class MainActivity : Activity() {
    private lateinit var world: CitySurface
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
        val root = FrameLayout(this)
        world = CitySurface(this)
        root.addView(world)
        root.addView(TouchHud(this, world))
        setContentView(root)
    }
    override fun onResume() { super.onResume(); if (::world.isInitialized) world.onResume() }
    override fun onPause() { if (::world.isInitialized) world.onPause(); super.onPause() }
}

private class CitySurface(activity: Activity) : GLSurfaceView(activity) {
    val game = CityRenderer()
    init {
        setEGLContextClientVersion(2)
        setRenderer(game)
        renderMode = RENDERMODE_CONTINUOUSLY
        preserveEGLContextOnPause = true
    }
}

private class CityRenderer : GLSurfaceView.Renderer {
    @Volatile var joyX = 0f
    @Volatile var joyY = 0f
    @Volatile var driving = false
    private var px = 0f
    private var pz = 5f
    private var yaw = 0f
    private var aspect = 1f
    private var program = 0
    private var posHandle = 0
    private var mvpHandle = 0
    private var colorHandle = 0
    private val projection = FloatArray(16)
    private val view = FloatArray(16)
    private val model = FloatArray(16)
    private val vp = FloatArray(16)
    private val mvp = FloatArray(16)
    private lateinit var cube: FloatBuffer
    private val vertexShader = "attribute vec3 aPosition; uniform mat4 uMVP; void main(){ gl_Position=uMVP*vec4(aPosition,1.0); }"
    private val fragmentShader = "precision mediump float; uniform vec4 uColor; void main(){ gl_FragColor=uColor; }"

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.48f, 0.72f, 0.88f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        program = GLES20.glCreateProgram()
        val vs = shader(GLES20.GL_VERTEX_SHADER, vertexShader)
        val fs = shader(GLES20.GL_FRAGMENT_SHADER, fragmentShader)
        GLES20.glAttachShader(program, vs); GLES20.glAttachShader(program, fs); GLES20.glLinkProgram(program)
        posHandle = GLES20.glGetAttribLocation(program, "aPosition")
        mvpHandle = GLES20.glGetUniformLocation(program, "uMVP")
        colorHandle = GLES20.glGetUniformLocation(program, "uColor")
        val vertices = floatArrayOf(
            -0.5f,-0.5f,0.5f, 0.5f,-0.5f,0.5f, 0.5f,0.5f,0.5f, -0.5f,-0.5f,0.5f, 0.5f,0.5f,0.5f, -0.5f,0.5f,0.5f,
            0.5f,-0.5f,-0.5f, -0.5f,-0.5f,-0.5f, -0.5f,0.5f,-0.5f, 0.5f,-0.5f,-0.5f, -0.5f,0.5f,-0.5f, 0.5f,0.5f,-0.5f,
            -0.5f,-0.5f,-0.5f, -0.5f,-0.5f,0.5f, -0.5f,0.5f,0.5f, -0.5f,-0.5f,-0.5f, -0.5f,0.5f,0.5f, -0.5f,0.5f,-0.5f,
            0.5f,-0.5f,0.5f, 0.5f,-0.5f,-0.5f, 0.5f,0.5f,-0.5f, 0.5f,-0.5f,0.5f, 0.5f,0.5f,-0.5f, 0.5f,0.5f,0.5f,
            -0.5f,0.5f,0.5f, 0.5f,0.5f,0.5f, 0.5f,0.5f,-0.5f, -0.5f,0.5f,0.5f, 0.5f,0.5f,-0.5f, -0.5f,0.5f,-0.5f,
            -0.5f,-0.5f,-0.5f, 0.5f,-0.5f,-0.5f, 0.5f,-0.5f,0.5f, -0.5f,-0.5f,-0.5f, 0.5f,-0.5f,0.5f, -0.5f,-0.5f,0.5f
        )
        cube = ByteBuffer.allocateDirect(vertices.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
        cube.put(vertices).position(0)
    }
    private fun shader(type: Int, source: String): Int {
        val s = GLES20.glCreateShader(type); GLES20.glShaderSource(s, source); GLES20.glCompileShader(s); return s
    }
    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0,0,width,height); aspect = width.toFloat()/height.coerceAtLeast(1)
        Matrix.perspectiveM(projection,0,62f,aspect,0.1f,180f)
    }
    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        val turn = joyX * 2.1f
        yaw += turn * 0.025f
        val speed = if (driving) 0.22f else 0.105f
        val forward = -joyY * speed
        px += sin(yaw) * forward
        pz += cos(yaw) * forward
        px = px.coerceIn(-34f,34f); pz = pz.coerceIn(-34f,34f)
        val camX = px - sin(yaw)*8.5f
        val camZ = pz - cos(yaw)*8.5f
        Matrix.setLookAtM(view,0,camX,5.8f,camZ,px,1.1f,pz,0f,1f,0f)
        Matrix.multiplyMM(vp,0,projection,0,view,0)
        GLES20.glUseProgram(program)
        // Grass base and city roads
        box(0f,-0.22f,0f,90f,0.35f,90f,0.20f,0.43f,0.27f)
        box(0f,-0.02f,0f,7f,0.08f,90f,0.16f,0.17f,0.19f)
        box(0f,0.025f,0f,90f,0.08f,7f,0.16f,0.17f,0.19f)
        // Road lane markings
        for (i in -40..40 step 5) {
            box(0f,0.04f,i.toFloat(),0.13f,0.025f,2.2f,0.86f,0.78f,0.55f)
            box(i.toFloat(),0.04f,0f,2.2f,0.025f,0.13f,0.86f,0.78f,0.55f)
        }
        // City blocks: low-poly buildings with contrasting roofs
        val palette = arrayOf(
            floatArrayOf(0.82f,0.72f,0.57f), floatArrayOf(0.72f,0.77f,0.79f),
            floatArrayOf(0.80f,0.57f,0.39f), floatArrayOf(0.63f,0.69f,0.57f),
            floatArrayOf(0.79f,0.78f,0.70f)
        )
        for (gx in -3..3) for (gz in -3..3) {
            if (abs(gx)<=1 && abs(gz)<=1) continue
            val x = gx*11f + if(gz%2==0) 1.2f else -1.2f
            val z = gz*11f + if(gx%2==0) 1.2f else -1.2f
            val h = 2.5f + ((abs(gx*13+gz*7)%5)*0.9f)
            val c = palette[(abs(gx*3+gz*5))%palette.size]
            box(x,h/2f,z,6.4f,h,6.4f,c[0],c[1],c[2])
            box(x,h+0.08f,z,6.55f,0.16f,6.55f,0.22f,0.25f,0.29f)
            // front windows
            for (w in -1..1) for (f in 0 until (h/1.2f).toInt().coerceAtMost(4)) {
                box(x+w*1.55f,0.9f+f*1.1f,z-3.24f,0.78f,0.58f,0.045f,0.20f,0.48f,0.62f)
            }
        }
        // Trees and street furniture
        for (i in -4..4) {
            val t = i*8f+3f
            tree(-6.2f,t); tree(6.2f,t); tree(t,-6.2f); tree(t,6.2f)
        }
        // A parked car close to the crossing
        car(3.1f,0f,3.0f,0.1f)
        car(-3.1f,0f,-5.2f,1.57f)
        if (driving) {
            car(px,0f,pz,yaw)
        } else {
            // Player avatar: dark trousers, gold jacket, head
            box(px,0.62f,pz,0.62f,1.15f,0.42f,0.12f,0.16f,0.22f, yaw)
            box(px,1.45f,pz,0.72f,0.58f,0.48f,0.78f,0.57f,0.27f,yaw)
            box(px,1.93f,pz,0.39f,0.39f,0.39f,0.63f,0.42f,0.29f)
        }
        // Small gold RIZQEN plaza marker
        box(0f,0.18f,0f,1.15f,0.22f,1.15f,0.78f,0.58f,0.27f)
    }
    private fun tree(x:Float,z:Float) {
        box(x,0.85f,z,0.24f,1.7f,0.24f,0.35f,0.22f,0.12f)
        box(x,2.05f,z,1.35f,1.5f,1.35f,0.12f,0.38f,0.22f)
        box(x,2.65f,z,0.9f,0.95f,0.9f,0.16f,0.48f,0.25f)
    }
    private fun car(x:Float,y:Float,z:Float,rot:Float) {
        box(x,0.48f,z,1.55f,0.72f,2.8f,0.12f,0.16f,0.20f,rot)
        box(x,0.94f,z-0.1f,1.25f,0.55f,1.35f,0.16f,0.42f,0.55f,rot)
        for (sx in listOf(-0.78f,0.78f)) for (sz in listOf(-0.85f,0.85f))
            box(x+sx,0.26f,z+sz,0.22f,0.46f,0.42f,0.055f,0.06f,0.07f,rot)
    }
    private fun box(x:Float,y:Float,z:Float,sx:Float,sy:Float,sz:Float,r:Float,g:Float,b:Float,rot:Float=0f) {
        Matrix.setIdentityM(model,0)
        Matrix.translateM(model,0,x,y,z)
        Matrix.rotateM(model,0,Math.toDegrees(rot.toDouble()).toFloat(),0f,1f,0f)
        Matrix.scaleM(model,0,sx,sy,sz)
        Matrix.multiplyMM(mvp,0,vp,0,model,0)
        GLES20.glUniformMatrix4fv(mvpHandle,1,false,mvp,0)
        GLES20.glUniform4f(colorHandle,r,g,b,1f)
        cube.position(0); GLES20.glEnableVertexAttribArray(posHandle)
        GLES20.glVertexAttribPointer(posHandle,3,GLES20.GL_FLOAT,false,12,cube)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,36)
    }
}

private class TouchHud(activity: Activity, private val surface: CitySurface) : View(activity) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private var cx=0f; private var cy=0f; private var knobX=0f; private var knobY=0f
    private var joystick=false
    private var driving=false
    private val density=resources.displayMetrics.density
    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val w=width.toFloat(); val h=height.toFloat()
        p.color=Color.argb(205,12,17,24); p.textSize=18*density; p.typeface=Typeface.create("sans-serif",Typeface.BOLD)
        c.drawRoundRect(18*density,14*density,220*density,54*density,14*density,14*density,p)
        p.color=Color.rgb(224,190,132); c.drawText("RIZQEN CITY",32*density,40*density,p)
        p.color=Color.WHITE; p.textSize=11*density; p.typeface=Typeface.create("sans-serif",Typeface.NORMAL)
        c.drawText("FIRST PLAYABLE  •  FREE ROAM",235*density,38*density,p)
        // joystick base
        cx=88*density; cy=h-88*density
        p.color=Color.argb(90,255,255,255); c.drawCircle(cx,cy,57*density,p)
        p.color=Color.argb(150,224,190,132); c.drawCircle(if(joystick)knobX else cx,if(joystick)knobY else cy,25*density,p)
        // drive toggle
        val bw=150*density; val bh=54*density
        p.color=Color.argb(220,12,17,24); c.drawRoundRect(w-bw-22*density,h-bh-22*density,w-22*density,h-22*density,16*density,16*density,p)
        p.color=Color.rgb(224,190,132); p.textSize=15*density; p.typeface=Typeface.create("sans-serif",Typeface.BOLD)
        val label=if(driving)"EXIT CAR" else "ENTER CAR"
        c.drawText(label,w-bw-2*density,h-52*density,p)
        p.color=Color.argb(185,12,17,24); c.drawRoundRect(w-168*density,20*density,w-20*density,62*density,12*density,12*density,p)
        p.color=Color.WHITE; p.textSize=11*density; c.drawText("MOVE  •  EXPLORE  •  DRIVE",w-156*density,46*density,p)
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        val x=e.x; val y=e.y; val w=width.toFloat(); val h=height.toFloat()
        val pad=57*density
        when(e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                if(x < w*0.43f && y > h*0.45f) {
                    joystick=true; knobX=x.coerceIn(cx-pad,cx+pad); knobY=y.coerceIn(cy-pad,cy+pad)
                    surface.game.joyX=((knobX-cx)/pad).coerceIn(-1f,1f)
                    surface.game.joyY=((knobY-cy)/pad).coerceIn(-1f,1f)
                }
                invalidate(); return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if(joystick) { joystick=false; surface.game.joyX=0f; surface.game.joyY=0f }
                if(e.actionMasked==MotionEvent.ACTION_UP && x>w-190*density && y>h-110*density) {
                    driving=!driving; surface.game.driving=driving
                }
                invalidate(); return true
            }
        }
        return true
    }
}