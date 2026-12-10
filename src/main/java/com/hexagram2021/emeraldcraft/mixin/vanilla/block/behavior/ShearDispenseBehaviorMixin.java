package com.hexagram2021.emeraldcraft.mixin.vanilla.block.behavior;

import com.hexagram2021.emeraldcraft.common.blocks.workstation.SqueezerBlock;
import com.hexagram2021.emeraldcraft.common.register.ECProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.ShearDispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShearDispenseBehavior.class)
public class ShearDispenseBehaviorMixin {
	@Inject(method = "execute", at = @At(value = "HEAD"), cancellable = true)
	private void emeraldcraft$tryShearSqueezer(BlockSource blockSource, ItemStack item, CallbackInfoReturnable<DispenseBehavior.DispenseResult> cir) {
		ServerLevel level = blockSource.level();
		BlockPos blockPos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
		BlockState blockState = level.getBlockState(blockPos);
		if(blockState.hasProperty(ECProperties.HONEY_COUNT)) {
			int honeyCount = blockState.getValue(ECProperties.HONEY_COUNT);
			if(honeyCount > 0) {
				level.playSound(null, blockPos, SoundEvents.BEEHIVE_SHEAR, SoundSource.BLOCKS, 1.0F, 1.0F);
				SqueezerBlock.dropHoneycomb(level, blockPos);
				if(blockState.getBlock() instanceof SqueezerBlock squeezerBlock) {
					squeezerBlock.resetHoneyCount(level, blockState, blockPos);
				}
				level.gameEvent(null, GameEvent.SHEAR, blockPos);
				item.hurtAndBreak(1, level, null, broken -> {});
				cir.setReturnValue(DispenseBehavior.DispenseResult.success(item));
			}
		}
	}
}
