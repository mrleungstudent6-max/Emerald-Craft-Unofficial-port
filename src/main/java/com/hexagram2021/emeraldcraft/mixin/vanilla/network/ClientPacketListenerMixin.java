package com.hexagram2021.emeraldcraft.mixin.vanilla.network;

import com.hexagram2021.emeraldcraft.common.crafting.menu.PiglinCuteyMerchantMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundMerchantOffersPacket;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
	@SuppressWarnings("DataFlowIssue")
	@Inject(method = "handleMerchantOffers", at = @At(value = "TAIL"))
	public void emeraldcraft$handlePiglinCuteyMerchantOffers(ClientboundMerchantOffersPacket packet, CallbackInfo ci) {
		AbstractContainerMenu menu = Minecraft.getInstance().player.containerMenu;
		if (packet.getContainerId() == menu.containerId && menu instanceof PiglinCuteyMerchantMenu merchantMenu) {
			merchantMenu.setOffers(packet.getOffers().copy());
			merchantMenu.setXp(packet.getVillagerXp());
			merchantMenu.setMerchantLevel(packet.getVillagerLevel());
			merchantMenu.setShowProgressBar(packet.showProgress());
			merchantMenu.setCanRestock(packet.canRestock());
		}
	}
}
