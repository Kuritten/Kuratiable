package dev.throng.client.mixin;

import dev.throng.Throng;
import dev.throng.client.ThrongClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderManager.class)
public abstract class EntityRenderManagerMixin {
    /** At low frame rates, stop drawing distant entities. x, y, z are the camera position. */
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void throng$distanceCull(Entity entity, Frustum frustum, double x, double y, double z,
                                     CallbackInfoReturnable<Boolean> cir) {
        int level = ThrongClient.level();
        if (level == 0 || !Throng.config.cullEntities || entity instanceof PlayerEntity || entity instanceof WitherEntity
                || entity instanceof EnderDragonEntity || entity.isGlowing()) return;
        double max = Throng.config.entityRenderDistance[level - 1];
        if (entity.squaredDistanceTo(x, y, z) > max * max) cir.setReturnValue(false);
    }
}
