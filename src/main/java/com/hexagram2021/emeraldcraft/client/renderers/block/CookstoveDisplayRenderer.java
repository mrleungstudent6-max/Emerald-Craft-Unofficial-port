package com.hexagram2021.emeraldcraft.client.renderers.block;

import com.hexagram2021.emeraldcraft.client.models.CookstoveDisplayModel;
import com.hexagram2021.emeraldcraft.client.renderers.state.CookstoveRenderState;
import com.hexagram2021.emeraldcraft.common.blocks.entity.CookstoveBlockEntity;
import com.hexagram2021.emeraldcraft.common.crafting.display.CookstoveBlockDisplay;
import com.hexagram2021.emeraldcraft.common.crafting.display.CookstoveItemsDisplay;
import com.hexagram2021.emeraldcraft.common.crafting.display.ICookstoveDisplay;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Client-side rendering of cookstove displays. Kept out of the display records (common code) since
 * Forge 64 no longer strips {@code @OnlyIn} members from mod classes.
 */
public final class CookstoveDisplayRenderer {
	private CookstoveDisplayRenderer() {
	}

	public static void extractRenderState(ICookstoveDisplay display, CookstoveRenderer renderer, CookstoveBlockEntity blockEntity, CookstoveRenderState state) {
		if(display instanceof CookstoveItemsDisplay items) {
			extractItems(items, renderer, blockEntity, state);
		} else if(display instanceof CookstoveBlockDisplay block) {
			extractBlock(block, renderer, blockEntity, state);
		}
	}

	public static void submit(ICookstoveDisplay display, CookstoveRenderer renderer, CookstoveRenderState state, PoseStack transform, SubmitNodeCollector collector) {
		if(display instanceof CookstoveItemsDisplay items) {
			submitItems(items, renderer, state, transform, collector);
		} else if(display instanceof CookstoveBlockDisplay block) {
			submitBlock(block, renderer, state, transform, collector);
		}
	}

	private static void extractItems(CookstoveItemsDisplay display, CookstoveRenderer renderer, CookstoveBlockEntity blockEntity, CookstoveRenderState state) {
		ItemStack[] displayItems = display.ingredient().items().map(ItemStack::new).toArray(ItemStack[]::new);
		state.resultCount = blockEntity.getResult().getCount();
		int seed = (int)blockEntity.getBlockPos().asLong();
		for(int i = 0; i < displayItems.length; ++i) {
			ItemStackRenderState itemState = new ItemStackRenderState();
			renderer.getItemModelResolver().updateForTopItem(itemState, displayItems[i], ItemDisplayContext.FIXED, blockEntity.getLevel(), null, seed + i);
			state.displayItems.add(itemState);
		}
	}

	private static void submitItems(CookstoveItemsDisplay display, CookstoveRenderer renderer, CookstoveRenderState state, PoseStack transform, SubmitNodeCollector collector) {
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
		SpriteId shape = new SpriteId(CookstoveItemsDisplay.COOKSTOVE_ATLAS, display.background().shape());
		int backgroundColor = display.background().color();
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

	private static void extractBlock(CookstoveBlockDisplay display, CookstoveRenderer renderer, CookstoveBlockEntity blockEntity, CookstoveRenderState state) {
		state.displayBlock = display.block().defaultBlockState();
		renderer.getBlockModelResolver().update(state.displayBlockModel, state.displayBlock, CookstoveRenderer.BLOCK_DISPLAY_CONTEXT);
	}

	private static void submitBlock(CookstoveBlockDisplay display, CookstoveRenderer renderer, CookstoveRenderState state, PoseStack transform, SubmitNodeCollector collector) {
		if(state.displayBlock == null) {
			return;
		}
		transform.pushPose();
		transform.translate(0.0D, 0.575F, 0.0D);
		state.displayBlockModel.submit(transform, collector, state.lightAbove, OverlayTexture.NO_OVERLAY, 0);
		transform.popPose();
	}
}
