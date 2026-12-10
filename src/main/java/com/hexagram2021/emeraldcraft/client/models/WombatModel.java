package com.hexagram2021.emeraldcraft.client.models;

import net.minecraft.client.model.BabyModelTransform;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.Set;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public class WombatModel extends QuadrupedModel<LivingEntityRenderState> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(MODID, "wombat"), "main");
	public static final ModelLayerLocation BABY_LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(MODID, "wombat"), "baby");
	public static final MeshTransformer BABY_TRANSFORMER = new BabyModelTransform(true, 10.0F, 3.0F, 2.0F, 2.0F, 24.0F, Set.of("head"));

	public WombatModel(ModelPart root) {
		super(root);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition root = meshdefinition.getRoot();

		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 17.0F, 1.0F));

		body.addOrReplaceChild("belly", CubeListBuilder.create().texOffs(0, 10).addBox(-5.0F, -10.0F, -3.0F, 10.0F, 18.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, Mth.HALF_PI, 0.0F, 0.0F));

		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -2.0F, -2.0F, 8.0F, 6.0F, 4.0F)
				.texOffs(24, 0).addBox(-3.0F, -0.5F, -4.75F, 6.0F, 5.0F, 4.0F, new CubeDeformation(-1.25F)), PartPose.offset(0.0F, 15.0F, -11.0F));

		head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(20, 0).addBox(1.5F, -3.25F, -1.25F, 2.0F, 2.0F, 2.0F).mirror(), PartPose.offsetAndRotation(0.0F, -1.0F, 1.0F, 0.0F, 0.0F, Mth.PI / 12.0F));
		head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(20, 0).addBox(-3.5F, -3.25F, -1.25F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -1.0F, 1.0F, 0.0F, 0.0F, -Mth.PI / 12.0F));

		root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(0, 10).addBox(0.8F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F).mirror(), PartPose.offset(1.1F, 18.0F, 7.0F));
		root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(0, 10).addBox(-2.8F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offset(-1.1F, 18.0F, 7.0F));
		root.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(0, 10).addBox(0.7F, 0.0F, -2.0F, 2.0F, 6.0F, 2.0F).mirror(), PartPose.offset(1.2F, 18.0F, -4.0F));
		root.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(0, 10).addBox(-2.7F, 0.0F, -2.0F, 2.0F, 6.0F, 2.0F), PartPose.offset(-1.2F, 18.0F, -4.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	public static LayerDefinition createBabyBodyLayer() {
		return createBodyLayer().apply(BABY_TRANSFORMER);
	}
}