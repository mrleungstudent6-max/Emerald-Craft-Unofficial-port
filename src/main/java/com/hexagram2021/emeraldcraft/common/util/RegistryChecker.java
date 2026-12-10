package com.hexagram2021.emeraldcraft.common.util;

import net.minecraft.locale.Language;
import net.minecraft.tags.BlockItemTags;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.*;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ConcretePowderBlock;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.server.ReloadableServerRegistries;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.CompositeEntryBase;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraftforge.common.Tags;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import static com.hexagram2021.emeraldcraft.common.util.RegistryHelper.getRegistryName;

@SuppressWarnings({"deprecation", "unused", "UnusedReturnValue", "OptionalGetWithoutIsPresent", "DataFlowIssue"})
public interface RegistryChecker {
	Set<Block> WHITELIST_NO_LOOT_TABLE_BLOCKS = ImmutableSet.of(
			Blocks.AIR, Blocks.VOID_AIR, Blocks.CAVE_AIR, Blocks.WATER, Blocks.LAVA, Blocks.LIGHT,
			Blocks.PISTON_HEAD, Blocks.MOVING_PISTON, Blocks.FIRE, Blocks.SOUL_FIRE, Blocks.END_PORTAL,
			Blocks.FROSTED_ICE, Blocks.END_GATEWAY, Blocks.END_PORTAL_FRAME, Blocks.COMMAND_BLOCK,
			Blocks.REPEATING_COMMAND_BLOCK, Blocks.CHAIN_COMMAND_BLOCK, Blocks.STRUCTURE_BLOCK, Blocks.STRUCTURE_VOID,
			Blocks.BUBBLE_COLUMN, Blocks.JIGSAW, Blocks.BARRIER
	);
	Set<Block> WHITELIST_NOT_IN_MINEABLE_TAGS = ImmutableSet.of(
			Blocks.COMMAND_BLOCK, Blocks.REPEATING_COMMAND_BLOCK, Blocks.CHAIN_COMMAND_BLOCK,
			Blocks.STRUCTURE_BLOCK, Blocks.JIGSAW
	);
	Set<Block> WHITELIST_NO_ITEM_BLOCKS = ImmutableSet.of(
			Blocks.AIR, Blocks.VOID_AIR, Blocks.CAVE_AIR, Blocks.WATER, Blocks.LAVA, Blocks.PISTON_HEAD,
			Blocks.MOVING_PISTON, Blocks.FIRE, Blocks.SOUL_FIRE, Blocks.END_PORTAL, Blocks.NETHER_PORTAL,
			Blocks.CANDLE_CAKE, Blocks.END_GATEWAY, Blocks.FROSTED_ICE, Blocks.BUBBLE_COLUMN
	);

