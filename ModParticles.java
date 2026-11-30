package com.example.soulreaper;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModParticles {
    /** 通常ヒット用の黒い斬撃線(向き・大きさ・長さは発生時に指定) */
    public static final SimpleParticleType SLASH = register("slash");

    /** 即死成功時の大きな斜め線 */
    public static final SimpleParticleType KILL_SLASH = register("kill_slash");

    /** 即死成功時に前方へ飛んでいく斬撃波 */
    public static final SimpleParticleType SLASH_WAVE = register("slash_wave");

    private static SimpleParticleType register(String name) {
        return Registry.register(Registries.PARTICLE_TYPE,
                Identifier.of(SoulReaperMod.MOD_ID, name), FabricParticleTypes.simple());
    }

    public static void register() {
        // クラスを読み込ませて登録するだけ
    }
}
