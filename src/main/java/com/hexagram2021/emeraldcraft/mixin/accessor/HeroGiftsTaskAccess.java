package com.hexagram2021.emeraldcraft.mixin.accessor;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.entity.ai.behavior.GiveGiftToHero;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(GiveGiftToHero.class)
public interface HeroGiftsTaskAccess  {
	@Accessor("GIFTS")
	static Map<ResourceKey<VillagerProfession>, ResourceKey<LootTable>> emeraldcraft$getGifts() {
		throw new UnsupportedOperationException("Replaced by Mixin");
	}

	/**
	 * Since 1.21.2 the vanilla map is immutable, so it has to be replaced by a mutable copy before adding entries.
	 */
	@Accessor("GIFTS") @Mutable
	static void emeraldcraft$setGifts(Map<ResourceKey<VillagerProfession>, ResourceKey<LootTable>> gifts) {
		throw new UnsupportedOperationException("Replaced by Mixin");
	}
}