	static void registryCheck(ReloadableServerRegistries.Holder lootDataManager) {
		ForgeRegistries.BLOCKS.forEach(block -> {
			Identifier id = getRegistryName(block);
			Item blockItem = block.asItem();
			if(!WHITELIST_NO_ITEM_BLOCKS.contains(block) && (!id.getPath().startsWith("potted_") && !id.getPath().endsWith("_candle_cake")) && blockItem.equals(Items.AIR)) {
				ECLogger.warn("[Registry Check] No BlockItem registered for block %s.".formatted(id));
			}
			//vanilla tags
			tagCheckSuffix(id, block, blockItem, "_slab", BlockTags.SLABS, BlockItemTags.SLABS.item());
			tagCheckSuffix(id, block, blockItem, "_stairs", BlockTags.STAIRS, BlockItemTags.STAIRS.item());
			tagCheckSuffix(id, block, blockItem, "_wall", BlockTags.WALLS, ItemTags.WALLS);
			tagCheckSuffix(id, block, blockItem, "_planks", BlockTags.PLANKS, ItemTags.PLANKS);
			tagCheckSuffix(id, block, blockItem, "_button", BlockTags.BUTTONS, BlockItemTags.BUTTONS.item());
			tagCheckSuffix(id, block, blockItem, "_door", BlockTags.DOORS, BlockItemTags.DOORS.item());
			tagCheckSuffix(id, block, blockItem, "_trapdoor", BlockTags.TRAPDOORS, BlockItemTags.TRAPDOORS.item());
			tagCheckSuffix(id, block, blockItem, "_fence", BlockTags.FENCES, BlockItemTags.FENCES.item());
			tagCheckSuffix(id, block, blockItem, "_fence_gate", BlockTags.FENCE_GATES, ItemTags.FENCE_GATES);
			tagCheckSuffix(id, block, "_pressure_plates", BlockTags.PRESSURE_PLATES);
			tagCheckSuffix(id, block, blockItem, "_leaves", BlockTags.LEAVES, ItemTags.LEAVES);
			tagCheckSuffix(id, block, "_wall_hanging_sign", BlockTags.WALL_HANGING_SIGNS).ifFailed(
					() -> tagCheckSuffix(id, block, blockItem, "_hanging_sign", BlockTags.CEILING_HANGING_SIGNS, ItemTags.HANGING_SIGNS).or(
							tagCheckSuffix(id, block, "_wall_sign", BlockTags.WALL_SIGNS)
					)
			).ifFailed(
					() -> tagCheckSuffix(id, block, blockItem, "_sign", BlockTags.STANDING_SIGNS, ItemTags.SIGNS)
			);
			tagCheckSuffix(id, block, blockItem, "_bed", BlockTags.BEDS, ItemTags.BEDS);
			tagCheckPrefix(id, block, "potted_", BlockTags.FLOWER_POTS).ifFailed(
					() -> tagCheckSuffix(id, block, blockItem, "_sapling", BlockItemTags.SAPLINGS.block(), ItemTags.SAPLINGS)
			);
			tagCheckSuffix(id, block, blockItem, "_rail", BlockTags.RAILS, ItemTags.RAILS);
			tagCheckSuffix(id, block, "_cauldron", BlockTags.CAULDRONS);

			tagCheckSuffix(id, block, blockItem, "_wool", BlockTags.WOOL, ItemTags.WOOL);
			tagCheckSuffix(id, block, blockItem, "_log", BlockTags.LOGS, ItemTags.LOGS);
			tagCheckSuffix(id, block, blockItem, "_wood", BlockTags.LOGS, ItemTags.LOGS);
			tagCheckSuffix(id, block, blockItem, "_stem", BlockTags.LOGS, ItemTags.LOGS);
			tagCheckSuffix(id, block, blockItem, "_hyphae", BlockTags.LOGS, ItemTags.LOGS);
			tagCheckSuffix(id, block, "_nylium", BlockTags.NYLIUM);
			tagCheckSuffix(id, block, blockItem, "_sand", BlockTags.SAND, ItemTags.SAND);
			tagCheckSuffix(id, "_glazed_terracotta").ifFailed(
					() -> tagCheckSuffix(id, block, blockItem, "_terracotta", BlockTags.TERRACOTTA, ItemTags.TERRACOTTA)
			);

			tagCheckSubstr(id, block, blockItem, "gold", BlockTags.GUARDED_BY_PIGLINS, ItemTags.PIGLIN_LOVED);

			//forge tags
			tagCheckSuffix(id, block, blockItem, "_ore", Tags.Blocks.ORES, Tags.Items.ORES).ifFailed(
					() -> tagCheckPrefix(id, block, blockItem, "ore_", Tags.Blocks.ORES, Tags.Items.ORES)
			);
			tagCheckSuffix(id, blockItem, "_seed", Tags.Items.SEEDS).ifFailed(
					() -> tagCheckPrefix(id, blockItem, "seed_", Tags.Items.SEEDS)
			);

			if(!WHITELIST_NO_LOOT_TABLE_BLOCKS.contains(block)) {
				if(block.getLootTable().isEmpty() || lootDataManager.getLootTable(block.getLootTable().get()).equals(LootTable.EMPTY)) {
					ECLogger.warn("[Registry Check] Missing loot table for block %s.".formatted(id));
				}
				if(block.defaultBlockState().requiresCorrectToolForDrops()) {
					checkIn(id, block, "mineable", BlockTags.MINEABLE_WITH_AXE, BlockTags.MINEABLE_WITH_HOE, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.MINEABLE_WITH_SHOVEL);
				}
			}
		});
	}

