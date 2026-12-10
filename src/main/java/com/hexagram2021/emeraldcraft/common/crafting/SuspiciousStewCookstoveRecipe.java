package com.hexagram2021.emeraldcraft.common.crafting;

import net.minecraft.tags.BlockItemTags;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.registries.BuiltInRegistries;
import com.hexagram2021.emeraldcraft.common.blocks.entity.CookstoveBlockEntity;
import com.hexagram2021.emeraldcraft.common.crafting.display.ICookstoveDisplay;
import com.hexagram2021.emeraldcraft.common.crafting.serializer.SuspiciousStewCookstoveRecipeSerializer;
import com.hexagram2021.emeraldcraft.common.register.ECRecipeSerializer;
import com.hexagram2021.emeraldcraft.common.register.ECRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.Items;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SuspiciousEffectHolder;
import net.minecraftforge.fluids.FluidStack;

public record SuspiciousStewCookstoveRecipe(FluidStack fluidStack, Optional<Ingredient> container, ItemStackTemplate result,
											ICookstoveDisplay cookstoveDisplay, int cookTime) implements ICookstoveRecipe {
	public static final int COOK_TIME = 100;

	private static final Ingredient BROWN_MUSHROOM = Ingredient.of(Items.BROWN_MUSHROOM);
	private static final Ingredient RED_MUSHROOM = Ingredient.of(Items.RED_MUSHROOM);
	// Ingredients hold tags as holder sets since 1.21.2, which do not exist yet when this class is initialized.
	private static final Predicate<ItemStack> SMALL_FLOWERS = itemStack -> itemStack.is(BlockItemTags.SMALL_FLOWERS.item());

	@Override
	public boolean matches(ContainerRecipeInput input, Level level) {
		CookstoveBlockEntity container = (CookstoveBlockEntity)input.container();
		FluidStack inputFluid = container.getFluidStack(CookstoveBlockEntity.TANK_INPUT);
		if(!inputFluid.containsFluid(this.fluidStack)) {
			return false;
		}

		boolean brown = false;
		boolean red = false;
		boolean flower = false;

		for(int i = 0; i < container.getContainerSize(); ++i) {
			ItemStack itemStack = container.getItem(i);
			if (!itemStack.isEmpty()) {
				if (BROWN_MUSHROOM.test(itemStack)) {
					if(brown) {
						return false;
					}
					brown = true;
				} else if (RED_MUSHROOM.test(itemStack)) {
					if(red) {
						return false;
					}
					red = true;
				} else if (SMALL_FLOWERS.test(itemStack)) {
					if(flower) {
						return false;
					}
					flower = true;
				} else {
					return false;
				}
			}
		}

		return brown && red && flower;
	}

	@Override
	public boolean matchesAllowEmpty(Container container) {
		boolean brown = false;
		boolean red = false;
		boolean flower = false;

		for(int i = 0; i < container.getContainerSize(); ++i) {
			ItemStack itemStack = container.getItem(i);
			if (!itemStack.isEmpty()) {
				if (BROWN_MUSHROOM.test(itemStack)) {
					if(brown) {
						return false;
					}
					brown = true;
				} else if (RED_MUSHROOM.test(itemStack)) {
					if(red) {
						return false;
					}
					red = true;
				} else if (SMALL_FLOWERS.test(itemStack)) {
					if(flower) {
						return false;
					}
					flower = true;
				} else {
					return false;
				}
			}
		}

		return true;
	}

	@Override
	public ItemStack assemble(ContainerRecipeInput input) {
		Container container = input.container();
		ItemStack result = this.result.create();

		for(int i = 0; i < container.getContainerSize(); ++i) {
			ItemStack ingredient = container.getItem(i);
			if (!ingredient.isEmpty()) {
				SuspiciousEffectHolder effect = SuspiciousEffectHolder.tryGet(ingredient.getItem());
				if (effect != null) {
					result.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, effect.getSuspiciousEffects());
					break;
				}
			}
		}

		return result;
	}

	@Override
	public RecipeSerializer<SuspiciousStewCookstoveRecipe> getSerializer() {
		return ECRecipeSerializer.SUSPICIOUS_STEW_COOKSTOVE_SERIALIZER.get();
	}

	@Override
	public RecipeType<SuspiciousStewCookstoveRecipe> getType() {
		return ECRecipes.SUSPICIOUS_STEW_COOKSTOVE_TYPE.get();
	}

	@Override
	public PlacementInfo placementInfo() {
		return BuiltInRegistries.ITEM.get(BlockItemTags.SMALL_FLOWERS.item())
				.map(flowers -> PlacementInfo.create(List.of(BROWN_MUSHROOM, RED_MUSHROOM, Ingredient.of(flowers))))
				.orElse(PlacementInfo.NOT_PLACEABLE);
	}
}
