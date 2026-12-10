package com.hexagram2021.emeraldcraft.common.util;

import com.hexagram2021.emeraldcraft.common.crafting.TradeShadowRecipe;
import com.hexagram2021.emeraldcraft.common.world.village.ECTrades;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;
import static com.hexagram2021.emeraldcraft.common.util.RegistryHelper.getRegistryName;

public class TradeUtil {
	private static void addTradeShadowRecipe(VillagerTrades.ItemListing list, LivingEntity trader, @Nullable VillagerProfession profession, int level,
											Set<String> names, List<TradeShadowRecipe> shadows) {
		MerchantOffer offer;
		if(list instanceof VillagerTrades.TreasureMapForEmeralds || list instanceof ECTrades.NetherStructureMapForEmeralds) {
			offer = new MerchantOffer(new ItemCost(Items.EMERALD, 13), Optional.of(new ItemCost(Items.COMPASS)), new ItemStack(Items.FILLED_MAP), 12, 5, 0.2F);
		} else {
			offer = trader.level() instanceof net.minecraft.server.level.ServerLevel serverLevel ? list.getOffer(serverLevel, trader, trader.getRandom()) : null;
		}
		if(offer != null) {
			ItemStack costAItem = withoutComponents(offer.getBaseCostA());
			ItemStack costBItem = withoutComponents(offer.getCostB());
			ItemStack resultItem = withoutComponents(offer.getResult());
			String costA = getRegistryName(costAItem.getItem()).toString().replace(':', '_') + "_" + costAItem.getCount();
			String costB = getRegistryName(costBItem.getItem()).toString().replace(':', '_') + "_" + costBItem.getCount();
			String result = getRegistryName(resultItem.getItem()).toString().replace(':', '_') + "_" + resultItem.getCount();

			String name;
			if(profession == null) {
				name = getRegistryName(trader.getType()).toString().replace(':', '_') +
						"_" + costA + "_" + costB + "_" + result;
			} else {
				name = getRegistryName(profession).toString().replace(':', '_') +
						"_" + costA + "_" + costB + "_" + result;
			}
			if(names.contains(name)) {
				ECLogger.warn("Duplicated trade entry: " + name);
			} else {
				names.add(name);
				shadows.add(new TradeShadowRecipe(costAItem, costBItem, resultItem, trader.getType(), profession, level, offer.getXp()));
			}
		}
	}

	private static ItemStack withoutComponents(ItemStack itemStack) {
		return itemStack.isEmpty() ? ItemStack.EMPTY : new ItemStack(itemStack.getItem(), itemStack.getCount());
	}

	public static <T extends LivingEntity> void addTradeShadowRecipesFromListingMap(Int2ObjectMap<VillagerTrades.ItemListing[]> listingMap, EntityType<T> entityType, @Nullable VillagerProfession profession,
																					Level world, Set<String> names, List<TradeShadowRecipe> shadows) {
		listingMap.forEach((level, lists) -> {
			T entity = entityType.create(world, EntitySpawnReason.LOAD);
			if(entity != null) {
				for(VillagerTrades.ItemListing list: lists) {
					addTradeShadowRecipe(list, entity, profession, level, names, shadows);
				}
				entity.discard();
			}
		});
	}
}
