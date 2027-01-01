package local.griffin;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;

public final class PeterModel extends PlayerEntityModel {
    private static final int SKIN=0, SHADE=1, HAIR=2, HAIR_LIGHT=3, INK=4, EYE=5, FRAME=6,
        SHIRT=7, SEAM=8, COLLAR=9, PANTS=10, FOREST=11, LEATHER=12, SOLE=13, BELT=14,
        GOLD=15, BRASS=16, MOUTH=17, LENS=18, EAR=19;

    public PeterModel() {
        super(bake(), false);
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

    private static ModelPart bake() {
        ModelData data = new ModelData();
        var root = data.getRoot();
        face(root);
        var shirt = new Boxes()
            .box(SHIRT,-9.16,0,-4.97,18.32,12,10.51)
            .box(SHIRT,-10.1,4.94,-5.9,20.2,7.04,11.99)
            .box(SHIRT,-9.55,5.26,-6.87,19.10,6.78,1.1)
            .box(SEAM,-10.04,11.97,-6.42,20.08,.4,12.48)
            .box(SKIN,-2.5,-.4,-5.19,5,1.85,1.1)
            .box(SKIN,-1.3,1.4,-5.16,2.6,1.12,.45)
            .box(SEAM,-.11,2.48,-5.03,.22,2.52,.15)
            .box(SEAM,-.11,5.25,-6.92,.22,6.74,.12)
            .box(BELT,-10.06,12.32,-6.24,20.12,2.45,12.24)
            .box(GOLD,-2.45,12.28,-6.69,4.9,2.52,.54)
            .box(BRASS,-1.94,12.74,-6.78,3.88,1.6,.18)
            .box(GOLD,-.2,13.28,-6.87,2.23,.48,.15);
        for (int s : new int[]{-1,1}) {
            shirt.pair(s,FOREST,6.57,12.2,-6.33,.86,2.67,12.45);
            shirt.pair(s,SEAM,.65,.45,-5.42,3.12,1.61,.5)
                 .pair(s,COLLAR,.6,.22,-5.49,3.14,1.52,.55)
                 .pair(s,COLLAR,1.35,1.66,-5.45,1.63,.74,.5);
        }
        for (double y : new double[]{3.45,6.7,9.91}) {
            shirt.box(SEAM,-.24,y,y<4?-5.21:-7.10,.48,.48,.28);
        }
        var body = shirt.attach(root,"body",0,0,0);
        new Boxes().attach(body,"jacket",0,0,0);
        for (int s : new int[]{-1,1}) {
            String side = s == 1 ? "left" : "right";
            var arm = new Boxes()
                .pair(s,SHIRT,-2.9,-2,-3.23,6.24,5.2,6.46)
                .pair(s,SEAM,-2.86,3.12,-3.20,6.16,.58,6.40)
                .pair(s,SKIN,-2.55,3.62,-2.95,5.66,7.42,5.9)
                .pair(s,SHADE,-2.59,8.08,-2.98,.84,2.04,1.6)
                .attach(root,side+"_arm",s*5,2,0);
            new Boxes().attach(arm,side+"_sleeve",0,0,0);
            var leg = new Boxes()
                .box(PANTS,-4.32,.72,-4.34,8.64,8.62,8.68)
                .box(FOREST,-4.36,8.38,-4.43,8.72,.98,8.86)
                .box(LEATHER,-4.27,9.31,-5.19,8.54,2.05,9.46)
                .box(SOLE,-4.31,11.32,-5.23,8.62,.68,9.54)
                .attach(root,side+"_leg",s*4.32f,12,0);
            new Boxes().attach(leg,side+"_pants",0,0,0);
        }
        return TexturedModelData.of(data,512,256).createModel();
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
            .box(MOUTH,1.87,-2.76,-5.34,.57,.38,.26)
            .box(SHADE,-1.93,-1.59,-5.43,3.86,2.12,1.16);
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
                .pair(s,LENS,1.12,-4.13,-5.62,2.19,.32,.23)
                .pair(s,SKIN,.09,-1.58,-5.91,1.79,2.04,1.02)
                .pair(s,SKIN,.27,.36,-5.73,1.42,.37,.78);
        }
        var skull = head.attach(root,"head",0,0,0);
        new Boxes().attach(skull,"hat",0,0,0);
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
    }
}
