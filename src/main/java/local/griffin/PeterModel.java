package local.griffin;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;

public final class PeterModel extends PlayerEntityModel {
    private static final int SKIN=0, SHADE=1, HAIR=2, HAIR_LIGHT=3, INK=4, EYE=5, FRAME=6,
        SHIRT=7, SEAM=8, PANTS=10, FOREST=11, LEATHER=12, SOLE=13, BELT=14,
        GOLD=15, BRASS=16, MOUTH=17, LENS=18, EAR=19;

    private static final int BLUE=20, NAVY=21, CYAN=22, RED=23, GRAY=24, BLACK=25,
            BURGUNDY=26, SILVER=27, GLINT=31;
    private final ModelPart lids;
    public PeterModel() {
        super(bake(), false);
        lids=head.getChild("lids");
        PeterTexture.ensureLoaded();
    }

    // Each of the 128 x 32 tiles is a solid material. All dimensions use model pixels.
    private static class Boxes {
        final ModelPartBuilder b = ModelPartBuilder.create();
        Boxes box(int color, double x, double y, double z, double w, double h, double d) {
            b.uv((color%4)*128+1, (color/4)*32+1).cuboid((float)x,(float)y,(float)z,(float)w,(float)h,(float)d);
            return this;
        }
        Boxes pair(int side, int color, double x, double y, double z, double w, double h, double d) {
            return box(color,side > 0 ? x : -x-w,y,z,w,h,d);
        }
        ModelPartData attach(ModelPartData parent, String name, float x, float y, float z) {
            return parent.addChild(name, b, ModelTransform.pivot(x,y,z));
        }
    }


    // UV positions here are in logical pixels (four texels per model pixel).
    // Integer box sizes keep seams aligned. Dilation adjusts the fit without changing the UVs.
    private static Boxes textile(int u,int v,double x,double y,double z,int w,int h,int d,float extra){
        var part=new Boxes();
        part.b.uv(u,64+Griffin.outfit*60+v).cuboid((float)x,(float)y,(float)z,w,h,d,
                new Dilation(extra),.25f,.25f);
        return part;
    }

    private static Boxes sleeve(int s,boolean pov) {
        int style=Griffin.outfit;
        int side=pov?4:6;
        int length=style==0?(pov?6:5):9;
        double edge=length-2, end=pov?10.05:11.04;
        float padding=pov?.19f:.10f;
        double w=side*.5+padding;
        var b=textile(pov?78:70,pov?28:0,-side*.5,-2,-side*.5,side,length,side,padding);
        // Rolled shirt hems, white French cuffs, or the ribbed wrist of the hoodie.
        int hem=style==2?NAVY:SHIRT;
        int piping=style==0?SEAM:style==1?BLACK:CYAN;
        b.box(hem,-w-.07,edge-.08,-w-.07,2*w+.14,.76,2*w+.14)
         .box(piping,-w-.11,edge-.15,-w-.11,2*w+.22,.19,2*w+.22)
         .box(SKIN,-w+.17,edge+.66,-w+.17,2*w-.34,end-edge-.66,2*w-.34);
        if(style==1){
            b.pair(s,GOLD,w+.04,edge+.11,-.47,.24,.44,.94)
             .pair(s,BRASS,w+.18,edge+.25,-.24,.13,.23,.48);
        }else if(style==2){
            b.box(BLUE,-w-.08,edge+.45,-w-.08,2*w+.16,.16,2*w+.16);
        }
        if(pov) {
            b.pair(s,SKIN,-w-.59,end-2.04,-w+.18,1.12,1.85,1.75);
            b.box(SHADE,-w+.18,end-.87,-w+.15,2*w-.36,.12,2*w-.3);
        } else b.pair(s,SHADE,-2.59,8.08,-2.98,.84,2.04,1.6);
        return b;
    }

    public static ModelPart hand(boolean left) {
        PeterTexture.ensureLoaded();
        ModelData data=new ModelData();
        int s=left?1:-1;
        sleeve(s,true).attach(data.getRoot(),"hand",s*5.8f,2,0);
        return TexturedModelData.of(data,512,1024).createModel().getChild("hand");
    }

