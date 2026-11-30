package com.example.soulreaper;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.SimpleParticleType;

/** 速度の向きへ飛びながら、膨らんで薄れていく斬撃波。軌跡に残像を残す */
@Environment(EnvType.CLIENT)
public class SlashWaveParticle extends SpriteBillboardParticle {
    private static final float BASE_SCALE = 1.0f;   // 出始めの大きさ
    private static final float GROWTH = 1.4f;       // 飛びながら何倍まで大きくなるか(1+この値)
    private static final float TILT = -0.6f;        // 斜めの傾き(rad)

    private final SpriteProvider spriteProvider;

    protected SlashWaveParticle(ClientWorld world, double x, double y, double z,
                                SpriteProvider spriteProvider,
                                double velocityX, double velocityY, double velocityZ) {
        super(world, x, y, z);
        this.spriteProvider = spriteProvider;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
        this.velocityZ = velocityZ;
        this.gravityStrength = 0.0f;
        this.collidesWithWorld = false;   // 壁をすり抜けて飛ぶ
        this.maxAge = 9;
        this.scale = BASE_SCALE;
        this.angle = TILT;
        this.prevAngle = TILT;
        setSpriteForAge(spriteProvider);
    }

    @Override
    public void tick() {
        super.tick();
        setSpriteForAge(spriteProvider);

        float progress = (float) this.age / (float) this.maxAge;
        this.scale = BASE_SCALE * (1.0f + progress * GROWTH);
        // 後半で徐々に透明に
        this.setAlpha(1.0f - Math.max(0.0f, (progress - 0.5f) * 2.0f));

        // 軌跡: 小さな斬撃線を残像として置いていく
        this.world.addParticle(ModParticles.SLASH, this.x, this.y, this.z,
                TILT, this.scale * 0.6f, 3);
    }

    @Override
    protected int getBrightness(float tint) {
        return 0xF000F0;   // 暗い場所でも光って見える
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider spriteProvider;

        public Factory(SpriteProvider spriteProvider) {
            this.spriteProvider = spriteProvider;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientWorld world,
                                       double x, double y, double z,
                                       double velocityX, double velocityY, double velocityZ) {
            return new SlashWaveParticle(world, x, y, z, spriteProvider, velocityX, velocityY, velocityZ);
        }
    }
}
