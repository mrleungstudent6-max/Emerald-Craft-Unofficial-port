package com.hexagram2021.emeraldcraft.common.world.grower;

import com.hexagram2021.emeraldcraft.common.register.ECConfiguredFeatureKeys;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;

public final class PeachTreeGrower {
	public static final TreeGrower INSTANCE = new TreeGrower(
			"ec_peach",
			WeightedList.of(ECConfiguredFeatureKeys.TreeConfiguredFeatures.PEACH),
			WeightedList.of(),
			WeightedList.of(ECConfiguredFeatureKeys.TreeConfiguredFeatures.PEACH_BEES),
			ECConfiguredFeatureKeys.TreeConfiguredFeatures.PEACH
	);

	private PeachTreeGrower() {
	}
}
