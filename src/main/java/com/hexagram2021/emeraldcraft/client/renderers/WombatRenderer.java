package com.hexagram2021.emeraldcraft.client.renderers;

import com.hexagram2021.emeraldcraft.client.models.WombatModel;
import com.hexagram2021.emeraldcraft.common.entities.mobs.WombatEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

@OnlyIn(Dist.CLIENT)
public class WombatRenderer extends AgeableMobRenderer<WombatEntity, LivingEntityRenderState, WombatModel> {
	public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(MODID, "textures/entity/wombat/wombat.png");

	public WombatRenderer(EntityRendererProvider.Context manager) {
		super(manager, new WombatModel(manager.bakeLayer(WombatModel.LAYER_LOCATION)), new WombatModel(manager.bakeLayer(WombatModel.BABY_LAYER_LOCATION)), 0.7F);
	}

	@Override
	public ResourceLocation getTextureLocation(LivingEntityRenderState state) { return TEXTURE; }

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}
}
