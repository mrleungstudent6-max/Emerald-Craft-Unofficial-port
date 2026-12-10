package com.hexagram2021.emeraldcraft.client.renderers;

import com.hexagram2021.emeraldcraft.client.models.WraithModel;
import com.hexagram2021.emeraldcraft.common.entities.mobs.WraithEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

@OnlyIn(Dist.CLIENT)
public class WraithRenderer extends MobRenderer<WraithEntity, HumanoidRenderState, WraithModel> {
	public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(MODID, "textures/entity/wraith/wraith.png");

	public WraithRenderer(EntityRendererProvider.Context manager) {
		super(manager, new WraithModel(manager.bakeLayer(WraithModel.LAYER_LOCATION)), 0.7F);
	}

	@Override
	public ResourceLocation getTextureLocation(HumanoidRenderState state) { return TEXTURE; }

	@Override
	public HumanoidRenderState createRenderState() {
		return new HumanoidRenderState();
	}

	@Override
	public void extractRenderState(WraithEntity wraith, HumanoidRenderState state, float partialTick) {
		super.extractRenderState(wraith, state, partialTick);
		HumanoidMobRenderer.extractHumanoidRenderState(wraith, state, partialTick, this.itemModelResolver);
	}
}
