package com.hexagram2021.emeraldcraft.common.crafting.display;

import com.hexagram2021.emeraldcraft.client.renderers.block.CookstoveRenderer;
import com.hexagram2021.emeraldcraft.common.blocks.entity.CookstoveBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface ICookstoveDisplay {
	Codec<ICookstoveDisplay> CODEC = ICookstoveDisplayType.REGISTRY_CODEC.dispatch(ICookstoveDisplay::type, ICookstoveDisplayType::codec);

	StreamCodec<RegistryFriendlyByteBuf, ICookstoveDisplay> STREAM_CODEC = ResourceLocation.STREAM_CODEC
			.map(ICookstoveDisplayType::getType, ICookstoveDisplayType::getId)
			.<RegistryFriendlyByteBuf>cast()
			.dispatch(ICookstoveDisplay::type, ICookstoveDisplayType::streamCodec);
	ICookstoveDisplayType type();

	@OnlyIn(Dist.CLIENT)
	void render(PoseStack transform, CookstoveRenderer renderer, CookstoveBlockEntity blockEntity, MultiBufferSource buffer, int color, int overlay);
}
