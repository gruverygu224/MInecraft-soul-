package com.example.soulreaper;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public class SoulDrops {
    /** ドロップ率 (1.0 = 100%)。バランス調整はここを変える */
    public static final float DROP_CHANCE = 1.0f;

    public static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            // Mob(敵・動物・村人など)のみ。プレイヤーは対象外
            if (!(entity instanceof MobEntity)) return;
            // プレイヤーに倒された場合のみ
            if (!(source.getAttacker() instanceof ServerPlayerEntity)) return;
            if (!(entity.getWorld() instanceof ServerWorld world)) return;
            if (world.random.nextFloat() >= DROP_CHANCE) return;

            entity.dropStack(world, SoulItem.create(entity.getType()));
        });
    }
}
