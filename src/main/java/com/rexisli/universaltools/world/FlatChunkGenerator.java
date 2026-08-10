package com.rexisli.universaltools.world;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.IChunkGenerator;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class FlatChunkGenerator implements IChunkGenerator {

    private final World world;

    private static final IBlockState WHITE_CONCRETE = Blocks.CONCRETE.getDefaultState();
    private static final IBlockState LIGHT_BLUE_CONCRETE = Blocks.CONCRETE.getStateFromMeta(3);
    private static final IBlockState BLACK_CONCRETE = Blocks.CONCRETE.getStateFromMeta(15);
    private static final IBlockState YELLOW_CONCRETE = Blocks.CONCRETE.getStateFromMeta(4);

    public FlatChunkGenerator(World world) {
        this.world = world;
    }

    @Override
    public Chunk generateChunk(int chunkX, int chunkZ) {
        ChunkPrimer primer = new ChunkPrimer();

        boolean isRoadX = (Math.floorMod(chunkX, 4) == 3);
        boolean isRoadZ = (Math.floorMod(chunkZ, 4) == 3);

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                IBlockState block = getBlock(isRoadX, isRoadZ, x, z, chunkX, chunkZ);
                primer.setBlockState(x, 0, z, block);
                primer.setBlockState(x, 1, z, block);
                primer.setBlockState(x, 48, z, block);
                primer.setBlockState(x, 49, z, block);
                primer.setBlockState(x, 68, z, block);
                primer.setBlockState(x, 69, z, block);
            }
        }

        Chunk chunk = new Chunk(world, primer, chunkX, chunkZ);

        byte biomeId = (byte) Biome.getIdForBiome(net.minecraft.init.Biomes.PLAINS);
        byte[] biomes = chunk.getBiomeArray();
        for (int i = 0; i < biomes.length; i++) {
            biomes[i] = biomeId;
        }

        chunk.generateSkylightMap();
        return chunk;
    }

    private IBlockState getBlock(boolean roadX, boolean roadZ, int localX, int localZ, int chunkX, int chunkZ) {
        if (roadX && roadZ) {
            return BLACK_CONCRETE;
        }
        if (roadX || roadZ) {
            if (roadX && (localX == 7 || localX == 8) && localZ % 2 == 0) {
                return YELLOW_CONCRETE;
            }
            if (roadZ && (localZ == 7 || localZ == 8) && localX % 2 == 0) {
                return YELLOW_CONCRETE;
            }
            return BLACK_CONCRETE;
        }
        return (localX == 0 || localX == 15 || localZ == 0 || localZ == 15) ? LIGHT_BLUE_CONCRETE : WHITE_CONCRETE;
    }

    @Override
    public void populate(int x, int z) {
    }

    @Override
    public boolean generateStructures(Chunk chunk, int x, int z) {
        return false;
    }

    @Override
    public List<Biome.SpawnListEntry> getPossibleCreatures(EnumCreatureType creatureType, BlockPos pos) {
        return Collections.emptyList();
    }

    @Nullable
    @Override
    public BlockPos getNearestStructurePos(World worldIn, String structureName, BlockPos pos, boolean findUnexplored) {
        return null;
    }

    @Override
    public void recreateStructures(Chunk chunk, int x, int z) {
    }

    @Override
    public boolean isInsideStructure(World worldIn, String structureName, BlockPos pos) {
        return false;
    }
}
