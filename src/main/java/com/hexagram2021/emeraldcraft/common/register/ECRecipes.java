package com.hexagram2021.emeraldcraft.common.register;

import com.hexagram2021.emeraldcraft.common.crafting.*;
import com.hexagram2021.emeraldcraft.common.crafting.display.RabbleFurnaceRecipeDisplay;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public class ECRecipes {
	/**
	 * Forge 61 does not support extending {@link RecipeBookType} (RecipeBookSettings#register throws), so the glass kiln
	 * and the rabble furnace share the open/filter settings of the vanilla furnace recipe book.
	 */
	public static final RecipeBookType GLASS_KILN = RecipeBookType.FURNACE;
	public static final RecipeBookType RABBLE_FURNACE = RecipeBookType.FURNACE;

	private static final DeferredRegister<RecipeType<?>> REGISTER = DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, MODID);

	public static final RegistryObject<RecipeType<CarpentryTableRecipe>> CARPENTRY_TABLE_TYPE = register("carpentry");
	public static final RegistryObject<RecipeType<GlassKilnRecipe>> GLASS_KILN_TYPE = register("glass_kiln");
	public static final RegistryObject<RecipeType<MineralTableRecipe>> MINERAL_TABLE_TYPE = register("mineral_table");
	public static final RegistryObject<RecipeType<IceMakerRecipe>> ICE_MAKER_TYPE = register("ice_maker");
	public static final RegistryObject<RecipeType<MelterRecipe>> MELTER_TYPE = register("melter");
	public static final RegistryObject<RecipeType<RabbleFurnaceRecipe>> RABBLE_FURNACE_TYPE = register("rabble_furnace");
	public static final RegistryObject<RecipeType<MeatGrinderRecipe>> MEAT_GRINDER_TYPE = register("meat_grinder");
	public static final RegistryObject<RecipeType<CookstoveRecipe>> COOKSTOVE_TYPE = register("cookstove");
	public static final RegistryObject<RecipeType<SuspiciousStewCookstoveRecipe>> SUSPICIOUS_STEW_COOKSTOVE_TYPE = register("suspicious_stew_cookstove");
	public static final RegistryObject<RecipeType<CookedDumplingCookstoveRecipe>> COOKED_DUMPLING_COOKSTOVE_TYPE = register("cooked_dumpling_cookstove");
	public static final RegistryObject<RecipeType<TradeShadowRecipe>> TRADE_SHADOW_TYPE = register("trade_shadow");

	/**
	 * Recipe book categories (a registry since 1.21.2). The first five are shown as tabs in the glass kiln and
	 * rabble furnace recipe books; the others only exist because every recipe has to name a category.
	 */
	private static final DeferredRegister<RecipeBookCategory> CATEGORY_REGISTER = DeferredRegister.create(Registries.RECIPE_BOOK_CATEGORY, MODID);

	public static final RegistryObject<RecipeBookCategory> GLASS_KILN_SAND = CATEGORY_REGISTER.register("glass_kiln_sand", RecipeBookCategory::new);
	public static final RegistryObject<RecipeBookCategory> GLASS_KILN_CLAY = CATEGORY_REGISTER.register("glass_kiln_clay", RecipeBookCategory::new);
	public static final RegistryObject<RecipeBookCategory> GLASS_KILN_TERRACOTTA = CATEGORY_REGISTER.register("glass_kiln_terracotta", RecipeBookCategory::new);
	public static final RegistryObject<RecipeBookCategory> RABBLE_FURNACE_RESIN = CATEGORY_REGISTER.register("rabble_furnace_resin", RecipeBookCategory::new);
	public static final RegistryObject<RecipeBookCategory> RABBLE_FURNACE_PAPER = CATEGORY_REGISTER.register("rabble_furnace_paper", RecipeBookCategory::new);
	public static final RegistryObject<RecipeBookCategory> CARPENTRY_TABLE_CATEGORY = CATEGORY_REGISTER.register("carpentry", RecipeBookCategory::new);
	public static final RegistryObject<RecipeBookCategory> MINERAL_TABLE_CATEGORY = CATEGORY_REGISTER.register("mineral_table", RecipeBookCategory::new);
	public static final RegistryObject<RecipeBookCategory> ICE_MAKER_CATEGORY = CATEGORY_REGISTER.register("ice_maker", RecipeBookCategory::new);
	public static final RegistryObject<RecipeBookCategory> MELTER_CATEGORY = CATEGORY_REGISTER.register("melter", RecipeBookCategory::new);
	public static final RegistryObject<RecipeBookCategory> MEAT_GRINDER_CATEGORY = CATEGORY_REGISTER.register("meat_grinder", RecipeBookCategory::new);
	public static final RegistryObject<RecipeBookCategory> COOKSTOVE_CATEGORY = CATEGORY_REGISTER.register("cookstove", RecipeBookCategory::new);
	public static final RegistryObject<RecipeBookCategory> TRADE_SHADOW_CATEGORY = CATEGORY_REGISTER.register("trade_shadow", RecipeBookCategory::new);

	private static final DeferredRegister<RecipeDisplay.Type<?>> DISPLAY_REGISTER = DeferredRegister.create(Registries.RECIPE_DISPLAY, MODID);

	public static final RegistryObject<RecipeDisplay.Type<RabbleFurnaceRecipeDisplay>> RABBLE_FURNACE_DISPLAY = DISPLAY_REGISTER.register(
			"rabble_furnace", () -> RabbleFurnaceRecipeDisplay.TYPE
	);

	public static void init(BusGroup bus) {
		REGISTER.register(bus);
		CATEGORY_REGISTER.register(bus);
		DISPLAY_REGISTER.register(bus);
	}

	private static <T extends Recipe<?>> RegistryObject<RecipeType<T>> register(String name) {
		return REGISTER.register(name, () -> new RecipeType<>() {
			@Override
			public String toString() {
				return Identifier.fromNamespaceAndPath(MODID, name).toString();
			}
		});
	}
}
