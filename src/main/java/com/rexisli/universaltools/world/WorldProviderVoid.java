package com.rexisli.universaltools.world;

import com.rexisli.universaltools.ModDimensions;
import net.minecraft.init.Biomes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.DimensionType;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.BiomeProviderSingle;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class WorldProviderVoid extends WorldProvider {

    @Override
    public void init() {
        this.biomeProvider = new BiomeProviderSingle(Biomes.PLAINS);
    }

    @Override
    public DimensionType getDimensionType() {
        return ModDimensions.dimensionType;
    }

    @Override
    public IChunkGenerator createChunkGenerator() {
        return new FlatChunkGenerator(this.world);
    }

    @Override
    public boolean canDropChunk(int x, int z) {
        return true;
    }

    @Override
    public String getSaveFolder() {
        return "DIM_UNIVERSAL_FLAT";
    }

    @Override
    public int getRespawnDimension(net.minecraft.entity.player.EntityPlayerMP player) {
        return 0;
    }

    @Override
    public boolean isSurfaceWorld() {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean doesXZShowFog(int x, int z) {
        return false;
    }

    @Override
    public int getAverageGroundLevel() {
        return 70;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Vec3d getFogColor(float celestialAngle, float partialTicks) {
        return new Vec3d(0.68, 0.85, 0.98);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getSunBrightness(float par1) {
        return 1.0F;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getStarBrightness(float par1) {
        return 0.0F;
    }

    @Override
    public BlockPos getSpawnPoint() {
        return ModDimensions.SPAWN_POS;
    }

    @Override
    public boolean canRespawnHere() {
        return false;
    }
}
