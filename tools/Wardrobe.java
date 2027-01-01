import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Pixel art for Griffin Local. Run java tools/Wardrobe.java from the project root. */
class Wardrobe {
    // First 256 rows are solid materials for the head, shoes, and raised tailoring.
    static final int[] palette={
        0xffceb1,0xe9a180,0x672c1b,0x874127,0x1e1516,0xfffefa,0x39242a,0xf5f6f8,
        0xc9cfd5,0xffffff,0x277333,0x194d25,0x6b3725,0x37201a,0x241d20,0xffce44,
        0xb57a1f,0x753a31,0xe4e6ec,0xe6987c,0x2872cf,0x193459,0x71e4f9,0xbe253a,
        0x485163,0x202533,0x741e31,0x9eacbf,0x458c51,0x193054,0x387fde,0xf7e2a0
    };
    static final int[] cloth={0xf1f4fa,0x222839,0x2469c3};
    static final int[] pants={0x297039,0x232836,0x263d60};
    static final BufferedImage sheet=new BufferedImage(512,1024,BufferedImage.TYPE_INT_RGB);
    static Graphics2D g=sheet.createGraphics();
    static int tone(int rgb,int d){
        int c=0;
        for(int i=0;i<24;i+=8)c|=Math.clamp(((rgb>>i)&255)+d,0,255)<<i;
        return c;
    }
    static void rect(int c,int x,int y,int w,int h){
        g.setColor(new Color(c)); g.fillRect(x,y,w,h);
    }
    static void line(int c,int x,int y,int u,int v){
        g.setColor(new Color(c));g.drawLine(x,y,u,v);
    }
    static void poly(int c,int... xy){
        Polygon p=new Polygon();
        for(int i=0;i<xy.length;i+=2)p.addPoint(xy[i],xy[i+1]);
        g.setColor(new Color(c));g.fillPolygon(p);
    }
    static void stitches(int c,int x,int y,int w){
        for(int a=0;a<w-1;a+=4)rect(c,x+a,y,2,1);
    }
    static void fabric(int c,int w,int h){
        rect(c,0,0,w,h);
        for(int j=0;j<h;j++)for(int i=0;i<w;i++){
            int shade=((i*7+j*11+i*j*3)%7)-3;
            if(i<2||i>=w-2)shade-=11;
            if(j==h-1)shade-=16;
            if(j==0)shade+=7;
            rect(tone(c,shade),i,j,1,1);
        }
    }
    static void side(int x,int y,int w,int h,int color,Runnable paint){
        var saved=g;
        g=(Graphics2D)saved.create(x,y,w,h);
        fabric(color,w,h);
        paint.run();
        g.dispose();g=saved;
    }
    static void mirrored(Runnable paint){
        paint.run();g.translate(80,0);g.scale(-1,1);paint.run();g.scale(-1,1);g.translate(-80,0);
    }
    static void folds(int c){
        mirrored(()->{
            poly(tone(c,-12),0,0,8,1,4,6,3,16,7,23,1,19,0,29);
            poly(tone(c,-17),0,36,12,39,3,39,0,41);
            poly(tone(c,-9),2,43,21,45,15,48,2,48);
            poly(tone(c,8),5,29,18,35,8,33);
        });
    }
    static void oxford(){
        int dark=0xadbacc,mid=0xcdd7e6,white=0xffffff;
        folds(cloth[0]);
        rect(mid,37,0,6,48);rect(white,38,0,4,48);
        for(int y=8;y<48;y+=4)rect(0xdde5ef,38,y,1,2);
        mirrored(()->{
            poly(dark,19,0,37,0,40,5,27,15);
            poly(mid,19,0,37,0,40,4,27,13);
            poly(white,21,0,36,0,39,4,28,11);
            line(mid,3,2,16,0);
        });
        for(int y:new int[]{10,21,32,43}){rect(dark,38,y,4,3);rect(white,39,y,2,1);}
        // Double-stitched chest pocket and a clipped fountain pen.
        rect(0x354c73,63,8,3,15);rect(0xf7c753,64,9,2,2);
        poly(dark,51,14,70,14,70,28,61,32,51,28);
        poly(0xe6edf6,52,16,69,16,69,27,61,30,52,27);
        rect(white,51,14,19,2);stitches(dark,53,17,16);
        rect(0xc09441,64,12,1,8);rect(0x8b97af,59,20,3,2);
        rect(white,60,20,1,1);
    }
    static void dinner(){
        folds(cloth[1]);
        poly(0xf4f6f9,22,0,58,0,40,32);
        for(int i=-3;i<=3;i++)rect(0xc3cfe1,40+i*3,0,1,28-5*Math.abs(i));
        mirrored(()->{
            poly(0x101726,10,0,24,0,40,30,40,35,13,13,19,11);
            poly(0x505b75,12,0,24,0,40,29,40,32,15,14,22,12);
            poly(0x384259,13,0,22,0,38,28,17,15,24,12);
            line(0x788399,12,0,21,11);
            line(0x101725,8,33,26,35);line(0x586078,8,34,26,36);
            line(0x111624,8,35,26,37);
        });
        rect(0x111827,39,31,2,17);
        poly(0xae2037,56,16,60,10,63,14,66,9,70,16);
        line(0xff6577,62,15,66,10);rect(0x646d84,54,16,18,2);
        rect(0x0c121f,54,18,18,1);
        for(int y:new int[]{12,18})rect(0x242536,39,y,2,2);
        // Watch chain, fitted to the waistcoat.
        for(int x=11;x<=38;x++){
            int y=27+(int)Math.round(6*Math.sin((x-11)*Math.PI/27.0));
            rect(0x976228,x,y,1,2);rect(x%2==0?0xffda76:0xd6993a,x,y,1,1);
        }
    }
    static void peaks(int x,int y,boolean large){
        var saved=g;g=(Graphics2D)g.create();
        g.translate(x,y);
        if(large)g.scale(2,2);
        rect(0xff9a48,11,1,6,8);rect(0xffc264,10,2,8,5);rect(0xffe9a6,11,1,6,2);
        poly(0x132b59,0,12,8,2,12,8,16,5,23,12);
        poly(0xd8fbff,5,6,8,2,12,8,8,6,7,7);
        poly(0x6ee4ed,8,12,15,5,22,12,16,9,13,11);
        rect(0xbcffff,2,13,18,1);rect(0x56cee9,6,15,10,1);
        g.dispose();g=saved;
    }
    static void hoodie(){
        folds(cloth[2]);
        mirrored(()->{
            poly(0x184e9d,0,0,16,0,4,11,0,23);
            line(0x549ff1,2,12,17,0);
            poly(0x123769,0,34,18,43,29,48,0,48);
            line(0x6beafa,0,33,23,44);
            poly(0x102c51,15,43,24,28,40,28,40,45,15,45);
            poly(0x20579e,17,43,25,29,40,29,40,43);
            line(0x87d7ff,18,41,25,30);
            line(0x377ad0,21,41,27,31);
            rect(0x1b4379,13,0,14,3);

        });
        peaks(29,10,false);
        stitches(0x80c2ff,27,30,27);
        rect(0x19345b,0,45,80,3);
    }
    static void torso(int k,int y){
        int c=cloth[k];
        rect(c,0,y,264,100);
        // Shoulder seams and a folded collar across the back of the neck.
        side(52,y,80,52,c,()->{
            mirrored(()->{
                line(tone(c,-20),0,24,20,26);
                line(tone(c,9),0,25,20,27);
                line(tone(c,-13),3,1,3,50);
            });
            rect(tone(c,-19),16,40,48,10);
            rect(tone(c,9),17,41,46,8);
        });
        side(52,y+52,80,48,c,()->{
            switch(k){case 0->oxford();case 1->dinner();default->hoodie();}
        });
        side(184,y+52,80,48,c,()->{
            folds(c);
            if(k==2){peaks(18,11,true);rect(0x19345b,0,45,80,3);}
            else {
                rect(tone(c,-25),0,10,80,1);
                stitches(tone(c,10),0,11,80);
                for(int s:new int[]{16,63})poly(tone(c,-15),s-2,11,s+2,11,s,34);
                if(k==1)rect(0x111623,39,0,2,48);
            }
        });
        for(int x:new int[]{0,132})side(x,y+52,52,48,c,()->{
            rect(tone(c,-18),25,0,2,48);
            rect(tone(c,12),27,0,1,48);
            if(k==2){rect(0x123769,0,34,52,14);rect(0x6beafa,0,33,52,1);}
        });
    }

