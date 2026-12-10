package com.hexagram2021.emeraldcraft.mixin.accessor;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FireBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(FireBlock.class)
public interface FireBlockAccess {
	@Invoker("setFlammable")
	void emeraldcraft$setFlammable(Block block, int igniteOdds, int burnOdds);
}
