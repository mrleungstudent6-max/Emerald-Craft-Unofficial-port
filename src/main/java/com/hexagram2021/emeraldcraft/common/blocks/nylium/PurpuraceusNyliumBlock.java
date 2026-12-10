package com.hexagram2021.emeraldcraft.common.blocks.nylium;

import com.hexagram2021.emeraldcraft.common.register.ECBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NyliumBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

import static com.hexagram2021.emeraldcraft.common.register.ECConfiguredFeatureKeys.VegetationConfiguredFeatures.PURPURACEUS_SWAMP_VEGETATION_BONEMEAL;

public class PurpuraceusNyliumBlock extends NyliumBlock {

	public PurpuraceusNyliumBlock(Properties props) {
		super(props);
	}


	@Override
	public void performBonemeal(ServerLevel level, RandomSource random, BlockPos blockPos, BlockState blockState, BonemealSource source) {
		BlockState current = level.getBlockState(blockPos);
		BlockPos above = blockPos.above();
		ChunkGenerator chunkgenerator = level.getChunkSource().getGenerator();
		net.minecraft.core.HolderGetter<Feature> registry = level.registryAccess().lookupOrThrow(Registries.FEATURE);
		if (current.is(ECBlocks.Plant.PURPURACEUS_NYLIUM.get())) {
			place(registry, PURPURACEUS_SWAMP_VEGETATION_BONEMEAL, level, chunkgenerator, random, above);
		}

		for(BlockPos mutable : BlockPos.betweenClosed(blockPos.offset(-1, -1, -1), blockPos.offset(1, 1, 1))) {
			BlockState blockstate = level.getBlockState(mutable);
			if (blockstate.is(Blocks.NETHERRACK) && random.nextBoolean()) {
				level.setBlock(mutable, ECBlocks.Plant.PURPURACEUS_NYLIUM.defaultBlockState(), Block.UPDATE_ALL);
			}
		}
	}

	@SuppressWarnings("SameParameterValue")
	private static void place(net.minecraft.core.HolderGetter<Feature> registry, ResourceKey<Feature> feature,
							  ServerLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos blockPos) {
		registry.get(feature).ifPresent(
				holder -> holder.value().place(level, chunkGenerator, random, blockPos)
		);
	}
}
