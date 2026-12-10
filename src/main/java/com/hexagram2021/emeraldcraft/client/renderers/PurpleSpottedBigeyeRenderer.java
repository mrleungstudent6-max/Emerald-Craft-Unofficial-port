package com.hexagram2021.emeraldcraft.client.renderers;

import com.hexagram2021.emeraldcraft.client.models.PurpleSpottedBigeyeModel;
import com.hexagram2021.emeraldcraft.common.entities.mobs.PurpleSpottedBigeyeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

@OnlyIn(Dist.CLIENT)
public class PurpleSpottedBigeyeRenderer extends MobRenderer<PurpleSpottedBigeyeEntity, LivingEntityRenderState, PurpleSpottedBigeyeModel> {
	public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(MODID, "textures/entity/fishes/purple_spotted_bigeye.png");

	public PurpleSpottedBigeyeRenderer(EntityRendererProvider.Context manager) {
		super(manager, new PurpleSpottedBigeyeModel(manager.bakeLayer(PurpleSpottedBigeyeModel.LAYER_LOCATION)), 0.7F);
	}

	@Override
	public ResourceLocation getTextureLocation(LivingEntityRenderState state) { return TEXTURE; }

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	protected void setupRotations(LivingEntityRenderState state, PoseStack transform, float bodyRot, float scale) {
		super.setupRotations(state, transform, bodyRot, scale);
		float bob = state.ageInTicks;
		float f = 1.0F;
		float f1 = 1.0F;
		if (!state.isInWater) {
			f = 1.3F;
			f1 = 1.7F;
		}

		float f2 = f * 4.3F * Mth.sin(f1 * 0.6F * bob);
		transform.mulPose(Axis.YP.rotationDegrees(f2));
		transform.translate(0.0D, 0.0D, -0.4D);
		if (!state.isInWater) {
			transform.translate(0.2D, 0.1D, 0.0D);
			transform.mulPose(Axis.ZP.rotationDegrees(90.0F));
		}
	}
}
