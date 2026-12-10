package com.hexagram2021.emeraldcraft.mixin.vanilla.entity;

import com.hexagram2021.emeraldcraft.api.tradable.ItemListing;
import com.hexagram2021.emeraldcraft.common.world.village.Villages;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Since 26.1 villager trades are data-driven trade sets and Forge no longer fires VillagerTradesEvent,
 * so Emerald Craft's code-driven trades are appended here.
 */
@Mixin(Villager.class)
public class VillagerMixin {
	private static final int EMERALDCRAFT_MOD_PROFESSION_TRADES_PER_LEVEL = 2;
	private static final int EMERALDCRAFT_VANILLA_PROFESSION_EXTRA_TRADES = 1;

	@Inject(method = "updateTrades", at = @At(value = "TAIL"))
	private void emeraldcraft$addModTrades(ServerLevel level, CallbackInfo ci) {
		Villager current = (Villager)(Object)this;
		VillagerData data = current.getVillagerData();
		Identifier profession = data.profession().unwrapKey().map(key -> key.identifier()).orElse(null);
		if(profession == null) {
			return;
		}
		List<ItemListing> listings = Villages.Trades.getTrades(profession, data.level());
		if(listings == null || listings.isEmpty()) {
			return;
		}
		int count = Villages.Trades.isModProfession(profession) ? EMERALDCRAFT_MOD_PROFESSION_TRADES_PER_LEVEL : EMERALDCRAFT_VANILLA_PROFESSION_EXTRA_TRADES;
		ItemListing.addOffersFromItemListings(level, current, current.getOffers(), listings, count);
	}
}
