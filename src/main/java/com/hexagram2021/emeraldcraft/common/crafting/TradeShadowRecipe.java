package com.hexagram2021.emeraldcraft.common.crafting;

import net.minecraft.world.entity.npc.villager.VillagerType;
import com.hexagram2021.emeraldcraft.api.tradable.ItemListing;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import java.util.Optional;
import net.minecraft.world.entity.EntitySpawnReason;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.hexagram2021.emeraldcraft.api.tradable.ITradableDataFactory;
import com.hexagram2021.emeraldcraft.api.tradable.TradeListingUtils;
import com.hexagram2021.emeraldcraft.common.world.village.Villages;
import com.hexagram2021.emeraldcraft.common.config.ECCommonConfig;
import com.hexagram2021.emeraldcraft.common.register.ECRecipeSerializer;
import com.hexagram2021.emeraldcraft.common.register.ECRecipes;
import com.hexagram2021.emeraldcraft.common.util.TradeUtil;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record TradeShadowRecipe(ItemStack costA, ItemStack costB, ItemStack result, EntityType<?> entityType,
								@Nullable VillagerProfession profession, int villagerLevel, int xp) implements Recipe<ContainerRecipeInput> {
	private static final Map<VillagerProfession, Int2ObjectMap<Villager>> LAZY_RENDER_VILLAGERS = Maps.newHashMap();
	private static final Map<EntityType<?>, Int2ObjectMap<LivingEntity>> LAZY_RENDER_TRADERS = Maps.newHashMap();

	@Nullable
	private static Map<VillagerProfession, List<Block>> cachedJobsites = null;
	@Nullable
	private static List<TradeShadowRecipe> cachedList = null;

	public static Map<VillagerProfession, List<Block>> getAllJobsites() {
		if (cachedJobsites != null) {
			return cachedJobsites;
		}

		Map<VillagerProfession, List<Block>> shadows = Maps.newIdentityHashMap();
		if (ECCommonConfig.ENABLE_JEI_TRADING_SHADOW_RECIPE.get()) {
			ForgeRegistries.VILLAGER_PROFESSIONS.forEach(villagerProfession -> {
				Set<Block> blocks = Sets.newHashSet();
				ForgeRegistries.POI_TYPES.forEach(poiType -> {
					if(villagerProfession.heldJobSite().test(ForgeRegistries.POI_TYPES.getDelegateOrThrow(poiType))) {
						poiType.matchingStates().forEach(blockState -> blocks.add(blockState.getBlock()));
					}
				});
				shadows.putIfAbsent(villagerProfession, blocks.stream().toList());
			});
		}
		return cachedJobsites = shadows;
	}

	public static List<TradeShadowRecipe> getTradeRecipes(Level world) {
		if (cachedList != null) {
			return cachedList;
		}

		List<TradeShadowRecipe> shadows = Lists.newArrayList();
		if (ECCommonConfig.ENABLE_JEI_TRADING_SHADOW_RECIPE.get()) {
			Set<String> names = Sets.newHashSet();

			// Vanilla trades are data-driven trade sets since 26.1; only Emerald Craft's code-driven trades are listed here.
			Villages.Trades.professionTrades().forEach((professionKey, trades) -> {
				VillagerProfession profession = ForgeRegistries.VILLAGER_PROFESSIONS.getValue(professionKey);
				if(profession != null) {
					it.unimi.dsi.fastutil.ints.Int2ObjectMap<ItemListing[]> arrays = new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>();
					trades.forEach((level, list) -> arrays.put(level, list.toArray(ItemListing[]::new)));
					TradeUtil.addTradeShadowRecipesFromListingMap(arrays, EntityType.VILLAGER, profession, world, names, shadows);
				}
			});
			TradeListingUtils.ADDITIONAL_TRADE_LISTINGS.forEach(tradeListing ->
					TradeUtil.addTradeShadowRecipesFromListingMap(tradeListing.listings(), tradeListing.entityType(), tradeListing.profession(), world, names, shadows));
		}

		return cachedList = shadows;
	}

	public static List<Block> getJobsitesFromProfession(VillagerProfession profession) {
		if(cachedJobsites == null) {
			return List.of();
		}
		return cachedJobsites.get(profession);
	}

	public static void setTradeRecipes(List<TradeShadowRecipe> shadows) {
		cachedList = shadows;
	}
	public static void setCachedJobsites(Map<VillagerProfession, List<Block>> shadows) {
		cachedJobsites = shadows;
	}

	@Override
	public boolean matches(ContainerRecipeInput container, Level level) {
		return ItemStack.isSameItem(this.costA, container.getItem(0)) && ItemStack.isSameItem(this.costB, container.getItem(1));
	}

	@Override
	public boolean showNotification() {
		return true;
	}

	@Override
	public String group() {
		return "";
	}

	@Override
	public ItemStack assemble(ContainerRecipeInput input) {
		return this.result.copy();
	}

	@Override
	public RecipeSerializer<TradeShadowRecipe> getSerializer() {
		return ECRecipeSerializer.TRADE_SHADOW_SERIALIZER.get();
	}

	@Override
	public RecipeType<TradeShadowRecipe> getType() {
		return ECRecipes.TRADE_SHADOW_TYPE.get();
	}


	@OnlyIn(Dist.CLIENT)
	public LivingEntity getRenderVillager() {
		assert Minecraft.getInstance().level != null;
		if (this.entityType != EntityType.VILLAGER || this.profession == null) {
			return LAZY_RENDER_TRADERS.computeIfAbsent(this.entityType, entityType1 -> new Int2ObjectOpenHashMap<>())
					.computeIfAbsent(this.villagerLevel, villagerLevel1 -> {
						Entity trader = this.entityType.create(Minecraft.getInstance().level, EntitySpawnReason.LOAD);
						assert trader != null;

						ITradableDataFactory.setTradableMobData(trader, this.profession, this.villagerLevel);
						return (LivingEntity) trader;
					});
		}
		return LAZY_RENDER_VILLAGERS.computeIfAbsent(this.profession, profession1 -> new Int2ObjectOpenHashMap<>())
				.computeIfAbsent(this.villagerLevel, villagerLevel1 -> {
					Villager villager = EntityType.VILLAGER.create(Minecraft.getInstance().level, EntitySpawnReason.LOAD);
					assert villager != null;
					villager.setNoAi(true);
					villager.setVillagerData(new VillagerData(
							villager.level().registryAccess().getOrThrow(VillagerType.PLAINS),
							ForgeRegistries.VILLAGER_PROFESSIONS.getHolder(this.profession).orElseThrow(),
							this.villagerLevel
					));
					return villager;
				});
	}

	/**
	 * Trade shadows are generated from the trade listings, they are never crafted, placed or unlocked.
	 */
	@Override
	public boolean isSpecial() {
		return true;
	}

	@Override
	public PlacementInfo placementInfo() {
		return PlacementInfo.NOT_PLACEABLE;
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return ECRecipes.TRADE_SHADOW_CATEGORY.get();
	}
}