	Set<Item> ENTRANCES = Util.make(Sets.newIdentityHashSet(), set -> set.addAll(ImmutableSet.of(
			Items.AIR, Items.BARRIER, Items.COMMAND_BLOCK, Items.END_PORTAL_FRAME, Items.JIGSAW, Items.LIGHT,
			Items.CHAIN_COMMAND_BLOCK, Items.STRUCTURE_BLOCK, Items.REPEATING_COMMAND_BLOCK, Items.STRUCTURE_VOID,

			Items.SUSPICIOUS_SAND, Items.SUSPICIOUS_GRAVEL, Items.BUNDLE, Items.FILLED_MAP,
			Items.WATER_BUCKET, Items.LAVA_BUCKET, Items.POWDER_SNOW_BUCKET, Items.MILK_BUCKET,
			Items.PUFFERFISH_BUCKET, Items.SALMON_BUCKET, Items.COD_BUCKET, Items.TROPICAL_FISH_BUCKET,
			Items.AXOLOTL_BUCKET, Items.TADPOLE_BUCKET,
			Items.EGG, Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION,
			Items.DRAGON_EGG, Items.DRAGON_BREATH, Items.ENCHANTED_BOOK, Items.HONEYCOMB, Items.TURTLE_SCUTE, Items.NETHER_STAR,
			Items.CHIPPED_ANVIL, Items.DAMAGED_ANVIL,

			Items.CREEPER_HEAD, Items.PIGLIN_HEAD, Items.PLAYER_HEAD, Items.ZOMBIE_HEAD, Items.SKELETON_SKULL,
			Items.ENDER_DRAGON_SPAWN_EGG, Items.WITHER_SPAWN_EGG
	)));

	/**
	 * API for recipe check.
	 * @param item  Natural resource item, not crafted by any other items.
	 */
	static void addEntranceItem(Item item) {
		ENTRANCES.add(item);
	}

	List<Pair<Item, Item>> EXTRA_RELATIONS = Util.make(Lists.newArrayList(), list -> list.addAll(ImmutableList.of(
			Pair.of(Items.COPPER_BLOCK.weathering().unaffected(), Items.COPPER_BLOCK.weathering().exposed()),
			Pair.of(Items.COPPER_BLOCK.weathering().exposed(), Items.COPPER_BLOCK.weathering().weathered()),
			Pair.of(Items.COPPER_BLOCK.weathering().weathered(), Items.COPPER_BLOCK.weathering().oxidized())
	)));

	/**
	 * API for recipe check.
	 * @param from  For example, copper_block in copper_block -> exposed_copper relation.
	 * @param to    For example, exposed_copper in copper_block -> exposed_copper relation.
	 */
	static void addRelation(Item from, Item to) {
		EXTRA_RELATIONS.add(Pair.of(from, to));
	}

