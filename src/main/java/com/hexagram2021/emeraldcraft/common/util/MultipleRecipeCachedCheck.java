package com.hexagram2021.emeraldcraft.common.util;

import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.server.level.ServerLevel;

import java.util.Arrays;
import java.util.Optional;

public interface MultipleRecipeCachedCheck<I extends RecipeInput, T extends Recipe<I>> {
	@SafeVarargs
	@SuppressWarnings({"unchecked", "rawtypes"})
	static <I extends RecipeInput, T extends Recipe<I>> MultipleRecipeCachedCheck<I, T> createCheck(final RecipeType<? extends T>... recipeTypes) {
		return new MultipleRecipeCachedCheck<>() {
			private final RecipeManager.CachedCheck<I, T>[] checks = Arrays.stream(recipeTypes)
					.map(recipeType -> (RecipeManager.CachedCheck<I, T>)RecipeManager.createCheck((RecipeType)recipeType))
					.toArray(RecipeManager.CachedCheck[]::new);

			@Override
			public Optional<RecipeHolder<T>> getRecipeFor(I input, ServerLevel level) {
				for (RecipeManager.CachedCheck<I, T> check : this.checks) {
					Optional<RecipeHolder<T>> optional = check.getRecipeFor(input, level);
					if(optional.isPresent()) {
						return optional;
					}
				}
				return Optional.empty();
			}
		};
	}

	Optional<RecipeHolder<T>> getRecipeFor(I input, ServerLevel level);
}
