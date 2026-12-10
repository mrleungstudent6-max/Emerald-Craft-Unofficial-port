package com.hexagram2021.emeraldcraft.common.register;

import com.hexagram2021.emeraldcraft.common.util.triggers.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegisterEvent;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, modid = MODID)
public class ECTriggers {
	public static final PiglinCuteyTrigger PIGLIN_CUTEY = new PiglinCuteyTrigger();
	public static final CuredZombifiedPiglinTrigger CURED_ZOMBIFIED_PIGLIN = new CuredZombifiedPiglinTrigger();
	public static final CuredPhantomTrigger CURED_PHANTOM = new CuredPhantomTrigger();

	/**
	 * Criterion triggers live in a registry ({@link Registries#TRIGGER_TYPE}) since 1.20.5, so they are registered in {@link RegisterEvent}.
	 */
	@SubscribeEvent
	public static void onRegister(RegisterEvent event) {
		event.register(Registries.TRIGGER_TYPE, helper -> {
			helper.register(Identifier.fromNamespaceAndPath(MODID, "saved_piglin_cutey"), PIGLIN_CUTEY);
			helper.register(Identifier.fromNamespaceAndPath(MODID, "cured_zombified_piglin"), CURED_ZOMBIFIED_PIGLIN);
			helper.register(Identifier.fromNamespaceAndPath(MODID, "cured_phantom"), CURED_PHANTOM);
		});
	}

	public static void init() { }
}
