package com.hexagram2021.emeraldcraft.client.models;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;

import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * Copy of the vanilla baby model mesh transformer, which was removed in 26.4 (vanilla now uses dedicated baby models).
 */
public record BabyModelTransform(
		boolean scaleHead, float babyYHeadOffset, float babyZHeadOffset, float babyHeadScale, float babyBodyScale, float bodyYOffset, Set<String> headParts
) implements MeshTransformer {
	/**
	 * Same values as the removed {@code HumanoidModel.BABY_TRANSFORMER}.
	 */
	public static final MeshTransformer HUMANOID = new BabyModelTransform(true, 16.0F, 0.0F, 2.0F, 2.0F, 24.0F, Set.of("head"));

	@Override
	public MeshDefinition apply(MeshDefinition mesh) {
		float headScale = this.scaleHead ? 1.5F / this.babyHeadScale : 1.0F;
		float bodyScale = 1.0F / this.babyBodyScale;
		UnaryOperator<PartPose> headTransform = p -> p.translated(0.0F, this.babyYHeadOffset, this.babyZHeadOffset).scaled(headScale);
		UnaryOperator<PartPose> bodyTransform = p -> p.translated(0.0F, this.bodyYOffset, 0.0F).scaled(bodyScale);
		MeshDefinition babyMesh = new MeshDefinition();

		for (Map.Entry<String, PartDefinition> entry : mesh.getRoot().getChildren()) {
			String name = entry.getKey();
			PartDefinition part = entry.getValue();
			babyMesh.getRoot().addOrReplaceChild(name, part.transformed(this.headParts.contains(name) ? headTransform : bodyTransform));
		}

		return babyMesh;
	}
}
