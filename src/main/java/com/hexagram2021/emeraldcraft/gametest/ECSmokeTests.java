package com.hexagram2021.emeraldcraft.gametest;

import net.minecraft.world.entity.EntityTypes;
import net.minecraftforge.gametest.GameTest;
import net.minecraftforge.gametest.GameTestNamespace;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

/**
 * Smoke tests, only run by the gameTestServer run configuration: every block, item, entity and placed feature of
 * the mod is exercised once in a live world.
 */
@GameTestNamespace(MODID)
public final class ECSmokeTests {
	/**
	 * Test functions live in the static registry {@link Registries#TEST_FUNCTION} since 1.21.5, the test instances that run
	 * them are data-driven ({@code data/emeraldcraft/test_instance/*.json}).
	 */
	public static void registerTestFunctions(BiConsumer<Identifier, Consumer<GameTestHelper>> register) {
		register.accept(Identifier.fromNamespaceAndPath(MODID, "smoke_blocks"), ECSmokeTests::blocks);
		register.accept(Identifier.fromNamespaceAndPath(MODID, "smoke_items"), ECSmokeTests::items);
		register.accept(Identifier.fromNamespaceAndPath(MODID, "smoke_entities"), ECSmokeTests::entities);
		register.accept(Identifier.fromNamespaceAndPath(MODID, "smoke_features"), ECSmokeTests::features);
		register.accept(Identifier.fromNamespaceAndPath(MODID, "smoke_trades"), ECSmokeTests::trades);
	}

	private static final BlockPos POS = new BlockPos(1, 1, 1);

	@GameTest(maxTicks = 400)
	public static void blocks(GameTestHelper helper) {
		List<String> failures = new ArrayList<>();
		for(Map.Entry<net.minecraft.resources.ResourceKey<Block>, Block> entry : BuiltInRegistries.BLOCK.entrySet()) {
			Identifier id = entry.getKey().identifier();
			if(!id.getNamespace().equals(MODID)) {
				continue;
			}
			try {
				for(BlockState state : entry.getValue().getStateDefinition().getPossibleStates()) {
					helper.setBlock(POS, state);
					ServerLevel level = helper.getLevel();
					BlockPos abs = helper.absolutePos(POS);
					state.randomTick(level, abs, level.getRandom());
					state.tick(level, abs, level.getRandom());
					state.getShape(level, abs);
					Block.getDrops(state, level, abs, level.getBlockEntity(abs));
				}
				new ItemStack(entry.getValue()).getHoverName();
			} catch(Throwable t) {
				failures.add(id + ": " + t);
			}
			helper.setBlock(POS, Blocks.AIR);
		}
		finish(helper, failures);
	}

