package com.hexagram2021.emeraldcraft.client;

import net.minecraft.world.entity.EntityTypes;
import com.hexagram2021.emeraldcraft.api.tradable.ITradableDataFactory;
import com.hexagram2021.emeraldcraft.client.screens.*;
import com.hexagram2021.emeraldcraft.common.CommonProxy;
import com.hexagram2021.emeraldcraft.common.entities.mobs.PiglinCuteyData;
import com.hexagram2021.emeraldcraft.common.register.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.level.FoliageColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.Objects;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;


@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = MODID)
public class ClientProxy extends CommonProxy {
	@SuppressWarnings("ConstantValue")
	public static void modConstruction() {
		Minecraft minecraft = Minecraft.getInstance();
		if(minecraft != null) {
			ReloadableResourceManager reloadableManager = (ReloadableResourceManager) minecraft.getResourceManager();
			ClientEventHandler handler = new ClientEventHandler();
			reloadableManager.registerReloadListener(handler);
		}
	}

	@SubscribeEvent
	public static void setup(final FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			registerTradableMobDataFactories();
		});
	}



	private static void registerTradableMobDataFactories() {
		ITradableDataFactory.registerDataFactory(
				EntityTypes.VILLAGER, (villager, profession, level) -> {
					villager.setNoAi(true);
					villager.setVillagerData(new VillagerData(villager.registryAccess().getOrThrow(VillagerType.PLAINS), net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION.wrapAsHolder(Objects.requireNonNull(profession)), level));
				}
		);
		ITradableDataFactory.registerDataFactory(
				EntityTypes.WANDERING_TRADER, (wanderingTrader, profession, level) -> wanderingTrader.setNoAi(true)
		);
		ITradableDataFactory.registerDataFactory(
				ECEntities.PIGLIN_CUTEY, (piglinCutey, profession, level) -> {
					piglinCutey.setNoAi(true);
					piglinCutey.setPiglinCuteyData(new PiglinCuteyData(level));
				}
		);
		ITradableDataFactory.registerDataFactory(
				ECEntities.NETHER_LAMBMAN, (netherLambman, profession, level) -> netherLambman.setNoAi(true)
		);
		ITradableDataFactory.registerDataFactory(
				ECEntities.NETHER_PIGMAN, (netherPigman, profession, level) -> netherPigman.setNoAi(true)
		);
	}


	@SubscribeEvent
	public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
		// Item tints of the leaves are described in assets/emeraldcraft/items/*_leaves.json since 1.21.4.
		event.register(java.util.List.of(net.minecraft.client.color.block.BlockTintSources.foliage()),
				ECBlocks.Plant.GINKGO_LEAVES.get(), ECBlocks.Plant.PALM_LEAVES.get(), ECBlocks.Plant.PEACH_LEAVES.get());
	}
}
