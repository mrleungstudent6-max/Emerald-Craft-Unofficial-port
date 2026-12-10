package com.hexagram2021.emeraldcraft.common.register;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegisterEvent;

import java.util.List;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, modid = MODID)
public final class ECDataComponents {
	/**
	 * Fillings of farci foods (dumplings). It was the NBT tag "emeraldcraft:fillings" (a list of item ids) before 1.20.5.
	 */
	public static final DataComponentType<List<Item>> FILLINGS = DataComponentType.<List<Item>>builder()
			.persistent(BuiltInRegistries.ITEM.byNameCodec().listOf())
			.networkSynchronized(ByteBufCodecs.registry(Registries.ITEM).apply(ByteBufCodecs.list()))
			.cacheEncoding()
			.build();

	private ECDataComponents() {
	}

	@SubscribeEvent
	public static void onRegister(RegisterEvent event) {
		event.register(Registries.DATA_COMPONENT_TYPE, helper -> helper.register(ResourceLocation.fromNamespaceAndPath(MODID, "fillings"), FILLINGS));
	}
}
