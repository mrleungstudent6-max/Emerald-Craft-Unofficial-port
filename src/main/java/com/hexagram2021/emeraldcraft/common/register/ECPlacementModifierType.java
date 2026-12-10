package com.hexagram2021.emeraldcraft.common.register;

import com.hexagram2021.emeraldcraft.common.util.placement_modifiers.AboveHeightmapFilter;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public class ECPlacementModifierType {
	public static final DeferredRegister<MapCodec<? extends PlacementModifier>> REGISTER = DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, MODID);

	public static final RegistryObject<MapCodec<AboveHeightmapFilter>> ABOVE_HEIGHTMAP_FILTER = REGISTER.register(
			"above_heightmap_filter", () -> AboveHeightmapFilter.CODEC
	);

	public static void init(BusGroup bus) {
		REGISTER.register(bus);
	}
}
