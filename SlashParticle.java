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

/** コマ画像をアニメーションして消える、黒い斬撃線 */
@Environment(EnvType.CLIENT)
public class SlashParticle extends SpriteBillboardParticle {
    private final SpriteProvider spriteProvider;

    protected SlashParticle(ClientWorld world, double x, double y, double z,
                            SpriteProvider spriteProvider, float angle, float scale, int maxAge) {
        super(world, x, y, z);
        this.spriteProvider = spriteProvider;
        // Particle の初期化でランダムな速度が付くので、その場に止める
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.gravityStrength = 0.0f;
        this.collidesWithWorld = false;
        this.maxAge = Math.max(maxAge, 2);
        this.scale = scale;
        this.angle = angle;
        this.prevAngle = angle;
        setSpriteForAge(spriteProvider);
    }

    @Override
    public void tick() {
        super.tick();
        setSpriteForAge(spriteProvider);
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }

    /** 通常ヒット用: 速度として届いた (向き, 大きさ, 表示tick) を使う */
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
            return new SlashParticle(world, x, y, z, spriteProvider,
                    (float) velocityX, (float) velocityY, (int) Math.round(velocityZ));
        }
    }

    /** 即死成功用: 大きな斜め線(固定サイズ・ほぼ固定の向き) */
    @Environment(EnvType.CLIENT)
    public static class KillFactory implements ParticleFactory<SimpleParticleType> {
        public static final float SCALE = 2.6f;   // 大きさ(ブロック単位)
        public static final int LIFE = 10;        // 表示tick

        private final SpriteProvider spriteProvider;

        public KillFactory(SpriteProvider spriteProvider) {
            this.spriteProvider = spriteProvider;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientWorld world,
                                       double x, double y, double z,
                                       double velocityX, double velocityY, double velocityZ) {
            float tilt = (world.random.nextFloat() - 0.5f) * 0.2f;
            return new SlashParticle(world, x, y, z, spriteProvider, tilt, SCALE, LIFE);
        }
    }
}
