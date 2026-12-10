package com.hexagram2021.emeraldcraft.network;

import com.hexagram2021.emeraldcraft.common.crafting.cache.SyncedRecipeData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.MinecraftServer;

/**
 * Sends what clients need to know about Emerald Craft recipes for their menus, see {@link SyncedRecipeData}.
 */
public class ClientboundRecipeSyncPacket implements IECPacket {
	private final SyncedRecipeData data;

	public ClientboundRecipeSyncPacket(SyncedRecipeData data) {
		this.data = data;
	}

	public ClientboundRecipeSyncPacket(RegistryFriendlyByteBuf buf) {
		this.data = SyncedRecipeData.STREAM_CODEC.decode(buf);
	}

	public static ClientboundRecipeSyncPacket create(MinecraftServer server) {
		return new ClientboundRecipeSyncPacket(SyncedRecipeData.getServerData(server.getRecipeManager(), server.getWorldData().enabledFeatures()));
	}

	@Override
	public void write(RegistryFriendlyByteBuf buf) {
		SyncedRecipeData.STREAM_CODEC.encode(buf, this.data);
	}

	@Override
	public void handle() {
		SyncedRecipeData.setClientData(this.data);
	}
}
