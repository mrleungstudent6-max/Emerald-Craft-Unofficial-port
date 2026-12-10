package com.hexagram2021.emeraldcraft.mixin.vanilla.block.behavior;

import com.hexagram2021.emeraldcraft.common.blocks.workstation.SqueezerBlock;
import com.hexagram2021.emeraldcraft.common.register.ECProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.FillBottleDispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FillBottleDispenseBehavior.class)
public abstract class FillBottleDispenseBehaviorMixin {
	@Shadow
	private DispenseBehavior.DispenseResult takeLiquid(BlockSource source, ItemStack dispensed, ItemStack filledItemStack) {
		throw new UnsupportedOperationException("Replaced by Mixin");
	}

	@Inject(method = "execute", at = @At(value = "HEAD"), cancellable = true)
	private void emeraldcraft$tryTakeHoneyFromSqueezer(BlockSource blockSource, ItemStack itemStack, CallbackInfoReturnable<DispenseBehavior.DispenseResult> cir) {
		ServerLevel level = blockSource.level();
		BlockPos blockPos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
		BlockState blockState = level.getBlockState(blockPos);
		if(blockState.hasProperty(ECProperties.HONEY_COUNT)) {
			int honeyCount = blockState.getValue(ECProperties.HONEY_COUNT);
			if(honeyCount > 0) {
				// The bottle fill sound is played by FillBottleDispenseBehavior#playSuccessSound.
				if(blockState.getBlock() instanceof SqueezerBlock squeezerBlock) {
					squeezerBlock.resetHoneyCount(level, blockState, blockPos);
				}
				cir.setReturnValue(this.takeLiquid(blockSource, itemStack, new ItemStack(Items.HONEY_BOTTLE)));
			}
		}
	}
}
