package com.hexagram2021.emeraldcraft.common.crafting;

import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import com.hexagram2021.emeraldcraft.common.blocks.entity.IceMakerBlockEntity;
import com.hexagram2021.emeraldcraft.common.crafting.cache.CachedRecipeList;
import com.hexagram2021.emeraldcraft.common.register.ECRecipeSerializer;
import com.hexagram2021.emeraldcraft.common.register.ECRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;

public record IceMakerRecipe(String group, FluidStack inputFluid, ItemStackTemplate result, int freezingTime) implements Recipe<ContainerRecipeInput> {
	public static final CachedRecipeList<IceMakerRecipe> recipeList = new CachedRecipeList<>(
			ECRecipes.ICE_MAKER_TYPE,
			IceMakerRecipe.class
	);

	public static final int FREEZING_TIME = 50;

	@Override
	public RecipeSerializer<IceMakerRecipe> getSerializer() {
		return ECRecipeSerializer.ICE_MAKER_SERIALIZER.get();
	}

	@Override
	public boolean showNotification() {
		return true;
	}

	@Override
	public ItemStack assemble(ContainerRecipeInput input) {
		return this.result.create();
	}

	@Override
	public boolean matches(ContainerRecipeInput input, Level level) {
		return ((IceMakerBlockEntity)input.container()).getFluidStack(IceMakerBlockEntity.TANK_INPUT).containsFluid(this.inputFluid);
	}

	@Override
	public RecipeType<IceMakerRecipe> getType() {
		return ECRecipes.ICE_MAKER_TYPE.get();
	}

	/**
	 * Ice maker recipes only consume fluid: there is no item a recipe book could place, and since 1.21.2 the recipe
	 * manager reports every non-special recipe without ingredients as broken. Nothing ever unlocked these recipes anyway.
	 */
	@Override
	public boolean isSpecial() {
		return true;
	}

	@Override
	public PlacementInfo placementInfo() {
		return PlacementInfo.NOT_PLACEABLE;
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return ECRecipes.ICE_MAKER_CATEGORY.get();
	}
}
