package com.hexagram2021.emeraldcraft.common.enchantments;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;

/**
 * The enchantment itself is data-driven since 1.21 (see data/emeraldcraft/enchantment/vein_mining.json).
 * This class only keeps the code-side helpers of the vein mining behaviour.
 */
public final class VeinMiningEnchantment {
	private VeinMiningEnchantment() {
	}

	public static boolean canWorkWhenHolding(ItemStack itemStack) {
		return itemStack.getItem() instanceof ShearsItem || itemStack.has(DataComponents.TOOL);
	}
}
