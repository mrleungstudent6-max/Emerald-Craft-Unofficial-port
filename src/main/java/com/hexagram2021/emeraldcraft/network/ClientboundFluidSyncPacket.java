package com.hexagram2021.emeraldcraft.network;

import com.google.common.collect.Lists;
import com.hexagram2021.emeraldcraft.client.screens.ScreenUtils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;

public class ClientboundFluidSyncPacket implements IECPacket {
	private static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> FLUID_STACK_STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(FluidStack.CODEC);

	private final List<FluidStack> fluidStacks;

	public ClientboundFluidSyncPacket(List<FluidStack> fluidStacks) {
		this.fluidStacks = fluidStacks;
	}

	public ClientboundFluidSyncPacket(RegistryFriendlyByteBuf buf) {
		int size = buf.readVarInt();
		this.fluidStacks = Lists.newArrayListWithCapacity(size);
		for(int i = 0; i < size; ++i) {
			this.fluidStacks.add(FLUID_STACK_STREAM_CODEC.decode(buf));
		}
	}

	@Override
	public void write(RegistryFriendlyByteBuf buf) {
		buf.writeVarInt(this.fluidStacks.size());
		this.fluidStacks.forEach(fluidStack -> FLUID_STACK_STREAM_CODEC.encode(buf, fluidStack));
	}

	@Override
	public void handle() {
		ScreenUtils.handleFluidSyncPacket(this.fluidStacks);
	}
}
