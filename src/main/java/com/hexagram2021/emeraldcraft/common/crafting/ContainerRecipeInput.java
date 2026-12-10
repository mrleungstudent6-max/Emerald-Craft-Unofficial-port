package com.hexagram2021.emeraldcraft.common.crafting;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/**
 * Adapter that exposes a {@link Container} as a {@link RecipeInput}, so that container-based recipes keep working
 * after Minecraft 1.21 replaced {@code Recipe<Container>} with {@code Recipe<RecipeInput>}.
 */
public record ContainerRecipeInput(Container container) implements RecipeInput {
	@Override
	public ItemStack getItem(int index) {
		return this.container.getItem(index);
	}

	@Override
	public int size() {
		return this.container.getContainerSize();
	}

	@Override
	public boolean isEmpty() {
		return this.container.isEmpty();
	}
}
