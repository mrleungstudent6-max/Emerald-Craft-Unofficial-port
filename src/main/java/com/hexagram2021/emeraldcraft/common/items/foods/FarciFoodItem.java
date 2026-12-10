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

	private static FarciFoodStorage.FarciFood buildDefault(int nutrition, float saturationModifier, List<Pair<Supplier<MobEffectInstance>, Float>> effects) {
		return FarciFoodStorage.buildFarciFood(List.of(), false, nutrition, saturationModifier, effects);
	}

	public FarciFoodItem(Properties properties, int nutrition, float saturationModifier, boolean cooked, List<Pair<Supplier<MobEffectInstance>, Float>> effects) {
		super(withDefaultFood(properties, buildDefault(nutrition, saturationModifier, effects)));
		this.nutrition = nutrition;
		this.saturationModifier = saturationModifier;
		this.cooked = cooked;
		this.effects = effects;

		this.defaultStorage = new DefaultFarciFoodStorageWrapper(buildDefault(nutrition, saturationModifier, effects).foodProperties());
	}

	private static Properties withDefaultFood(Properties properties, FarciFoodStorage.FarciFood food) {
		return properties.food(food.foodProperties(), food.consumable());
	}

	/**
	 * Food properties are stored in the data component {@link DataComponents#FOOD} of item stacks since 1.20.5.
	 * This makes sure that a dumpling with fillings always has its own food properties, no matter how the item stack is created.
	 */
	@Override
	public void verifyComponentsAfterLoad(ItemStack stack) {
		super.verifyComponentsAfterLoad(stack);
		FarciFoodStorage.fixLegacyFillings(stack);
		if(stack.has(ECDataComponents.FILLINGS) && (stack.getComponentsPatch().get(DataComponents.FOOD) == null || stack.getComponentsPatch().get(DataComponents.CONSUMABLE) == null)) {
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
		// Always compute from fillings, in case of the food components of the item stack are not up-to-date (e.g. copied from another farci food item).
		if(itemStack.has(ECDataComponents.FILLINGS)) {
			FarciFoodStorage.updateFoodProperties(itemStack);
		}
		return super.finishUsingItem(itemStack, level, entity);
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
