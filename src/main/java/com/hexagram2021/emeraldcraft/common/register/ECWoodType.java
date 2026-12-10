package com.hexagram2021.emeraldcraft.common.register;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.properties.WoodType;

public class ECWoodType {
	public static final WoodType GINKGO = new WoodType("ec_ginkgo", ECBlockSetTypes.GINKGO);
	public static final WoodType PALM = new WoodType("ec_palm", ECBlockSetTypes.PALM);
	public static final WoodType PEACH = new WoodType("ec_peach", ECBlockSetTypes.PEACH);
	public static final WoodType PURPURACEUS = new WoodType(
			"ec_purpuraceus", ECBlockSetTypes.PURPURACEUS,
			BlockSoundSets.NETHER_WOOD, BlockSoundSets.NETHER_WOOD_HANGING_SIGN,
			SoundEvents.NETHER_WOOD_FENCE_GATE_CLOSE, SoundEvents.NETHER_WOOD_FENCE_GATE_OPEN
	);

	public static void init() {}
}
