package com.hexagram2021.emeraldcraft.common.crafting;

import com.hexagram2021.emeraldcraft.common.crafting.cache.CachedRecipeList;
import com.hexagram2021.emeraldcraft.common.register.ECBlocks;
import com.hexagram2021.emeraldcraft.common.register.ECRecipeSerializer;
import com.hexagram2021.emeraldcraft.common.register.ECRecipes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public class MineralTableRecipe extends AbstractCookingRecipe {
	public static final CachedRecipeList<MineralTableRecipe> recipeList = new CachedRecipeList<>(
			ECRecipes.MINERAL_TABLE_TYPE,
			MineralTableRecipe.class
	);

	public static final int BURN_TIME = 500;

	public MineralTableRecipe(String group, Ingredient ingredient, ItemStackTemplate result, float experience, int cookingTime) {
		super(new Recipe.CommonInfo(true), new AbstractCookingRecipe.CookingBookInfo(CookingBookCategory.MISC, group), ingredient, result, experience, cookingTime);
	}

	@Override
	public RecipeType<MineralTableRecipe> getType() {
		return ECRecipes.MINERAL_TABLE_TYPE.get();
	}

	@Override
	public RecipeSerializer<? extends MineralTableRecipe> getSerializer() {
		return ECRecipeSerializer.MINERAL_TABLE_SERIALIZER.get();
	}

	@Override
	protected Item furnaceIcon() {
		return ECBlocks.WorkStation.MINERAL_TABLE.asItem();
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return ECRecipes.MINERAL_TABLE_CATEGORY.get();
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

	public String getGroup() {
		return this.group();
	}

	public float getExperience() {
		return this.experience();
	}

	public int getCookingTime() {
		return this.cookingTime();
	}
}
