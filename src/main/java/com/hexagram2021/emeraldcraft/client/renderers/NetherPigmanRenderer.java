package com.hexagram2021.emeraldcraft.client.renderers;

import com.hexagram2021.emeraldcraft.client.models.NetherPigmanModel;
import com.hexagram2021.emeraldcraft.common.entities.mobs.NetherPigmanEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

@OnlyIn(Dist.CLIENT)
public class NetherPigmanRenderer extends AgeableMobRenderer<NetherPigmanEntity, PlayerRenderState, NetherPigmanModel> {
	public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(MODID, "textures/entity/nether_pigman/nether_pigman.png");

	public NetherPigmanRenderer(EntityRendererProvider.Context manager) {
		super(manager, new NetherPigmanModel(manager.bakeLayer(NetherPigmanModel.LAYER_LOCATION)), new NetherPigmanModel(manager.bakeLayer(NetherPigmanModel.BABY_LAYER_LOCATION)), 0.7F);
	}

	@Override
	public ResourceLocation getTextureLocation(PlayerRenderState state) { return TEXTURE; }

	@Override
	public PlayerRenderState createRenderState() {
		return new PlayerRenderState();
	}

	@Override
	public void extractRenderState(NetherPigmanEntity entity, PlayerRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTick, this.itemModelResolver);
	}
}
