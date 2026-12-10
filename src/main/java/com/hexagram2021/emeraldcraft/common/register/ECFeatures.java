package com.hexagram2021.emeraldcraft.common.register;

import com.hexagram2021.emeraldcraft.common.ECContent;
import com.hexagram2021.emeraldcraft.common.world.features.RawBerylFeature;
import com.hexagram2021.emeraldcraft.common.world.features.VineGrowthFeature;
import com.hexagram2021.emeraldcraft.common.world.features.VolcanicCavesLavaPoolFeature;
import com.hexagram2021.emeraldcraft.common.world.features.ZombieVillagerRoomFeature;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.feature.Feature;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

/**
 * Feature types. Since 26.3 a feature type is the codec of a (configured) {@link Feature}.
 */
public class ECFeatures {
	public static void init(ECContent.RegisterConsumer<MapCodec<? extends Feature>> register) {
		register.accept(Identifier.fromNamespaceAndPath(MODID, "zombie_villager_room"), ZombieVillagerRoomFeature.CODEC);
		register.accept(Identifier.fromNamespaceAndPath(MODID, "volcanic_caves_lava_pool"), VolcanicCavesLavaPoolFeature.CODEC);
		register.accept(Identifier.fromNamespaceAndPath(MODID, "vine_growth"), VineGrowthFeature.CODEC);
		register.accept(Identifier.fromNamespaceAndPath(MODID, "raw_beryl"), RawBerylFeature.CODEC);
	}
}
