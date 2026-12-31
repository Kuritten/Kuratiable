package dev.throng.client.mixin;

import dev.throng.Throng;
import dev.throng.client.ThrongClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    @Unique private int throng$count;

    /** At low frame rates keep only 1 in (level + 1) particles, so fewer are stored and drawn. */
    @Inject(method = "addParticle(Lnet/minecraft/client/particle/Particle;)V", at = @At("HEAD"), cancellable = true)
    private void throng$fewerParticles(Particle particle, CallbackInfo ci) {
        int level = ThrongClient.level();
        if (level == 0 || !Throng.config.reduceParticles) return;
        if (++throng$count % (level + 1) != 0) ci.cancel();
    }
}
