package local.griffin.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import local.griffin.Griffin;
import local.griffin.PeterModel;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
abstract class LivingRender {
    // The intermediary name is stable. The trailing render arguments changed in 1.21.9.
    @Unique private static final String DEV_RENDER = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V";
    @Shadow protected EntityModel<?> model;
    @Unique private PeterModel griffin$peter;

    @Unique private int griffin$outfit=-1;

    @Inject(method = {"method_4054", DEV_RENDER}, remap = false, at = @At("HEAD"))
    private void griffin$begin(CallbackInfo ci, @Local(argsOnly = true) LivingEntityRenderState state,
                               @Share("original") LocalRef<EntityModel<?>> saved) {
        if (!(state instanceof PlayerEntityRenderState player) || !(model instanceof PlayerEntityModel)
                || !Griffin.matches(player)) return;
        if (griffin$peter == null || griffin$outfit!=Griffin.style()) {
            griffin$peter = new PeterModel();
            griffin$outfit = Griffin.style();
        }
        saved.set(model);
        model = griffin$peter;
        // Only the per-frame visual snapshot, never the equipment or inventory of the entity.
        player.equippedHeadStack = player.equippedChestStack = ItemStack.EMPTY;
        player.equippedLegsStack = player.equippedFeetStack = ItemStack.EMPTY;
        player.wearingSkullType = null;
        player.headItemRenderState.clear();
        player.capeVisible = false;
    }

    @Inject(method = {"method_4054", DEV_RENDER}, remap = false, at = @At("RETURN"))
    private void griffin$end(CallbackInfo ci, @Share("original") LocalRef<EntityModel<?>> saved) {
        if (saved.get() != null) model = saved.get();
    }
}
