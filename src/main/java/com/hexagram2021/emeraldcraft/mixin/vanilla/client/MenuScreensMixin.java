package com.hexagram2021.emeraldcraft.mixin.vanilla.client;

import com.hexagram2021.emeraldcraft.client.ECClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MenuScreens.class)
public class MenuScreensMixin {
	@Inject(method = "bootstrap", at = @At(value = "TAIL"))
	private static void emeraldcraft$registerMenuScreens(WritableRegistry<MenuScreens.ScreenConstructor<?, ?>> registry, CallbackInfo ci) {
		ECClientRegistries.bootstrapMenuScreens(registry);
	}
}
