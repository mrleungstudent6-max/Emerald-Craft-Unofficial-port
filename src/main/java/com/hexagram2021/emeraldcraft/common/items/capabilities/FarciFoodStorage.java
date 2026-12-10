package com.hexagram2021.emeraldcraft.common.items.capabilities;

import com.google.common.collect.Lists;
import com.hexagram2021.emeraldcraft.api.events.FarciFoodComputeNutritionEvent;
import com.hexagram2021.emeraldcraft.common.items.foods.AbstractMincedMeatItem;
import com.hexagram2021.emeraldcraft.common.items.foods.FarciFoodItem;
import com.hexagram2021.emeraldcraft.common.register.ECDataComponents;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.Tags;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

//Read-only capability. A view of the data components of the item stack.
public class FarciFoodStorage implements IFoodStorage {
	private final ItemStack self;
	private final FarciFoodItem item;

	/**
	 * Legacy NBT key of the fillings (before 1.20.5). Now fillings are stored in the data component {@link ECDataComponents#FILLINGS}.
	 */
	public static final String TAG_FILLINGS = "emeraldcraft:fillings";

	/**
	 * Since 1.21.2, the nutrition is in {@link FoodProperties} and effects are consume effects of {@link Consumable}.
	 */
	public record FarciFood(FoodProperties foodProperties, Consumable consumable) {
	}

	private static void addEffects(Consumable consumable, List<Pair<Supplier<MobEffectInstance>, Float>> newEffects) {
		for(ConsumeEffect consumeEffect: consumable.onConsumeEffects()) {
			if(consumeEffect instanceof ApplyStatusEffectsConsumeEffect apply) {
				for(MobEffectInstance effect: apply.effects()) {
					newEffects.add(Pair.of(() -> new MobEffectInstance(effect), apply.probability()));
				}
			}
		}
	}

	@SuppressWarnings("deprecation")
	public static FarciFood buildFarciFood(List<Item> fillingFoods, boolean cooked, int nutrition, float saturationModifier,
										   List<Pair<Supplier<MobEffectInstance>, Float>> effects) {
		List<Pair<Supplier<MobEffectInstance>, Float>> newEffects = Lists.newArrayList();
		for(Item item: fillingFoods) {
			if(item != null) {
				int nutritionAdder = 0;
				FoodProperties foodProperties = item.components().get(DataComponents.FOOD);
				if(foodProperties != null) {
					nutritionAdder = (foodProperties.nutrition() + 1) / 2;
					Consumable consumable = item.components().get(DataComponents.CONSUMABLE);
					if(consumable != null) {
						addEffects(consumable, newEffects);
					}
				} else if(item.builtInRegistryHolder().is(Tags.Items.MUSHROOMS)) {
					nutritionAdder = 1;
				} else if(item.builtInRegistryHolder().is(Tags.Items.EGGS)) {
					nutritionAdder = cooked ? 2 : 1;
				} else if(item instanceof AbstractMincedMeatItem mincedMeatItem) {
					Item meatItem = cooked ? mincedMeatItem.cookedMeatItem() : mincedMeatItem.rawMeatItem();
					FoodProperties meatFoodProperties = meatItem.components().get(DataComponents.FOOD);
					if(meatFoodProperties != null) {
						nutritionAdder = (meatFoodProperties.nutrition() + 1) / 2;
						Consumable consumable = meatItem.components().get(DataComponents.CONSUMABLE);
						if(consumable != null) {
							addEffects(consumable, newEffects);
						}
					}
				}
				FarciFoodComputeNutritionEvent event = new FarciFoodComputeNutritionEvent(item, cooked, nutritionAdder, newEffects);
				MinecraftForge.EVENT_BUS.post(event);
				nutrition += event.getNutritionAdder();
			}
		}
		FoodProperties foodProperties = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturationModifier).build();
		Consumable.Builder builder = Consumables.defaultFood();
		effects.forEach(pair -> builder.onConsume(new ApplyStatusEffectsConsumeEffect(pair.getFirst().get(), pair.getSecond())));
		newEffects.forEach(pair -> builder.onConsume(new ApplyStatusEffectsConsumeEffect(pair.getFirst().get(), pair.getSecond())));

