package com.hexagram2021.emeraldcraft.common.crafting;

import java.util.Optional;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import com.hexagram2021.emeraldcraft.common.register.ECRecipes;
import com.hexagram2021.emeraldcraft.common.blocks.entity.CookstoveBlockEntity;
import com.hexagram2021.emeraldcraft.common.crafting.display.ICookstoveDisplay;
import net.minecraft.world.Container;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.fluids.FluidStack;

public interface ICookstoveRecipe extends Recipe<ContainerRecipeInput>, IPartialMatchRecipe<Container> {
	FluidStack fluidStack();
	Optional<Ingredient> container();
	ICookstoveDisplay cookstoveDisplay();
	int cookTime();

	@Override
	default boolean showNotification() {
		return true;
	}

	@Override
	default String group() {
		return "";
	}

	@Override
	default RecipeBookCategory recipeBookCategory() {
		return ECRecipes.COOKSTOVE_CATEGORY.get();
	}
}
