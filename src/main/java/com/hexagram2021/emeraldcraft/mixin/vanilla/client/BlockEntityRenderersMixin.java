package com.hexagram2021.emeraldcraft.mixin.vanilla.client;

import com.hexagram2021.emeraldcraft.client.ECClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderers.class)
public class BlockEntityRenderersMixin {
	@Inject(method = "bootstrap", at = @At(value = "TAIL"))
	private static void emeraldcraft$registerBlockEntityRenderers(WritableRegistry<BlockEntityRendererProvider<?, ?>> registry, CallbackInfo ci) {
		ECClientRegistries.bootstrapBlockEntityRenderers(registry);
	}
}
