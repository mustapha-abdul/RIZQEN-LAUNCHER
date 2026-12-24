package com.rizqen.city
import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import kotlin.math.*
import kotlin.random.Random

class MainActivity: Activity() {
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); window.decorView.systemUiVisibility=View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY; setContentView(PartyView(this)) }
}
private class PartyView(ctx:Context):View(ctx) {
 private val p=Paint(3); private val prefs=ctx.getSharedPreferences("party",0)
 private val gold=Color.rgb(245,194,112); private val ink=Color.rgb(17,21,34); private val cream=Color.rgb(249,247,239)
 private val colors=intArrayOf(Color.rgb(255,91,110),Color.rgb(255,190,70),Color.rgb(73,190,145),Color.rgb(83,151,255))
 private val names=arrayOf("CORAL","SUN","MINT","SKY")
 private val titles=arrayOf("OBSTACLE RUSH","SPEED TAP","COLOR SNAP","MEMORY MATCH","QUICK MATH")
 private val subs=arrayOf("Jump over the chaos","Tap the target fast","Pick the named colour","Find matching pairs","Solve before time runs out")
 private var screen=0; private var mode=0; private var score=0; private var best=prefs.getInt("best",0); private var elapsed=0f; private var last=System.nanoTime(); private var round=0
 private var playerY=0f; private var velocity=0f; private val obstacles=mutableListOf<Float>()
 private var tx=0f; private var ty=0f; private var prompt=0; private var order=intArrayOf(0,1,2,3)
 private val pairs=intArrayOf(0,1,2,3,0,1,2,3).toList().shuffled().toIntArray()
 private val chosen=mutableListOf<Int>(); private val found=mutableSetOf<Int>(); private var revealUntil=0L
 private var a=4; private var b=5; private var answers=intArrayOf(9,7,8,10)
 override fun onDraw(c:Canvas) {
  super.onDraw(c); val now=System.nanoTime(); val dt=((now-last)/1e9f).coerceIn(0f,.04f); last=now
  if(screen==1) update(dt)
  c.drawColor(ink); p.shader=LinearGradient(0f,0f,width.toFloat(),height.toFloat(),Color.rgb(34,43,67),ink,Shader.TileMode.CLAMP); c.drawRect(0f,0f,width.toFloat(),height.toFloat(),p); p.shader=null
  p.color=Color.argb(20,255,255,255); for(i in 0..12)c.drawCircle((i*103f+35)%width,(i*157f+28)%height,2.5f,p)
  when(screen){0->menu(c);1->game(c);else->result(c)}; postInvalidateOnAnimation()
 }
 private fun t(c:Canvas,s:String,x:Float,y:Float,z:Float,col:Int=cream,b:Boolean=false,center:Boolean=false) { p.color=col;p.textSize=z;p.typeface=Typeface.create("sans-serif",if(b)1 else 0);p.textAlign=if(center)Paint.Align.CENTER else Paint.Align.LEFT;c.drawText(s,x,y,p);p.textAlign=Paint.Align.LEFT }
 private fun box(c:Canvas,r:RectF,col:Int,rad:Float=18f){p.color=col;c.drawRoundRect(r,rad,rad,p)}
 private fun menu(c:Canvas) {
  val w=width.toFloat();val s=w/420f; t(c,"RIZQEN",26*s,48*s,16*s,gold,true);t(c,"PARTY",26*s,110*s,58*s,cream,true);t(c,"FIVE QUICK GAMES. ONE BIG PARTY.",28*s,140*s,11*s,Color.LTGRAY,true);t(c,"BEST  $best",w-26*s,47*s,11*s,gold,true)
  val l=20*s;val gap=12*s;val cw=(w-2*l-gap)/2;val ch=103*s;val top=165*s
  for(i in 0..4){val x=l+(i%2)*(cw+gap);val y=top+(i/2)*(ch+gap);box(c,RectF(x,y,x+cw,y+ch),Color.rgb(37,46,68));p.color=colors[i%4];c.drawCircle(x+31*s,y+31*s,18*s,p);t(c, arrayOf("RUN","TAP","COL","MEM","MATH")[i],x+31*s,y+35*s,8*s,Color.WHITE,true,true);t(c,titles[i],x+13*s,y+69*s,12*s,cream,true);t(c,subs[i],x+13*s,y+88*s,9*s,Color.LTGRAY)}
  val y=top+3*(ch+gap)+1*s;box(c,RectF(l,y,w-l,y+44*s),gold,14*s);t(c,"TAP A GAME TO PLAY",w/2,y+28*s,13*s,ink,true,true);t(c,"OFFLINE  •  FREE TO PLAY  •  RIZQEN",w/2,height-16*s,9*s,Color.GRAY,true,true)
 }
 private fun start(m:Int){mode=m;score=0;round=0;elapsed=0f;playerY=0f;velocity=0f;obstacles.clear();chosen.clear();found.clear();if(m==1)target();if(m==2)colorRound();if(m==3)revealUntil=System.currentTimeMillis()+1800;if(m==4)mathRound();screen=1}
 private fun update(dt:Float){
  elapsed+=dt
  when(mode){
   0->{if(Random.nextFloat()<dt*1.4f)obstacles.add(width+25f);for(i in obstacles.indices.reversed()){val n=obstacles[i]-dt*(235f+elapsed*3f);if(n< -35)obstacles.removeAt(i)else obstacles[i]=n};if(playerY>0||velocity>0){velocity-=1250*dt;playerY=(playerY+velocity*dt).coerceAtLeast(0f);if(playerY==0f)velocity=0f};if(obstacles.any{it in (width*.22f-28)..(width*.22f+28)}&&playerY<35)finish();if(elapsed>=60)finish()}
   1->if(elapsed>=15)finish();2->if(elapsed>=35)finish();3->if(elapsed>=60)finish();4->if(elapsed>=35)finish()
  }
 }
 private fun game(c:Canvas){
  val w=width.toFloat();val h=height.toFloat();val s=w/420f;t(c,"‹ MENU",20*s,36*s,13*s,gold,true);t(c,titles[mode],w/2,40*s,15*s,cream,true,true);t(c,"$score PTS",w-20*s,36*s,12*s,gold,true)
  val duration=when(mode){0->60f;1->15f;2->35f;3->60f;else->35f};box(c,RectF(20*s,51*s,w-20*s,57*s),Color.rgb(59,67,88),3*s);p.color=gold;c.drawRoundRect(20*s,51*s,20*s+(w-40*s)*(1-elapsed/duration).coerceIn(0f,1f),57*s,3*s,3*s,p);t(c,"TIME  "+(duration-elapsed).toInt().coerceAtLeast(0),20*s,77*s,10*s,Color.LTGRAY,true)
  when(mode){
   0->{val g=h*.74f;p.color=Color.rgb(48,61,81);c.drawRect(0f,g,w,h,p);p.color=gold;c.drawRect(0f,g,w,g+3*s,p);obstacles.forEach{box(c,RectF(it-14*s,g-35*s,it+14*s,g),colors[0],7*s)};p.color=colors[3];c.drawCircle(w*.22f,g-22*s-playerY,21*s,p);t(c,"TAP ANYWHERE TO JUMP",w/2,h*.39f,14*s,cream,true,true);t(c,"Avoid the blocks and last 60 seconds",w/2,h*.43f,10*s,Color.LTGRAY,false,true)}
   1->{t(c,"TAP THE TARGET!",w/2,h*.26f,18*s,cream,true,true);p.color=colors[1];c.drawCircle(tx,ty,42*s,p);p.color=Color.WHITE;c.drawCircle(tx-11*s,ty-12*s,9*s,p);t(c,"HITS  $score",w/2,h*.83f,15*s,gold,true,true)}
   2->{t(c,"FIND THIS COLOUR",w/2,h*.25f,13*s,Color.LTGRAY,true,true);t(c,names[prompt],w/2,h*.35f,30*s,cream,true,true);val bw=(w-66*s)/2;val bh=70*s;for(i in 0..3){val x=22*s+(i%2)*(bw+22*s);val y=h*.45f+(i/2)*(bh+14*s);box(c,RectF(x,y,x+bw,y+bh),colors[order[i]])};t(c,"ROUND  "+(round+1)+" / 10",w/2,h*.85f,11*s,gold,true,true)}
   3->{t(c,"REMEMBER THE PAIRS",w/2,h*.22f,13*s,Color.LTGRAY,true,true);val size=min((w-64*s)/4,h*.12f);val gap=7*s;for(i in 0..15){val x=(w-4*size-3*gap)/2+(i%4)*(size+gap);val y=h*.30f+(i/4)*(size+gap);val show=System.currentTimeMillis()<revealUntil||i in chosen||i in found;box(c,RectF(x,y,x+size,y+size),if(show)colors[pairs[i%8]] else Color.rgb(55,68,95),10*s);t(c,if(show)listOf("★","●","◆","♥")[pairs[i%8]] else "?",x+size/2,y+size*.67f,size*.43f,Color.WHITE,true,true)};t(c,"PAIRS  "+(found.size/2)+" / 8",w/2,h*.87f,12*s,gold,true,true)}
   4->{t(c,"SOLVE IT QUICK!",w/2,h*.25f,13*s,Color.LTGRAY,true,true);t(c,"$a + $b = ?",w/2,h*.39f,34*s,cream,true,true);val bw=(w-66*s)/2;val bh=62*s;for(i in 0..3){val x=22*s+(i%2)*(bw+22*s);val y=h*.51f+(i/2)*(bh+14*s);box(c,RectF(x,y,x+bw,y+bh),colors[i],15*s);t(c,answers[i].toString(),x+bw/2,y+bh*.65f,21*s,Color.WHITE,true,true)};t(c,"ROUND  "+(round+1)+" / 10",w/2,h*.87f,12*s,gold,true,true)}
  };t(c,"TAP BACK TO RETURN",w/2,h-18*s,9*s,Color.GRAY,true,true)
 }
 private fun result(c:Canvas){val w=width.toFloat();val h=height.toFloat();val s=w/420f;t(c,"RIZQEN PARTY",w/2,h*.22f,15*s,gold,true,true);t(c,if(score>0)"NICE PLAY!" else "GOOD TRY!",w/2,h*.39f,32*s,cream,true,true);t(c,score.toString(),w/2,h*.53f,58*s,gold,true,true);t(c,"YOUR SCORE",w/2,h*.59f,11*s,Color.LTGRAY,true,true);t(c,"BEST  $best",w/2,h*.67f,14*s,cream,true,true);box(c,RectF(32*s,h*.75f,w-32*s,h*.75f+52*s),gold,15*s);t(c,"PLAY AGAIN",w/2,h*.75f+33*s,14*s,ink,true,true);box(c,RectF(32*s,h*.75f+63*s,w-32*s,h*.75f+111*s),Color.rgb(45,54,77),15*s);t(c,"BACK TO PARTY",w/2,h*.75f+94*s,13*s,cream,true,true)}
 private fun target(){tx=width*(.18f+Random.nextFloat()*.64f);ty=height*(.34f+Random.nextFloat()*.42f)}
 private fun colorRound(){prompt=Random.nextInt(4);order=intArrayOf(0,1,2,3).also{it.shuffle()}}
 private fun mathRound(){a=Random.nextInt(2,10);b=Random.nextInt(1,10);val v=a+b;answers=intArrayOf(v,v+2,v-1,v+3).also{it.shuffle()}}
 private fun finish(){screen=2;if(score>best){best=score;prefs.edit().putInt("best",best).apply()}}
 override fun onTouchEvent(e:MotionEvent):Boolean{
  if(e.action!=MotionEvent.ACTION_UP)return true
  val x=e.x;val y=e.y;val w=width.toFloat();val h=height.toFloat();val s=w/420f
  if(screen==0){val l=20*s;val gap=12*s;val cw=(w-2*l-gap)/2;val ch=103*s;val top=165*s;for(i in 0..4){val xx=l+(i%2)*(cw+gap);val yy=top+(i/2)*(ch+gap);if(RectF(xx,yy,xx+cw,yy+ch).contains(x,y)){start(i);return true}}}
  else if(screen==2){if(y in (h*.75f)..(h*.75f+55*s))start(mode)else if(y>h*.75f+58*s)screen=0}
  else if(y<49*s&&x<100*s)screen=0
  else when(mode){
   0->if(playerY<=0)velocity=560*s
   1->if(hypot(x-tx,y-ty)<58*s){score+=10;target()}else score=max(0,score-2)
   2->{val bw=(w-66*s)/2;val bh=70*s;for(i in 0..3){val xx=22*s+(i%2)*(bw+22*s);val yy=h*.45f+(i/2)*(bh+14*s);if(RectF(xx,yy,xx+bw,yy+bh).contains(x,y)){if(order[i]==prompt)score+=10 else score=max(0,score-3);round++;if(round>=10)finish()else colorRound();break}}}
   3->{if(System.currentTimeMillis()<revealUntil)return true;val size=min((w-64*s)/4,h*.12f);val gap=7*s;for(i in 0..15){val xx=(w-4*size-3*gap)/2+(i%4)*(size+gap);val yy=h*.30f+(i/4)*(size+gap);if(RectF(xx,yy,xx+size,yy+size).contains(x,y)&&i !in chosen&&i !in found){chosen.add(i);if(chosen.size==2){if(pairs[chosen[0]%8]==pairs[chosen[1]%8]){found.addAll(chosen);score+=20}else score=max(0,score-2);chosen.clear();if(found.size==16)finish()};break}}}
   4->{val bw=(w-66*s)/2;val bh=62*s;for(i in 0..3){val xx=22*s+(i%2)*(bw+22*s);val yy=h*.51f+(i/2)*(bh+14*s);if(RectF(xx,yy,xx+bw,yy+bh).contains(x,y)){if(answers[i]==a+b)score+=10 else score=max(0,score-3);round++;if(round>=10)finish()else mathRound();break}}}
  };invalidate();return true
 }
}