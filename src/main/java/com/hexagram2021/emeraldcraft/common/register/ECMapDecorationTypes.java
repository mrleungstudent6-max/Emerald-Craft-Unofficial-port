package com.hexagram2021.emeraldcraft.common.register;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public class ECMapDecorationTypes {
	private static final DeferredRegister<MapDecorationType> REGISTER = DeferredRegister.create(Registries.MAP_DECORATION_TYPE, MODID);

	//Textures: assets/emeraldcraft/textures/map/decorations/<name>.png
	public static final RegistryObject<MapDecorationType> SHELTER = register("shelter", true, 0xa81228, true, false);
	public static final RegistryObject<MapDecorationType> ENTRENCHMENT = register("entrenchment", true, 0xd606d6, true, false);

	@SuppressWarnings("SameParameterValue")
	private static RegistryObject<MapDecorationType> register(String name, boolean showOnItemFrame, int mapColor, boolean explorationMapElement, boolean trackCount) {
		return REGISTER.register(name, () -> new MapDecorationType(ResourceLocation.fromNamespaceAndPath(MODID, name), showOnItemFrame, mapColor, explorationMapElement, trackCount));
	}

	public static Holder<MapDecorationType> holder(RegistryObject<MapDecorationType> type) {
		return type.getHolder().orElseThrow();
	}

	public static void init(IEventBus bus) {
		REGISTER.register(bus);
	}
}
