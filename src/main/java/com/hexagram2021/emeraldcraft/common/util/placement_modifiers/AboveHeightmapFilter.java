package com.hexagram2021.emeraldcraft.common.util.placement_modifiers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;

public record AboveHeightmapFilter(Heightmap.Types heightmap) implements PlacementFilter {
	public static final MapCodec<AboveHeightmapFilter> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
			Heightmap.Types.CODEC.fieldOf("above_type").forGetter(AboveHeightmapFilter::heightmap)
	).apply(builder, AboveHeightmapFilter::new));

	@Override
	public boolean shouldPlace(PlacementContext placementContext, RandomSource random, BlockPos blockPos) {
		return blockPos.getY() >= placementContext.getHeight(this.heightmap, blockPos.getX(), blockPos.getZ());
	}

	@Override
	public MapCodec<AboveHeightmapFilter> codec() {
		return CODEC;
	}
}
