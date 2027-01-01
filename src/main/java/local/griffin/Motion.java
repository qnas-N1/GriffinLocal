package local.griffin;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;

/** Local player's visual motion only. A ladder cycle follows actual height, not a timer. */
final class Motion {
    private static int playerId=-1;
    private static double previousY;
    private static float climb,swim,climbPhase,swimPhase;
    private static float oldClimb,oldSwim,oldHeight,oldStroke;

    static void reset(){
        playerId=-1;
        climb=swim=climbPhase=swimPhase=oldClimb=oldSwim=oldHeight=oldStroke=0;
    }

    static void tick(ClientPlayerEntity player){
        if(playerId!=player.getId()){
            reset();
            playerId=player.getId();
            previousY=player.getY();
        }
        double dy=player.getY()-previousY;
        previousY=player.getY();
        boolean free=!player.hasVehicle() && !player.isSleeping() && !player.getAbilities().flying;
        boolean stroke=free && player.isTouchingWater() && (player.isSwimming() || player.isInSwimmingPose());
        boolean ladder=free && !stroke && player.isClimbing();
        oldClimb=climb;
        oldSwim=swim;
        oldHeight=climbPhase;
        oldStroke=swimPhase;
        climb+=Math.clamp((ladder?1f:0f)-climb,-.25f,.25f);
        swim+=Math.clamp((stroke?1f:0f)-swim,-.2f,.2f);
        if(ladder && Math.abs(dy)<1)climbPhase+=(float)dy*3.1415927f;
        if(stroke){
            var v=player.getVelocity();
            float speed=(float)Math.sqrt(v.x*v.x+v.y*v.y+v.z*v.z);
            swimPhase+=.16f+Math.min(.25f,speed*.95f);
        }
        if(climb==0 && oldClimb==0)climbPhase=0;
        if(swim==0 && oldSwim==0)swimPhase=0;
    }

    private static float mix(float a,float b,float t){return a+(b-a)*t;}
    private static float sin(float a){return (float)Math.sin(a);}
    private static float cos(float a){return (float)Math.cos(a);}
    private static float angle(float current,float target,float amount){
        float diff=target-current;
        return current+(float)Math.atan2(sin(diff),cos(diff))*amount;
    }

    private static void reach(ModelPart arm,float sign,float phase,float weight){
        float reach=sin(phase)*sign;
        arm.pitch=angle(arm.pitch,-2.12f-.75f*reach,weight);
        arm.yaw=mix(arm.yaw,.43f*sign,weight);
        arm.roll=angle(arm.roll,-.23f*sign,weight);
        arm.pivotY-=weight*reach*.86f;
        arm.pivotZ-=weight*(1.5f+.82f*sign*cos(phase));
    }

    private static void stroke(ModelPart arm,float sign,float theta,float weight){
        // Reach, pull below the chest, then recover above the water on the outside.
        float recovery=Math.max(0,-sin(theta));
        arm.pitch=angle(arm.pitch,theta-(float)Math.PI,weight);
        arm.yaw=mix(arm.yaw,sign*.24f*sin(theta),weight);
        arm.roll=angle(arm.roll,sign*(.22f+.85f*recovery),weight);
        arm.pivotY-=weight*1.12f*cos(theta);
        arm.pivotX+=weight*sign*.6f*recovery;
    }

    static boolean apply(PeterModel m,PlayerEntityRenderState state,ClientPlayerEntity player){
        float dt=state.age-(float)Math.floor(state.age);
        float c=mix(oldClimb,climb,dt),s=mix(oldSwim,swim,dt);
        boolean arms=!state.isUsingItem && !player.handSwinging;
        if(c>0){
            float phase=mix(oldHeight,climbPhase,dt),step=sin(phase);
            m.body.pitch=mix(m.body.pitch,.11f,c);
            m.body.roll+=.048f*step*c;
            m.head.pitch-=.10f*c;
            m.rightLeg.pitch=mix(m.rightLeg.pitch,-.42f-.42f*step,c);
            m.leftLeg.pitch=mix(m.leftLeg.pitch,-.42f+.42f*step,c);
            m.rightLeg.pivotY-=c*(1+step);
            m.leftLeg.pivotY-=c*(1-step);
            if(arms){
                reach(m.rightArm,-1,phase,c);
                reach(m.leftArm,1,phase,c);
            }
        }
        if(s>0){
            float phase=mix(oldStroke,swimPhase,dt);
            float kick=sin(phase*3f);
            m.body.roll+=.16f*sin(phase)*s;
            m.head.roll+=.10f*sin(phase)*s;
            m.head.pitch-=.22f*s;
            m.rightLeg.pitch=mix(m.rightLeg.pitch,.34f*kick,s);
            m.leftLeg.pitch=mix(m.leftLeg.pitch,-.34f*kick,s);
            if(arms){
                stroke(m.rightArm,-1,phase,s);
                stroke(m.leftArm,1,phase+(float)Math.PI,s);
            }
        }
        return c>0 || s>0;
    }
}
