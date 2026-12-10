package com.hexagram2021.emeraldcraft.client.renderers;

import com.hexagram2021.emeraldcraft.client.models.NetherPigmanModel;
import com.hexagram2021.emeraldcraft.common.entities.mobs.NetherPigmanEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

@OnlyIn(Dist.CLIENT)
public class NetherPigmanRenderer extends AgeableMobRenderer<NetherPigmanEntity, AvatarRenderState, NetherPigmanModel> {
	public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(MODID, "textures/entity/nether_pigman/nether_pigman.png");

	public NetherPigmanRenderer(EntityRendererProvider.Context manager) {
		super(manager, new NetherPigmanModel(manager.bakeLayer(NetherPigmanModel.LAYER_LOCATION)), new NetherPigmanModel(manager.bakeLayer(NetherPigmanModel.BABY_LAYER_LOCATION)), 0.7F);
	}

	@Override
	public Identifier getTextureLocation(AvatarRenderState state) { return TEXTURE; }

	@Override
	public AvatarRenderState createRenderState() {
		return new AvatarRenderState();
	}

	@Override
	public void extractRenderState(NetherPigmanEntity entity, AvatarRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTick, this.itemModelResolver);
	}
}
