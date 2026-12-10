package com.hexagram2021.emeraldcraft.common.register;

import net.minecraft.core.Holder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.event.brewing.BrewingRecipeRegisterEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.FORGE, modid = MODID)
public class ECBrewingRecipes {
	/**
	 * Brewing recipes are registered when {@link BrewingRecipeRegisterEvent} is fired (Forge bus) since 1.20.5.
	 */
	public static void init() {
	}

	@SubscribeEvent
	public static void onRegisterBrewingRecipes(BrewingRecipeRegisterEvent event) {
		PotionBrewing.Builder builder = event.getBuilder();
		addFullRecipe(builder, Potions.WEAKNESS, Potions.LONG_WEAKNESS, null, ECItems.WARPED_WART, ECPotions.HUNGER, ECPotions.LONG_HUNGER, ECPotions.STRONG_HUNGER);
		addFullRecipe(builder, Potions.POISON, Potions.LONG_POISON, Potions.STRONG_POISON, ECItems.WARPED_WART, ECPotions.WITHER, ECPotions.LONG_WITHER, ECPotions.STRONG_WITHER);
		addFullRecipe(builder, Potions.REGENERATION, Potions.LONG_REGENERATION, Potions.STRONG_REGENERATION, ECItems.WARPED_WART, ECPotions.ABSORPTION, ECPotions.LONG_ABSORPTION, ECPotions.STRONG_ABSORPTION);
		addFullRecipeWithoutStronger(builder, Potions.NIGHT_VISION, Potions.LONG_NIGHT_VISION, ECItems.WARPED_WART, ECPotions.BLINDNESS, ECPotions.LONG_BLINDNESS);
		addFullRecipeWithoutLonger(builder, Potions.HEALING, Potions.STRONG_HEALING, ECItems.WARPED_WART, ECPotions.SATURATION, ECPotions.STRONG_SATURATION);
		addFullRecipeWithoutStronger(builder, Potions.AWKWARD, null, Items.GLOW_BERRIES, ECPotions.GLOWING, ECPotions.LONG_GLOWING);
	}

	@SuppressWarnings("SameParameterValue")
	private static void addFullRecipe(PotionBrewing.Builder builder, Holder<Potion> input, @Nullable Holder<Potion> input_longer, @Nullable Holder<Potion> input_stronger, ItemLike add, Potion origin, Potion longer, Potion stronger) {
		addRecipe(builder, input, add, origin);
		if(input_longer != null) {
			addRecipe(builder, input_longer, add, longer);
		}
		if(input_stronger != null) {
			addRecipe(builder, input_stronger, add, stronger);
		}
		addProlongRecipe(builder, origin, longer);
		addStrengthenRecipe(builder, origin, stronger);
	}

	@SuppressWarnings("SameParameterValue")
	private static void addFullRecipeWithoutStronger(PotionBrewing.Builder builder, Holder<Potion> input, @Nullable Holder<Potion> input_longer, ItemLike add, Potion origin, Potion longer) {
		addRecipe(builder, input, add, origin);
		if(input_longer != null) {
			addRecipe(builder, input_longer, add, longer);
		}
		addProlongRecipe(builder, origin, longer);
	}

	@SuppressWarnings("SameParameterValue")
	private static void addFullRecipeWithoutLonger(PotionBrewing.Builder builder, Holder<Potion> input, @Nullable Holder<Potion> input_stronger, ItemLike add, Potion origin, Potion stronger) {
		addRecipe(builder, input, add, origin);
		if(input_stronger != null) {
			addRecipe(builder, input_stronger, add, stronger);
		}
		addStrengthenRecipe(builder, origin, stronger);
	}

	private static void addProlongRecipe(PotionBrewing.Builder builder, Potion origin, Potion longer) {
		addRecipe(builder, origin, Items.REDSTONE, longer);
	}

	private static void addStrengthenRecipe(PotionBrewing.Builder builder, Potion origin, Potion stronger) {
		addRecipe(builder, origin, Items.GLOWSTONE_DUST, stronger);
	}

	private static void addRecipe(PotionBrewing.Builder builder, Potion input, ItemLike add, Potion output) {
		addRecipe(builder, ECPotions.holder(input), add, output);
	}

	private static void addRecipe(PotionBrewing.Builder builder, Holder<Potion> input, ItemLike add, Potion output) {
		// Works for all the potion containers (potion, splash potion and lingering potion), and keeps the container.
		builder.addMix(input, add.asItem(), ECPotions.holder(output));
	}
}
