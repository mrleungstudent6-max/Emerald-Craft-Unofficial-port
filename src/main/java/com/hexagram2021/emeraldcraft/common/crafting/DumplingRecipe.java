package com.hexagram2021.emeraldcraft.common.crafting;

import com.hexagram2021.emeraldcraft.common.items.capabilities.FarciFoodStorage;
import com.hexagram2021.emeraldcraft.common.register.ECItemTags;
import com.hexagram2021.emeraldcraft.common.register.ECItems;
import com.hexagram2021.emeraldcraft.common.register.ECRecipeSerializer;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class DumplingRecipe extends CustomRecipe {
	private static final int MAX_VEGETABLE_FILLINGS = 3;

	public DumplingRecipe(CraftingBookCategory category) {
		super(category);
	}

	@Override
	public boolean matches(CraftingInput craftingContainer, Level level) {
		boolean dough = false;
		boolean mince = false;
		int count = 0;
		for(int i = 0; i < craftingContainer.size(); ++i) {
			ItemStack itemstack = craftingContainer.getItem(i);
			if(itemstack.isEmpty()) {
				continue;
			}
			if(itemstack.is(ECItemTags.WHEAT_DOUGH) && !dough) {
				dough = true;
			} else if(itemstack.is(ECItemTags.MINCE) && !mince) {
				mince = true;
			} else if(count < MAX_VEGETABLE_FILLINGS && itemstack.is(ECItemTags.VEGETABLE_FILLINGS)) {
				count += 1;
			} else {
				return false;
			}
		}
		return dough && count > 0;
	}

	@Override
	public ItemStack assemble(CraftingInput craftingContainer, HolderLookup.Provider registryAccess) {
		ItemStack ret = new ItemStack(ECItems.RAW_DUMPLING.get(), 4);

		List<Item> fillings = new ArrayList<>();
		for(int i = 0; i < craftingContainer.size(); ++i) {
			ItemStack itemstack = craftingContainer.getItem(i);
			if(itemstack.is(ECItemTags.MINCE) || itemstack.is(ECItemTags.VEGETABLE_FILLINGS)) {
				fillings.add(itemstack.getItem());
			}
		}
		FarciFoodStorage.setFillings(ret, fillings);
		return ret;
	}

	@Override
	public boolean canCraftInDimensions(int wid, int hgt) {
		return wid >= 2 && hgt >= 2;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return ECRecipeSerializer.CRAFTING_DUMPLING_SERIALIZER.get();
	}
}