	@SuppressWarnings("ConstantValue")
	static void recipeCheck(ReloadableServerRegistries.Holder lootDataManager, RecipeManager recipeManager, RegistryAccess registryAccess) {
		ItemGraph graph = new ItemGraph();
		ContextMap displayContext = new ContextMap.Builder().withParameter(SlotDisplayContext.REGISTRIES, registryAccess).create(SlotDisplayContext.CONTEXT);
		recipeManager.getRecipes().forEach(recipeHolder ->  {
			Recipe<?> recipe = recipeHolder.value();
			// Recipes are no longer synchronized to clients and expose their ingredients by placement info and their results by displays since 1.21.2.
			List<Ingredient> ingredients = Lists.newArrayList(recipe.placementInfo().ingredients());
			if(recipe instanceof SmithingTransformRecipe smithingTransformRecipe)  {
				ingredients.clear();
				RegistryChecker.<Optional<Ingredient>>getPrivate(SmithingTransformRecipe.class, smithingTransformRecipe, "template").ifPresent(ingredients::add);
				RegistryChecker.<Optional<Ingredient>>getPrivate(SmithingTransformRecipe.class, smithingTransformRecipe, "base").ifPresent(ingredients::add);
				RegistryChecker.<Optional<Ingredient>>getPrivate(SmithingTransformRecipe.class, smithingTransformRecipe, "addition").ifPresent(ingredients::add);
			}
			List<ItemStack> results = Lists.newArrayList();
			recipe.display().forEach(display -> results.addAll(display.result().resolveForStacks(displayContext)));
			results.forEach(result -> ingredients.forEach(
					ingredient -> ingredient.items().forEach(holder -> graph.addEdge(holder.value(), result.getItem()))
			));
		});
		ForgeRegistries.ENTITY_TYPES.forEach(entityType -> {
			if (entityType.getDefaultLootTable().isPresent()) {
				LootTable table = lootDataManager.getLootTable(entityType.getDefaultLootTable().get());
				if (!table.equals(LootTable.EMPTY)) {
					forEachEntry(table, entry -> {
						if (entry instanceof LootItem lootItem) {
							addEntranceItem(getLootItem(lootItem));
						}
					});
				}
			}
		});
		lootDataManager.lookup().lookupOrThrow(Registries.LOOT_TABLE).listElementIds().map(ResourceKey::identifier).forEach(tableId -> {
			LootTable table = lootDataManager.getLootTable(ResourceKey.create(Registries.LOOT_TABLE, tableId));
			ContextKeySet type = RegistryChecker.<ContextKeySet>getPrivate(LootTable.class, table, "paramSet");
			if(type.equals(LootContextParamSets.CHEST) ||
					type.equals(LootContextParamSets.ARCHAEOLOGY) ||
					type.equals(LootContextParamSets.FISHING)) {
				if (!table.equals(LootTable.EMPTY)) {
					forEachEntry(table, entry -> {
						if (entry instanceof LootItem lootItem) {
							addEntranceItem(getLootItem(lootItem));
						}
					});
				}
			}
		});
		EXTRA_RELATIONS.forEach(pair -> graph.addEdge(pair.getLeft(), pair.getRight()));
		RegistryChecker.<CreativeModeTab.DisplayItemsGenerator>getPrivate(CreativeModeTab.class, Objects.requireNonNull(registryAccess.lookupOrThrow(Registries.CREATIVE_MODE_TAB).getValue(CreativeModeTabs.NATURAL_BLOCKS)), "displayItemsGenerator")
				.accept(null, (itemStack, ignored) -> addEntranceItem(itemStack.getItem()));
		RegistryChecker.<CreativeModeTab.DisplayItemsGenerator>getPrivate(CreativeModeTab.class, Objects.requireNonNull(registryAccess.lookupOrThrow(Registries.CREATIVE_MODE_TAB).getValue(CreativeModeTabs.SPAWN_EGGS)), "displayItemsGenerator")
				.accept(null, (itemStack, ignored) -> addEntranceItem(itemStack.getItem()));

		ForgeRegistries.ITEMS.forEach(item -> {
			addEdgesForLoot(item, graph, lootDataManager);
			if(item instanceof BlockItem blockItem) {
				Block block = blockItem.getBlock();
				BlockState blockState;
				if((blockState = AxeItem.getAxeStrippingState(block.defaultBlockState())) != null) {
					graph.addEdge(item, blockState.getBlock().asItem());
				}
				if((blockState = ShovelItem.getShovelPathingState(block.defaultBlockState())) != null) {
					graph.addEdge(item, blockState.getBlock().asItem());
				}
				if(InfestedBlock.isCompatibleHostBlock(block.defaultBlockState())) {
					graph.addEdge(item, InfestedBlock.infestedStateByHost(block.defaultBlockState()).getBlock().asItem());
				}
				if(block instanceof ConcretePowderBlock concretePowderBlock) {
					graph.addEdge(item, RegistryChecker.<Block>getPrivate(ConcretePowderBlock.class, concretePowderBlock, "concrete").asItem());
				}
			}
		});

		ENTRANCES.forEach(graph::visit);

		ForgeRegistries.ITEMS.forEach(item -> graph.degreeIfNotVisited(item).ifPresent(
				degree -> ECLogger.warn("[Recipe Check] Found a non-natural item %s without any recipes or loot tables (degree = %d).".formatted(getRegistryName(item), degree))
		));
	}

