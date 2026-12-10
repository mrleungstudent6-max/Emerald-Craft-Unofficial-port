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

public class MeatGrinderRecipe extends AbstractCookingRecipe {
	private final float bonusChance;

	public static final CachedRecipeList<MeatGrinderRecipe> recipeList = new CachedRecipeList<>(ECRecipes.MEAT_GRINDER_TYPE, MeatGrinderRecipe.class);

	public static final int GRIND_TIME = 120;

	public MeatGrinderRecipe(String group, Ingredient ingredient, ItemStackTemplate result, float experience, int cookingTime, float bonusChance) {
		super(new Recipe.CommonInfo(true), new AbstractCookingRecipe.CookingBookInfo(CookingBookCategory.MISC, group), ingredient, result, experience, cookingTime);
		this.bonusChance = bonusChance;
	}

	@Override
	public RecipeType<MeatGrinderRecipe> getType() {
		return ECRecipes.MEAT_GRINDER_TYPE.get();
	}

	@Override
	public RecipeSerializer<? extends MeatGrinderRecipe> getSerializer() {
		return ECRecipeSerializer.MEAT_GRINDER_SERIALIZER.get();
	}

	@Override
	protected Item furnaceIcon() {
		return ECBlocks.WorkStation.MEAT_GRINDER.asItem();
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return ECRecipes.MEAT_GRINDER_CATEGORY.get();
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

	public float getBonusChance() {
		return this.bonusChance;
	}
}
