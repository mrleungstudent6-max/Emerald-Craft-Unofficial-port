package com.hexagram2021.emeraldcraft.common.crafting.display;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.hexagram2021.emeraldcraft.client.models.CookstoveDisplayModel;
import com.hexagram2021.emeraldcraft.client.renderers.state.CookstoveRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Unit;
import com.hexagram2021.emeraldcraft.client.renderers.block.CookstoveRenderer;
import com.hexagram2021.emeraldcraft.common.blocks.entity.CookstoveBlockEntity;
import com.hexagram2021.emeraldcraft.common.util.CodecUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.resources.model.sprite.SpriteId;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ARGB;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public record CookstoveItemsDisplay(Background background, Ingredient ingredient) implements ICookstoveDisplay {
	public static final MapCodec<CookstoveItemsDisplay> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Background.CODEC.fieldOf("background").forGetter(CookstoveItemsDisplay::background),
			CodecUtil.INGREDIENT_CODEC.fieldOf("ingredient").forGetter(CookstoveItemsDisplay::ingredient)
	).apply(instance, CookstoveItemsDisplay::new));

	public static final Identifier COOKSTOVE_ATLAS = Identifier.fromNamespaceAndPath(MODID, "textures/atlas/cookstove_shapes.png");

	public static final StreamCodec<RegistryFriendlyByteBuf, CookstoveItemsDisplay> STREAM_CODEC = StreamCodec.composite(
			Background.STREAM_CODEC, CookstoveItemsDisplay::background,
			Ingredient.CONTENTS_STREAM_CODEC, CookstoveItemsDisplay::ingredient,
			CookstoveItemsDisplay::new
	);

	@Override
	public ICookstoveDisplayType type() {
		return CookstoveDisplayTypes.ITEMS;
	}

	@Override @OnlyIn(Dist.CLIENT)
	public void extractRenderState(CookstoveRenderer renderer, CookstoveBlockEntity blockEntity, CookstoveRenderState state) {
		ItemStack[] displayItems = this.ingredient().items().map(ItemStack::new).toArray(ItemStack[]::new);
		state.resultCount = blockEntity.getResult().getCount();
		int seed = (int)blockEntity.getBlockPos().asLong();
		for(int i = 0; i < displayItems.length; ++i) {
			ItemStackRenderState itemState = new ItemStackRenderState();
			renderer.getItemModelResolver().updateForTopItem(itemState, displayItems[i], ItemDisplayContext.FIXED, blockEntity.getLevel(), null, seed + i);
			state.displayItems.add(itemState);
		}
	}

	@Override @OnlyIn(Dist.CLIENT)
	public void submit(CookstoveRenderer renderer, CookstoveRenderState state, PoseStack transform, SubmitNodeCollector collector) {
		// items
		int count = state.displayItems.size();
		int length = count * state.resultCount;
		for(int i = 0; i < length; ++i) {
			double angle = i * Math.PI * 2.0D / length;
			double dz = Math.cos(angle) * 0.25D;
			double dx = Math.sin(angle) * 0.25D;
			transform.pushPose();
			transform.translate(dx + 0.5D, 0.6F, dz + 0.5D);
			transform.mulPose(Axis.YP.rotationDegrees(Mth.RAD_TO_DEG * (float) angle));
			transform.mulPose(Axis.XP.rotationDegrees(85.0F));
			transform.scale(0.25F, 0.25F, 0.25F);
			state.displayItems.get(i % count).submit(transform, collector, state.lightAbove, OverlayTexture.NO_OVERLAY, 0);
			transform.popPose();
		}
		// shape
		transform.pushPose();
		transform.translate(0.5D, 0.575F, 0.5D);
		SpriteId shape = new SpriteId(COOKSTOVE_ATLAS, this.background().shape());
		int backgroundColor = this.background().color();
		int r = (backgroundColor >> 16) & 0xff;
		int g = (backgroundColor >> 8) & 0xff;
		int b = backgroundColor & 0xff;
		CookstoveDisplayModel model = renderer.getDisplayModel();
		collector.submitModel(
				model, Unit.INSTANCE, transform, shape.renderType(RenderTypes::entityTranslucent), state.lightAbove, OverlayTexture.NO_OVERLAY,
				ARGB.color(255, r, g, b), renderer.getMaterials().get(shape), 0, null
		);
		transform.popPose();
	}

	public record Background(int color, Identifier shape) {
		public static final Codec<Background> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.INT.fieldOf("color").forGetter(Background::color),
				Identifier.CODEC.fieldOf("shape").forGetter(Background::shape)
		).apply(instance, Background::new));

		public static final StreamCodec<ByteBuf, Background> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_INT, Background::color,
				Identifier.STREAM_CODEC, Background::shape,
				Background::new
		);
	}
}
