package com.hexagram2021.emeraldcraft.network;

import net.minecraft.network.RegistryFriendlyByteBuf;

public interface IECPacket {
	void write(RegistryFriendlyByteBuf buf);
	void handle();
}
