package com.hexagram2021.emeraldcraft.common.register;

import com.hexagram2021.emeraldcraft.common.dispenser.ECBoatDispenseBehavior;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public class ECDispenseBehaviorTypes {
	private static final DeferredRegister<MapCodec<? extends DispenseBehavior>> REGISTER = DeferredRegister.create(Registries.DISPENSE_BEHAVIOR_TYPE, MODID);

	public static final RegistryObject<MapCodec<ECBoatDispenseBehavior>> PLACE_BOAT = REGISTER.register(
			"place_boat", () -> ECBoatDispenseBehavior.MAP_CODEC
	);

	public static void init(BusGroup bus) {
		REGISTER.register(bus);
	}
}