	@GameTest(maxTicks = 400)
	public static void items(GameTestHelper helper) {
		List<String> failures = new ArrayList<>();
		for(Map.Entry<net.minecraft.resources.ResourceKey<Item>, Item> entry : BuiltInRegistries.ITEM.entrySet()) {
			Identifier id = entry.getKey().identifier();
			if(!id.getNamespace().equals(MODID)) {
				continue;
			}
			try {
				ItemStack stack = new ItemStack(entry.getValue());
				stack.getHoverName();
				stack.getTooltipLines(Item.TooltipContext.of(helper.getLevel()), null, net.minecraft.world.item.TooltipFlag.NORMAL);
				var ops = helper.getLevel().registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
				ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, stack).getOrThrow()).getOrThrow();
			} catch(Throwable t) {
				failures.add(id + ": " + t);
			}
		}
		finish(helper, failures);
	}

	@GameTest(maxTicks = 400)
	public static void entities(GameTestHelper helper) {
		List<String> failures = new ArrayList<>();
		List<Entity> spawned = new ArrayList<>();
		for(Map.Entry<net.minecraft.resources.ResourceKey<EntityType<?>>, EntityType<?>> entry : BuiltInRegistries.ENTITY_TYPE.entrySet()) {
			Identifier id = entry.getKey().identifier();
			if(!id.getNamespace().equals(MODID)) {
				continue;
			}
			try {
				Entity entity = entry.getValue().spawn(helper.getLevel(), helper.absolutePos(POS), EntitySpawnReason.COMMAND);
				if(entity == null) {
					failures.add(id + ": could not be spawned");
				} else {
					spawned.add(entity);
				}
			} catch(Throwable t) {
				failures.add(id + ": " + t);
			}
		}
		// Let the entities live (AI, brains, saving) for a while before checking the result.
		helper.runAfterDelay(100, () -> {
			for(Entity entity : spawned) {
				try {
					entity.saveWithoutId(net.minecraft.world.level.storage.TagValueOutput.createWithContext(
							net.minecraft.util.ProblemReporter.DISCARDING, entity.registryAccess()
					));
				} catch(Throwable t) {
					failures.add(entity.getType() + ": " + t);
				}
				entity.discard();
			}
			finish(helper, failures);
		});
	}

	@GameTest(maxTicks = 400)
	public static void features(GameTestHelper helper) {
		List<String> failures = new ArrayList<>();
		ServerLevel level = helper.getLevel();
		BlockPos origin = helper.absolutePos(POS).offset(64, 0, 64);
		level.registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE).listElements().forEach((Holder.Reference<net.minecraft.world.level.levelgen.feature.ConfiguredFeature<?, ?>> holder) -> {
			Identifier id = holder.key().identifier();
			if(!id.getNamespace().equals(MODID)) {
				return;
			}
			try {
				holder.value().place(level, level.getChunkSource().getGenerator(), level.getRandom(), origin);
			} catch(Throwable t) {
				failures.add(id + ": " + t);
			}
		});
		finish(helper, failures);
	}

	/**
	 * Villager and wandering trader offers are data-driven since 26.1, the mod's code-driven offers are appended by mixins.
	 */
	@GameTest(maxTicks = 400)
	public static void trades(GameTestHelper helper) {
		List<String> failures = new ArrayList<>();
		ServerLevel level = helper.getLevel();
		for(net.minecraft.world.entity.npc.villager.VillagerProfession profession : net.minecraftforge.registries.ForgeRegistries.VILLAGER_PROFESSIONS) {
			Identifier id = net.minecraftforge.registries.ForgeRegistries.VILLAGER_PROFESSIONS.getKey(profession);
			if(id == null || !id.getNamespace().equals(MODID)) {
				continue;
			}
			try {
				net.minecraft.world.entity.npc.villager.Villager villager = EntityTypes.VILLAGER.spawn(level, helper.absolutePos(POS), EntitySpawnReason.COMMAND);
				if(villager == null) {
					failures.add(id + ": villager could not be spawned");
					continue;
				}
				villager.setVillagerData(villager.getVillagerData().withProfession(
						net.minecraftforge.registries.ForgeRegistries.VILLAGER_PROFESSIONS.getHolder(profession).orElseThrow()
				).withLevel(1));
				if(villager.getOffers().isEmpty()) {
					failures.add(id + ": no offers");
				}
				villager.discard();
			} catch(Throwable t) {
				failures.add(id + ": " + t);
			}
		}
		for(EntityType<? extends net.minecraft.world.entity.npc.villager.AbstractVillager> type : List.of(
				EntityTypes.WANDERING_TRADER,
				com.hexagram2021.emeraldcraft.common.register.ECEntities.PIGLIN_CUTEY,
				com.hexagram2021.emeraldcraft.common.register.ECEntities.NETHER_PIGMAN,
				com.hexagram2021.emeraldcraft.common.register.ECEntities.NETHER_LAMBMAN
		)) {
			try {
				net.minecraft.world.entity.npc.villager.AbstractVillager trader = type.spawn(level, helper.absolutePos(POS), EntitySpawnReason.COMMAND);
				if(trader == null) {
					failures.add(type + ": could not be spawned");
				} else {
					if(trader.getOffers().isEmpty()) {
						failures.add(type + ": no offers");
					}
					trader.discard();
				}
			} catch(Throwable t) {
				failures.add(type + ": " + t);
			}
		}
		finish(helper, failures);
	}

	private static void finish(GameTestHelper helper, List<String> failures) {
		if(failures.isEmpty()) {
			helper.succeed();
		} else {
			failures.forEach(f -> com.hexagram2021.emeraldcraft.common.util.ECLogger.error("[smoke] " + f));
			helper.fail(failures.size() + " failures, first: " + failures.get(0));
		}
	}

	private ECSmokeTests() {
	}
}
