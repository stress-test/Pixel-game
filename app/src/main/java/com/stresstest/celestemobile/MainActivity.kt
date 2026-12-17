package com.stresstest.celestemobile

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import kotlin.math.max
import kotlin.math.min

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        setContentView(PlatformerView(this))
    }
}

private class PlatformerView(activity: Activity) : View(activity) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val player = RectF(82f, 390f, 106f, 426f)
    private val platforms = listOf(
        RectF(0f,450f,310f,540f), RectF(360f,450f,520f,540f), RectF(590f,450f,760f,540f),
        RectF(830f,450f,1100f,540f), RectF(220f,355f,340f,375f), RectF(455f,330f,565f,350f),
        RectF(680f,285f,790f,305f), RectF(850f,365f,970f,385f)
    )
    private val spikes = listOf(RectF(260f,426f,310f,450f),RectF(650f,426f,700f,450f),RectF(900f,341f,940f,365f))
    private val buttons = mutableMapOf<String,RectF>()
    private var vx=0f; private var vy=0f; private var left=false; private var right=false
    private var jumpQueued=false; private var dashQueued=false; private var grounded=false
    private var jumps=0; private var dashReady=true; private var dashing=0; private var facing=1
    private var deaths=0; private var won=false; private var checkpoint=82f; private var camera=0f
    private var last=System.nanoTime()
    private fun fill(c:Canvas,r:RectF,col:Int,rad:Float=0f){paint.color=col;paint.style=Paint.Style.FILL;if(rad>0)c.drawRoundRect(r,rad,rad,paint)else c.drawRect(r,paint)}
    private fun label(c:Canvas,s:String,x:Float,y:Float,size:Float,col:Int=0xffffffff.toInt()){paint.color=col;paint.textSize=size;paint.typeface=android.graphics.Typeface.create("monospace",android.graphics.Typeface.BOLD);c.drawText(s,x,y,paint)}
    override fun onDraw(c:Canvas){
        super.onDraw(c); val sx=width/960f;val sy=height/540f;c.save();c.scale(sx,sy)
        val now=System.nanoTime();val dt=min(.033f,((now-last)/1e9).toFloat().coerceAtLeast(0f));last=now;update(dt)
        fill(c,RectF(0f,0f,960f,540f),0xff101a36.toInt())
        for(i in 0..16)fill(c,RectF(i*70f-camera*.15f,80f,i*70f+2-camera*.15f,410f),0xff24375a.toInt())
        c.save();c.translate(-camera,0f)
        for(i in 0..7){val x=i*180f;paint.color=0xff263c65.toInt();val path=android.graphics.Path();path.moveTo(x,450f);path.lineTo(x+90f,210f+(i%3)*35f);path.lineTo(x+180f,450f);path.close();c.drawPath(path,paint)}
        platforms.forEach{fill(c,it,0xff5b638f.toInt());fill(c,RectF(it.left,it.top,it.right,it.top+6),0xffa5b6d8.toInt())}
        spikes.forEach{r->paint.color=0xffff6b83.toInt();val path=android.graphics.Path();path.moveTo(r.left,r.bottom);path.lineTo(r.centerX(),r.top);path.lineTo(r.right,r.bottom);path.close();c.drawPath(path,paint)}
        fill(c,RectF(575f,385f,581f,450f),0xffe7e9ff.toInt());fill(c,RectF(581f,386f,620f,414f),0xff65e6c2.toInt())
        fill(c,RectF(1030f,350f,1038f,450f),0xffffe18a.toInt());fill(c,RectF(1038f,350f,1080f,378f),0xffff6b83.toInt())
        fill(c,player,0xfff3d6bd.toInt(),4f);fill(c,RectF(player.left+2,player.top+7,player.right-2,player.top+12),0xff25243d.toInt())
        fill(c,RectF(if(facing>0)player.right-7 else player.left+1,player.top+15,if(facing>0)player.right-3 else player.left+5,player.top+19),0xff25243d.toInt())
        fill(c,RectF(player.left-5,player.top+22,player.left+10,player.top+27),0xffef667f.toInt());c.restore()
        label(c,"CELESTE / MOBILE",24f,38f,22f);label(c,"TỬ VONG: ${deaths}",24f,68f,14f,0xffc3d4f5.toInt())
        label(c,"DASH ${if(dashReady) "SẴN SÀNG" else "ĐANG HỒI"}",760f,38f,14f,if(dashReady)0xff65e6c2.toInt() else 0xffffa6b2.toInt())
        drawControls(c)
        if(won){fill(c,RectF(250f,190f,710f,350f),0xee11182f.toInt(),18f);label(c,"BẠN ĐÃ LÊN ĐỈNH!",315f,255f,26f,0xffffe18a.toInt());label(c,"Chạm màn hình để chơi lại",325f,295f,15f)}
        c.restore();postInvalidateDelayed(16)
    }
    private fun update(dt:Float){
        if(won)return
        if(dashQueued&&dashReady){dashing=10;dashReady=false;vx=facing*520f;vy=0f;dashQueued=false}
        if(jumpQueued){if(grounded||jumps<2){vy=-440f;grounded=false;jumps++};jumpQueued=false}
        if(dashing>0)dashing-- else {val dir=(if(right)1 else 0)-(if(left)1 else 0);if(dir!=0)facing=dir;vx+=(dir*210f-vx)*min(1f,dt*12f);vy=min(650f,vy+1050f*dt)}
        val oldBottom=player.bottom;player.offset(vx*dt,vy*dt);grounded=false
        for(pl in platforms)if(player.right>pl.left&&player.left<pl.right&&oldBottom<=pl.top+8&&player.bottom>=pl.top&&vy>=0){player.offset(0f,pl.top-player.bottom);vy=0f;grounded=true;jumps=0;dashReady=true}
        if(player.top>600f||spikes.any{player.right>it.left+8&&player.left<it.right-8&&player.bottom>it.top+5&&player.top<it.bottom})respawn()
        if(player.left<0){player.offset(-player.left,0f);vx=0f};if(player.right>1100f)won=true
        if(player.centerX()>600f&&checkpoint<620f)checkpoint=600f
        camera=max(0f,min(140f,player.centerX()-400f))
    }
    private fun respawn(){player.set(checkpoint,390f,checkpoint+24f,426f);vx=0f;vy=0f;jumps=0;dashReady=true;dashing=0;deaths++}
    private fun drawControls(c:Canvas){
        val items=listOf("LEFT" to RectF(28f,430f,112f,510f),"RIGHT" to RectF(122f,430f,206f,510f),"JUMP" to RectF(730f,430f,814f,510f),"DASH" to RectF(830f,430f,914f,510f))
        items.forEach{(n,r)->buttons[n]=r;fill(c,r,0x883e5682.toInt(),16f);label(c,when(n){"LEFT"->"◀";"RIGHT"->"▶";"JUMP"->"NHẢY";else->"DASH"},r.left+if(n=="LEFT"||n=="RIGHT")28f else 12f,r.centerY()+6f,if(n=="LEFT"||n=="RIGHT")28f else 15f)}
    }
    override fun onTouchEvent(e:MotionEvent):Boolean{
        val x=e.x*960f/width;val y=e.y*540f/height
        if(won&&e.action==MotionEvent.ACTION_DOWN){won=false;deaths=0;checkpoint=82f;respawn();return true}
        when(e.actionMasked){
            MotionEvent.ACTION_DOWN,MotionEvent.ACTION_POINTER_DOWN->{buttons.forEach{(n,r)->if(r.contains(x,y))when(n){"LEFT"->left=true;"RIGHT"->right=true;"JUMP"->jumpQueued=true;"DASH"->dashQueued=true}};if(y<400f){if(x<480f)left=true else right=true}}
            MotionEvent.ACTION_UP,MotionEvent.ACTION_POINTER_UP,MotionEvent.ACTION_CANCEL->{left=false;right=false}
        };return true
    }
}
