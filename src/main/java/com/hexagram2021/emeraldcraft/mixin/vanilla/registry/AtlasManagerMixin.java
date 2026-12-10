package com.hexagram2021.emeraldcraft.mixin.vanilla.registry;

import com.google.common.collect.ImmutableList;
import com.hexagram2021.emeraldcraft.common.crafting.display.CookstoveItemsDisplay;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

/**
 * Texture atlases are listed in {@link AtlasManager} since 1.21.9 (they were listed in ModelManager before).
 * The atlas definition is {@code assets/emeraldcraft/atlases/cookstove_shapes.json}.
 */
@Mixin(AtlasManager.class)
public class AtlasManagerMixin {
	@Shadow @Final @Mutable
	private static List<AtlasManager.AtlasConfig> KNOWN_ATLASES;

	@Inject(method = "<clinit>", at = @At(value = "TAIL"))
	private static void emeraldcraft$registerAtlases(CallbackInfo ci) {
		KNOWN_ATLASES = ImmutableList.<AtlasManager.AtlasConfig>builder()
				.addAll(KNOWN_ATLASES)
				.add(new AtlasManager.AtlasConfig(CookstoveItemsDisplay.COOKSTOVE_ATLAS, Identifier.fromNamespaceAndPath(MODID, "cookstove_shapes"), false))
				.build();
	}
}
