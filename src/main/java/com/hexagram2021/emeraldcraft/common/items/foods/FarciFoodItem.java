package com.hexagram2021.emeraldcraft.common.items.foods;

import com.hexagram2021.emeraldcraft.common.items.capabilities.DefaultFarciFoodStorageWrapper;
import com.hexagram2021.emeraldcraft.common.items.capabilities.FarciFoodStorage;
import com.hexagram2021.emeraldcraft.common.register.ECDataComponents;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Supplier;

public class FarciFoodItem extends Item {
	private final int nutrition;
	private final float saturationModifier;
	private final boolean cooked;
	private final List<Pair<Supplier<MobEffectInstance>, Float>> effects;
	private final DefaultFarciFoodStorageWrapper defaultStorage;

	private static FoodProperties buildDefaultFoodProperties(int nutrition, float saturationModifier, List<Pair<Supplier<MobEffectInstance>, Float>> effects) {
		FoodProperties.Builder builder = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturationModifier);
		effects.forEach(pair -> builder.effect(pair.getFirst().get(), pair.getSecond()));
		return builder.build();
	}

	public FarciFoodItem(Properties properties, int nutrition, float saturationModifier, boolean cooked, List<Pair<Supplier<MobEffectInstance>, Float>> effects) {
		super(properties.food(buildDefaultFoodProperties(nutrition, saturationModifier, effects)));
		this.nutrition = nutrition;
		this.saturationModifier = saturationModifier;
		this.cooked = cooked;
		this.effects = effects;

		this.defaultStorage = new DefaultFarciFoodStorageWrapper(buildDefaultFoodProperties(nutrition, saturationModifier, effects));
	}

	/**
	 * Food properties are stored in the data component {@link DataComponents#FOOD} of item stacks since 1.20.5.
	 * This makes sure that a dumpling with fillings always has its own food properties, no matter how the item stack is created.
	 */
	@Override
	public void verifyComponentsAfterLoad(ItemStack stack) {
		super.verifyComponentsAfterLoad(stack);
		FarciFoodStorage.fixLegacyFillings(stack);
		if(stack.has(ECDataComponents.FILLINGS) && stack.getComponentsPatch().get(DataComponents.FOOD) == null) {
			FarciFoodStorage.updateFoodProperties(stack);
		}
	}

	/**
	 * @return	The default food properties of this item, without any fillings.
	 */
	public FoodProperties getDefaultFoodProperties() {
		return this.defaultStorage.foodProperties();
	}

	/**
	 * @return	The food properties of the item stack, computed from its fillings.
	 */
	public FoodProperties getFoodProperties(ItemStack stack) {
		if(stack.has(ECDataComponents.FILLINGS)) {
			return FarciFoodStorage.buildFoodProperties(FarciFoodStorage.getFillings(stack), this);
		}
		return this.getDefaultFoodProperties();
	}

	@Override
	public ItemStack finishUsingItem(ItemStack itemStack, Level level, LivingEntity entity) {
		// Always compute from fillings, in case of the food component of the item stack is not up-to-date (e.g. copied from another farci food item).
		return entity.eat(level, itemStack, this.getFoodProperties(itemStack));
	}

	@Override
	public void appendHoverText(ItemStack itemStack, TooltipContext context, List<Component> components, TooltipFlag flag) {
		super.appendHoverText(itemStack, context, components, flag);
		List<Item> fillings = FarciFoodStorage.getFillings(itemStack);
		if(!fillings.isEmpty()) {
			Component filling = Component.translatable(fillings.get(0).getDescriptionId());
			for(int i = 1; i < fillings.size(); ++i) {
				filling = Component.translatable("item.emeraldcraft.dumpling.filling_combination", filling, Component.translatable(fillings.get(i).getDescriptionId()));
			}
			components.add(Component.translatable("item.emeraldcraft.dumpling.filling", filling));
		}
	}

	public int getNutrition() {
		return this.nutrition;
	}
	public float getSaturationModifier() {
		return this.saturationModifier;
	}
	public boolean isCooked() {
		return this.cooked;
	}
	public List<Pair<Supplier<MobEffectInstance>, Float>> getEffects() {
		return this.effects;
	}
}
