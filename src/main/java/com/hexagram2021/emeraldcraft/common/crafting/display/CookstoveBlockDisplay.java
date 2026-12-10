package com.hexagram2021.emeraldcraft.common.crafting.display;

import com.hexagram2021.emeraldcraft.client.renderers.block.CookstoveRenderer;
import com.hexagram2021.emeraldcraft.common.blocks.entity.CookstoveBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.data.ModelData;


public record CookstoveBlockDisplay(Block block) implements ICookstoveDisplay {
	public static final MapCodec<CookstoveBlockDisplay> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").forGetter(CookstoveBlockDisplay::block)
	).apply(instance, CookstoveBlockDisplay::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, CookstoveBlockDisplay> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.registry(Registries.BLOCK), CookstoveBlockDisplay::block, CookstoveBlockDisplay::new
	);

	@Override
	public ICookstoveDisplayType type() {
		return CookstoveDisplayTypes.BLOCK;
	}

	@SuppressWarnings("DataFlowIssue")
	@Override
	public void render(PoseStack transform, CookstoveRenderer renderer, CookstoveBlockEntity blockEntity, MultiBufferSource buffer, int color, int overlay) {
		transform.pushPose();
		transform.translate(0.0D, 0.575F, 0.0D);
		renderer.getBlockRenderer().renderSingleBlock(this.block.defaultBlockState(), transform, buffer, color, overlay, ModelData.EMPTY, null);
		transform.popPose();
	}
}
