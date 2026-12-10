package com.hexagram2021.emeraldcraft.common.crafting.display;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public interface ICookstoveDisplay {
	Codec<ICookstoveDisplay> CODEC = ICookstoveDisplayType.REGISTRY_CODEC.dispatch(ICookstoveDisplay::type, ICookstoveDisplayType::codec);

	StreamCodec<RegistryFriendlyByteBuf, ICookstoveDisplay> STREAM_CODEC = Identifier.STREAM_CODEC
			.map(ICookstoveDisplayType::getType, ICookstoveDisplayType::getId)
			.<RegistryFriendlyByteBuf>cast()
			.dispatch(ICookstoveDisplay::type, ICookstoveDisplayType::streamCodec);
	ICookstoveDisplayType type();

}
