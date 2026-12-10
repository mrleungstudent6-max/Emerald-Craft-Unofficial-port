package com.hexagram2021.emeraldcraft.mixin.vanilla.client;

import com.hexagram2021.emeraldcraft.client.ECClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderers.class)
public class EntityRenderersMixin {
	@Inject(method = "bootstrap", at = @At(value = "TAIL"))
	private static void emeraldcraft$registerEntityRenderers(WritableRegistry<EntityRendererProvider<?>> registry, CallbackInfo ci) {
		ECClientRegistries.bootstrapEntityRenderers(registry);
	}
}
