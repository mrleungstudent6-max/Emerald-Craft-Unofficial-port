package com.hexagram2021.emeraldcraft.common.world.grower;

import com.hexagram2021.emeraldcraft.common.register.ECConfiguredFeatureKeys;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;

public final class GinkgoTreeGrower {
	/**
	 * 1.20.1: random.nextInt(3) == 1 -> tall variant, i.e. 1/3 chance for the secondary tree.
	 */
	public static final TreeGrower INSTANCE = new TreeGrower(
			"ec_ginkgo",
			WeightedList.of(new Weighted<>(ECConfiguredFeatureKeys.TreeConfiguredFeatures.GINKGO, 2), new Weighted<>(ECConfiguredFeatureKeys.TreeConfiguredFeatures.GINKGO_TALL, 1)),
			WeightedList.of(),
			WeightedList.of(),
			ECConfiguredFeatureKeys.TreeConfiguredFeatures.GINKGO
	);

	private GinkgoTreeGrower() {
	}
}
