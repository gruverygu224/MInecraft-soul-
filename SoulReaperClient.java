package com.example.soulreaper;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.gui.screen.ingame.HandledScreens;

public class SoulReaperClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HandledScreens.register(ModScreenHandlers.SOUL_REAPER, SoulReaperScreen::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.SLASH, SlashParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.KILL_SLASH, SlashParticle.KillFactory::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.SLASH_WAVE, SlashWaveParticle.Factory::new);
    }
}
