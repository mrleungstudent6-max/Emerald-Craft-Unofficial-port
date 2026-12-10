package com.hexagram2021.emeraldcraft.mixin.vanilla.client;

import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

/**
 * The dispatcher sends every {@link AvatarRenderState} to the player renderer. The nether pigman and lambman renderers
 * use avatar render states (for the player model) and would be drawn with the player renderer (default player skin)
 * instead of their own renderer, so look up the renderer of their entity type first.
 */
@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
	@Shadow
	public Map<EntityType<?>, EntityRenderer<?, ?>> renderers;

	@Inject(method = "getRenderer(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;)Lnet/minecraft/client/renderer/entity/EntityRenderer;", at = @At(value = "HEAD"), cancellable = true)
	private void emeraldcraft$useEntityTypeRendererForModAvatars(EntityRenderState state, CallbackInfoReturnable<EntityRenderer<?, ?>> cir) {
		if(state instanceof AvatarRenderState && state.entityType != null && state.entityType != EntityTypes.PLAYER) {
			EntityRenderer<?, ?> renderer = this.renderers.get(state.entityType);
			if(renderer != null) {
				cir.setReturnValue(renderer);
			}
		}
	}
}