    private static void classic(Boxes body){
        // Keep the front solid right up to the head. Collar tips sit on top of it.
        for(int s:new int[]{-1,1}) {
            body.pair(s,SHIRT,.65,.01,-7.16,3.65,.78,.36)
                .pair(s,EYE,1.5,.74,-7.18,2.37,.7,.38)
                .pair(s,SHIRT,2.07,1.4,-7.2,1.25,.7,.4);
        }
        for(double y:new double[]{2.55,5.3,8.05,10.8})
            body.box(SILVER,-.36,y,-7.12,.72,.71,.30).box(EYE,-.23,y+.03,-7.21,.45,.43,.18);
        body.box(SHIRT,2.76,3.52,-7.16,4.71,.48,.32)
            .box(NAVY,5.74,2,-7.19,.71,1.52,.36)
            .box(GOLD,5.98,2.33,-7.27,.22,2.13,.29);
    }

    private static void formal(Boxes body){
        for(int s:new int[]{-1,1}){
            body.pair(s,RED,.58,.56,-7.58,1.51,1.42,.79)
                .pair(s,BURGUNDY,1.59,.32,-7.48,.65,1.92,.68)
                .pair(s,RED,1.69,.38,-7.63,.47,1.54,.19)
                .pair(s,GRAY,3.67,8.6,-7.15,4.35,.4,.39);
        }
        body.box(BURGUNDY,-.68,.65,-7.86,1.36,1.23,1.01)
            .box(RED,-.48,.7,-7.93,.96,.83,.15)
            .box(GRAY,3.53,4.01,-7.17,4.47,.42,.34);
        for(double y:new double[]{8.0,10.27})
            body.box(BRASS,-.42,y,-7.17,.84,.84,.38).box(GOLD,-.29,y+.05,-7.25,.56,.54,.26);
    }

    private static void sport(Boxes body){
        // Layered hood with a raised edge and two different cord lengths.
        body.box(BLUE,-6.4,-.55,4.54,12.8,3.45,3.47)
            .box(NAVY,-5.55,2.84,5.83,11.1,1.1,1.78)
            .box(BLUE,-4.42,3.86,5.83,8.84,.56,1.34)
            .box(NAVY,-5.93,-.29,7.91,11.86,.58,.18)
            .box(NAVY,-5.98,-.24,-7.15,11.96,.78,1.33)
            .box(NAVY,-5.83,10.93,-7.06,11.66,.34,.36);
        for(int s:new int[]{-1,1}){
            double len=s<0?4.38:3.72;
            body.pair(s,NAVY,2.98,1.01,-7.25,1.15,1.01,.55)
                .pair(s,CYAN,3.08,1.13,-7.38,.92,.72,.24)
                .pair(s,EYE,3.32,1.41,-7.56,.42,len,.42)
                .pair(s,SILVER,3.25,1.41+len,-7.61,.56,.74,.54)
                .pair(s,BLUE,4.05,7.22,-7.07,1.27,.61,.32);
        }
    }

    private static void waist(Boxes body,int style){
        if(style==2){
            body.box(NAVY,-10.14,11.62,-6.95,20.28,2.72,13.21)
                .box(CYAN,-10.19,12.23,-7.02,20.38,.32,13.35)
                .box(BLUE,-10.16,13.61,-6.98,20.32,.31,13.29)
                .box(EYE,6.21,12.86,-7.08,1.32,.94,.23)
                .box(RED,6.48,13.02,-7.13,.78,.52,.14);
            return;
        }
        int edge=style==0?FOREST:GRAY;
        body.box(edge,-10.04,11.96,-6.56,20.08,2.8,12.8)
            .box(BELT,-10.09,12.27,-6.71,20.18,2.23,13.09)
            .box(style==0?LEATHER:BLACK,-10.12,12.51,-6.76,20.24,1.72,13.19)
            .box(BRASS,-2.45,12.17,-7.03,4.9,2.5,.58)
            .box(GOLD,-2.35,12.15,-7.14,4.71,2.27,.46)
            .box(BELT,-1.92,12.58,-7.21,3.84,1.44,.17)
            .box(GOLD,-.15,13.08,-7.32,2.23,.36,.18)
            .box(GLINT,-2.27,12.18,-7.18,2.75,.21,.09);
        for(int s:new int[]{-1,1}){
            body.pair(s,edge,6.63,12.02,-6.89,1.03,2.72,13.44);
            for(int j=0;j<3;j++) body.pair(s,INK,3.1+j*1.08,13.17,-6.83,.32,.35,.16);
        }
    }

