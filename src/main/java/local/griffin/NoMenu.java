package local.griffin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;
import static local.griffin.GlassTexture.paint;

public final class NoMenu extends Screen {
    private final GlassPass glass=new GlassPass();
    private final ButtonWidget[] buttons=new ButtonWidget[10];
    private boolean fallback, settings, closing, placed, pressed;
    private long lastFrame, closeTime;
    private int x,y,baseY,drag,startX,startY,alpha;
    private float position,lightX=85,lightY=24,progress,angle,initialAngle;
    private static final int TOGGLE=0,DONE=1,TAB=2,LANG=3,PREV=4,NEXT=5,UPDATE=6,RESET=7,LEFT=8,RIGHT=9;
    private static final int MOVE=1,ROTATE=2,OPACITY=3,BLUR=4;

    public NoMenu(){ super(Text.literal("No menu")); }
    public float rotation(){return angle;}
    private String tr(String ru,String en){return Griffin.english?en:ru;}

    private void button(int i,int w,int h,Runnable action){
        buttons[i]=addSelectableChild(ButtonWidget.builder(Text.empty(),b->{
            if(!closing){action.run();layout();}
        }).dimensions(0,0,w,h).build());
    }

    @Override protected void init(){
        GlassTexture.ensureLoaded();
        if(!placed){x=(width-288)/2;baseY=(height-174)/2;placed=true;}
        clampPanel();
        y=baseY;
        lastFrame=System.nanoTime();
        position=Griffin.enabled()?1:0;
        drag=0;
        button(TOGGLE,132,26,Griffin::toggle);
        button(DONE,132,26,this::close);
        button(TAB,56,19,()->settings=!settings);
        button(LANG,30,19,()->{Griffin.english=!Griffin.english;Griffin.save();});
        button(PREV,32,26,()->dress(-1));
        button(NEXT,100,26,()->dress(1));
        button(UPDATE,132,26,()->{
            if(Updates.status==Updates.Status.NEW)Util.getOperatingSystem().open(java.net.URI.create(Updates.RELEASES));
            else Updates.check();
        });
        button(RESET,34,18,()->angle=0);
        button(LEFT,18,18,()->angle-=Math.PI/4);
        button(RIGHT,18,18,()->angle+=Math.PI/4);
        layout();
    }

    private void dress(int direction){
        Griffin.outfit=Math.floorMod(Griffin.outfit+direction,3);
        if(!Griffin.enabled())Griffin.toggle(); else Griffin.save();
    }

    private void clampPanel(){
        x=Math.clamp(x,0,Math.max(0,width-288));
        baseY=Math.clamp(baseY,0,Math.max(0,height-174));
    }

    private void place(int i,int dx,int dy,boolean active,String text){
        var b=buttons[i];
        b.setPosition(x+dx,y+dy);
        b.visible=active;
        b.active=active&&!closing;
        if(!b.getMessage().getString().equals(text))b.setMessage(Text.literal(text));
    }
    private void layout(){
        place(TOGGLE,140,68,!settings,tr("Модель","Model"));
        place(DONE,140,134,true,tr("Готово","Done"));
        place(TAB,140,11,true,settings?tr("Облик","Style"):tr("Стекло","Glass"));
        place(LANG,202,11,true,tr("English","Русский"));
        place(PREV,140,101,!settings,tr("Предыдущий костюм","Previous outfit"));
        place(NEXT,172,101,!settings,tr("Следующий костюм","Next outfit"));
        place(UPDATE,140,101,settings,Updates.status==Updates.Status.NEW?tr("Открыть GitHub","Open GitHub"):tr("Обновления","Check updates"));
        place(LEFT,35,143,true,tr("Повернуть влево","Turn left"));
        place(RIGHT,87,143,true,tr("Повернуть вправо","Turn right"));
        place(RESET,53,143,true,tr("Сбросить поворот","Reset rotation"));
    }

    @Override public void close(){
        if(closing)return;
        closing=true;
        closeTime=System.nanoTime();
        if(drag==OPACITY||drag==BLUR)Griffin.save();
        drag=0;
    }

    @Override public void tick(){
        super.tick();
        if(closing && System.nanoTime()-closeTime>=145_000_000L && client.currentScreen==this) super.close();
    }

    @Override public void removed(){
        if(drag==OPACITY || drag==BLUR)Griffin.save();
        glass.close();
        super.removed();
    }

    private static int fade(int color,int a){
        return (color&0xffffff)|(((color>>>24)*a/255)<<24);
    }
    @Override public void renderBackground(DrawContext c,int mx,int my,float delta){
        c.fillGradient(0,0,width,height,fade(0x200B1424,alpha),fade(0x4C050F1C,alpha));
    }

    private void backdrop(DrawContext c){
        if(!fallback){
            try{glass.draw(c,x,y,lightX,lightY,alpha);return;}
            catch(RuntimeException|LinkageError problem){
                fallback=true;
                System.err.println("[Griffin] Glass shader unavailable: "+problem);
                glass.close();
            }
        }
        for(int j=0;j<174;j++){
            double dy=Math.max(0,Math.abs(j+.5-87)-61);
            int inset=(int)Math.round(26-Math.sqrt(676-dy*dy));
            c.fill(x+inset,y+j,x+288-inset,y+j+1,fade(0x00222D41|((235-Griffin.transparency)<<24),alpha));
        }
    }

