package com.example.soulreaper;

import net.minecraft.component.ComponentType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModComponents {
    /** 魂アイテムに付く「元のMobの種類ID」(例: minecraft:zombie) */
    public static final ComponentType<Identifier> SOUL_MOB = Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            Identifier.of(SoulReaperMod.MOD_ID, "soul_mob"),
            ComponentType.<Identifier>builder()
                    .codec(Identifier.CODEC)
                    .packetCodec(Identifier.PACKET_CODEC)
                    .build());

    public static void register() {
        // クラスを読み込ませて登録するだけ
    }
}
