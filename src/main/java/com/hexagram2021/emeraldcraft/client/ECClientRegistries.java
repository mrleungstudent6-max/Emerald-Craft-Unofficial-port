package com.hexagram2021.emeraldcraft.client;

import com.hexagram2021.emeraldcraft.client.renderers.*;
import com.hexagram2021.emeraldcraft.client.screens.*;
import com.hexagram2021.emeraldcraft.client.renderers.block.CookstoveRenderer;
import com.hexagram2021.emeraldcraft.client.renderers.block.MeatGrinderRenderer;
import com.hexagram2021.emeraldcraft.common.entities.ECBoat;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

/**
 * Since 26.4, entity and block entity renderers are registered to client-side built-in registries
 * ({@link ClientRegistries#ENTITY_RENDERER} and {@link ClientRegistries#BLOCK_ENTITY_RENDERER}), and so are menu screens
 * ({@link ClientRegistries#MENU_SCREEN}). These registries are bootstrapped and frozen before mods are loaded. The entries
 * are keyed by the id of the entity type / block entity type / menu type.
 * <p>
 * These methods are called from mixins at the end of the vanilla bootstrap methods. They must not touch any of the
 * mod's registry objects (the game registries are not open yet), so everything is keyed by id and resolved lazily.
 */
public final class ECClientRegistries {
	private ECClientRegistries() {
	}

	public static void bootstrapEntityRenderers(WritableRegistry<EntityRendererProvider<?>> registry) {
		entity(registry, "piglin_cutey", PiglinCuteyRenderer::new);
		entity(registry, "nether_pigman", NetherPigmanRenderer::new);
		entity(registry, "nether_lambman", NetherLambmanRenderer::new);
		entity(registry, "herring", HerringRenderer::new);
		entity(registry, "purple_spotted_bigeye", PurpleSpottedBigeyeRenderer::new);
		entity(registry, "snakehead", SnakeheadRenderer::new);
		entity(registry, "wraith", WraithRenderer::new);
		entity(registry, "manta", MantaRenderer::new);
		entity(registry, "lumine", LumineRenderer::new);
		entity(registry, "wombat", WombatRenderer::new);
		entity(registry, "ginkgo_boat", context -> new ECBoatRenderer(context, ECBoat.ECBoatType.GINKGO, false));
		entity(registry, "palm_boat", context -> new ECBoatRenderer(context, ECBoat.ECBoatType.PALM, false));
		entity(registry, "peach_boat", context -> new ECBoatRenderer(context, ECBoat.ECBoatType.PEACH, false));
		entity(registry, "ginkgo_chest_boat", context -> new ECBoatRenderer(context, ECBoat.ECBoatType.GINKGO, true));
		entity(registry, "palm_chest_boat", context -> new ECBoatRenderer(context, ECBoat.ECBoatType.PALM, true));
		entity(registry, "peach_chest_boat", context -> new ECBoatRenderer(context, ECBoat.ECBoatType.PEACH, true));
		// Legacy boat entities only exist until their first server tick.
		entity(registry, "boat", NoopRenderer::new);
		entity(registry, "chest_boat", NoopRenderer::new);
	}

	public static void bootstrapBlockEntityRenderers(WritableRegistry<BlockEntityRendererProvider<?, ?>> registry) {
		blockEntity(registry, "meat_grinder", MeatGrinderRenderer::new);
		blockEntity(registry, "cookstove", CookstoveRenderer::new);
	}

	public static void bootstrapMenuScreens(WritableRegistry<MenuScreens.ScreenConstructor<?, ?>> registry) {
		menuScreen(registry, "carpentry", CarpentryTableScreen::new);
		menuScreen(registry, "glass_kiln", GlassKilnScreen::new);
		menuScreen(registry, "mineral_table", MineralTableScreen::new);
		menuScreen(registry, "continuous_miner", ContinuousMinerScreen::new);
		menuScreen(registry, "ice_maker", IceMakerScreen::new);
		menuScreen(registry, "melter", MelterScreen::new);
		menuScreen(registry, "rabble_furnace", RabbleFurnaceScreen::new);
		menuScreen(registry, "piglin_cutey_merchant", PiglinCuteyMerchantScreen::new);
	}

	private static <T extends Entity> void entity(WritableRegistry<EntityRendererProvider<?>> registry, String name, EntityRendererProvider<T> provider) {
		Registry.register(registry, ResourceKey.create(ClientRegistries.ENTITY_RENDERER, Identifier.fromNamespaceAndPath(MODID, name)), provider);
	}

	private static <T extends BlockEntity, S extends BlockEntityRenderState> void blockEntity(WritableRegistry<BlockEntityRendererProvider<?, ?>> registry, String name, BlockEntityRendererProvider<T, S> provider) {
		Registry.register(registry, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, Identifier.fromNamespaceAndPath(MODID, name)), provider);
	}

	private static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void menuScreen(WritableRegistry<MenuScreens.ScreenConstructor<?, ?>> registry, String name, MenuScreens.ScreenConstructor<M, U> factory) {
		Registry.register(registry, ResourceKey.create(ClientRegistries.MENU_SCREEN, Identifier.fromNamespaceAndPath(MODID, name)), factory);
	}
}
