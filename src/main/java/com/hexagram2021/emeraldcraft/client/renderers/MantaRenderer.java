package com.hexagram2021.emeraldcraft.client.renderers;

import com.hexagram2021.emeraldcraft.client.models.MantaModel;
import com.hexagram2021.emeraldcraft.client.renderers.state.MantaRenderState;
import com.hexagram2021.emeraldcraft.common.entities.mobs.MantaEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

@OnlyIn(Dist.CLIENT)
public class MantaRenderer extends MobRenderer<MantaEntity, MantaRenderState, MantaModel> {
	public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(MODID, "textures/entity/manta/manta.png");

	public MantaRenderer(EntityRendererProvider.Context manager) {
		super(manager, new MantaModel(manager.bakeLayer(MantaModel.LAYER_LOCATION)), 0.8F);
	}

	@Override
	public ResourceLocation getTextureLocation(MantaRenderState state) { return TEXTURE; }

	@Override
	public MantaRenderState createRenderState() {
		return new MantaRenderState();
	}

	@Override
	public void extractRenderState(MantaEntity manta, MantaRenderState state, float partialTick) {
		super.extractRenderState(manta, state, partialTick);
		state.flapTime = (float)manta.getUniqueFlapTickOffset() + state.ageInTicks;
	}

	@Override
	protected int getBlockLightLevel(MantaEntity manta, BlockPos blockPos) {
		return 15;
	}
}
