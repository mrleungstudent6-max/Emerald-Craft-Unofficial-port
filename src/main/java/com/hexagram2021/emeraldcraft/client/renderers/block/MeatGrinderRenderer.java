package com.hexagram2021.emeraldcraft.client.renderers.block;

import com.hexagram2021.emeraldcraft.client.renderers.state.MeatGrinderRenderState;
import com.hexagram2021.emeraldcraft.common.blocks.entity.MeatGrinderBlockEntity;
import com.hexagram2021.emeraldcraft.common.blocks.workstation.MeatGrinderBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class MeatGrinderRenderer implements BlockEntityRenderer<MeatGrinderBlockEntity, MeatGrinderRenderState> {
	private final ItemModelResolver itemModelResolver;

	public MeatGrinderRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	@Override
	public MeatGrinderRenderState createRenderState() {
		return new MeatGrinderRenderState();
	}

	@Override
	public void extractRenderState(MeatGrinderBlockEntity blockEntity, MeatGrinderRenderState state, float partialTick, Vec3 cameraPos, @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPos, crumblingOverlay);
		state.working = blockEntity.isWorking();
		state.progress = blockEntity.getProgress();
		state.facing = blockEntity.getBlockState().getValue(MeatGrinderBlock.FACING);
		this.itemModelResolver.updateForTopItem(state.item, blockEntity.getItem(0), ItemDisplayContext.FIXED, blockEntity.getLevel(), null, (int)blockEntity.getBlockPos().asLong());
	}

	@Override
	public void submit(MeatGrinderRenderState state, PoseStack transform, SubmitNodeCollector collector, CameraRenderState cameraState) {
		if(!state.working || state.item.isEmpty()) {
			return;
		}
		transform.pushPose();
		transform.translate(0.5F, state.progress * 0.4F + 0.3F, 0.5F);
		transform.scale(0.5F, 0.5F, 0.5F);
		transform.rotateAround(Axis.YP.rotationDegrees(state.facing.toYRot()), 0.0F, 0.0F, 0.0F);
		state.item.submit(transform, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		transform.popPose();
	}

	@Override
	public int getViewDistance() {
		return 48;
	}
}
