package com.hexagram2021.emeraldcraft.common.blocks.plant;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.VegetationBlock;

/**
 * Plain bush block (VegetationBlock is the plain plant base class since 1.21.5).
 */
public class WildCropBlock extends VegetationBlock {
	public static final MapCodec<WildCropBlock> CODEC = simpleCodec(WildCropBlock::new);

	public WildCropBlock(Properties props) {
		super(props);
	}

	@Override
	protected MapCodec<WildCropBlock> codec() {
		return CODEC;
	}
}
