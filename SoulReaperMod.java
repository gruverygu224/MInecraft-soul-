package com.example.soulreaper;

import net.fabricmc.api.ModInitializer;

public class SoulReaperMod implements ModInitializer {
    public static final String MOD_ID = "soulreaper";

    @Override
    public void onInitialize() {
        ModComponents.register();
        ServerScheduler.register();
        ModSounds.register();
        ModParticles.register();
        ModItems.register();
        ModScreenHandlers.register();
        SoulDrops.register();
    }
}