		return new FarciFood(foodProperties, builder.build());
	}

	public static FarciFood buildFarciFood(List<Item> fillingFoods, FarciFoodItem item) {
		return buildFarciFood(fillingFoods, item.isCooked(), item.getNutrition(), item.getSaturationModifier(), item.getEffects());
	}

	public static FoodProperties buildFoodProperties(List<Item> fillingFoods, boolean cooked, int nutrition, float saturationModifier,
													 List<Pair<Supplier<MobEffectInstance>, Float>> effects) {
		return buildFarciFood(fillingFoods, cooked, nutrition, saturationModifier, effects).foodProperties();
	}

	public static FoodProperties buildFoodProperties(List<Item> fillingFoods, FarciFoodItem item) {
		return buildFarciFood(fillingFoods, item).foodProperties();
	}

	/**
	 * @return	Items from a list tag of item ids. Unknown items are skipped.
	 */
	public static List<Item> readFillings(ListTag listTag) {
		List<Item> fillingFoods = Lists.newArrayList();
		for(Tag tag: listTag) {
			ResourceLocation id = ResourceLocation.tryParse(tag.getAsString());
			Item item = id == null ? null : ForgeRegistries.ITEMS.getValue(id);
			if(item != null && item != Items.AIR) {
				fillingFoods.add(item);
			}
		}
		return fillingFoods;
	}

	/**
	 * @return	Fillings of a farci food item stack, empty if it has no fillings.
	 */
	public static List<Item> getFillings(ItemStack itemStack) {
		List<Item> ret = itemStack.get(ECDataComponents.FILLINGS);
		return ret == null ? List.of() : ret;
	}

	/**
	 * Set fillings of a farci food item stack, and update its food properties.
	 */
	public static void setFillings(ItemStack itemStack, List<Item> fillingFoods) {
		itemStack.set(ECDataComponents.FILLINGS, List.copyOf(fillingFoods));
		updateFoodProperties(itemStack);
	}

	/**
	 * Copy fillings from an item stack to another item stack (e.g. from raw dumplings to cooked dumplings), and update food properties of the target.
	 */
	public static void copyFillings(ItemStack from, ItemStack to) {
		List<Item> fillings = from.get(ECDataComponents.FILLINGS);
		if(fillings != null) {
			setFillings(to, fillings);
		}
	}

	/**
	 * Recompute the food properties (data component {@link DataComponents#FOOD}) of a farci food item stack according to its fillings.
	 */
	public static void updateFoodProperties(ItemStack itemStack) {
		if(itemStack.getItem() instanceof FarciFoodItem farciFoodItem) {
			FarciFood farciFood = buildFarciFood(getFillings(itemStack), farciFoodItem);
			itemStack.set(DataComponents.FOOD, farciFood.foodProperties());
			itemStack.set(DataComponents.CONSUMABLE, farciFood.consumable());
		}
	}

	/**
	 * Convert the legacy NBT tag (now in custom data) to the data component.
	 */
	public static void fixLegacyFillings(ItemStack itemStack) {
		CustomData customData = itemStack.get(DataComponents.CUSTOM_DATA);
		if(customData != null && customData.contains(TAG_FILLINGS)) {
			CompoundTag nbt = customData.copyTag();
			@Nullable List<Item> fillings = nbt.contains(TAG_FILLINGS, Tag.TAG_LIST) ? readFillings(nbt.getList(TAG_FILLINGS, Tag.TAG_STRING)) : null;
			nbt.remove(TAG_FILLINGS);
			CustomData.set(DataComponents.CUSTOM_DATA, itemStack, nbt);
			if(fillings != null && !itemStack.has(ECDataComponents.FILLINGS)) {
				itemStack.set(ECDataComponents.FILLINGS, List.copyOf(fillings));
			}
		}
	}

	public FarciFoodStorage(ItemStack self, FarciFoodItem item) {
		this.self = self;
		this.item = item;
	}

	@Override
	public FoodProperties foodProperties() {
		return buildFoodProperties(getFillings(this.self), this.item);
	}

	@Override
	public void setFoodTag(ListTag listTag) {
		setFillings(this.self, readFillings(listTag));
	}
}
