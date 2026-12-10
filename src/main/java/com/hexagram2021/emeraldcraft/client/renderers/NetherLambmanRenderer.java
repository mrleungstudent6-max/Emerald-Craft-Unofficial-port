package com.hexagram2021.emeraldcraft.client.renderers;

import com.hexagram2021.emeraldcraft.client.models.NetherLambmanModel;
import com.hexagram2021.emeraldcraft.common.entities.mobs.NetherLambmanEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

@OnlyIn(Dist.CLIENT)
public class NetherLambmanRenderer extends AgeableMobRenderer<NetherLambmanEntity, PlayerRenderState, NetherLambmanModel> {
	public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(MODID, "textures/entity/nether_lambman/nether_lambman.png");

	public NetherLambmanRenderer(EntityRendererProvider.Context manager) {
		super(manager, new NetherLambmanModel(manager.bakeLayer(NetherLambmanModel.LAYER_LOCATION)), new NetherLambmanModel(manager.bakeLayer(NetherLambmanModel.BABY_LAYER_LOCATION)), 0.7F);
	}

	@Override
	public ResourceLocation getTextureLocation(PlayerRenderState state) { return TEXTURE; }

	@Override
	public PlayerRenderState createRenderState() {
		return new PlayerRenderState();
	}

	@Override
	public void extractRenderState(NetherLambmanEntity entity, PlayerRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTick, this.itemModelResolver);
	}
}
