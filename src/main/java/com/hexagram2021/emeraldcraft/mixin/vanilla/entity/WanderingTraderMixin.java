package com.hexagram2021.emeraldcraft.mixin.vanilla.entity;

import com.hexagram2021.emeraldcraft.api.tradable.ItemListing;
import com.hexagram2021.emeraldcraft.common.world.village.Villages;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Since 26.1 wandering trader offers are data-driven trade sets and Forge no longer fires WandererTradesEvent,
 * so Emerald Craft's extra offers are appended here.
 */
@Mixin(WanderingTrader.class)
public class WanderingTraderMixin {
	@Inject(method = "updateTrades", at = @At(value = "TAIL"))
	private void emeraldcraft$addModTrades(ServerLevel level, CallbackInfo ci) {
		WanderingTrader current = (WanderingTrader)(Object)this;
		if(current.getRandom().nextInt(2) == 0) {
			ItemListing.addOffersFromItemListings(level, current, current.getOffers(), Villages.Trades.WANDERER_GENERIC, 1);
		}
		if(current.getRandom().nextInt(6) == 0) {
			ItemListing.addOffersFromItemListings(level, current, current.getOffers(), Villages.Trades.WANDERER_RARE, 1);
		}
	}
}
