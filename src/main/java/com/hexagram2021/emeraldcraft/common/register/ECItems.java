package com.hexagram2021.emeraldcraft.common.register;

import com.google.common.collect.Lists;
import com.hexagram2021.emeraldcraft.common.crafting.compat.ModsLoadedEventSubscriber;
import com.hexagram2021.emeraldcraft.common.entities.ECBoat;
import com.hexagram2021.emeraldcraft.common.items.foods.*;
import com.hexagram2021.emeraldcraft.common.items.ECBoatItem;
import com.hexagram2021.emeraldcraft.common.items.armors.EmeraldArmorItem;
import com.hexagram2021.emeraldcraft.common.items.armors.LapisArmorItem;
import com.hexagram2021.emeraldcraft.common.items.armors.WoodenArmorItem;
import com.hexagram2021.emeraldcraft.common.util.ECFoods;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;
import static com.hexagram2021.emeraldcraft.common.util.RegistryHelper.getRegistryName;

@SuppressWarnings("unused")
public class ECItems {
	public static final DeferredRegister<Item> REGISTER = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

	public static final Map<ArmorType, ItemEntry<EmeraldArmorItem>> EMERALD_ARMOR = new EnumMap<>(ArmorType.class);
	public static final Map<ArmorType, ItemEntry<LapisArmorItem>> LAPIS_ARMOR = new EnumMap<>(ArmorType.class);
	public static final Map<ArmorType, ItemEntry<WoodenArmorItem>> WOODEN_ARMOR = new EnumMap<>(ArmorType.class);

