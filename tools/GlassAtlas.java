import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;

/** Rebuild with "java tools/GlassAtlas.java" from the project directory.
 *  Paint in logical GUI units at 4x resolution. No fonts are shipped. */
class GlassAtlas {
    static final int S=4;
    static final BufferedImage atlas=new BufferedImage(320*S,384*S,BufferedImage.TYPE_INT_ARGB);
    static final Graphics2D g=atlas.createGraphics();
    static Color col(int value) { return new Color(value,true); }
    static Color white(int alpha) { return new Color(255,255,255,alpha); }
    static Shape round(double x,double y,double w,double h,double r) {
        return new RoundRectangle2D.Double(x,y,w,h,2*r,2*r);
    }
    static void fill(Shape shape,Paint p){g.setPaint(p);g.fill(shape);}
    static void line(Shape shape,Paint p,float width){
        g.setPaint(p);
        g.setStroke(new BasicStroke(width,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        g.draw(shape);
    }
    static void glow(float x,float y,float rx,float ry,Color color){
        var t=g.getTransform();
        g.translate(x,y);g.scale(rx,ry);
        var end=new Color(color.getRed(),color.getGreen(),color.getBlue(),0);
        fill(new Ellipse2D.Float(-1,-1,2,2),new RadialGradientPaint(0,0,1,new float[]{0,1},new Color[]{color,end}));
        g.setTransform(t);
    }
    static Paint grad(float top,float bottom,int a,int b){
        return new GradientPaint(0,top,col(a),0,bottom,col(b));
    }
    static void label(String s,float x,float mid,float size,boolean bold,boolean center,int color) {
        Font f=new Font(bold?"Segoe UI Semibold":"Segoe UI",Font.PLAIN,12).deriveFont(size);
        if (f.getFamily().equals("Dialog")) f=new Font("SansSerif",bold?Font.BOLD:Font.PLAIN,12).deriveFont(size);
        g.setFont(f);
        float left=x-(center?(float)f.getStringBounds(s,g.getFontRenderContext()).getWidth()/2:0);
        float base=mid+size*.335f;
        g.setColor(col(0x39001124));g.drawString(s,left,base+.65f);
        g.setColor(col(color));g.drawString(s,left,base);
    }
    static void glass(float x,float y,float w,float h,float r,int top,int bottom,boolean bright){
        Shape lens=round(x,y,w,h,r);
        fill(lens,grad(y,y+h,top,bottom));
        Shape clip=g.getClip();
        g.clip(lens);
        glow(x+w*.14f,y-.4f,w*.68f,h*.8f,white(bright?55:28));
        glow(x+w*.84f,y+h,w*.55f,h*.43f,col(bright?0x5470EEFF:0x2170EEFF));
        line(lens,grad(y,y+h,0x2FFFFFFF,0x05FFFFFF),3.1f);
        g.setClip(clip);
        line(lens,new LinearGradientPaint(x,y,x+w*.24f,y+h,
                new float[]{0,.36f,.76f,1},new Color[]{white(bright?226:167),white(55),white(35),white(bright?141:95)}),.66f);
    }
    static void panel(){
        g.translate(16,14);
        // A continuous wire-frame glasses mark.
        Color ice=col(0xF1FFFFFF);
        for(int x:new int[]{19,32}) line(new Ellipse2D.Float(x,16,9.7f,9.7f),ice,1.55f);
        line(new QuadCurve2D.Float(28.9f,20,30.4f,18.8f,32.1f,20),ice,1.45f);
        line(new Line2D.Float(17.5f,19.5f,19.2f,19.5f),ice,1.5f);
        line(new Line2D.Float(41.8f,19.5f,43.5f,19.5f),ice,1.5f);
        label("No menu",50,20,15,true,false,0xFFFFFFFF);
        glass(235,11,36,19,9.5f,0x20FFFFFF,0x14FFFFFF,false);
        label("F12",253,20.3f,10,true,true,0xFFF6FCFF);
        glass(14,42,112,118,20,0x1DFFFFFF,0x149FD8FF,false);
        g.setClip(round(14,42,112,118,20));
        glow(67,95,77,73,col(0x1DC2E8FF));
        glow(70,145,62,17,col(0x237DB7FD));
        glow(70,146,42,6,col(0x82081529));
        g.setClip(null);
        g.translate(-16,-14);
    }
    static void controls(int x,boolean hot){
        label(hot?"Обычный скин":"Питер Гриффин",x+6,218,14.5f,true,false,0xFFFFFFFF);
        label("Видно только тебе",x+6,235,10.5f,false,false,0xF9E4F1FF);
        glass(x+6,252,132,31,15.5f,hot?0x40FFFFFF:0x18FFFFFF,hot?0x26E2F6FF:0x10173045,false);
        label("Модель",x+19,267,11.5f,true,false,0xFFFFFFFF);
        for(int j=6;j>0;j--) line(round(x+6,298,132,31,15.5f),col(0x0A002451),j*1.55f);
        glass(x+6,295,132,31,15.5f,hot?0xED499BFF:0xD92187FF,hot?0xE42780FF:0xE61166EF,true);
        label("Готово",x+72,310,12.3f,true,true,0xFFFFFFFF);
    }
    static void track(int x,boolean on){
        glass(x+3,340,38,22,11,on?0xFF23BE70:0x89536175,on?0xFF2AD481:0x91778391,false);
    }
    public static void main(String[] args) throws Exception {
        g.scale(S,S);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,RenderingHints.VALUE_STROKE_PURE);
        panel(); controls(0,false); controls(144,true); track(0,false);track(44,true);
        for(int j=1;j<6;j++) line(round(92,343,18,18,9),col(0x13000920),j*.9f);
        fill(round(92,342,18,18,9),grad(342,360,0xFFFFFFFF,0xFFE5F1FF));
        line(round(92,342,18,18,9),white(240),.65f);

        g.dispose();
        ImageIO.write(atlas,"png",new File("src/main/resources/assets/griffin/textures/glass.png"));
    }
}
