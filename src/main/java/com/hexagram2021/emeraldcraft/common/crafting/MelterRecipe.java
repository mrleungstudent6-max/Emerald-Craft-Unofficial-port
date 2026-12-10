package com.hexagram2021.emeraldcraft.common.crafting;

import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.StonecutterRecipeDisplay;
import java.util.List;
import com.hexagram2021.emeraldcraft.common.crafting.cache.CachedRecipeList;
import com.hexagram2021.emeraldcraft.common.crafting.menu.MelterMenu;
import com.hexagram2021.emeraldcraft.common.register.ECBlocks;
import com.hexagram2021.emeraldcraft.common.register.ECRecipeSerializer;
import com.hexagram2021.emeraldcraft.common.register.ECRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;

public record MelterRecipe(String group, Ingredient ingredient, FluidStack resultFluid, int meltingTime) implements Recipe<ContainerRecipeInput> {
	public static final CachedRecipeList<MelterRecipe> recipeList = new CachedRecipeList<>(
			ECRecipes.MELTER_TYPE,
			MelterRecipe.class
	);

	public static final int MELTING_TIME = 200;

	@Override
	public RecipeSerializer<MelterRecipe> getSerializer() {
		return ECRecipeSerializer.MELTER_SERIALIZER.get();
	}

	public Ingredient getIngredient() {
		return this.ingredient;
	}

	@Override
	public boolean showNotification() {
		return true;
	}

	@Override
	public ItemStack assemble(ContainerRecipeInput input) {
		return ItemStack.EMPTY;
	}

	@Override
	public boolean matches(ContainerRecipeInput input, Level level) {
		return this.ingredient.test(input.getItem(MelterMenu.INGREDIENT_SLOT));
	}

	@Override
	public RecipeType<MelterRecipe> getType() {
		return ECRecipes.MELTER_TYPE.get();
	}

	@Override
	public PlacementInfo placementInfo() {
		return PlacementInfo.create(this.ingredient);
	}

	/**
	 * Only used by the "recipe unlocked" toast (workstation icon; the result is a fluid, so no item is shown, as before).
	 */
	@Override
	public List<RecipeDisplay> display() {
		return List.of(new StonecutterRecipeDisplay(
				this.ingredient.display(), SlotDisplay.Empty.INSTANCE, new SlotDisplay.ItemSlotDisplay(ECBlocks.WorkStation.MELTER.asItem())
		));
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return ECRecipes.MELTER_CATEGORY.get();
	}
}
