package local.griffin.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import local.griffin.Griffin;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(InventoryScreen.class)
abstract class InventoryPreview {
    // A 50-pixel preview needs room for the wider arms.
    @ModifyVariable(method = "drawEntity(Lnet/minecraft/client/gui/DrawContext;IIIIIFFFLnet/minecraft/entity/LivingEntity;)V",
            at = @At("HEAD"), ordinal = 4, argsOnly = true)
    private static int griffin$fit(int scale, @Local(argsOnly = true) LivingEntity entity) {
        return Griffin.enabled() && entity == MinecraftClient.getInstance().player
                ? Math.max(1, Math.round(scale * .72f)) : scale;
    }
}
