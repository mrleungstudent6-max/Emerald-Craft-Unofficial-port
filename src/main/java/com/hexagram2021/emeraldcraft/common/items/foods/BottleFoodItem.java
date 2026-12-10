package com.hexagram2021.emeraldcraft.common.items.foods;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Drink time, sound and the glass bottle returned are components of the item since 1.21.2
 * ({@link com.hexagram2021.emeraldcraft.common.util.ECFoods#drink(int)} and {@link net.minecraft.core.component.DataComponents#USE_REMAINDER}).
 */
public class BottleFoodItem extends Item {
	@SuppressWarnings("unused")
	public BottleFoodItem(int drinkDuration, Properties props) {
		super(props);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack itemStack, Level level, LivingEntity entity) {
		ItemStack result = super.finishUsingItem(itemStack, level, entity);

		this.additionalEffects(level, entity);

		return result;
	}

	protected void additionalEffects(Level level, LivingEntity entity) {
	}
}
