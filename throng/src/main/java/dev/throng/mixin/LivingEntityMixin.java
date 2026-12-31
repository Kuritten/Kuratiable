package dev.throng.mixin;

import dev.throng.Distances;
import dev.throng.Throng;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    /** Under load, distant mobs push each other every other tick. */
    @Inject(method = "tickCramming", at = @At("HEAD"), cancellable = true)
    private void throng$reducePushing(CallbackInfo ci) {
        if (Throng.level() == 0 || !Throng.config.reducePushing) return;
        if (!((Object) this instanceof MobEntity mob) || !(mob.getEntityWorld() instanceof ServerWorld)) return;
        double radius = Throng.config.fullAiRadius;
        if ((mob.age & 1) != 0 && Distances.sqToPlayer(mob) > radius * radius) ci.cancel();
    }
}
