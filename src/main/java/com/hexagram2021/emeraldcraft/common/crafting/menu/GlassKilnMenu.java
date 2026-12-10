package com.hexagram2021.emeraldcraft.common.crafting.menu;

import com.hexagram2021.emeraldcraft.common.crafting.cache.SyncedRecipeData;
import com.hexagram2021.emeraldcraft.common.register.ECContainerTypes;
import com.hexagram2021.emeraldcraft.common.register.ECRecipes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipePropertySet;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public class GlassKilnMenu extends AbstractFurnaceMenu {
	/**
	 * Vanilla only synchronizes its own property sets, so this one is always empty.
	 * {@link #canSmelt} asks {@link SyncedRecipeData} instead.
	 */
	public static final ResourceKey<RecipePropertySet> GLASS_KILN_INPUT = ResourceKey.create(RecipePropertySet.TYPE_KEY, ResourceLocation.fromNamespaceAndPath(MODID, "glass_kiln_input"));

	public GlassKilnMenu(int id, Inventory inventory) {
		super(ECContainerTypes.GLASS_KILN_MENU.get(), ECRecipes.GLASS_KILN_TYPE.get(), GLASS_KILN_INPUT, ECRecipes.GLASS_KILN, id, inventory);
	}

	public GlassKilnMenu(int id, Inventory inventory, Container container, ContainerData data) {
		super(ECContainerTypes.GLASS_KILN_MENU.get(), ECRecipes.GLASS_KILN_TYPE.get(), GLASS_KILN_INPUT, ECRecipes.GLASS_KILN, id, inventory, container, data);
	}

	@Override
	protected boolean canSmelt(ItemStack itemStack) {
		return SyncedRecipeData.InputSet.GLASS_KILN.test(this.level, itemStack);
	}
}
