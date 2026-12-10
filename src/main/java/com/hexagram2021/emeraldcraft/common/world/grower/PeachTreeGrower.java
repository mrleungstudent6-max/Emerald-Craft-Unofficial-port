package com.hexagram2021.emeraldcraft.common.world.grower;

import com.hexagram2021.emeraldcraft.common.register.ECConfiguredFeatureKeys;
import net.minecraft.world.level.block.grower.TreeGrower;

import java.util.Optional;

public final class PeachTreeGrower {
	public static final TreeGrower INSTANCE = new TreeGrower(
			"ec_peach", 0.0F,
			Optional.empty(), Optional.empty(),
			Optional.of(ECConfiguredFeatureKeys.TreeConfiguredFeatures.PEACH),
			Optional.empty(),
			Optional.of(ECConfiguredFeatureKeys.TreeConfiguredFeatures.PEACH_BEES),
			Optional.empty()
	);

	private PeachTreeGrower() {
	}
}
