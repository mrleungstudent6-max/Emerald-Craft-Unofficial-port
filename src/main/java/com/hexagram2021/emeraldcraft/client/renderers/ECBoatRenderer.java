package com.hexagram2021.emeraldcraft.client.renderers;

import com.hexagram2021.emeraldcraft.common.entities.ECBoat;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

/**
 * Since 1.21.2 every boat has its own entity type and vanilla's {@link BoatRenderer} derives the texture
 * ({@code <namespace>:textures/entity/<layer path>.png}) from the model layer, so one renderer per wood type is created.
 */
@OnlyIn(Dist.CLIENT)
public class ECBoatRenderer extends BoatRenderer {
	public ECBoatRenderer(EntityRendererProvider.Context context, ECBoat.ECBoatType type, boolean withChest) {
		super(context, withChest ? createChestBoatModelName(type) : createBoatModelName(type));
	}

	@SuppressWarnings("SameParameterValue")
	private static ModelLayerLocation createLocation(String name, String layer) {
		return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(MODID, name), layer);
	}

	public static ModelLayerLocation createBoatModelName(ECBoat.ECBoatType model) {
		return createLocation("boat/" + model.getName(), "main");
	}

	public static ModelLayerLocation createChestBoatModelName(ECBoat.ECBoatType model) {
		return createLocation("chest_boat/" + model.getName(), "main");
	}
}
