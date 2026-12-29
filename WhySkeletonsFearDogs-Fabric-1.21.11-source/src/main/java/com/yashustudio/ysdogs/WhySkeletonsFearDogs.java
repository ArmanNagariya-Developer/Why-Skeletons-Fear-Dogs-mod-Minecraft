package com.yashustudio.ysdogs;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class WhySkeletonsFearDogs implements ModInitializer {
    private static final double DETECT_RANGE = 14.0;
    private static final double ATTACK_RANGE = 2.8;
    private static final Map<UUID, Long> LAST_HIT = new HashMap<>();

    @Override
    public void onInitialize() {
        ServerTickEvents.END_WORLD_TICK.register(WhySkeletonsFearDogs::tickWorld);
    }

    private static void tickWorld(ServerWorld world) {
        long now = world.getTime();
        Box area = new Box(world.getBottomY(), world.getBottomY(), world.getBottomY(),
                world.getBottomY() + 1, world.getTopY(), world.getTopY());
        // Iterate loaded wolves in the world; each wolf checks nearby living skeletons.
        for (WolfEntity wolf : world.getEntitiesByClass(WolfEntity.class,
                new Box(-30_000_000, world.getBottomY(), -30_000_000,
                        30_000_000, world.getTopY(), 30_000_000), w -> w.isAlive())) {
            Box search = wolf.getBoundingBox().expand(DETECT_RANGE);
            SkeletonEntity skeleton = world.getClosestEntity(
                    world.getEntitiesByClass(SkeletonEntity.class, search,
                            s -> s.isAlive() && !s.isRemoved()),
                    net.minecraft.entity.ai.TargetPredicate.DEFAULT, wolf, wolf.getX(), wolf.getY(), wolf.getZ());
            if (skeleton == null) continue;

            wolf.setTarget(skeleton);
            if (wolf.squaredDistanceTo(skeleton) <= ATTACK_RANGE * ATTACK_RANGE) {
                long previous = LAST_HIT.getOrDefault(wolf.getUuid(), -100L);
                if (now - previous >= 20) {
                    LAST_HIT.put(wolf.getUuid(), now);
                    skeleton.damage(world, world.getDamageSources().mobAttack(wolf), 5.0f);
                    Vec3d p = skeleton.getPos().add(0, 1.0, 0);
                    world.spawnParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 10, .25, .35, .25, .08);
                    world.spawnParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 6, .2, .2, .2, .03);
                    wolf.playSound(net.minecraft.sound.SoundEvents.ENTITY_WOLF_GROWL, 1.0f, 0.75f);
                }
            }
        }
        if (LAST_HIT.size() > 4096) LAST_HIT.clear();
    }
}
