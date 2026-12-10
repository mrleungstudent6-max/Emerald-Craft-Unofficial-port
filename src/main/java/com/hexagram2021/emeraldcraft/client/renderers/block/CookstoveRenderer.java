package com.hexagram2021.emeraldcraft.client.renderers.block;

import com.hexagram2021.emeraldcraft.client.models.CookstoveDisplayModel;
import com.hexagram2021.emeraldcraft.client.renderers.state.CookstoveRenderState;
import com.hexagram2021.emeraldcraft.common.blocks.entity.CookstoveBlockEntity;
import com.hexagram2021.emeraldcraft.common.crafting.display.ICookstoveDisplay;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.data.AtlasIds;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public class CookstoveRenderer implements BlockEntityRenderer<CookstoveBlockEntity, CookstoveRenderState> {
	public static final net.minecraft.client.renderer.block.model.BlockDisplayContext BLOCK_DISPLAY_CONTEXT = net.minecraft.client.renderer.block.model.BlockDisplayContext.create();
	private final ItemModelResolver itemModelResolver;
	private final net.minecraft.client.renderer.block.BlockModelResolver blockModelResolver;
	private final SpriteGetter materials;
	private final CookstoveDisplayModel displayModel;

	public CookstoveRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
		this.blockModelResolver = context.blockModelResolver();
		this.materials = context.sprites();
		this.displayModel = new CookstoveDisplayModel(context.bakeLayer(CookstoveDisplayModel.LAYER_LOCATION));
	}

	@Override
	public CookstoveRenderState createRenderState() {
		return new CookstoveRenderState();
	}

	@Override
	public void extractRenderState(CookstoveBlockEntity blockEntity, CookstoveRenderState state, float partialTick, Vec3 cameraPos, @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPos, crumblingOverlay);
		Level level = blockEntity.getLevel();
		state.animateTick = blockEntity.animateTick;
		state.lightAbove = level == null ? state.lightCoords : LevelRenderer.getLightCoords(level, blockEntity.getBlockPos().above());
		state.display = blockEntity.getDisplay();
		state.displayItems.clear();
		state.displayBlock = null;
		state.displayBlockModel.clear();
		state.fluidSprite = null;
		int seed = (int)blockEntity.getBlockPos().asLong();
		if(state.display == null) {
			for (int i = 0; i < CookstoveBlockEntity.COUNT_SLOTS; ++i) {
				this.itemModelResolver.updateForTopItem(state.ingredients[i], blockEntity.getItem(i), ItemDisplayContext.FIXED, level, null, seed + i);
			}
			FluidStack fluidStack = blockEntity.getFluidStack(CookstoveBlockEntity.TANK_INPUT);
			if(!fluidStack.isEmpty() && level != null) {
				Fluid fluid = fluidStack.getFluid();
				FluidState fluidState = fluid.defaultFluidState();
				IClientFluidTypeExtensions extensions = IClientFluidTypeExtensions.of(fluid.getFluidType());
				state.fluidSprite = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(extensions.getStillTexture());
				state.fluidTint = extensions.getTintColor(fluidStack);
				state.fluidAmount = fluidStack.getAmount();
			}
		} else {
			CookstoveDisplayRenderer.extractRenderState(state.display, this, blockEntity, state);
		}
	}

	@Override
	public void submit(CookstoveRenderState state, PoseStack transform, SubmitNodeCollector collector, CameraRenderState cameraState) {
		ICookstoveDisplay display = state.display;
		if (display == null) {
			// render ingredients
			for (int i = 0; i < CookstoveBlockEntity.COUNT_SLOTS; ++i) {
				if (state.ingredients[i].isEmpty()) {
					continue;
				}
				double angle = (i - 4) * Math.PI / 4.0D;
				double dx = Math.cos(angle) * 0.375D;
				double dz = Math.sin(angle) * 0.375D;
				double animateTick = state.animateTick * 7.0D / 3.0D / SharedConstants.TICKS_PER_SECOND;
				double deltaHeight = Math.max(0.0D, Math.sin(animateTick) * 0.25D - 0.15D) * Math.pow(Math.sin(animateTick), 15.0D);
				double deltaRot = deltaHeight > 0.0D ? Math.sin(4.0D * animateTick) * 10.0D : 0.0D;
				transform.pushPose();
				transform.translate(dx + 0.5D, 0.575F + deltaHeight, dz + 0.5D);
				transform.mulPose(Axis.YP.rotationDegrees(Mth.RAD_TO_DEG * (float) angle + 90.0F));
				transform.mulPose(Axis.XP.rotationDegrees(90.0F + (float) deltaRot));
				transform.scale(0.3F, 0.3F, 0.3F);
				state.ingredients[i].submit(transform, collector, state.lightAbove, OverlayTexture.NO_OVERLAY, 0);
				transform.popPose();
			}

			// render fluids
			TextureAtlasSprite sprite = state.fluidSprite;
			if(sprite != null) {
				float height = (float)(0.5625D + 0.000045D * state.fluidAmount);
				int light = state.lightCoords;
				int tint = state.fluidTint;
				collector.submitCustomGeometry(transform, RenderTypes.translucentMovingBlock(), (pose, builder) ->
						drawQuad(builder, pose.pose(), 0.025F, 0.025F, 0.975F, 0.975F, height, sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1(), light, tint)
				);
			}
		} else {
			// render display
			CookstoveDisplayRenderer.submit(display, this, state, transform, collector);
		}
	}

	@Override
	public int getViewDistance() {
		return 32;
	}

	public ItemModelResolver getItemModelResolver() {
		return this.itemModelResolver;
	}
	public net.minecraft.client.renderer.block.BlockModelResolver getBlockModelResolver() {
		return this.blockModelResolver;
	}
	public SpriteGetter getMaterials() {
		return this.materials;
	}
	public CookstoveDisplayModel getDisplayModel() {
		return this.displayModel;
	}

	private static void drawVertex(VertexConsumer builder, Matrix4f pose, float x, float y, float z, float u, float v, int light, int color) {
		builder.addVertex(pose, x, y, z).setColor(color)
				.setUv(u, v).setLight(light)
				.setNormal(0, 1, 0);
	}

	@SuppressWarnings("SameParameterValue")
	private static void drawQuad(VertexConsumer builder, Matrix4f pose, float x0, float z0, float x1, float z1, float y, float u0, float v0, float u1, float v1, int packedLight, int color) {
		drawVertex(builder, pose, x0, y, z0, u0, v0, packedLight, color);
		drawVertex(builder, pose, x0, y, z1, u0, v1, packedLight, color);
		drawVertex(builder, pose, x1, y, z1, u1, v1, packedLight, color);
		drawVertex(builder, pose, x1, y, z0, u1, v0, packedLight, color);
	}
}
