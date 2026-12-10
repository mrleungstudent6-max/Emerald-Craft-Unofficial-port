package com.hexagram2021.emeraldcraft.common.crafting.display;

import com.hexagram2021.emeraldcraft.client.renderers.state.CookstoveRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import com.hexagram2021.emeraldcraft.client.renderers.block.CookstoveRenderer;
import com.hexagram2021.emeraldcraft.common.blocks.entity.CookstoveBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface ICookstoveDisplay {
	Codec<ICookstoveDisplay> CODEC = ICookstoveDisplayType.REGISTRY_CODEC.dispatch(ICookstoveDisplay::type, ICookstoveDisplayType::codec);

	StreamCodec<RegistryFriendlyByteBuf, ICookstoveDisplay> STREAM_CODEC = Identifier.STREAM_CODEC
			.map(ICookstoveDisplayType::getType, ICookstoveDisplayType::getId)
			.<RegistryFriendlyByteBuf>cast()
			.dispatch(ICookstoveDisplay::type, ICookstoveDisplayType::streamCodec);
	ICookstoveDisplayType type();

	/**
	 * Copy what is needed for rendering from the block entity to the render state (1.21.9+ render state system).
	 */
	@OnlyIn(Dist.CLIENT)
	void extractRenderState(CookstoveRenderer renderer, CookstoveBlockEntity blockEntity, CookstoveRenderState state);

	@OnlyIn(Dist.CLIENT)
	void submit(CookstoveRenderer renderer, CookstoveRenderState state, PoseStack transform, SubmitNodeCollector collector);
}