	Set<Item> ITEMS_ALREADY_ADDED_EDGES = Sets.newIdentityHashSet();
	private static void addEdgesForLoot(Item item, ItemGraph graph, ReloadableServerRegistries.Holder lootDataManager) {
		if(ITEMS_ALREADY_ADDED_EDGES.contains(item)) {
			return;
		}
		ITEMS_ALREADY_ADDED_EDGES.add(item);
		if (item instanceof BlockItem blockItem) {
			Block block = blockItem.getBlock();
			if (block.getLootTable().isPresent()) {
				LootTable table = lootDataManager.getLootTable(block.getLootTable().get());
				if (!table.equals(LootTable.EMPTY)) {
					forEachEntry(table, entry -> addEdgeForLootTableEntry(item, entry, graph, lootDataManager));
				}
			}
		}
	}

	private static void addEdgeForLootTableEntry(Item item, LootPoolEntryContainer entryContainer, ItemGraph graph, ReloadableServerRegistries.Holder lootDataManager) {
		if (entryContainer instanceof LootItem lootItem) {
			graph.addEdge(item, getLootItem(lootItem));
		} else if(entryContainer instanceof CompositeEntryBase compositeEntry) {
			RegistryChecker.<List<LootPoolEntryContainer>>getPrivate(CompositeEntryBase.class, compositeEntry, "children")
					.forEach(entry -> addEdgeForLootTableEntry(item, entry, graph, lootDataManager));
		} else if(entryContainer instanceof NestedLootTable nestedLootTable) {
			Either<ResourceKey<LootTable>, LootTable> contents = getPrivate(NestedLootTable.class, nestedLootTable, "contents");
			LootTable table = contents.map(lootDataManager::getLootTable, inline -> inline);
			forEachEntry(table, entry -> addEdgeForLootTableEntry(item, entry, graph, lootDataManager));
		}
	}

	// Private members of vanilla classes are read reflectively (Forge 1.21 uses official names at runtime), so this debug utility
	// does not depend on access transformers.
	@SuppressWarnings("unchecked")
	private static <T> T getPrivate(Class<?> clazz, Object instance, String fieldName) {
		return (T)Objects.requireNonNull(ObfuscationReflectionHelper.getPrivateValue((Class<Object>)clazz, instance, fieldName));
	}

	private static Item getLootItem(LootItem lootItem) {
		return RegistryChecker.<Holder<Item>>getPrivate(LootItem.class, lootItem, "item").value();
	}

	private static void forEachEntry(LootTable table, Consumer<LootPoolEntryContainer> consumer) {
		RegistryChecker.<List<LootPool>>getPrivate(LootTable.class, table, "pools").forEach(
				pool -> RegistryChecker.<List<LootPoolEntryContainer>>getPrivate(LootPool.class, pool, "entries").forEach(consumer)
		);
	}

	static void i18nCheck() {
		ForgeRegistries.BLOCKS.forEach(block -> {
			Identifier id = getRegistryName(block);
			if(!Language.getInstance().has(block.getDescriptionId())) {
				ECLogger.warn("[I18n Check] Missing I18n for block %s.".formatted(id));
			}
		});
		ForgeRegistries.ITEMS.forEach(item -> {
			Identifier id = getRegistryName(item);
			if(!Language.getInstance().has(item.getDescriptionId())) {
				ECLogger.warn("[I18n Check] Missing I18n for item %s.".formatted(id));
			}
		});
		ForgeRegistries.ENTITY_TYPES.forEach(entityType -> {
			Identifier id = getRegistryName(entityType);
			if(!Language.getInstance().has(entityType.getDescriptionId())) {
				ECLogger.warn("[I18n Check] Missing I18n for entity type %s.".formatted(id));
			}
		});
		ForgeRegistries.SOUND_EVENTS.forEach(soundEvent -> {
			Identifier id = soundEvent.location();
			WeighedSoundEvents weighedSoundEvents = Minecraft.getInstance().getSoundManager().getSoundEvent(id);
			if(weighedSoundEvents != null &&
					weighedSoundEvents.getSubtitle() instanceof MutableComponent translatableComponent &&
					translatableComponent.getContents() instanceof TranslatableContents translatableContents &&
					!Language.getInstance().has(translatableContents.getKey())) {
				ECLogger.warn("[I18n Check] Missing I18n for subtitle of sound %s.".formatted(id));
			}
		});
	}

