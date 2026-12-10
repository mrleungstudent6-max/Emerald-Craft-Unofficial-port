package com.hexagram2021.emeraldcraft.api.tradable;

import com.google.common.collect.Lists;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.List;

/**
 * Code-driven trade listing. Vanilla removed {@code VillagerTrades.ItemListing} in 26.1 in favour of
 * data-driven trade sets; Emerald Craft keeps its own equivalent for its merchants and profession trades.
 */
@FunctionalInterface
public interface ItemListing {
	@Nullable
	MerchantOffer getOffer(ServerLevel level, Entity trader, RandomSource random);

	/**
	 * Picks up to {@code max} distinct listings at random and adds the resulting offers (mirrors the pre-26.1 vanilla behaviour).
	 */
	static void addOffersFromItemListings(ServerLevel level, Entity trader, MerchantOffers offers, ItemListing[] listings, int max) {
		addOffersFromItemListings(level, trader, offers, Arrays.asList(listings), max);
	}

	static void addOffersFromItemListings(ServerLevel level, Entity trader, MerchantOffers offers, List<ItemListing> listings, int max) {
		List<ItemListing> list = Lists.newArrayList(listings);
		RandomSource random = trader.getRandom();
		int i = 0;
		while(i < max && !list.isEmpty()) {
			MerchantOffer offer = list.remove(random.nextInt(list.size())).getOffer(level, trader, random);
			if(offer != null) {
				offers.add(offer);
				++i;
			}
		}
	}
}
