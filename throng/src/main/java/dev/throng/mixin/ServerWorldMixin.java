package dev.throng.mixin;

import dev.throng.Distances;
import dev.throng.Throng;
import dev.throng.core.AiTiers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerWorld.class)
public abstract class ServerWorldMixin {
    /** Under load, distant idle mobs are only updated every few ticks, so they act in slow motion. */
    @Inject(method = "tickEntity", at = @At("HEAD"), cancellable = true)
    private void throng$skipMobTick(Entity entity, CallbackInfo ci) {
        int level = Throng.level();
        if (level == 0 || !Throng.config.skipMobTicks || !(entity instanceof MobEntity mob)) return;
        if (!mob.isAlive() || !mob.isOnGround() || mob.hurtTime > 0 || mob.getTarget() != null
                || mob.hasVehicle() || mob.hasPassengers()) return;
        int interval = AiTiers.mobTickInterval(Throng.config, level, Distances.sqToPlayer(mob));
        long time = ((ServerWorld) (Object) this).getTime();
        if (interval > 1 && Math.floorMod(time + mob.getId(), (long) interval) != 0) {
            Throng.skippedMobTicks++;
            ci.cancel();
        }
    }

    @ModifyVariable(method = "tickChunk", at = @At("HEAD"), argsOnly = true)
    private int throng$fewerRandomTicks(int randomTickSpeed) {
        int level = Throng.level();
        if (level == 0 || !Throng.config.reduceRandomTicks || randomTickSpeed <= 0) return randomTickSpeed;
        return Math.max(1, randomTickSpeed / (level + 1));
    }
}
