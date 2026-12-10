package com.hexagram2021.emeraldcraft.mixin.vanilla.block;

import com.hexagram2021.emeraldcraft.common.entities.mobs.PiglinCuteyEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.NetherPortalBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NetherPortalBlock.class)
public class NetherPortalBlockMixin {
	@Inject(method = "getPortalTransitionTime", at = @At(value = "HEAD"), cancellable = true)
	private void emeraldcraft$getPiglinCuteyPortalTransitionTime(ServerLevel level, Entity entity, CallbackInfoReturnable<Integer> cir) {
		if(entity instanceof PiglinCuteyEntity piglinCutey) {
			cir.setReturnValue(piglinCutey.getPortalWaitTime());
		}
	}
}
