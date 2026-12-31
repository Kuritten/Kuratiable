package dev.throng.mixin;

import dev.throng.Throng;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Mixin(EntityNavigation.class)
public abstract class EntityNavigationMixin {
    @Shadow @Final protected MobEntity entity;
    @Shadow protected Path currentPath;
    @Shadow private BlockPos currentTarget;

    /** Over budget, a mob keeps its current path and asks again later. */
    @Inject(method = "findPathToAny(Ljava/util/Set;IZIF)Lnet/minecraft/entity/ai/pathing/Path;",
            at = @At("HEAD"), cancellable = true)
    private void throng$budget(Set<BlockPos> targets, int range, boolean useHeadPos, int distance,
                               float followRange, CallbackInfoReturnable<Path> cir) {
        if (Throng.level() == 0 || !Throng.config.limitPaths || !(entity.getEntityWorld() instanceof ServerWorld world)) return;
        // Vanilla reuses this path without searching, so it costs nothing.
        if (currentPath != null && !currentPath.isFinished() && targets.contains(currentTarget)) return;
        boolean priority = entity.getTarget() != null;
        if (!priority) {
            PlayerEntity player = world.getClosestPlayer(entity, Throng.config.fullAiRadius);
            priority = player != null;
        }
        if (!Throng.PATHS.tryAcquire(priority)) cir.setReturnValue(currentPath);
    }
}