    static void sleeve(int k,int x,int y,int span,boolean pov){
        int c=cloth[k],h=k==0?(pov?25:20):37;
        rect(c,x,y,4*span,h+span);
        for(int f=0;f<4;f++){
            int face=f;
            side(x+f*span,y+span,span,h,c,()->{
                int w=span;
                if(k==0){
                    line(0xc0cad9,0,h-10,w/3,h-6);
                    rect(0xd2dbe9,0,h-5,w,5);rect(0xffffff,0,h-4,w,2);
                    stitches(0x9fabbc,1,h-2,w);
                }else if(k==1){
                    rect(0x343c53,0,0,1,h);
                    line(0x111929,0,h-18,w-4,h-13);
                    rect(0x141a29,0,h-7,w,7);
                    for(int m=0;m<3;m++){
                        rect(0x94602a,2+m*4,h-5,3,3);
                        rect(0xffdb83,2+m*4,h-5,2,2);
                    }
                }else{
                    rect(0x153461,0,h-15,w,15);
                    rect(0x71e4f9,0,h-15,w,2);rect(0xecfaff,0,h-11,w,1);
                    if(face%2==0){
                        rect(0x163668,w/2-5,5,10,9);rect(0x61d3ed,w/2-4,6,8,7);
                        poly(0x183462,w/2-4,12,w/2,7,w/2+4,12);
                    }
                    for(int i=0;i<w;i+=3)rect(0x26538b,i,h-7,1,7);
                }
            });
        }
    }
    static void trousers(int k,int x,int y,int s){
        int c=pants[k];
        rect(c,x,y,144,72);
        for(int i=0;i<4;i++){
            int face=i;
            side(x+i*36,y+36,36,36,c,()->{
                int seam=k==2?0xb89258:tone(c,-22);
                if(face%2==0) {
                    rect(seam,16,0,k==1?4:1,36);
                    rect(tone(c,22),18,0,1,36);
                }else if(face==1){
                    int end=s>0?35:0;
                    line(seam,end,14,s>0?26:9,6);
                    line(tone(c,20),end,15,s>0?26:9,7);
                    poly(tone(c,-11),0,26,17,24,10,27,0,28);
                    poly(tone(c,10),36,28,36,31,19,30);
                    if(k==1)rect(0x373e50,17,0,1,36);
                }else{
                    rect(tone(c,-14),7,9,23,13);
                    rect(c,8,10,21,11);
                    stitches(seam,9,11,20);
                    if(k==2)rect(0xbc3034,28,10,3,5);
                }
                rect(tone(c,-21),0,32,36,4);
                stitches(tone(c,19),1,33,36);
            });
        }
    }
    public static void main(String[] args)throws Exception{
        for(int i=0;i<palette.length;i++)rect(palette[i],i%4*128,i/4*32,128,32);
        for(int k=0;k<3;k++){
            int y=256+k*240;
            torso(k,y);
            sleeve(k,280,y,24,false);
            sleeve(k,312,y+112,16,true);
            trousers(k,0,y+112,-1);
            trousers(k,152,y+112,1);
        }
        g.dispose();
        ImageIO.write(sheet,"png",new File("src/main/resources/assets/griffin/textures/peter.png"));
    }
}