	public static final ItemEntry<BlockItem> WARPED_WART = ItemEntry.register(
			"warped_wart", props -> new BlockItem(ECBlocks.Plant.WARPED_WART.get(), props.useItemDescriptionPrefix()), ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS
	);
	public static final ItemEntry<Item> BARK = ItemEntry.register(
			"bark", props -> new Item(props.cookingFuel(ContextIntProviders.COOKING_TIME_BAMBOO)), ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS
	);
	public static final ItemEntry<Item> CHILI = ItemEntry.register(
			"chili", props -> new Item(props.food(ECFoods.CHILI)) {
				@Override
				public ItemStack finishUsingItem(ItemStack itemStack, Level level, LivingEntity entity) {
					if(entity instanceof Player player) {
						player.getCooldowns().addCooldown(itemStack, 120);
					}
					return super.finishUsingItem(itemStack, level, entity);
				}
			}, ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<BlockItem> CHILI_SEED = ItemEntry.register(
			"chili_seed", props -> new BlockItem(ECBlocks.Plant.CHILI.get(), props.useItemDescriptionPrefix()), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> CABBAGE = ItemEntry.register(
			"cabbage", props -> new Item(props.food(ECFoods.CABBAGE)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<BlockItem> CABBAGE_SEED = ItemEntry.register(
			"cabbage_seed", props -> new BlockItem(ECBlocks.Plant.CABBAGE.get(), props.useItemDescriptionPrefix()), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<SpawnEggItem> PIGLIN_CUTEY_SPAWN_EGG = ItemEntry.register(
			"piglin_cutey_spawn_egg", props -> new SpawnEggItem(props.spawns(ECEntities.PIGLIN_CUTEY).dispensed(DispenseBehaviorIds.SPAWN_EGG)), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
	);
	public static final ItemEntry<SpawnEggItem> NETHER_PIGMAN_SPAWN_EGG = ItemEntry.register(
			"nether_pigman_spawn_egg", props -> new SpawnEggItem(props.spawns(ECEntities.NETHER_PIGMAN).dispensed(DispenseBehaviorIds.SPAWN_EGG)), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
	);
	public static final ItemEntry<SpawnEggItem> NETHER_LAMBMAN_SPAWN_EGG = ItemEntry.register(
			"nether_lambman_spawn_egg", props -> new SpawnEggItem(props.spawns(ECEntities.NETHER_LAMBMAN).dispensed(DispenseBehaviorIds.SPAWN_EGG)), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
	);
	public static final ItemEntry<SpawnEggItem> BIGEYE_SPAWN_EGG = ItemEntry.register(
			"bigeye_spawn_egg", props -> new SpawnEggItem(props.spawns(ECEntities.PURPLE_SPOTTED_BIGEYE).dispensed(DispenseBehaviorIds.SPAWN_EGG)), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
	);
	public static final ItemEntry<SpawnEggItem> HERRING_SPAWN_EGG = ItemEntry.register(
			"herring_spawn_egg", props -> new SpawnEggItem(props.spawns(ECEntities.HERRING).dispensed(DispenseBehaviorIds.SPAWN_EGG)), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
	);
	public static final ItemEntry<SpawnEggItem> SNAKEHEAD_SPAWN_EGG = ItemEntry.register(
			"snakehead_spawn_egg", props -> new SpawnEggItem(props.spawns(ECEntities.SNAKEHEAD).dispensed(DispenseBehaviorIds.SPAWN_EGG)), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
	);
	public static final ItemEntry<SpawnEggItem> WRAITH_SPAWN_EGG = ItemEntry.register(
			"wraith_spawn_egg", props -> new SpawnEggItem(props.spawns(ECEntities.WRAITH).dispensed(DispenseBehaviorIds.SPAWN_EGG)), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
	);
	public static final ItemEntry<SpawnEggItem> MANTA_SPAWN_EGG = ItemEntry.register(
			"manta_spawn_egg", props -> new SpawnEggItem(props.spawns(ECEntities.MANTA).dispensed(DispenseBehaviorIds.SPAWN_EGG)), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
	);
	public static final ItemEntry<SpawnEggItem> LUMINE_SPAWN_EGG = ItemEntry.register(
			"lumine_spawn_egg", props -> new SpawnEggItem(props.spawns(ECEntities.LUMINE).dispensed(DispenseBehaviorIds.SPAWN_EGG)), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
	);
	public static final ItemEntry<SpawnEggItem> WOMBAT_SPAWN_EGG = ItemEntry.register(
			"wombat_spawn_egg", props -> new SpawnEggItem(props.spawns(ECEntities.WOMBAT).dispensed(DispenseBehaviorIds.SPAWN_EGG)), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
	);

	public static final ItemEntry<Item> AGATE_APPLE = ItemEntry.register(
			"agate_apple", props -> new Item(props.rarity(Rarity.RARE).food(ECFoods.AGATE_APPLE, ECFoods.AGATE_APPLE_CONSUMABLE)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> JADE_APPLE = ItemEntry.register(
			"jade_apple", props -> new Item(props.rarity(Rarity.RARE).food(ECFoods.JADE_APPLE, ECFoods.JADE_APPLE_CONSUMABLE)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> GINKGO_NUT = ItemEntry.register(
			"ginkgo_nut", props -> new Item(props.food(ECFoods.GINKGO_NUT, ECFoods.GINKGO_NUT_CONSUMABLE)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> PEACH = ItemEntry.register(
			"peach", props -> new Item(props.food(ECFoods.PEACH)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> GOLDEN_PEACH = ItemEntry.register(
			"golden_peach", props -> new Item(props.food(ECFoods.GOLDEN_PEACH, ECFoods.GOLDEN_PEACH_CONSUMABLE)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);

	public static final ItemEntry<Item> POTION_COOKIE = ItemEntry.register(
			"potion_cookie", props -> new Item(props.food(ECFoods.POTION_COOKIE, ECFoods.POTION_COOKIE_CONSUMABLE)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> COOKED_TROPICAL_FISH = ItemEntry.register(
			"cooked_tropical_fish", props -> new Item(props.food(ECFoods.COOKED_TROPICAL_FISH)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> COOKED_PURPURACEUS_FUNGUS = ItemEntry.register(
			"cooked_purpuraceus_fungus", props -> new Item(props.food(ECFoods.COOKED_PURPURACEUS_FUNGUS, ECFoods.COOKED_PURPURACEUS_FUNGUS_CONSUMABLE)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> BOILED_EGG = ItemEntry.register(
			"boiled_egg", props -> new Item(props.food(ECFoods.BOILED_EGG)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> CHORUS_FLOWER_EGGDROP_SOUP = ItemEntry.register(
			"chorus_flower_eggdrop_soup", props -> new ChorusFlowerEggdropSoupItem(props.stacksTo(16).food(ECFoods.CHORUS_FLOWER_EGGDROP_SOUP).usingConvertsTo(Items.BOWL)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> CARAMELIZED_POTATO = ItemEntry.register(
			"caramelized_potato", props -> new Item(props.food(ECFoods.CARAMELIZED_POTATO)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> ROUGAMO = ItemEntry.register(
			"rougamo", props -> new Item(props.food(ECFoods.ROUGAMO)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> BEEF_AND_POTATO_STEW = ItemEntry.register(
			"beef_and_potato_stew", props -> new Item(props.stacksTo(16).food(ECFoods.BEEF_AND_POTATO_STEW).usingConvertsTo(Items.BOWL)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> BRAISED_CHICKEN = ItemEntry.register(
			"braised_chicken", props -> new Item(props.stacksTo(16).food(ECFoods.BRAISED_CHICKEN).usingConvertsTo(Items.BOWL)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> SAUERKRAUT_FISH = ItemEntry.register(
			"sauerkraut_fish", props -> new Item(props.stacksTo(16).food(ECFoods.SAUERKRAUT_FISH).usingConvertsTo(Items.BOWL)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<StickFoodItem> SAUSAGE = ItemEntry.register(
			"sausage", props -> new StickFoodItem(props.stacksTo(16).food(ECFoods.SAUSAGE).usingConvertsTo(Items.STICK)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<StickFoodItem> COOKED_SAUSAGE = ItemEntry.register(
			"cooked_sausage", props -> new StickFoodItem(props.stacksTo(16).food(ECFoods.COOKED_SAUSAGE).usingConvertsTo(Items.STICK)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<StickFoodItem> GLUTEN = ItemEntry.register(
			"gluten", props -> new StickFoodItem(props.stacksTo(16).food(ECFoods.GLUTEN).usingConvertsTo(Items.STICK)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> WARDEN_HEART = ItemEntry.register(
			"warden_heart", props -> new Item(props.rarity(Rarity.EPIC).food(ECFoods.WARDEN_HEART, ECFoods.WARDEN_HEART_CONSUMABLE)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> STIR_FRIED_WARDEN_HEART = ItemEntry.register(
			"stir_fried_warden_heart", props -> new Item(props.stacksTo(16).rarity(Rarity.EPIC).food(ECFoods.STIR_FRIED_WARDEN_HEART, ECFoods.STIR_FRIED_WARDEN_HEART_CONSUMABLE).usingConvertsTo(Items.BOWL)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> HERRING = ItemEntry.register(
			"herring", props -> new Item(props.food(ECFoods.HERRING)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> COOKED_HERRING = ItemEntry.register(
			"cooked_herring", props -> new Item(props.food(ECFoods.COOKED_HERRING)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> PURPLE_SPOTTED_BIGEYE = ItemEntry.register(
			"purple_spotted_bigeye", props -> new Item(props.food(ECFoods.PURPLE_SPOTTED_BIGEYE)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> COOKED_PURPLE_SPOTTED_BIGEYE = ItemEntry.register(
			"cooked_purple_spotted_bigeye", props -> new Item(props.food(ECFoods.COOKED_PURPLE_SPOTTED_BIGEYE)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> SNAKEHEAD = ItemEntry.register(
			"snakehead", props -> new Item(props.food(ECFoods.SNAKEHEAD)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> COOKED_SNAKEHEAD = ItemEntry.register(
			"cooked_snakehead", props -> new Item(props.food(ECFoods.COOKED_SNAKEHEAD)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<BottleFoodItem> APPLE_JUICE = ItemEntry.register(
			"apple_juice", props -> new BottleFoodItem(20, props.food(ECFoods.APPLE_JUICE, ECFoods.drink(20)).usingConvertsTo(Items.GLASS_BOTTLE)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<BottleFoodItem> BEETROOT_JUICE = ItemEntry.register(
			"beetroot_juice", props -> new BottleFoodItem(20, props.food(ECFoods.BEETROOT_JUICE, ECFoods.drink(20)).usingConvertsTo(Items.GLASS_BOTTLE)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<BottleFoodItem> CARROT_JUICE = ItemEntry.register(
			"carrot_juice", props -> new BottleFoodItem(20, props.food(ECFoods.CARROT_JUICE, ECFoods.drink(20)).usingConvertsTo(Items.GLASS_BOTTLE)) {
				@Override
				protected void additionalEffects(Level level, LivingEntity entity) {
					if(!level.isClientSide()) {
						entity.removeEffect(MobEffects.BLINDNESS);
						entity.removeEffect(MobEffects.DARKNESS);
					}
				}
			}, ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<BottleFoodItem> MELON_JUICE = ItemEntry.register(
			"melon_juice", props -> new BottleFoodItem(20, props.food(ECFoods.MELON_JUICE, ECFoods.drink(20)).usingConvertsTo(Items.GLASS_BOTTLE)) {
				@Override
				protected void additionalEffects(Level level, LivingEntity entity) {
					if(!level.isClientSide()) {
						if(entity.isOnFire()) {
							entity.clearFire();
						}
					}
				}
			}, ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<BottleFoodItem> PEACH_JUICE = ItemEntry.register(
			"peach_juice", props -> new BottleFoodItem(20, props.food(ECFoods.PEACH_JUICE, ECFoods.drink(20)).usingConvertsTo(Items.GLASS_BOTTLE)), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<BottleFoodItem> PUMPKIN_JUICE = ItemEntry.register(
			"pumpkin_juice", props -> new BottleFoodItem(20, props.food(ECFoods.PUMPKIN_JUICE, ECFoods.drink(20)).usingConvertsTo(Items.GLASS_BOTTLE)) {
				@Override
				protected void additionalEffects(Level level, LivingEntity entity) {
					if(!level.isClientSide()) {
						entity.removeEffect(MobEffects.WITHER);
					}
				}
			}, ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);

	public static final ItemEntry<Item> RESIN_SHARD = ItemEntry.register(
			"resin_shard", props -> new Item(props), ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS
	);
	public static final ItemEntry<Item> RESIN_BOTTLE = ItemEntry.register(
			"resin_bottle", props -> new Item(props.craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)), ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS
	);
	public static final ItemEntry<Item> WINDOW_FILM = ItemEntry.register(
			"window_film", props -> new Item(props), ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS
	);
	public static final ItemEntry<Item> THICK_WINDOW_FILM = ItemEntry.register(
			"thick_window_film", props -> new Item(props), ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS
	);

	public static final ItemEntry<Item> DIAMOND_NUGGET = ItemEntry.register(
			"diamond_nugget", props -> new Item(props), ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS
	);
	public static final ItemEntry<Item> EMERALD_NUGGET = ItemEntry.register(
			"emerald_nugget", props -> new Item(props), ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS
	);
	public static final ItemEntry<Item> LAPIS_NUGGET = ItemEntry.register(
			"lapis_nugget", props -> new Item(props), ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS
	);

	public static final ItemEntry<Item> IRON_CONCENTRATE = ItemEntry.register(
			"iron_concentrate", props -> new Item(props), ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS
	);
	public static final ItemEntry<Item> GOLD_CONCENTRATE = ItemEntry.register(
			"gold_concentrate", props -> new Item(props), ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS
	);
	public static final ItemEntry<Item> COPPER_CONCENTRATE = ItemEntry.register(
			"copper_concentrate", props -> new Item(props), ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS
	);

	public static final ItemEntry<Item> ROCK_BREAKER = ItemEntry.register(
			"rock_breaker", props -> new Item(props), ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS
	);

	public static final ItemEntry<ECBoatItem> GINKGO_BOAT = ItemEntry.register(
			"ginkgo_boat", props -> new ECBoatItem(false, ECBoat.ECBoatType.GINKGO, props.stacksTo(1)), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
	);
	public static final ItemEntry<ECBoatItem> PALM_BOAT = ItemEntry.register(
			"palm_boat", props -> new ECBoatItem(false, ECBoat.ECBoatType.PALM, props.stacksTo(1)), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
	);
	public static final ItemEntry<ECBoatItem> PEACH_BOAT = ItemEntry.register(
			"peach_boat", props -> new ECBoatItem(false, ECBoat.ECBoatType.PEACH, props.stacksTo(1)), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
	);

	public static final ItemEntry<ECBoatItem> GINKGO_CHEST_BOAT = ItemEntry.register(
			"ginkgo_chest_boat", props -> new ECBoatItem(true, ECBoat.ECBoatType.GINKGO, props.stacksTo(1)), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
	);
	public static final ItemEntry<ECBoatItem> PALM_CHEST_BOAT = ItemEntry.register(
			"palm_chest_boat", props -> new ECBoatItem(true, ECBoat.ECBoatType.PALM, props.stacksTo(1)), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
	);
	public static final ItemEntry<ECBoatItem> PEACH_CHEST_BOAT = ItemEntry.register(
			"peach_chest_boat", props -> new ECBoatItem(true, ECBoat.ECBoatType.PEACH, props.stacksTo(1)), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
	);

	public static final ItemEntry<MobBucketItem> HERRING_BUCKET = ItemEntry.register(
			"herring_bucket", props -> new MobBucketItem(() -> ECEntities.HERRING, () -> Fluids.WATER, () -> SoundEvents.BUCKET_EMPTY_FISH, props.stacksTo(1)), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
	);
	public static final ItemEntry<MobBucketItem> BIGEYE_BUCKET = ItemEntry.register(
			"bigeye_bucket", props -> new MobBucketItem(() -> ECEntities.PURPLE_SPOTTED_BIGEYE, () -> Fluids.WATER, () -> SoundEvents.BUCKET_EMPTY_FISH, props.stacksTo(1)), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
	);
	public static final ItemEntry<MobBucketItem> SNAKEHEAD_BUCKET = ItemEntry.register(
			"snakehead_bucket", props -> new MobBucketItem(() -> ECEntities.SNAKEHEAD, () -> Fluids.WATER, () -> SoundEvents.BUCKET_EMPTY_FISH, props.stacksTo(1)), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
	);

	public static final ItemEntry<Item> MINCED_BEEF = ItemEntry.register(
			"minced_beef", props -> new AbstractMincedMeatItem(props) {
				@Override
				public Item rawMeatItem() {
					return Items.BEEF;
				}
				@Override
				public Item cookedMeatItem() {
					return Items.COOKED_BEEF;
				}
			}, ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> MINCED_CHICKEN = ItemEntry.register(
			"minced_chicken", props -> new AbstractMincedMeatItem(props) {
				@Override
				public Item rawMeatItem() {
					return Items.CHICKEN;
				}
				@Override
				public Item cookedMeatItem() {
					return Items.COOKED_CHICKEN;
				}
			}, ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> MINCED_MUTTON = ItemEntry.register(
			"minced_mutton", props -> new AbstractMincedMeatItem(props) {
				@Override
				public Item rawMeatItem() {
					return Items.MUTTON;
				}
				@Override
				public Item cookedMeatItem() {
					return Items.COOKED_MUTTON;
				}
			}, ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> MINCED_PORK = ItemEntry.register(
			"minced_pork", props -> new AbstractMincedMeatItem(props) {
				@Override
				public Item rawMeatItem() {
					return Items.PORKCHOP;
				}
				@Override
				public Item cookedMeatItem() {
					return Items.COOKED_PORKCHOP;
				}
			}, ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> MINCED_RABBIT = ItemEntry.register(
			"minced_rabbit", props -> new AbstractMincedMeatItem(props) {
				@Override
				public Item rawMeatItem() {
					return Items.RABBIT;
				}
				@Override
				public Item cookedMeatItem() {
					return Items.COOKED_RABBIT;
				}
			}, ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> WHEAT_DOUGH = ItemEntry.register(
			"wheat_dough", props -> new Item(props), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<Item> WHEAT_FLOUR = ItemEntry.register(
			"wheat_flour", props -> new Item(props), ItemEntry.ItemGroupType.FOODS_AND_DRINKS
	);
	public static final ItemEntry<FarciFoodItem> RAW_DUMPLING = ItemEntry.register(
			"raw_dumpling", props -> new FarciFoodItem(props, 1, 0.3F, false, Lists.newArrayList()), null
	);
	public static final ItemEntry<FarciFoodItem> COOKED_DUMPLING = ItemEntry.register(
			"cooked_dumpling", props -> new FarciFoodItem(props, 2, 1.0F, true, Lists.newArrayList()), null
	);

	public static class CreateCompatItems {
		public static final ItemEntry<Item> ZINC_CONCENTRATE = ItemEntry.register(
				"zinc_concentrate", props -> new Item(props),
				ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS, ModsLoadedEventSubscriber.CREATE
		);

		private static void init() {}
	}

	public static class IECompatItems {
		public static final ItemEntry<Item> ALUMINUM_CONCENTRATE = ItemEntry.register(
				"aluminum_concentrate", props -> new Item(props),
				ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS, ModsLoadedEventSubscriber.IE
		);
		public static final ItemEntry<Item> LEAD_CONCENTRATE = ItemEntry.register(
				"lead_concentrate", props -> new Item(props),
				ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS, ModsLoadedEventSubscriber.IE
		);
		public static final ItemEntry<Item> SILVER_CONCENTRATE = ItemEntry.register(
				"silver_concentrate", props -> new Item(props),
				ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS, ModsLoadedEventSubscriber.IE
		);
		public static final ItemEntry<Item> NICKEL_CONCENTRATE = ItemEntry.register(
				"nickel_concentrate", props -> new Item(props),
				ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS, ModsLoadedEventSubscriber.IE
		);
		public static final ItemEntry<Item> URANIUM_CONCENTRATE = ItemEntry.register(
				"uranium_concentrate", props -> new Item(props),
				ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS, ModsLoadedEventSubscriber.IE
		);

		private static void init() {}
	}

	private ECItems() { }

	public static void init(BusGroup bus) {
		REGISTER.register(bus);

		for(ArmorType type : ArmorType.values()) {
			if(type == ArmorType.BODY) {
				// Armors for animals (since 1.20.5).
				continue;
			}
			EMERALD_ARMOR.put(type, ItemEntry.register(
					"emerald_" + type.getName().toLowerCase(Locale.ENGLISH), props -> new EmeraldArmorItem(type, props), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
			));
			LAPIS_ARMOR.put(type, ItemEntry.register(
					"lapis_" + type.getName().toLowerCase(Locale.ENGLISH), props -> new LapisArmorItem(type, props), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
			));
			WOODEN_ARMOR.put(type, ItemEntry.register(
					"wooden_" + type.getName().toLowerCase(Locale.ENGLISH), props -> new WoodenArmorItem(type, props), ItemEntry.ItemGroupType.TOOLS_AND_ARMORS
			));
		}

		CreateCompatItems.init();
		IECompatItems.init();
	}

	public static class ItemEntry<T extends Item> implements Supplier<T>, ItemLike {
		public enum ItemGroupType {
			BUILDING_BLOCKS,
			FUNCTIONAL_BLOCKS_AND_MATERIALS,
			TOOLS_AND_ARMORS,
			FOODS_AND_DRINKS
		}

		public static final List<ItemEntry<? extends Item>> BUILDING_BLOCKS = Lists.newArrayList();
		public static final List<ItemEntry<? extends Item>> FUNCTIONAL_BLOCKS_AND_MATERIALS = Lists.newArrayList();
		public static final List<ItemEntry<? extends Item>> TOOLS_AND_ARMORS = Lists.newArrayList();
		public static final List<ItemEntry<? extends Item>> FOODS_AND_DRINKS = Lists.newArrayList();

		private final RegistryObject<T> regObject;

		/**
		 * Item ids must be set before the item is constructed since 1.21.2.
		 * @return	Item properties with the id of the item set.
		 */
		public static Item.Properties props(String name) {
			return ECItemDataProperties.apply(name, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, name))));
		}

		private static ItemEntry<Item> simple(String name, ItemGroupType type) {
			return simple(name, $ -> { }, $ -> { }, type);
		}

		private static ItemEntry<Item> simple(String name, Consumer<Item.Properties> makeProps, Consumer<Item> processItem, ItemGroupType type) {
			return register(name, props -> {
				makeProps.accept(props);
				Item item = new Item(props);
				processItem.accept(item);
				return item;
			}, type);
		}

		static <T extends Item> ItemEntry<T> register(String name, Function<Item.Properties, ? extends T> make, @Nullable ItemGroupType type) {
			return new ItemEntry<>(REGISTER.register(name, () -> make.apply(props(name))), type);
		}

		/**
		 * The supplier must construct the item with properties whose id is set (see {@link #props(String)}).
		 */
		public static <T extends Item> ItemEntry<T> register(String name, Supplier<? extends T> make, @Nullable ItemGroupType type) {
			return new ItemEntry<>(REGISTER.register(name, make), type);
		}

		@SuppressWarnings("SameParameterValue")
		static <T extends Item> ItemEntry<T> register(String name, Function<Item.Properties, ? extends T> make, ItemGroupType type, boolean compat) {
			return new ItemEntry<>(REGISTER.register(name, () -> make.apply(props(name))), compat ? type : null);
		}

		private static <T extends Item> ItemEntry<T> of(T existing, ItemGroupType type) {
			return new ItemEntry<>(RegistryObject.create(getRegistryName(existing), ForgeRegistries.ITEMS), type);
		}

		private ItemEntry(RegistryObject<T> regObject, @Nullable ItemGroupType type) {
			this.regObject = regObject;
			if(type != null) {
				(switch (type) {
					case BUILDING_BLOCKS -> BUILDING_BLOCKS;
					case FUNCTIONAL_BLOCKS_AND_MATERIALS -> FUNCTIONAL_BLOCKS_AND_MATERIALS;
					case TOOLS_AND_ARMORS -> TOOLS_AND_ARMORS;
					case FOODS_AND_DRINKS -> FOODS_AND_DRINKS;
				}).add(this);
			}
		}

		@Override
		public T get() {
			return regObject.get();
		}

		@Override
		public Item asItem() {
			return regObject.get();
		}

		public Identifier getId() {
			return regObject.getId();
		}
	}
}
