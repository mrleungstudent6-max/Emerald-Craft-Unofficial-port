package com.hexagram2021.emeraldcraft.common.register;

import com.google.common.collect.ImmutableMap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.List;
import java.util.Map;

/**
 * Since 26.3, compostable chances and cooking fuel burn times are item data components that must be set on the
 * item properties at registration (they were global maps/item tags before).
 */
public final class ECItemDataProperties {
	private ECItemDataProperties() {}

	private static final Map<String, ResourceKey<ContextIntProvider>> COMPOSTABLES = ImmutableMap.<String, ResourceKey<ContextIntProvider>>builder()
			/* 30% */
			.put("chili_seed", ContextIntProviders.COMPOSTABLE_LOW)
			.put("cabbage_seed", ContextIntProviders.COMPOSTABLE_LOW)
			.put("ginkgo_leaves", ContextIntProviders.COMPOSTABLE_LOW)
			.put("ginkgo_sapling", ContextIntProviders.COMPOSTABLE_LOW)
			.put("palm_leaves", ContextIntProviders.COMPOSTABLE_LOW)
			.put("palm_sapling", ContextIntProviders.COMPOSTABLE_LOW)
			.put("peach_leaves", ContextIntProviders.COMPOSTABLE_LOW)
			.put("peach_sapling", ContextIntProviders.COMPOSTABLE_LOW)
			/* 65% */
			.put("chili", ContextIntProviders.COMPOSTABLE_MEDIUM)
			.put("cabbage", ContextIntProviders.COMPOSTABLE_MEDIUM)
			.put("ginkgo_nut", ContextIntProviders.COMPOSTABLE_MEDIUM)
			.put("peach", ContextIntProviders.COMPOSTABLE_MEDIUM)
			.put("wild_chili", ContextIntProviders.COMPOSTABLE_MEDIUM)
			.put("wild_cabbage", ContextIntProviders.COMPOSTABLE_MEDIUM)
			.put("cyan_petunia", ContextIntProviders.COMPOSTABLE_MEDIUM)
			.put("magenta_petunia", ContextIntProviders.COMPOSTABLE_MEDIUM)
			.put("higan_bana", ContextIntProviders.COMPOSTABLE_MEDIUM)
			.put("warped_wart", ContextIntProviders.COMPOSTABLE_MEDIUM)
			.put("purpuraceus_roots", ContextIntProviders.COMPOSTABLE_MEDIUM)
			.put("purpuraceus_fungus", ContextIntProviders.COMPOSTABLE_MEDIUM)
			/* 85% */
			.put("purpuraceus_wart_block", ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH)
			.build();

	private static final List<String> FLAMMABLE_WOODS = List.of("ginkgo", "palm", "peach");

	private static final Map<String, ResourceKey<ContextIntProvider>> WOOD_FUELS = ImmutableMap.<String, ResourceKey<ContextIntProvider>>builder()
			.put("%s_log", ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
			.put("%s_wood", ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
			.put("stripped_%s_log", ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
			.put("stripped_%s_wood", ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
			.put("%s_planks", ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
			.put("%s_stairs", ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
			.put("%s_fence", ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
			.put("%s_fence_gate", ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
			.put("%s_trapdoor", ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
			.put("%s_pressure_plate", ContextIntProviders.COOKING_TIME_WOOD_BLOCKS)
			.put("%s_slab", ContextIntProviders.COOKING_TIME_WOOD_SLABS)
			.put("%s_door", ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE)
			.put("%s_sign", ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE)
			.put("%s_button", ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL)
			.put("%s_sapling", ContextIntProviders.COOKING_TIME_DRY_PLANTS)
			.put("%s_boat", ContextIntProviders.COOKING_TIME_BOATS)
			.put("%s_chest_boat", ContextIntProviders.COOKING_TIME_BOATS)
			.build();

	private static final Map<String, ResourceKey<ContextIntProvider>> FUELS;

	static {
		ImmutableMap.Builder<String, ResourceKey<ContextIntProvider>> builder = ImmutableMap.builder();
		for(String wood: FLAMMABLE_WOODS) {
			WOOD_FUELS.forEach((pattern, fuel) -> builder.put(pattern.formatted(wood), fuel));
		}
		FUELS = builder.build();
	}

	public static Item.Properties apply(String path, Item.Properties props) {
		ResourceKey<ContextIntProvider> compostable = COMPOSTABLES.get(path);
		if(compostable != null) {
			props.compostable(compostable);
		}
		ResourceKey<ContextIntProvider> fuel = FUELS.get(path);
		if(fuel != null) {
			props.cookingFuel(fuel);
		}
		return props;
	}
}
