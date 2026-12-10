package com.hexagram2021.emeraldcraft.common.world.features;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Since 26.3 features are configured objects themselves (the former VineGrowthConfiguration is merged in here).
 */
public record VineGrowthFeature(Block placeBlock, int searchRange, HolderSet<Block> canBePlacedOn) implements Feature {
	public static final MapCodec<VineGrowthFeature> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			BuiltInRegistries.BLOCK.byNameCodec().validate(VineGrowthFeature::validateBlock).optionalFieldOf("block", Blocks.VINE).forGetter(VineGrowthFeature::placeBlock),
			Codec.intRange(1, 64).optionalFieldOf("search_range", 10).forGetter(VineGrowthFeature::searchRange),
			RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("can_be_placed_on").forGetter(VineGrowthFeature::canBePlacedOn)
	).apply(instance, VineGrowthFeature::new));

	private static DataResult<Block> validateBlock(Block block) {
		BlockState blockState = block.defaultBlockState();
		if (blockState.hasProperty(PipeBlock.NORTH) && blockState.hasProperty(PipeBlock.SOUTH) &&
				blockState.hasProperty(PipeBlock.EAST) && blockState.hasProperty(PipeBlock.WEST)) {
			return DataResult.success(block);
		}
		return DataResult.error(() -> "Growth block should have north, south, east and west properties.");
	}

	@Override
	public MapCodec<VineGrowthFeature> codec() {
		return CODEC;
	}

	private static List<Direction> horizontalDirections() {
		return Direction.Plane.HORIZONTAL.stream().toList();
	}

	public List<Direction> getShuffledDirectionsExcept(RandomSource random, Direction except) {
		return Util.toShuffledList(horizontalDirections().stream().filter(direction -> direction != except), random);
	}

	public List<Direction> getShuffledDirections(RandomSource random) {
		return Util.toShuffledList(horizontalDirections().stream(), random);
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
		VineGrowthFeature config = this;
		if (isNotAirOrWater(level.getBlockState(origin))) {
			return false;
		}

		List<Direction> list = config.getShuffledDirections(random);
		if (placeGrowthIfPossible(level, origin, level.getBlockState(origin), config, list)) {
			return true;
		}
		BlockPos.MutableBlockPos mutable = origin.mutable();

		for(Direction direction : list) {
			mutable.set(origin);
			List<Direction> list1 = config.getShuffledDirectionsExcept(random, direction.getOpposite());

			for(int i = 0; i < config.searchRange; ++i) {
				mutable.setWithOffset(origin, direction);
				BlockState blockstate = level.getBlockState(mutable);
				if (isNotAirOrWater(blockstate) && !blockstate.is(config.placeBlock)) {
					break;
				}

				if (placeGrowthIfPossible(level, mutable, blockstate, config, list1)) {
					return true;
				}
			}
		}

		return false;
	}

	public static boolean placeGrowthIfPossible(WorldGenLevel level, BlockPos pos, BlockState blockState,
												VineGrowthFeature configuration, List<Direction> directions) {
		BlockPos.MutableBlockPos mutable = pos.mutable();

		for(Direction direction : directions) {
			BlockState blockstate = level.getBlockState(mutable.setWithOffset(pos, direction));
			if (blockstate.is(configuration.canBePlacedOn)) {
				BlockState placement = getStateForPlacement(configuration.placeBlock, blockState, direction);
				if (placement == null) {
					return false;
				}

				level.setBlock(pos, placement, Block.UPDATE_ALL);
				level.getChunk(pos).markPosForPostProcessing(pos);

				return true;
			}
		}

		return false;
	}

	private static boolean isNotAirOrWater(BlockState blockState) {
		return !blockState.isAir() && !blockState.is(Blocks.WATER);
	}

	@Nullable
	private static BlockState getStateForPlacement(Block block, BlockState blockState, Direction direction) {
		BlockState ret = block.defaultBlockState().setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction), Boolean.TRUE);
		if(blockState.is(Blocks.WATER)) {
			if(block.defaultBlockState().hasProperty(BlockStateProperties.WATERLOGGED)) {
				ret = ret.setValue(BlockStateProperties.WATERLOGGED, true);
			} else {
				ret = null;
			}
		}
		return ret;
	}
}
