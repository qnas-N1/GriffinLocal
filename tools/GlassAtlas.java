import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;

/** Run "java tools/GlassAtlas.java" in the project directory.
 *  Rasterize Minecraft Rus at each GUI scale to preserve square pixel edges. */
class GlassAtlas {
    static Font minecraftRus;
    static Graphics2D g;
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
    static void label(String s,float x,float mid,float size,float maxWidth,boolean center,int color) {
        if (minecraftRus.canDisplayUpTo(s) != -1) throw new IllegalArgumentException("Missing glyph in "+s);
        Font f=minecraftRus.deriveFont(size);
        Shape text=f.createGlyphVector(g.getFontRenderContext(),s.toCharArray()).getOutline();
        Rectangle2D bounds=text.getBounds2D();
        if(bounds.getWidth()>maxWidth) throw new IllegalArgumentException("Label too wide: "+s+" "+bounds);
        var t=g.getTransform();
        g.translate(x-(center?bounds.getCenterX():bounds.getMinX()),mid-bounds.getCenterY());
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_OFF);
        g.translate(1,1);
        fill(text,col(0x88081729));
        g.translate(-1,-1);
        fill(text,col(color));
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setTransform(t);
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
        Color ice=col(0xF1FFFFFF);
        for(int x:new int[]{19,32}) line(new Ellipse2D.Float(x,16,9.7f,9.7f),ice,1.55f);
        line(new QuadCurve2D.Float(28.9f,20,30.4f,18.8f,32.1f,20),ice,1.45f);
        line(new Line2D.Float(17.5f,19.5f,19.2f,19.5f),ice,1.5f);
        line(new Line2D.Float(41.8f,19.5f,43.5f,19.5f),ice,1.5f);
        label("No menu",49,20,14,88,false,0xFFFFFFFF);
        glass(239,11,33,19,9.5f,0x20FFFFFF,0x14FFFFFF,false);
        label("F12",255,20,9,29,true,0xFFF6FCFF);
        for(int i=0;i<2;i++){
            int x=i*144;
            glass(x+6,47,132,26,13,i==0?0x25FFFFFF:0x4DFFFFFF,0x28173045,false);
            glass(x+6,79,132,26,13,i==0?0xE93392FF:0xFF57ACFF,0xF01767DE,true);
            glass(i*40+3,111,34,18,9,i==0?0xFF61718A:0xFF23C775,i==0?0xFF40516A:0xFF2AD481,false);
            glass(i*60+2,134,56,19,9.5f,i==0?0x25FFFFFF:0x60FFFFFF,0x26152D4E,false);
            glass(i*34+122,134,30,19,9.5f,i==0?0x25FFFFFF:0x60FFFFFF,0x26152D4E,false);
            int side=i==0?-1:1, cx=115+14*i;
            line(new Line2D.Float(cx-side,116,cx+2*side,119.5f),ice,1.55f);
            line(new Line2D.Float(cx+2*side,119.5f,cx-side,123),ice,1.55f);
        }
        fill(round(83,113,14,14,7),grad(113,127,0xFFFFFFFF,0xFFE5F1FF));
        fill(round(143,115,10,10,5),white(255));
        for(int i=0;i<11;i++) label(i==10?"%":""+i,4+i*9,170,9,9,true,0xFFFFFFFF);
        String[][] labels={
            {"Питер Гриффин","Peter Griffin"},{"Обычный скин","Normal skin"},
            {"Модель","Model"},{"Классика","Classic"},{"Смокинг","Tuxedo"},{"Худи","Hoodie"},
            {"Готово","Done"},{"Стекло","Glass"},{"Облик","Style"},{"RU","EN"},
            {"Прозрачность","Transparency"},{"Размытие","Blur"},
            {"Обновления","Check updates"},{"Проверка...","Checking..."},
            {"Версия свежая","Up to date"},{"Открыть GitHub","Open GitHub"},{"Повторить","Try again"},
            {"Только для тебя","Only you see this"},{"Гардероб","Wardrobe"},{"360°","360°"}
        };
        for(int lang=0;lang<2;lang++)for(int i=0;i<labels.length;i++){
            float size=switch(i){case 0,1->13;case 2,3,4,5,6->11;case 7,8,9,10,11,17,18,19->9;default->10;};
            label(labels[i][lang],lang*160+80,200+16*i,size,145,true,i==17||i==18?0xFFDEEEFF:0xFFFFFFFF);
        }
    }

    public static void main(String[] args) throws Exception {
        minecraftRus=Font.createFont(Font.TRUETYPE_FONT,new File("tools/minecraft-rus/minecraft-rus.ttf"));
        for(int scale=1;scale<=4;scale++) generate(scale);
    }
    static void generate(int S) throws Exception {
        var atlas=new BufferedImage(320*S,512*S,BufferedImage.TYPE_INT_ARGB);
        g=atlas.createGraphics();
        g.scale(S,S);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,RenderingHints.VALUE_STROKE_PURE);
        panel();
        g.dispose();
        String name=S==4?"glass.png":"glass-"+S+".png";
        ImageIO.write(atlas,"png",new File("src/main/resources/assets/griffin/textures",name));
    }
}
