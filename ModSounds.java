package com.example.soulreaper;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class ModSounds {
    /** 即死成功時の音(assets/soulreaper/sounds/kill.ogg) */
    public static final SoundEvent KILL = register("kill");

    private static SoundEvent register(String name) {
        Identifier id = Identifier.of(SoulReaperMod.MOD_ID, name);
        return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
    }

    public static void register() {
        // クラスを読み込ませて登録するだけ
    }
}
