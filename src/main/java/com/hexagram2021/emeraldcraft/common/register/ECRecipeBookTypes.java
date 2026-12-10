package com.hexagram2021.emeraldcraft.common.register;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RecipesUpdatedEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

/**
 * Client side of the recipe books of the glass kiln and the rabble furnace.
 * <p>
 * Since 1.21.2 the categories of recipes are registry entries (see {@link ECRecipes}) and the tabs of a recipe book
 * are given to its component. Forge 54 no longer has {@code RegisterRecipeBookCategoriesEvent}.
 */
@Mod.EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
public class ECRecipeBookTypes {
	public static final SearchCategory GLASS_KILN_SEARCH = new SearchCategory("glass_kiln", List.of(ECRecipes.GLASS_KILN_SAND, ECRecipes.GLASS_KILN_CLAY, ECRecipes.GLASS_KILN_TERRACOTTA));
	public static final SearchCategory RABBLE_FURNACE_SEARCH = new SearchCategory("rabble_furnace", List.of(ECRecipes.RABBLE_FURNACE_RESIN, ECRecipes.RABBLE_FURNACE_PAPER));

	private static final List<SearchCategory> SEARCH_CATEGORIES = List.of(GLASS_KILN_SEARCH, RABBLE_FURNACE_SEARCH);

	public static List<RecipeBookComponent.TabInfo> glassKilnTabs() {
		return List.of(
				new RecipeBookComponent.TabInfo(new ItemStack(Items.COMPASS), Optional.empty(), GLASS_KILN_SEARCH, Component.translatable("gui.recipebook.tab.all")),
				new RecipeBookComponent.TabInfo(Items.SAND, ECRecipes.GLASS_KILN_SAND.get()),
				new RecipeBookComponent.TabInfo(Items.CLAY, ECRecipes.GLASS_KILN_CLAY.get()),
				new RecipeBookComponent.TabInfo(Items.GLAZED_TERRACOTTA.cyan(), Items.GLAZED_TERRACOTTA.magenta(), ECRecipes.GLASS_KILN_TERRACOTTA.get())
		);
	}

	public static List<RecipeBookComponent.TabInfo> rabbleFurnaceTabs() {
		return List.of(
				new RecipeBookComponent.TabInfo(new ItemStack(Items.COMPASS), Optional.empty(), RABBLE_FURNACE_SEARCH, Component.translatable("gui.recipebook.tab.all")),
				new RecipeBookComponent.TabInfo(ECBlocks.Decoration.RESIN_BLOCK.asItem(), ECRecipes.RABBLE_FURNACE_RESIN.get()),
				new RecipeBookComponent.TabInfo(Items.PAPER, ECRecipes.RABBLE_FURNACE_PAPER.get())
		);
	}

	/**
	 * The client recipe book only builds the "all recipes" tabs of the vanilla {@code SearchRecipeBookCategory} enum,
	 * which can not be extended. So whenever it has rebuilt its tabs, the ones of our recipe books are added.
	 */
	@SubscribeEvent
	public static void onRecipesUpdated(RecipesUpdatedEvent event) {
		ClientRecipeBook book = event.getRecipeBook();
		Map<ExtendedRecipeBookCategory, List<RecipeCollection>> collectionsByTab = ObfuscationReflectionHelper.getPrivateValue(ClientRecipeBook.class, book, "collectionsByTab");
		if (collectionsByTab == null) {
			return;
		}
		Map<ExtendedRecipeBookCategory, List<RecipeCollection>> newCollectionsByTab = new HashMap<>(collectionsByTab);
		for (SearchCategory searchCategory : SEARCH_CATEGORIES) {
			newCollectionsByTab.put(
					searchCategory,
					searchCategory.includedCategories().stream()
							.flatMap(category -> collectionsByTab.getOrDefault(category, List.of()).stream())
							.collect(ImmutableList.toImmutableList())
			);
		}
		ObfuscationReflectionHelper.setPrivateValue(ClientRecipeBook.class, book, Map.copyOf(newCollectionsByTab), "collectionsByTab");
	}

	/**
	 * The tab that shows the recipes of all other tabs of a recipe book.
	 */
	public static final class SearchCategory implements ExtendedRecipeBookCategory {
		private final String name;
		private final List<? extends Supplier<RecipeBookCategory>> includedCategories;

		private SearchCategory(String name, List<? extends Supplier<RecipeBookCategory>> includedCategories) {
			this.name = name;
			this.includedCategories = includedCategories;
		}

		public List<RecipeBookCategory> includedCategories() {
			return this.includedCategories.stream().map(Supplier::get).toList();
		}

		@Override
		public String toString() {
			return "SearchCategory[" + this.name + "]";
		}
	}
}
