package com.hexagram2021.emeraldcraft.common.util;

import com.hexagram2021.emeraldcraft.common.crafting.IPartialMatchRecipe;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.Optional;

/**
 * Finds a recipe that a partially filled container could still become.
 * Recipes only exist on the logical server: on a client level nothing is ever found.
 */
public interface PartialRecipeCachedCheck<CP extends Container, T extends Recipe<?> & IPartialMatchRecipe<CP>> {
	@SuppressWarnings("unchecked")
	static <CP extends Container, T extends Recipe<?> & IPartialMatchRecipe<CP>> Optional<RecipeHolder<T>> getRecipeFor(RecipeManager recipeManager, RecipeType<? extends T> recipeType, CP container, @Nullable ResourceKey<Recipe<?>> lastRecipe) {
		if (lastRecipe != null) {
			RecipeHolder<?> holder = recipeManager.byKey(lastRecipe).orElse(null);
			if (holder != null && holder.value().getType() == recipeType && ((T)holder.value()).matchesAllowEmpty(container)) {
				return Optional.of((RecipeHolder<T>)holder);
			}
		}
		for (RecipeHolder<?> object : recipeManager.getRecipes()) {
			if (object.value().getType() != recipeType) {
				continue;
			}
			RecipeHolder<T> holder = (RecipeHolder<T>)object;
			if (holder.value().matchesAllowEmpty(container)) {
				return Optional.of(holder);
			}
		}
		return Optional.empty();
	}

	static <CP extends Container, T extends Recipe<?> & IPartialMatchRecipe<CP>> PartialRecipeCachedCheck<CP, T> createCheck(final RecipeType<? extends T> recipeType) {
		return new PartialRecipeCachedCheck<>() {
			@Nullable
			private ResourceKey<Recipe<?>> lastRecipe;

			@Override
			public Optional<RecipeHolder<T>> getRecipeFor(CP container, Level level) {
				if (!(level instanceof ServerLevel serverLevel)) {
					return Optional.empty();
				}
				Optional<RecipeHolder<T>> optional = PartialRecipeCachedCheck.getRecipeFor(serverLevel.recipeAccess(), recipeType, container, this.lastRecipe);
				optional.ifPresent(holder -> this.lastRecipe = holder.id());
				return optional;
			}
		};
	}

	static <CP extends Container, T extends Recipe<?> & IPartialMatchRecipe<CP>> PartialRecipeCachedCheck<CP, T> createDummy() {
		return (container, level) -> Optional.empty();
	}

	Optional<RecipeHolder<T>> getRecipeFor(CP container, Level level);
}
