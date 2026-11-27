package com.lord.mythical_creatures_port.world;

import com.lord.mythical_creatures_port.init.Content;
import com.lord.mythical_creatures_port.config.PortConfig;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraftforge.fml.common.IWorldGenerator;
import java.util.Random;

public final class OreGeneration implements IWorldGenerator {
    @Override public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator generator, IChunkProvider provider) {
        int x = chunkX * 16, z = chunkZ * 16;
        switch (world.provider.getDimension()) {
            case -1:
                if (!PortConfig.netherOres) break;
                veins(world, random, x, z, "bone_ore", Blocks.NETHERRACK, 15 + random.nextInt(10), 3, 10, 117, 13, 108);
                veins(world, random, x, z, "phoenix_block", Blocks.SOUL_SAND, 1 + random.nextInt(2), 1, 10, 117, 13, 108);
                break;
            case 0:
                if (!PortConfig.overworldOres) break;
                random.nextInt(20);
                veins(world, random, x, z, "crystal_ore", Blocks.STONE, 4 + random.nextInt(5), 6, 4, 35, 10, 128);
                veins(world, random, x, z, "robot_block", Blocks.STONE, 8 + random.nextInt(10), 4, 20, 52, 10, 128);
                veins(world, random, x, z, "glow_bone", Blocks.STONE, 6 + random.nextInt(7), 6, 1, 35, 10, 128);
                break;
            case 1:
                if (!PortConfig.endOres) break;
                veins(world, random, x, z, "twilicorn_block", Blocks.END_STONE, 1 + random.nextInt(2), 1, 10, 117, 13, 108);
                break;
            default: break;
        }
    }

    private static void veins(World world, Random random, int x, int z, String name, Block replace, int attempts, int size, int min, int max, int spread, int height) {
        WorldGenMinable gen = new WorldGenMinable(Content.BLOCKS.get(name).getDefaultState(), size, state -> state != null && state.getBlock() == replace);
        for (int i = 0; i < attempts; i++) {
            int px = x + 3 + random.nextInt(spread);
            int y = random.nextInt(height) + (height == 108 ? 10 : 0);
            int pz = z + 3 + random.nextInt(spread);
            if (y >= min && y <= max) gen.generate(world, random, new BlockPos(px, y, pz));
        }
    }
}
