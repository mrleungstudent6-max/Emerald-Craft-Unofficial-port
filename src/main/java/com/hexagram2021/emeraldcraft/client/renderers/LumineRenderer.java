package com.hexagram2021.emeraldcraft.client.renderers;

import com.hexagram2021.emeraldcraft.client.models.LumineModel;
import com.hexagram2021.emeraldcraft.client.renderers.state.LumineRenderState;
import com.hexagram2021.emeraldcraft.common.entities.mobs.LumineEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public class LumineRenderer extends MobRenderer<LumineEntity, LumineRenderState, LumineModel> {
	private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(MODID, "textures/entity/lumine/lumine.png");

	public LumineRenderer(EntityRendererProvider.Context context) {
		super(context, new LumineModel(context.bakeLayer(LumineModel.LAYER_LOCATION)), 0.4F);
		this.addLayer(new ItemInHandLayer<>(this));
	}

	@Override
	public ResourceLocation getTextureLocation(LumineRenderState lumine) {
		return TEXTURE;
	}

	@Override
	public LumineRenderState createRenderState() {
		return new LumineRenderState();
	}

	@Override
	public void extractRenderState(LumineEntity lumine, LumineRenderState state, float partialTick) {
		super.extractRenderState(lumine, state, partialTick);
		ArmedEntityRenderState.extractArmedEntityRenderState(lumine, state, this.itemModelResolver);
		state.isDancing = lumine.isDancing();
		state.isSpinning = lumine.isSpinning();
		state.spinningProgress = lumine.getSpinningProgress(partialTick);
		state.holdingAnimationProgress = lumine.getHoldingItemAnimationProgress(partialTick);
	}

	@Override
	protected int getBlockLightLevel(LumineEntity lumine, BlockPos blockPos) {
		return 15;
	}
}
