package com.workshopcraft.dire.client;

import com.workshopcraft.dire.gas.GasBlock;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
//? if >=26.1 {
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.util.LightCoordsUtil;
//?} else {
/*import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
*///?}

//? if >=26.1 {
public class GasWispParticle extends SingleQuadParticle {
//?} else {
/*public class GasWispParticle extends TextureSheetParticle {
*///?}
    private final float peakAlpha;
    private final boolean plume;
    private final float startSize;

    private GasWispParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites, RandomSource random, boolean plume) {
        //? if >=26.1 {
        super(level, x, y, z, 0.0, 0.0, 0.0, sprites.get(random));
        //?} else {
        /*super(level, x, y, z, 0.0, 0.0, 0.0);
        setSprite(sprites.get(random));
        *///?}
        BlockState state = level.getBlockState(BlockPos.containing(x, y - 0.5, z));
        int lvl = state.getBlock() instanceof GasBlock ? state.getValue(GasBlock.LEVEL) : 1;
        this.xd = (random.nextDouble() - 0.5) * 0.012;
        this.yd = (random.nextDouble() - 0.6) * 0.006;
        this.zd = (random.nextDouble() - 0.5) * 0.012;
        this.friction = 0.97F;
        this.gravity = 0.0F;
        this.hasPhysics = false;
        this.lifetime = 50 + random.nextInt(40);
        this.quadSize = 0.06F + random.nextFloat() * 0.05F + lvl * 0.006F;
        this.roll = this.oRoll = random.nextFloat() * Mth.TWO_PI;
        float shade = 0.85F + random.nextFloat() * 0.15F;
        setColor(0.55F * shade, 0.95F * shade, 0.25F * shade);
        this.peakAlpha = 0.45F + lvl * 0.05F;
        this.alpha = 0.0F;
        this.plume = plume;
        if (plume) {
            // meteor vent: a thick green column that rises and spreads
            this.xd = (random.nextDouble() - 0.5) * 0.02;
            this.yd = 0.06 + random.nextDouble() * 0.05;
            this.zd = (random.nextDouble() - 0.5) * 0.02;
            this.friction = 0.985F;
            this.lifetime = 70 + random.nextInt(50);
            this.quadSize = 0.25F + random.nextFloat() * 0.15F;
            setColor(0.45F * shade, 0.9F * shade, 0.3F * shade);
        }
        this.startSize = this.quadSize;
    }

    @Override
    public void tick() {
        super.tick();
        float t = (float) this.age / this.lifetime;
        this.alpha = this.peakAlpha * Math.min(1.0F, Math.min(t * 5.0F, (1.0F - t) * 2.5F));
        if (plume) {
            this.quadSize = startSize * (1.0F + t * 3.0F);
            this.xd += (this.random.nextDouble() - 0.5) * 0.004;
            this.zd += (this.random.nextDouble() - 0.5) * 0.004;
        }
    }

    //? if >=26.1 {
    @Override
    public int getLightCoords(float a) {
        return LightCoordsUtil.FULL_BRIGHT;
    }

    @Override
    protected SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }
    //?} else {
    /*@Override
    public int getLightColor(float a) {
        return LightTexture.FULL_BRIGHT;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
    *///?}

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        private final boolean plume;

        public Provider(SpriteSet sprites) {
            this(sprites, false);
        }

        private Provider(SpriteSet sprites, boolean plume) {
            this.sprites = sprites;
            this.plume = plume;
        }

        public static Provider plume(SpriteSet sprites) {
            return new Provider(sprites, true);
        }

        //? if >=26.1 {
        @Override
        public Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z,
                                       double xAux, double yAux, double zAux, RandomSource random) {
            return new GasWispParticle(level, x, y, z, sprites, random, plume);
        }
        //?} else {
        /*@Override
        public Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z,
                                       double xAux, double yAux, double zAux) {
            return new GasWispParticle(level, x, y, z, sprites, level.random, plume);
        }
        *///?}
    }
}
