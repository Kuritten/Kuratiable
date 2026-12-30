package dev.throng.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.throng.Throng;
import dev.throng.core.AiTiers;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MobEntity.class)
public abstract class MobEntityMixin {
    /**
     * Under load, distant idle mobs re-evaluate goals less often. On skipped ticks they
     * run the same cheap update vanilla already uses every other tick.
     */
    @WrapOperation(method = "tickNewAi",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/goal/GoalSelector;tick()V"))
    private void throng$throttleGoals(GoalSelector selector, Operation<Void> original) {
        int level = Throng.level();
        if (level == 0) {
            original.call(selector);
            return;
        }
        MobEntity mob = (MobEntity) (Object) this;
        PlayerEntity player = mob.getEntityWorld().getClosestPlayer(mob, -1);
        double distanceSq = player == null ? Double.MAX_VALUE : mob.squaredDistanceTo(player);
        int interval = AiTiers.interval(Throng.config, level, distanceSq, mob.getTarget() != null);
        if (AiTiers.thinks(mob.age, mob.getId(), interval)) {
            original.call(selector);
        } else {
            Throng.skippedThinks++;
            selector.tickGoals(false);
        }
    }
}
