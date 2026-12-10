package com.hexagram2021.emeraldcraft.common.fluids;

import net.minecraft.server.level.ServerLevel;
import com.hexagram2021.emeraldcraft.common.register.ECFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.fluids.FluidType;

/**
 * Since 26.4, a flowing fluid is a single fluid whose states carry the source/level information (there are no
 * separate source and flowing fluids anymore).
 */
public class ECFluid extends FlowingFluid {
	private final ECFluids.FluidEntry<ECFluid> fluidEntry;
	private final TagKey<Fluid> fluidTag;

	public ECFluid(Fluid.Properties properties, ECFluids.FluidEntry<ECFluid> fluidEntry, TagKey<Fluid> fluidTag) {
		super(properties);
		this.fluidEntry = fluidEntry;
		this.fluidTag = fluidTag;
	}

	@Override
	public void animateTick(Level level, BlockPos blockPos, FluidState fluidState, RandomSource random) {
		if (!fluidState.isSource() && !fluidState.isFalling()) {
			if (random.nextInt(64) == 0) {
				level.playLocalSound((double)blockPos.getX() + 0.5D, (double)blockPos.getY() + 0.5D, (double)blockPos.getZ() + 0.5D, SoundEvents.WATER_AMBIENT, SoundSource.BLOCKS, random.nextFloat() * 0.25F + 0.75F, random.nextFloat() + 0.5F, false);
			}
		} else if (random.nextInt(10) == 0) {
			level.addParticle(ParticleTypes.UNDERWATER, (double)blockPos.getX() + random.nextDouble(), (double)blockPos.getY() + random.nextDouble(), (double)blockPos.getZ() + random.nextDouble(), 0.0D, 0.0D, 0.0D);
		}
	}

	@Override
	protected boolean canConvertToSource(ServerLevel level) {
		return false;
	}

	@Override
	protected void beforeDestroyingBlock(LevelAccessor level, BlockPos blockPos, BlockState blockState) {
		BlockEntity blockentity = blockState.hasBlockEntity() ? level.getBlockEntity(blockPos) : null;
		Block.dropResources(blockState, level, blockPos, blockentity);
	}

	@Override
	public FluidType getFluidType() {
		return this.fluidEntry.type().get();
	}

	@Override
	protected int getSlopeFindDistance(LevelReader level) {
		return 4;
	}

	@Override
	protected int getDropOff(LevelReader level) {
		return 1;
	}

	@Override
	protected boolean canBeReplacedWith(FluidState fluidState, BlockGetter level, BlockPos blockPos, FluidState other, Direction direction) {
		return direction == Direction.DOWN && !other.is(this.fluidTag);
	}

	@Override
	public int getTickDelay(LevelReader level) {
		return 10;
	}

	@Override
	protected BlockState createLegacyBlock(FluidState fluidState) {
		return Blocks.AIR.defaultBlockState();
	}
}