    // GLFW gives the same drag state on both sides of the 1.21.9 input API change.
    private void pointer(int mx,int my,boolean down){
        if(closing)return;
        int u=mx-x,v=my-y;
        if(down&&!pressed){
            startX=mx;startY=my;
            if(u>=10 && u<137 && v>=3 && v<=36){drag=MOVE;startX=u;startY=my-baseY;}
            else if(u>=8 && u<132 && v>=37 && v<143){drag=ROTATE;initialAngle=angle;}
            else if(settings && u>=137 && u<=275 && v>=36 && v<=97)drag=v<67?OPACITY:BLUR;
        }
        if(!down){
            if(drag==OPACITY || drag==BLUR)Griffin.save();
            drag=0;
        } else if(drag==MOVE){
            x=mx-startX;baseY=my-startY;clampPanel();
        } else if(drag==ROTATE){
            angle=(initialAngle+(mx-startX)*(float)Math.PI/72f)%(float)(2*Math.PI);
        } else if(drag==OPACITY||drag==BLUR){
            int value=Math.clamp(Math.round((u-145)*100f/122),0,100);
            if(drag==OPACITY)Griffin.transparency=value;else Griffin.blur=value;
        }
        pressed=down;
    }

    private void pic(DrawContext c,int dx,int dy,int u,int v,int w,int h){
        paint(c,x+dx,y+dy,u,v,w,h,alpha);
    }
    // Each localized label is centered in a 160 x 16 atlas cell.
    private void label(DrawContext c,int row,int cx,int cy){
        pic(c,cx-80,cy-8,Griffin.english?160:0,192+row*16,160,16);
    }
    private void arrows(DrawContext c,int l,int r,int cy){
        pic(c,l-6,cy-7,109,113,12,14);
        pic(c,r-6,cy-7,123,113,12,14);
    }
    private boolean hot(int id,int mx,int my){
        return buttons[id].isMouseOver(mx,my)||buttons[id].isFocused();
    }
    private void row(DrawContext c,int top,boolean blue,boolean hover){
        pic(c,134,top-3,hover?144:0,blue?76:44,144,32);
    }
    private void slider(DrawContext c,int row,int top,int value){
        label(c,row,181,top+7);
        String s=value+"%";
        for(int j=0;j<s.length();j++){
            int digit=s.charAt(j)=='%'?10:s.charAt(j)-'0';
            pic(c,271-(s.length()-j)*9,top-1,9*digit,162,9,16);
        }
        int thumb=x+145+Math.round(122*value/100f);
        c.fill(x+145,y+top+20,x+267,y+top+23,fade(0x60EFF6FF,alpha));
        if(value>0)c.fill(x+145,y+top+20,thumb,y+top+23,fade(0xFF45ACFF,alpha));
        pic(c,thumb-x-6,top+15,142,114,12,12);
    }
    @Override public void render(DrawContext c,int mx,int my,float delta){
        if(client.player==null)return;
        long now=System.nanoTime();
        float dt=Math.clamp((now-lastFrame)*1e-9f,0,.1f);
        lastFrame=now;
        progress=Math.clamp(progress+dt*(closing?-7.7f:5.4f),0,1);
        float open=progress*progress*(3-2*progress);
        alpha=Math.round(open*255);
        super.render(c,mx,my,delta);
        if(alpha==0)return;
        pointer(mx,my,client.isWindowFocused()&&GLFW.glfwGetMouseButton(client.getWindow().getHandle(),0)==GLFW.GLFW_PRESS);
        y=baseY+Math.round((1-open)*13);
        layout();
        boolean on=Griffin.enabled();
        float ease=1f-(float)Math.exp(-21f*dt);
        position+=((on?1:0)-position)*ease;
        lightX+=(Math.clamp(144+(mx-x-144)*.65f,68f,220f)-lightX)*ease*.65f;
        lightY+=(Math.clamp(87+(my-y-87)*.72f,20f,154f)-lightY)*ease*.65f;
        backdrop(c);
        pic(c,0,0,0,0,288,40);
        pic(c,138,9,hot(TAB,mx,my)?60:0,132,60,23);
        pic(c,200,9,hot(LANG,mx,my)?154:120,132,34,23);
        label(c,settings?8:7,168,20);
        label(c,9,217,20);
        if(Updates.status==Updates.Status.NEW){
            int bx=x+(settings?260:191), by=y+(settings?112:11);
            c.fill(bx-1,by,bx+5,by+4,fade(0xff54e5af,alpha));
            c.fill(bx,by-1,bx+4,by+5,fade(0xff54e5af,alpha));
        }
        arrows(c,46,94,152);
        label(c,19,70,152);
        if(settings){
            slider(c,10,37,Griffin.transparency);
            slider(c,11,68,Griffin.blur);
            row(c,101,false,hot(UPDATE,mx,my));
            label(c,12+Updates.status.ordinal(),206,114);
        }else{
            label(c,on?0:1,206,42);
            label(c,17,206,57);
            row(c,68,false,hot(TOGGLE,mx,my));
            label(c,2,181,81);
            pic(c,226,69,0,108,40,24);
            paint(c,x+226,y+69,40,108,40,24,Math.round(alpha*position));
            pic(c,228+Math.round(position*16),71,80,110,20,20);
            row(c,101,false,hot(PREV,mx,my)||hot(NEXT,mx,my));
            label(c,3+Griffin.outfit,206,114);
            arrows(c,155,257,114);
        }
        row(c,134,true,hot(DONE,mx,my));
        label(c,6,206,147);
        float lookX=angle==0&&drag!=ROTATE?Math.clamp((mx-x-70)*.14f,-10f,10f):0;
        int scale=Math.max(1,Math.round((on?56:43)*open));
        InventoryScreen.drawEntity(c,x+9,y+36,x+131,y+144,scale,.0625f,x+70+lookX,y+90,client.player);
    }
}
