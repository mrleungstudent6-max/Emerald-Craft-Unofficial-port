package com.hexagram2021.emeraldcraft.client;

import com.hexagram2021.emeraldcraft.client.models.*;
import com.hexagram2021.emeraldcraft.client.renderers.*;
import com.hexagram2021.emeraldcraft.client.renderers.block.CookstoveRenderer;
import com.hexagram2021.emeraldcraft.client.renderers.block.MeatGrinderRenderer;
import com.hexagram2021.emeraldcraft.common.entities.ECBoat;
import com.hexagram2021.emeraldcraft.common.register.ECBlockEntity;
import com.hexagram2021.emeraldcraft.common.register.ECEntities;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

@EventBusSubscriber(modid = MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class ClientEntityEventSubscriber {
	@SubscribeEvent
	public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(PiglinCuteyModel.LAYER_LOCATION, PiglinCuteyModel::createBodyLayer);
		event.registerLayerDefinition(NetherPigmanModel.LAYER_LOCATION, NetherPigmanModel::createBodyLayer);
		event.registerLayerDefinition(NetherPigmanModel.BABY_LAYER_LOCATION, NetherPigmanModel::createBabyBodyLayer);
		event.registerLayerDefinition(NetherLambmanModel.LAYER_LOCATION, NetherLambmanModel::createBodyLayer);
		event.registerLayerDefinition(NetherLambmanModel.BABY_LAYER_LOCATION, NetherLambmanModel::createBabyBodyLayer);
		event.registerLayerDefinition(HerringModel.LAYER_LOCATION, HerringModel::createBodyLayer);
		event.registerLayerDefinition(PurpleSpottedBigeyeModel.LAYER_LOCATION, PurpleSpottedBigeyeModel::createBodyLayer);
		event.registerLayerDefinition(SnakeheadModel.LAYER_LOCATION, SnakeheadModel::createBodyLayer);
		event.registerLayerDefinition(WraithModel.LAYER_LOCATION, WraithModel::createBodyLayer);
		event.registerLayerDefinition(MantaModel.LAYER_LOCATION, MantaModel::createBodyLayer);
		event.registerLayerDefinition(LumineModel.LAYER_LOCATION, LumineModel::createBodyLayer);
		event.registerLayerDefinition(WombatModel.LAYER_LOCATION, WombatModel::createBodyLayer);
		event.registerLayerDefinition(WombatModel.BABY_LAYER_LOCATION, WombatModel::createBabyBodyLayer);
		event.registerLayerDefinition(CookstoveDisplayModel.LAYER_LOCATION, CookstoveDisplayModel::createBodyLayer);

		for(ECBoat.ECBoatType type: ECBoat.ECBoatType.values()) {
			event.registerLayerDefinition(ECBoatRenderer.createBoatModelName(type), BoatModel::createBoatModel);
			event.registerLayerDefinition(ECBoatRenderer.createChestBoatModelName(type), BoatModel::createChestBoatModel);
		}
	}

	@SubscribeEvent
	public static void onRegisterRenderer(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(ECEntities.PIGLIN_CUTEY, PiglinCuteyRenderer::new);
		event.registerEntityRenderer(ECEntities.NETHER_PIGMAN, NetherPigmanRenderer::new);
		event.registerEntityRenderer(ECEntities.NETHER_LAMBMAN, NetherLambmanRenderer::new);
		event.registerEntityRenderer(ECEntities.HERRING, HerringRenderer::new);
		event.registerEntityRenderer(ECEntities.PURPLE_SPOTTED_BIGEYE, PurpleSpottedBigeyeRenderer::new);
		event.registerEntityRenderer(ECEntities.SNAKEHEAD, SnakeheadRenderer::new);
		event.registerEntityRenderer(ECEntities.WRAITH, WraithRenderer::new);
		event.registerEntityRenderer(ECEntities.MANTA, MantaRenderer::new);
		event.registerEntityRenderer(ECEntities.LUMINE, LumineRenderer::new);
		event.registerEntityRenderer(ECEntities.WOMBAT, WombatRenderer::new);
		for(ECBoat.ECBoatType type: ECBoat.ECBoatType.values()) {
			event.registerEntityRenderer(type.getBoat(), context -> new ECBoatRenderer(context, type, false));
			event.registerEntityRenderer(type.getChestBoat(), context -> new ECBoatRenderer(context, type, true));
		}
		// Legacy boat entities only exist until their first server tick.
		event.registerEntityRenderer(ECEntities.BOAT, NoopRenderer::new);
		event.registerEntityRenderer(ECEntities.CHEST_BOAT, NoopRenderer::new);

		event.registerBlockEntityRenderer(ECBlockEntity.MEAT_GRINDER.get(), MeatGrinderRenderer::new);
		event.registerBlockEntityRenderer(ECBlockEntity.COOKSTOVE.get(), CookstoveRenderer::new);
	}
}
