package com.hexagram2021.emeraldcraft.common.crafting;

import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import com.hexagram2021.emeraldcraft.common.crafting.display.RabbleFurnaceRecipeDisplay;
import java.util.List;
import java.util.Optional;
import com.hexagram2021.emeraldcraft.common.crafting.cache.CachedRecipeList;
import com.hexagram2021.emeraldcraft.common.register.ECBlocks;
import com.hexagram2021.emeraldcraft.common.register.ECRecipeSerializer;
import com.hexagram2021.emeraldcraft.common.register.ECRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public record RabbleFurnaceRecipe(String group, String category, Ingredient ingredient, Optional<Ingredient> mix1, Optional<Ingredient> mix2,
								  ItemStack result, float experience, int rabblingTime) implements Recipe<ContainerRecipeInput>, IPartialMatchRecipe<Container> {
	public static final CachedRecipeList<RabbleFurnaceRecipe> recipeList = new CachedRecipeList<>(
			ECRecipes.RABBLE_FURNACE_TYPE,
			RabbleFurnaceRecipe.class
	);

	public static final int RABBLING_TIME = 100;

	@Override
	public boolean matches(ContainerRecipeInput container, Level level) {
		return this.ingredient.test(container.getItem(0)) && (
				(testMix(this.mix1, container.getItem(1)) && testMix(this.mix2, container.getItem(2))) ||
						(testMix(this.mix1, container.getItem(2)) && testMix(this.mix2, container.getItem(1)))
		);
	}

	@Override
	public boolean matchesAllowEmpty(Container container) {
		boolean empty1 = container.getItem(1).isEmpty();
		boolean empty2 = container.getItem(2).isEmpty();
		boolean mix1 = (empty1 || testMix(this.mix1, container.getItem(1))) && (empty2 || testMix(this.mix2, container.getItem(2)));
		boolean mix2 = (empty1 || testMix(this.mix2, container.getItem(1))) && (empty2 || testMix(this.mix1, container.getItem(2)));
		return (container.getItem(0).isEmpty() || this.ingredient.test(container.getItem(0))) && (mix1 || mix2);
	}

	@Override
	public boolean showNotification() {
		return true;
	}

	@Override
	public ItemStack assemble(ContainerRecipeInput input) {
		return this.result.copy();
	}

	@Override
	public RecipeSerializer<RabbleFurnaceRecipe> getSerializer() {
		return ECRecipeSerializer.RABBLE_FURNACE_SERIALIZER.get();
	}

	@Override
	public RecipeType<RabbleFurnaceRecipe> getType() {
		return ECRecipes.RABBLE_FURNACE_TYPE.get();
	}

	/**
	 * An absent mix ingredient only matches an empty slot (what {@code Ingredient.EMPTY} did before 1.21.2).
	 */
	private static boolean testMix(Optional<Ingredient> mix, ItemStack itemStack) {
		return Ingredient.testOptionalIngredient(mix, itemStack);
	}

	/**
	 * The three inputs in slot order: ingredient, mix1, mix2.
	 */
	@Override
	public PlacementInfo placementInfo() {
		return PlacementInfo.createFromOptionals(List.of(Optional.of(this.ingredient), this.mix1, this.mix2));
	}

	@Override
	public List<RecipeDisplay> display() {
		return List.of(new RabbleFurnaceRecipeDisplay(
				this.ingredient.display(),
				Ingredient.optionalIngredientToDisplay(this.mix1),
				Ingredient.optionalIngredientToDisplay(this.mix2),
				SlotDisplay.AnyFuel.INSTANCE,
				(this.result.isEmpty() ? SlotDisplay.Empty.INSTANCE : new SlotDisplay.ItemStackSlotDisplay(net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(this.result))),
				new SlotDisplay.ItemSlotDisplay(ECBlocks.WorkStation.RABBLE_FURNACE.asItem()),
				this.rabblingTime,
				this.experience
		));
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return this.category.equals("resin") ? ECRecipes.RABBLE_FURNACE_RESIN.get() : ECRecipes.RABBLE_FURNACE_PAPER.get();
	}
}