	static CheckResult tagCheckSubstr(Identifier id, String substr) {
		return new CheckResult(id.getPath().contains(substr));
	}
	static CheckResult tagCheckSubstr(Identifier id, Block block, Item blockItem, String substr, TagKey<Block> blockTag, TagKey<Item> itemTag) {
		if(id.getPath().contains(substr)) {
			boolean error = false;
			substr = substr.replace('_', ' ');
			if(!block.builtInRegistryHolder().is(blockTag)) {
				ECLogger.warn("[Registry Check] Likely %s block %s is not in tag %s.".formatted(substr, id, blockTag));
				error = true;
			}
			if(!blockItem.builtInRegistryHolder().is(itemTag)) {
				ECLogger.warn("[Registry Check] Likely %s item %s is not in tag %s.".formatted(substr, id, itemTag));
				error = true;
			}
			return new CheckResult(true, error);
		}
		return new CheckResult(false);
	}
	static CheckResult tagCheckSubstr(Identifier id, Block block, String substr, TagKey<Block> blockTag) {
		if(id.getPath().contains(substr)) {
			boolean error = false;
			substr = substr.replace('_', ' ');
			if(!block.builtInRegistryHolder().is(blockTag)) {
				ECLogger.warn("[Registry Check] Likely %s block %s is not in tag %s.".formatted(substr, id, blockTag));
				error = true;
			}
			return new CheckResult(true, error);
		}
		return new CheckResult(false);
	}
	static CheckResult tagCheckSubstr(Identifier id, Item item, String substr, TagKey<Item> itemTag) {
		if(id.getPath().contains(substr)) {
			boolean error = false;
			substr = substr.replace('_', ' ');
			if(!item.builtInRegistryHolder().is(itemTag)) {
				ECLogger.warn("[Registry Check] Likely %s item %s is not in tag %s.".formatted(substr, id, itemTag));
				error = true;
			}
			return new CheckResult(true, error);
		}
		return new CheckResult(false);
	}

	static CheckResult tagCheckSuffix(Identifier id, String suffix) {
		return new CheckResult(id.getPath().endsWith(suffix));
	}
	static CheckResult tagCheckSuffix(Identifier id, Block block, Item blockItem, String suffix, TagKey<Block> blockTag, TagKey<Item> itemTag) {
		if(id.getPath().endsWith(suffix)) {
			boolean error = false;
			suffix = suffix.substring(1).replace('_', ' ');
			if(!block.builtInRegistryHolder().is(blockTag)) {
				ECLogger.warn("[Registry Check] Likely %s block %s is not in tag %s.".formatted(suffix, id, blockTag));
				error = true;
			}
			if(!blockItem.builtInRegistryHolder().is(itemTag)) {
				ECLogger.warn("[Registry Check] Likely %s item %s is not in tag %s.".formatted(suffix, id, itemTag));
				error = true;
			}
			return new CheckResult(true, error);
		}
		return new CheckResult(false);
	}
	static CheckResult tagCheckSuffix(Identifier id, Block block, String suffix, TagKey<Block> blockTag) {
		if(id.getPath().endsWith(suffix)) {
			boolean error = false;
			suffix = suffix.substring(1).replace('_', ' ');
			if(!block.builtInRegistryHolder().is(blockTag)) {
				ECLogger.warn("[Registry Check] Likely %s block %s is not in tag %s.".formatted(suffix, id, blockTag));
				error = true;
			}
			return new CheckResult(true, error);
		}
		return new CheckResult(false);
	}
	static CheckResult tagCheckSuffix(Identifier id, Item item, String suffix, TagKey<Item> itemTag) {
		if(id.getPath().endsWith(suffix)) {
			boolean error = false;
			suffix = suffix.substring(1).replace('_', ' ');
			if(!item.builtInRegistryHolder().is(itemTag)) {
				ECLogger.warn("[Registry Check] Likely %s item %s is not in tag %s.".formatted(suffix, id, itemTag));
				error = true;
			}
			return new CheckResult(true, error);
		}
		return new CheckResult(false);
	}

