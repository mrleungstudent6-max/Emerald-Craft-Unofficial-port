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

public class GlassKilnRecipe extends AbstractCookingRecipe {
	private final String category;

	public static final CachedRecipeList<GlassKilnRecipe> recipeList = new CachedRecipeList<>(
			ECRecipes.GLASS_KILN_TYPE,
			GlassKilnRecipe.class
	);

	public GlassKilnRecipe(String group, String category, Ingredient ingredient,
						   ItemStackTemplate result, float experience, int cookingTime) {
		super(new Recipe.CommonInfo(true), new AbstractCookingRecipe.CookingBookInfo(CookingBookCategory.MISC, group), ingredient, result, experience, cookingTime);
		this.category = category;
	}

	@Override
	public RecipeType<GlassKilnRecipe> getType() {
		return ECRecipes.GLASS_KILN_TYPE.get();
	}

	@Override
	public RecipeSerializer<? extends GlassKilnRecipe> getSerializer() {
		return ECRecipeSerializer.GLASS_KILN_SERIALIZER.get();
	}

	@Override
	protected Item furnaceIcon() {
		return ECBlocks.WorkStation.GLASS_KILN.asItem();
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		if (this.category.equals("sand")) {
			return ECRecipes.GLASS_KILN_SAND.get();
		}
		if (this.category.equals("terracotta")) {
			return ECRecipes.GLASS_KILN_TERRACOTTA.get();
		}
		return ECRecipes.GLASS_KILN_CLAY.get();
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

	public String getCategory() {
		return this.category;
	}
}