    private static Boxes lower(int s,int style){
        var leg=textile(s<0?0:38,28,-4.5,.42,-4.5,9,9,9,-.18f);
        int shoe=style==0?LEATHER:style==1?INK:EYE;
        int sole=style==2?SEAM:SOLE;
        int accent=style==0?HAIR_LIGHT:style==1?GRAY:BLUE;
        leg.box(shoe,-4.27,9.18,-5.19,8.54,2.25,9.46)
           .box(sole,-4.31,11.32,-5.23,8.62,.68,9.54)
           .box(accent,-4.30,11.08,-5.21,8.60,.25,9.5)
           .box(shoe,-3.78,9.48,-5.36,7.56,1.53,.31);
        for(int i=0;i<2;i++)leg.box(accent,-1.6,9.33+i*.52,-5.43,3.2,.2,.33);
        if(style==2)for(int j=0;j<3;j++)leg.pair(s,BLUE,4.22,9.39,-2+j*1.23,.16,1.46,.67);
        return leg;
    }

    private static ModelPart bake(){
        ModelData data=new ModelData();
        var root=data.getRoot();
        face(root);
        int style=Griffin.outfit;
        var shirt=textile(0,0,-10,0,-6.87,20,12,13,0);
        switch(style){case 1 -> formal(shirt);case 2 -> sport(shirt);default -> classic(shirt);}
        waist(shirt,style);
        var body=shirt.attach(root,"body",0,0,0);
        new Boxes().attach(body,"jacket",0,0,0);
        for(int s:new int[]{-1,1}){
            String side=s==1?"left":"right";
            var arm=sleeve(s,false).attach(root,side+"_arm",s*5,2,0);
            new Boxes().attach(arm,side+"_sleeve",0,0,0);
            var leg=lower(s,style).attach(root,side+"_leg",s*4.32f,12,0);
            new Boxes().attach(leg,side+"_pants",0,0,0);
        }
        return TexturedModelData.of(data,512,1024).createModel();
    }

