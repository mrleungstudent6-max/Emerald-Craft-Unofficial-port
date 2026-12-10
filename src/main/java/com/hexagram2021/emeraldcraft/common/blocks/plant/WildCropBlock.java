package com.hexagram2021.emeraldcraft.common.blocks.plant;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.BushBlock;

/**
 * Plain bush block (BushBlock became abstract in 1.20.3+).
 */
public class WildCropBlock extends BushBlock {
	public static final MapCodec<WildCropBlock> CODEC = simpleCodec(WildCropBlock::new);

	public WildCropBlock(Properties props) {
		super(props);
	}

	@Override
	protected MapCodec<WildCropBlock> codec() {
		return CODEC;
	}
}