	static CheckResult tagCheckPrefix(Identifier id, String prefix) {
		return new CheckResult(id.getPath().startsWith(prefix));
	}
	static CheckResult tagCheckPrefix(Identifier id, Block block, Item blockItem, String prefix, TagKey<Block> blockTag, TagKey<Item> itemTag) {
		if(id.getPath().startsWith(prefix)) {
			boolean error = false;
			prefix = prefix.substring(0, prefix.length() - 1).replace('_', ' ');
			if(!block.builtInRegistryHolder().is(blockTag)) {
				ECLogger.warn("[Registry Check] Likely %s block %s is not in tag %s.".formatted(prefix, id, blockTag));
				error = true;
			}
			if(!blockItem.builtInRegistryHolder().is(itemTag)) {
				ECLogger.warn("[Registry Check] Likely %s item %s is not in tag %s.".formatted(prefix, id, itemTag));
				error = true;
			}
			return new CheckResult(true, error);
		}
		return new CheckResult(false);
	}
	static CheckResult tagCheckPrefix(Identifier id, Block block, String prefix, TagKey<Block> blockTag) {
		if(id.getPath().startsWith(prefix)) {
			boolean error = false;
			prefix = prefix.substring(0, prefix.length() - 1).replace('_', ' ');
			if(!block.builtInRegistryHolder().is(blockTag)) {
				ECLogger.warn("[Registry Check] Likely %s block %s is not in tag %s.".formatted(prefix, id, blockTag));
				error = true;
			}
			return new CheckResult(true, error);
		}
		return new CheckResult(false);
	}
	static CheckResult tagCheckPrefix(Identifier id, Item item, String prefix, TagKey<Item> itemTag) {
		if(id.getPath().startsWith(prefix)) {
			boolean error = false;
			prefix = prefix.substring(0, prefix.length() - 1).replace('_', ' ');
			if(!item.builtInRegistryHolder().is(itemTag)) {
				ECLogger.warn("[Registry Check] Likely %s item %s is not in tag %s.".formatted(prefix, id, itemTag));
				error = true;
			}
			return new CheckResult(true, error);
		}
		return new CheckResult(false);
	}

	@SafeVarargs
	static CheckResult checkIn(Identifier id, Block block, String tagDesc, TagKey<Block>... blockTags) {
		boolean error = true;
		Holder.Reference<Block> holder = block.builtInRegistryHolder();
		for(TagKey<Block> blockTag: blockTags) {
			if(holder.is(blockTag)) {
				error = false;
				break;
			}
		}
		if(error) {
			ECLogger.warn("[Registry Check] Block %s is not in any of the `%s` tags.".formatted(id, tagDesc));
		}
		return new CheckResult(true, error);
	}

	@SafeVarargs
	static CheckResult checkNotIn(Identifier id, Block block, TagKey<Block>... blockTags) {
		boolean error = false;
		Holder.Reference<Block> holder = block.builtInRegistryHolder();
		for(TagKey<Block> blockTag: blockTags) {
			if(holder.is(blockTag)) {
				error = true;
				ECLogger.warn("[Registry Check] Block %s is not supposed to be in tag %s.".formatted(id, blockTag));
				break;
			}
		}
		return new CheckResult(true, error);
	}

	class CheckResult {
		private final boolean matches;
		private final boolean error;

		public CheckResult(boolean matches) {
			this(matches, false);
		}

		public CheckResult(boolean matches, boolean error) {
			this.matches = matches;
			this.error = error;
		}

		public CheckResult ifFailed(Supplier<CheckResult> next) {
			return this.matches ? this : next.get();
		}

		public CheckResult ifError(Supplier<CheckResult> next) {
			return this.error ? this : next.get();
		}

		public CheckResult or(CheckResult other) {
			return new CheckResult(this.matches || other.matches, this.error || other.error);
		}
	}
}
