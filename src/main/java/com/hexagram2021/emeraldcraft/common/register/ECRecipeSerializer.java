package com.hexagram2021.emeraldcraft.common.register;

import com.hexagram2021.emeraldcraft.common.crafting.*;
import com.hexagram2021.emeraldcraft.common.crafting.serializer.*;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public class ECRecipeSerializer {
	public static final DeferredRegister<RecipeSerializer<?>> REGISTER = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, MODID);

	public static final RegistryObject<RecipeSerializer<CarpentryTableRecipe>> CARPENTRY_SERIALIZER = REGISTER.register(
			"carpentry", () -> new CarpentryTableRecipeSerializer<>(CarpentryTableRecipe::new).toSerializer()
	);
	public static final RegistryObject<RecipeSerializer<GlassKilnRecipe>> GLASS_KILN_SERIALIZER = REGISTER.register(
			"glass_kiln", () -> new GlassKilnRecipeSerializer<>(GlassKilnRecipe::new, 100).toSerializer()
	);
	public static final RegistryObject<RecipeSerializer<MineralTableRecipe>> MINERAL_TABLE_SERIALIZER = REGISTER.register(
			"mineral_table", () -> new MineralTableRecipeSerializer<>(MineralTableRecipe::new, MineralTableRecipe.BURN_TIME).toSerializer()
	);
	public static final RegistryObject<RecipeSerializer<IceMakerRecipe>> ICE_MAKER_SERIALIZER = REGISTER.register(
			"ice_maker", () -> new IceMakerRecipeSerializer<>(IceMakerRecipe::new, IceMakerRecipe.FREEZING_TIME).toSerializer()
	);
	public static final RegistryObject<RecipeSerializer<MelterRecipe>> MELTER_SERIALIZER = REGISTER.register(
			"melter", () -> new MelterRecipeSerializer<>(MelterRecipe::new, MelterRecipe.MELTING_TIME).toSerializer()
	);
	public static final RegistryObject<RecipeSerializer<RabbleFurnaceRecipe>> RABBLE_FURNACE_SERIALIZER = REGISTER.register(
			"rabble_furnace", () -> new RabbleFurnaceRecipeSerializer<>(RabbleFurnaceRecipe::new, RabbleFurnaceRecipe.RABBLING_TIME).toSerializer()
	);
	public static final RegistryObject<RecipeSerializer<MeatGrinderRecipe>> MEAT_GRINDER_SERIALIZER = REGISTER.register(
			"meat_grinder", () -> new MeatGrinderRecipeSerializer<>(MeatGrinderRecipe::new, MeatGrinderRecipe.GRIND_TIME).toSerializer()
	);
	public static final RegistryObject<RecipeSerializer<CookstoveRecipe>> COOKSTOVE_SERIALIZER = REGISTER.register(
			"cookstove", () -> new CookstoveRecipeSerializer<>(CookstoveRecipe::new, CookstoveRecipe.COOK_TIME).toSerializer()
	);
	public static final RegistryObject<RecipeSerializer<SuspiciousStewCookstoveRecipe>> SUSPICIOUS_STEW_COOKSTOVE_SERIALIZER = REGISTER.register(
			"suspicious_stew_cookstove", () -> new SuspiciousStewCookstoveRecipeSerializer<>(SuspiciousStewCookstoveRecipe::new, SuspiciousStewCookstoveRecipe.COOK_TIME).toSerializer()
	);
	public static final RegistryObject<RecipeSerializer<CookedDumplingCookstoveRecipe>> COOKED_DUMPLING_COOKSTOVE_SERIALIZER = REGISTER.register(
			"cooked_dumpling_cookstove", () -> new CookedDumplingCookstoveRecipeSerializer<>(CookedDumplingCookstoveRecipe::new, CookedDumplingCookstoveRecipe.COOK_TIME).toSerializer()
	);
	public static final RegistryObject<RecipeSerializer<DumplingRecipe>> CRAFTING_DUMPLING_SERIALIZER = REGISTER.register(
			"crafting_dumpling", () -> DumplingRecipe.SERIALIZER
	);
	public static final RegistryObject<RecipeSerializer<TradeShadowRecipe>> TRADE_SHADOW_SERIALIZER = REGISTER.register(
			"trade_shadow", () -> new TradeShadowRecipeSerializer<>(TradeShadowRecipe::new).toSerializer()
	);

	public static void init(BusGroup bus) {
		REGISTER.register(bus);
	}
}