    private static void face(ModelPartData root) {
        var head = new Boxes()
            .box(SKIN,-5,-8.1,-4.8,10,8.37,9.3)
            .box(SKIN,-5.85,-4.35,-5.2,11.7,4.77,9.43)
            .box(HAIR,-5.16,-9.35,-4.97,10.32,2.35,9.61)
            .box(HAIR,-4.35,-9.9,-4.19,8.7,.65,8.29)
            .box(HAIR_LIGHT,-3.8,-9.38,-5.03,4.92,.59,.2)
            .box(HAIR,-5.14,-7.1,1.68,10.28,2.92,2.93)
            .box(HAIR,-4.6,-7.3,-5.02,2.1,.83,.58)
            .box(HAIR,2.65,-7.4,-5.01,2.29,.81,.61)
            .box(FRAME,-.71,-5.49,-5.47,1.42,.32,.6)
            .box(SHADE,-.89,-4.96,-6.33,1.78,1.62,1.41)
            .box(SKIN,-.9,-5.19,-6.42,1.8,1.55,1.16)
            .box(MOUTH,-1.67,-2.44,-5.31,3.79,.29,.25)
            .box(MOUTH,1.87,-2.76,-5.34,.57,.38,.26);
        for (int s : new int[]{-1,1}) {
            head.pair(s,HAIR,4.43,-7.45,-3.78,.82,2.99,6.58)
                .pair(s,SKIN,5.47,-4.65,-1.4,1.06,2.63,2.13)
                .pair(s,EAR,6.46,-4.16,-1.12,.16,1.46,1.22)
                .pair(s,FRAME,3.76,-5.41,-5.16,1.66,.27,.5)
                .pair(s,FRAME,5.13,-5.42,-4.95,.29,.28,4.78)
                .pair(s,FRAME,.37,-6.02,-5.46,3.72,1.96,.8)
                .pair(s,FRAME,.89,-6.58,-5.48,2.68,3.07,.8)
                .pair(s,EYE,.65,-5.85,-5.55,3.15,1.62,.4)
                .pair(s,EYE,1.1,-6.29,-5.58,2.22,2.49,.46)
                .pair(s,INK,1.67,-5.44,-5.71,.67,.81,.25)
                .pair(s,LENS,1.12,-4.13,-5.62,2.19,.32,.23);
        }
        var skull = head.attach(root,"head",0,0,0);
        new Boxes().attach(skull,"hat",0,0,0);
        eyelids(skull,SKIN,2.18,-6.28,-5.78,3.1,2.48);
    }

    private static void eyelids(ModelPartData head,int color,double x,double y,double z,double w,double h) {
        var b=new Boxes();
        for(int s:new int[]{-1,1}) {
            b.pair(s,color,x-w/2,0,0,w,h,.14);
            b.pair(s,INK,x-w/2,h-.36,-.03,w,.34,.12);
        }
        b.attach(head,"lids",0,(float)y,(float)z);
    }

    @Override public void setAngles(PlayerEntityRenderState state) {
        super.setAngles(state);
        // Preserve vanilla walking, swimming, crouching, item use and head tracking.
        rightArm.pivotX *= 2.24f;
        leftArm.pivotX *= 2.24f;
        rightArm.pivotZ *= 1.93f;
        leftArm.pivotZ *= 1.93f;
        rightArm.roll += .25f;
        leftArm.roll -= .25f;
        head.xScale = 1.06f;
        head.pivotY -= .4f;
        head.pivotZ -= 1.32f;
        head.pitch *= .82f;

        // A short asymmetric blink, also active while the game is paused.
        float phase=Math.floorMod(System.nanoTime()/1_000_000L,4170L);
        float blink=Math.clamp(Math.min(phase/74f,(192f-phase)/99f),0f,1f);
        lids.visible=blink>0;
        lids.yScale=blink;
        var self=net.minecraft.client.MinecraftClient.getInstance().player;
        if(self==null || state.isGliding || state.hasVehicle || self.isSleeping())return;
        if(Motion.apply(this,state,self))return;
        if(state.isSwimming || state.isInSneakingPose)return;
        float run=Griffin.run()*Math.clamp(state.limbAmplitudeMultiplier*2f,0f,1f);
        float stride=(float)Math.cos(state.limbFrequency*.6662f);
        float jump=Griffin.jump();
        float lift=Math.clamp((float)self.getVelocity().y*2.8f,-1f,1f);
        float bounce=run*stride*stride*.63f;
        body.pivotY-=bounce;
        head.pivotY-=bounce;
        leftArm.pivotY-=bounce;
        rightArm.pivotY-=bounce;
        rightLeg.pitch+=stride*.30f*run-(.5f+.32f*lift)*jump;
        leftLeg.pitch-=stride*.30f*run-(.36f-.14f*lift)*jump;
        body.pitch+=.105f*run;
        head.pitch-=.06f*run;
        if(!state.isUsingItem && !self.handSwinging) {
            rightArm.pitch-=stride*.42f*run+(.36f+.26f*lift)*jump;
            leftArm.pitch+=stride*.42f*run+(.18f+.15f*lift)*jump;
            rightArm.roll+=jump*.58f;
            leftArm.roll-=jump*.58f;
        }
    }
}
