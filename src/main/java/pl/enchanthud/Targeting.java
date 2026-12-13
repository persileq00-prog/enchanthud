package pl.enchanthud;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Kto jest pod celownikiem. Działa dalej niż zasięg ataku i nie widzi przez ściany. */
public final class Targeting {
    private Targeting() {}

    public static LivingEntity find(Minecraft mc, Config config, float partialTick) {
        Entity camera = mc.getCameraEntity();
        if (camera == null || mc.level == null || mc.player == null) return null;

        Vec3 start = camera.getEyePosition(partialTick);
        Vec3 look = camera.getViewVector(partialTick);
        Vec3 end = start.add(look.scale(config.range));

        HitResult block = mc.level.clip(new ClipContext(
                start, end, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, camera));
        if (block.getType() != HitResult.Type.MISS) end = block.getLocation();

        AABB area = camera.getBoundingBox().expandTowards(look.scale(config.range)).inflate(1.0);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(camera, start, end, area,
                e -> e instanceof LivingEntity
                        && (!config.playersOnly || e instanceof Player)
                        && !e.isSpectator()
                        && !e.isInvisibleTo(mc.player),
                start.distanceToSqr(end));

        return hit != null && hit.getEntity() instanceof LivingEntity living ? living : null;
    }
}
