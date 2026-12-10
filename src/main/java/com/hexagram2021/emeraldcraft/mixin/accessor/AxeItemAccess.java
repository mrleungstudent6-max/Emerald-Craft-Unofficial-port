package com.hexagram2021.emeraldcraft.mixin.accessor;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(AxeItem.class)
public interface AxeItemAccess {
	@Accessor("STRIPPABLES")
	static Map<Block, Block> emeraldcraft$getStrippables() {
		throw new UnsupportedOperationException("Replaced by Mixin");
	}

	@Mutable
	@Accessor("STRIPPABLES")
	static void emeraldcraft$setStrippables(Map<Block, Block> strippables) {
		throw new UnsupportedOperationException("Replaced by Mixin");
	}
}
