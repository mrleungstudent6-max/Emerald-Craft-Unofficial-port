package com.hexagram2021.emeraldcraft.client.renderers;

import com.hexagram2021.emeraldcraft.client.models.NetherLambmanModel;
import com.hexagram2021.emeraldcraft.common.entities.mobs.NetherLambmanEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

@OnlyIn(Dist.CLIENT)
public class NetherLambmanRenderer extends AgeableMobRenderer<NetherLambmanEntity, AvatarRenderState, NetherLambmanModel> {
	public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(MODID, "textures/entity/nether_lambman/nether_lambman.png");

	public NetherLambmanRenderer(EntityRendererProvider.Context manager) {
		super(manager, new NetherLambmanModel(manager.bakeLayer(NetherLambmanModel.LAYER_LOCATION)), new NetherLambmanModel(manager.bakeLayer(NetherLambmanModel.BABY_LAYER_LOCATION)), 0.7F);
	}

	@Override
	public Identifier getTextureLocation(AvatarRenderState state) { return TEXTURE; }

	@Override
	public AvatarRenderState createRenderState() {
		return new AvatarRenderState();
	}

	@Override
	public void extractRenderState(NetherLambmanEntity entity, AvatarRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTick, this.itemModelResolver);
	}
}
