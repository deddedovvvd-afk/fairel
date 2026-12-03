package com.example.penguinrust;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.MotionEvent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.Color;
import android.graphics.Path;
import java.util.Locale;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512);
        setContentView(new GameView());
    }

    final class GameView extends View {
        final Paint p = new Paint(3);
        final float W=960, H=540, WORLD_W=2200, WORLD_H=1400;
        float px=1100, py=700, joyX=115, joyY=420, joyDX=0, joyDY=0;
        float fuel=24, scrap=0, health=100, hunger=100;
        int map=0;
        boolean moving=false, interactDown=false;
        long last=System.currentTimeMillis();
        String notice="Найди очистную станцию и пополни запас топлива";
        long noticeUntil=System.currentTimeMillis()+5000;
        final String[] mapNames={"ЗЕЛЁНАЯ", "СИНЯЯ", "КРАСНАЯ"};
        final int[] mapColors={Color.rgb(83,145,75),Color.rgb(65,142,173),Color.rgb(168,75,66)};
        GameView(){ super(MainActivity.this); setLayerType(View.LAYER_TYPE_SOFTWARE,null); }
        void text(Canvas c,String s,float x,float y,float size,int color){ p.setColor(color); p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD)); p.setTextSize(size); c.drawText(s,x,y,p); }
        void box(Canvas c,float l,float t,float r,float b,int color,float rad){ p.setColor(color); c.drawRoundRect(l,t,r,b,rad,rad,p); }
        @Override protected void onDraw(Canvas raw){
            super.onDraw(raw); Canvas c=raw; c.save(); c.scale(getWidth()/W,getHeight()/H);
            long now=System.currentTimeMillis(); float dt=Math.min(.05f,(now-last)/1000f); last=now;
            if(moving){ px+=joyDX*190*dt; py+=joyDY*190*dt; }
            px=Math.max(28,Math.min(WORLD_W-28,px)); py=Math.max(28,Math.min(WORLD_H-28,py));
            hunger=Math.max(0,hunger-dt*.11f); if(hunger==0) health=Math.max(0,health-dt*.5f);
            float camX=Math.max(0,Math.min(WORLD_W-W,px-W/2)), camY=Math.max(0,Math.min(WORLD_H-H,py-H/2));
            c.drawColor(mapColors[map]);
            // Terrain patches and paths
            for(int yy=0;yy< WORLD_H;yy+=130) for(int xx=0;xx<WORLD_W;xx+=160){
                int seed=(xx*17+yy*31+map*271)%100;
                int col;
                if(map==0) col=seed<48?Color.rgb(91,153,79):Color.rgb(77,137,71);
                else if(map==1) col=seed<50?Color.rgb(83,163,185):Color.rgb(64,143,169);
                else col=seed<55?Color.rgb(177,83,69):Color.rgb(154,69,62);
                p.setColor(col); c.drawRect(xx-camX,yy-camY,xx+160-camX,yy+130-camY,p);
                if(seed%9==0){p.setColor(map==1?0x5575d9dd:0x554c7d3c);c.drawCircle(xx+42-camX,yy+55-camY,18,p);}
            }
            // Trails
            p.setColor(0x55463b2c); p.setStrokeWidth(34); c.drawLine(0-camX,740-camY,WORLD_W-camX,740-camY,p); c.drawLine(900-camX,0-camY,900-camX,WORLD_H-camY,p);
            drawFacility(c,420,430,camX,camY,"СТАНЦИЯ");
            drawFacility(c,1510,900,camX,camY,"ОЧИСТНЫЕ");
            drawFacility(c,1780,300,camX,camY,"СКЛАД");
            drawScrap(c,720,640,camX,camY); drawScrap(c,1300,500,camX,camY); drawScrap(c,1850,1020,camX,camY);
            // Player penguin
            float sx=px-camX, sy=py-camY;
            p.setColor(Color.BLACK); c.drawOval(sx-15,sy-22,sx+15,sy+23,p);
            p.setColor(Color.WHITE); c.drawOval(sx-9,sy-12,sx+9,sy+14,p);
            p.setColor(0xffffb52e); Path beak=new Path(); beak.moveTo(sx-5,sy-15);beak.lineTo(sx+5,sy-15);beak.lineTo(sx,sy-8);beak.close();p.setColor(0xffffb52e);c.drawPath(beak,p);
            p.setColor(Color.WHITE);c.drawCircle(sx-5,sy-17,2,p);c.drawCircle(sx+5,sy-17,2,p);
            // HUD
            box(c,14,12,270,111,0xdd101a20,14); text(c,"ПИНГВИНЬЯ ЭКСПЕДИЦИЯ",28,38,16,Color.WHITE);
            text(c,String.format(Locale.US,"HP %d   ЕДА %d",(int)health,(int)hunger),28,64,15,0xffd8efff);
            text(c,String.format(Locale.US,"ТОПЛИВО %d   ЛОМ %d",(int)fuel,(int)scrap),28,89,15,0xffffdc85);
            for(int i=0;i<3;i++){float x=620+i*106; box(c,x,15,x+96,51,map==i?0xfff2c14e:0xdd17232b,10);text(c,mapNames[i],x+9,38,13,map==i?Color.BLACK:Color.WHITE);}
            box(c,340,12,612,43,0xaa101a20,12); text(c,mapNames[map]+" КАРТА · СОБИРАЙ ЛОМ · ЗАПРАВЛЯЙ СТАНЦИИ",350,33,12,Color.WHITE);
            if(now<noticeUntil){box(c,280,470,680,508,0xdd101a20,10);text(c,notice,292,490,13,Color.WHITE);}
            // controls
            p.setColor(0x777fffff);c.drawCircle(joyX,joyY,63,p);p.setColor(0xbbd9f2ff);c.drawCircle(joyX+joyDX*29,joyY+joyDY*29,26,p);
            box(c,800,405,935,505,0xdd17313c,25); text(c,"ДЕЙСТВИЕ",820,447,16,Color.WHITE); text(c,"СБОР / ТОПЛИВО",807,472,11,0xffc7e9f2);
            // compact map locator
            box(c,857,65,944,130,0xaa101a20,10); p.setColor(0xffffd45a);c.drawCircle(900+(px/WORLD_W)*34,98+(py/WORLD_H)*22,4,p); text(c,"MAP",881,123,10,Color.WHITE);
            c.restore(); postInvalidateDelayed(30);
        }
        void drawFacility(Canvas c,float x,float y,float cx,float cy,String label){
            float a=x-cx,b=y-cy; if(a<-100||a>W+100||b<-100||b>H+100)return;
            box(c,a-48,b-32,a+48,b+32,0xff454c50,7); box(c,a-39,b-25,a+39,b+25,0xff8a9698,4);
            p.setColor(0xff303a3d); c.drawRect(a-18,b-48,a+18,b-25,p); c.drawRect(a+25,b-43,a+38,b-25,p);
            p.setColor(0xffd9c17a); c.drawRect(a-32,b-18,a-8,b+17,p); c.drawRect(a+8,b-10,a+31,b+17,p);
            box(c,a-50,b+37,a+50,b+60,0xdd101a20,6); text(c,label,a-44,b+53,11,Color.WHITE);
        }
        void drawScrap(Canvas c,float x,float y,float cx,float cy){float a=x-cx,b=y-cy;if(a<-20||a>W+20||b<-20||b>H+20)return;p.setColor(0xffffd34d);c.drawRect(a-9,b-7,a+9,b+7,p);p.setColor(0xff754e1c);c.drawRect(a-4,b-5,a+4,b+5,p);}
        @Override public boolean onTouchEvent(MotionEvent e){
            float x=e.getX()*W/getWidth(), y=e.getY()*H/getHeight(); int act=e.getActionMasked();
            if(act==MotionEvent.ACTION_DOWN||act==MotionEvent.ACTION_MOVE){
                if(y<58&&x>=610){map=Math.min(2,Math.max(0,(int)((x-610)/106)));notice="Ты переместился на карту: "+mapNames[map];noticeUntil=System.currentTimeMillis()+2200; invalidate();return true;}
                if(x<230&&y>330){moving=true;float dx=x-joyX,dy=y-joyY;float m=(float)Math.sqrt(dx*dx+dy*dy);if(m>4){joyDX=dx/m;joyDY=dy/m;}invalidate();return true;}
                if(x>780&&y>390){if(act==MotionEvent.ACTION_DOWN&&!interactDown){interactDown=true;interact();}invalidate();return true;}
            }
            if(act==MotionEvent.ACTION_UP||act==MotionEvent.ACTION_CANCEL){moving=false;joyDX=joyDY=0;interactDown=false;invalidate();return true;}
            return true;
        }
        void interact(){
            float d1=(float)Math.hypot(px-420,py-430), d2=(float)Math.hypot(px-1510,py-900), d3=(float)Math.hypot(px-1780,py-300);
            if(d1<115||d2<115){fuel=Math.min(100,fuel+28);notice="Заправка выполнена: +28 топлива";}
            else if(d3<110){scrap+=3;notice="На складе найдено 3 единицы лома";}
            else if(Math.hypot(px-720,py-640)<95||Math.hypot(px-1300,py-500)<95||Math.hypot(px-1850,py-1020)<95){scrap++;notice="Лом собран: +1";}
            else {notice="Подойди к станции, складу или куче лома";}
            noticeUntil=System.currentTimeMillis()+2500;
        }
    }
}
