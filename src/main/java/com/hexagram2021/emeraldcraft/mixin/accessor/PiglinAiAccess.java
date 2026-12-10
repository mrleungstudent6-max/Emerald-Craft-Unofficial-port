package com.hexagram2021.emeraldcraft.mixin.accessor;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(PiglinAi.class)
public interface PiglinAiAccess {
	@Invoker("maybeRetaliate")
	static void emeraldcraft$maybeRetaliate(ServerLevel level, AbstractPiglin piglin, LivingEntity target) {
		throw new UnsupportedOperationException("Replaced by Mixin");
	}
}
