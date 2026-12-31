package dev.throng.client.mixin;

import dev.throng.Throng;
import dev.throng.client.ThrongClient;
import net.minecraft.client.texture.TextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextureManager.class)
public abstract class TextureManagerMixin {
    @Unique private boolean throng$skip;

    /** At load level 2 and above, animated textures run at half speed. */
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void throng$slowAnimations(CallbackInfo ci) {
        if (!Throng.config.enabled) return;
        if (Throng.config.freezeTextureAnimations) {
            ci.cancel();
            return;
        }
        if (!Throng.config.slowTextureAnimations || ThrongClient.level() < 2) return;
        throng$skip = !throng$skip;
        if (throng$skip) ci.cancel();
    }
}
