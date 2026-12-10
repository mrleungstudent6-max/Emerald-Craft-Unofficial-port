package com.hexagram2021.emeraldcraft.common.crafting;

import com.hexagram2021.emeraldcraft.common.crafting.cache.CachedRecipeList;
import com.hexagram2021.emeraldcraft.common.register.ECBlocks;
import com.hexagram2021.emeraldcraft.common.register.ECRecipeSerializer;
import com.hexagram2021.emeraldcraft.common.register.ECRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.StonecutterRecipeDisplay;

import java.util.List;

public class CarpentryTableRecipe extends SingleItemRecipe {
	private final String group;

	public static final CachedRecipeList<CarpentryTableRecipe> recipeList = new CachedRecipeList<>(
			ECRecipes.CARPENTRY_TABLE_TYPE,
			CarpentryTableRecipe.class
	);

	public CarpentryTableRecipe(String group, Ingredient ingredient, ItemStackTemplate result) {
		super(new Recipe.CommonInfo(true), ingredient, result);
		this.group = group;
	}

	@Override
	public RecipeType<CarpentryTableRecipe> getType() {
		return ECRecipes.CARPENTRY_TABLE_TYPE.get();
	}

	@Override
	public RecipeSerializer<? extends CarpentryTableRecipe> getSerializer() {
		return ECRecipeSerializer.CARPENTRY_SERIALIZER.get();
	}

	@Override
	public List<RecipeDisplay> display() {
		return List.of(new StonecutterRecipeDisplay(this.input().display(), this.resultDisplay(), new SlotDisplay.ItemSlotDisplay(ECBlocks.WorkStation.CARPENTRY_TABLE.asItem())));
	}

	public SlotDisplay resultDisplay() {
		return new SlotDisplay.ItemStackSlotDisplay(this.result());
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return ECRecipes.CARPENTRY_TABLE_CATEGORY.get();
	}

	@Override
	public String group() {
		return this.group;
	}

	public Ingredient getIngredient() {
		return this.input();
	}

	public ItemStackTemplate getResultTemplate() {
		return this.result();
	}

	public ItemStack getResult() {
		return this.result().create();
	}
}
