package local.griffin.mixin;

import local.griffin.Griffin;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
abstract class ClientKeys {
    @Inject(method = "tick", at = @At("TAIL"))
    private void griffin$tick(CallbackInfo ci) {
        Griffin.tick((MinecraftClient)(Object)this);
    }
}
