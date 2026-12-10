package com.hexagram2021.emeraldcraft.common.register;

import com.hexagram2021.emeraldcraft.common.ECContent;
import com.hexagram2021.emeraldcraft.common.util.loot_function.DumplingsRandomFillingFunction;
import net.minecraft.resources.Identifier;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public final class ECLootItemFunctions {
	public static final MapCodec<DumplingsRandomFillingFunction> DUMPLINGS_RANDOM_FILLINGS = DumplingsRandomFillingFunction.CODEC;

	public static void init(ECContent.RegisterConsumer<MapCodec<? extends LootItemFunction>> register) {
		register.accept(Identifier.fromNamespaceAndPath(MODID, "dumplings_random_fillings"), DUMPLINGS_RANDOM_FILLINGS);
	}
}
