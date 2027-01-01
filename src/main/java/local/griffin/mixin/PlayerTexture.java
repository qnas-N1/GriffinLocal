package local.griffin.mixin;

import local.griffin.Griffin;
import local.griffin.PeterModel;
import net.minecraft.client.model.ModelPart;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntityRenderer.class)
abstract class PlayerTexture {
    @Inject(method = "getTexture(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)Lnet/minecraft/util/Identifier;",
            at = @At("HEAD"), cancellable = true)
    private void griffin$texture(PlayerEntityRenderState state, CallbackInfoReturnable<Identifier> ci) {
        if (Griffin.matches(state)) ci.setReturnValue(Griffin.TEXTURE);
    }

    @Unique private final ModelPart[] griffin$arms=new ModelPart[6];

    // Only the arm mesh and texture change. Vanilla still positions maps, tools and held items.
    @ModifyVariable(method={"method_23205","renderArm"},at=@At("HEAD"),argsOnly=true,remap=false)
    private ModelPart griffin$hand(ModelPart original) {
        if(!Griffin.firstPerson())return original;
        boolean left=original.pivotX>0;
        int index=Griffin.style()*2+(left?1:0);
        if(griffin$arms[index]==null) griffin$arms[index]=PeterModel.hand(left);
        return griffin$arms[index];
    }

    @ModifyVariable(method={"method_23205","renderArm"},at=@At("HEAD"),argsOnly=true,remap=false)
    private Identifier griffin$handTexture(Identifier original) {
        return Griffin.firstPerson()?Griffin.TEXTURE:original;
    }
}
