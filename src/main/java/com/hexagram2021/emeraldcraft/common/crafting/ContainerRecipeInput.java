package com.hexagram2021.emeraldcraft.common.crafting;

import com.hexagram2021.emeraldcraft.common.blocks.entity.Tank;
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

	/**
	 * The recipe manager does not look for recipes at all when the input is empty.
	 * Containers with tanks are not empty while they hold fluid: ice maker recipes only need fluid.
	 */
	@Override
	public boolean isEmpty() {
		if(!this.container.isEmpty()) {
			return false;
		}
		if(this.container instanceof Tank tank) {
			for(int i = 0; i < tank.getTankSize(); ++i) {
				if(!tank.getFluidStack(i).isEmpty()) {
					return false;
				}
			}
		}
		return true;
	}
}
