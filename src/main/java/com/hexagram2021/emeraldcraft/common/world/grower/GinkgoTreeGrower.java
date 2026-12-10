package com.hexagram2021.emeraldcraft.common.world.grower;

import com.hexagram2021.emeraldcraft.common.register.ECConfiguredFeatureKeys;
import net.minecraft.world.level.block.grower.TreeGrower;

import java.util.Optional;

public final class GinkgoTreeGrower {
	/**
	 * 1.20.1: random.nextInt(3) == 1 -> tall variant, i.e. 1/3 chance for the secondary tree.
	 */
	public static final TreeGrower INSTANCE = new TreeGrower(
			"ec_ginkgo", 1.0F / 3.0F,
			Optional.empty(), Optional.empty(),
			Optional.of(ECConfiguredFeatureKeys.TreeConfiguredFeatures.GINKGO),
			Optional.of(ECConfiguredFeatureKeys.TreeConfiguredFeatures.GINKGO_TALL),
			Optional.empty(), Optional.empty()
	);

	private GinkgoTreeGrower() {
	}
}
