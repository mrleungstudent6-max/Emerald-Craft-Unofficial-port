package com.hexagram2021.emeraldcraft.common.register;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.properties.BlockSetType;

public class ECBlockSetTypes {
	public static final BlockSetType GINKGO = BlockSetType.DEFAULT_WOOD;
	public static final BlockSetType PALM = BlockSetType.DEFAULT_WOOD;
	public static final BlockSetType PEACH = BlockSetType.DEFAULT_WOOD;
	public static final BlockSetType PURPURACEUS = new BlockSetType(
			true, true, true, BlockSetType.PressurePlateSensitivity.EVERYTHING, BlockSoundSets.NETHER_WOOD,
			SoundEvents.NETHER_WOOD_DOOR_CLOSE, SoundEvents.NETHER_WOOD_DOOR_OPEN,
			SoundEvents.NETHER_WOOD_TRAPDOOR_CLOSE, SoundEvents.NETHER_WOOD_TRAPDOOR_OPEN,
			SoundEvents.NETHER_WOOD_PRESSURE_PLATE_CLICK_OFF, SoundEvents.NETHER_WOOD_PRESSURE_PLATE_CLICK_ON,
			SoundEvents.NETHER_WOOD_BUTTON_CLICK_OFF, SoundEvents.NETHER_WOOD_BUTTON_CLICK_ON
	);

	public static void init() {}
}
