package com.hexagram2021.emeraldcraft;

import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.entity.EntityTypes;
import com.google.common.collect.ImmutableMap;
import com.hexagram2021.emeraldcraft.api.tradable.TradeListingUtils;
import com.hexagram2021.emeraldcraft.client.ClientProxy;
import com.hexagram2021.emeraldcraft.common.CommonProxy;
import com.hexagram2021.emeraldcraft.common.ECContent;
import com.hexagram2021.emeraldcraft.common.ECSaveData;
import com.hexagram2021.emeraldcraft.common.ModVanillaCompat;
import com.hexagram2021.emeraldcraft.common.config.ECCommonConfig;
import com.hexagram2021.emeraldcraft.common.crafting.TradeShadowRecipe;
import com.hexagram2021.emeraldcraft.common.register.*;
import com.hexagram2021.emeraldcraft.common.util.ECFoods;
import com.hexagram2021.emeraldcraft.common.world.village.ECTrades;
import com.hexagram2021.emeraldcraft.common.world.village.Villages;
import com.hexagram2021.emeraldcraft.mixin.accessor.BlockEntityTypeAccess;
import com.hexagram2021.emeraldcraft.network.ClientboundFluidSyncPacket;
import com.hexagram2021.emeraldcraft.network.ClientboundRecipeSyncPacket;
import com.hexagram2021.emeraldcraft.network.ClientboundTradeSyncPacket;
import com.hexagram2021.emeraldcraft.network.IECPacket;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.hexagram2021.emeraldcraft.common.util.Tuple;
import net.minecraft.world.entity.EntityType;
import com.hexagram2021.emeraldcraft.api.tradable.ItemListing;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

@SuppressWarnings("unused")
@Mod(EmeraldCraft.MODID)
public class EmeraldCraft {
	public static final String MODID = "emeraldcraft";
	public static final String MODNAME = "Emerald Craft";
	public static final String VERSION = ModList.getModFileById(MODID).versionString();
	public static final int CHANNEL_VERSION = 1;

	public static final CommonProxy proxy = FMLEnvironment.dist == Dist.CLIENT ? createClientProxy() : new CommonProxy();

	// Loaded reflectively so that the dedicated server never links client-only classes (DistExecutor was removed in Forge 64).
	private static CommonProxy createClientProxy() {
		try {
			return (CommonProxy)Class.forName("com.hexagram2021.emeraldcraft.client.ClientProxy").getDeclaredConstructor().newInstance();
		} catch(ReflectiveOperationException e) {
			throw new RuntimeException(e);
		}
	}

	public static final SimpleChannel packetHandler = ChannelBuilder
			.named(Identifier.fromNamespaceAndPath(MODID, "main"))
			.networkProtocolVersion(CHANNEL_VERSION)
			.acceptedVersions(Channel.VersionTest.exact(CHANNEL_VERSION))
			.simpleChannel();

	public static <T>
	Supplier<T> bootstrapErrorToXCPInDev(Supplier<T> in) {
		if(FMLLoader.isProduction()) {
			return in;
		}
		return () -> {
			try {
				return in.get();
			} catch(BootstrapMethodError e) {
				throw new RuntimeException(e);
			}
		};
	}

	@SuppressWarnings("SameParameterValue")
	private static <T extends IECPacket> void registerMessage(Class<T> packetType,
													   Function<RegistryFriendlyByteBuf, T> constructor,
													   NetworkDirection<RegistryFriendlyByteBuf> direction) {
		packetHandler.messageBuilder(packetType, direction)
				.encoder(IECPacket::write)
				.decoder(constructor)
				.consumerMainThread((packet, ctx) -> packet.handle())
				.add();
	}

	public static void sendMessageToPlayer(IECPacket packet, ServerPlayer player) {
		packetHandler.send(packet, PacketDistributor.PLAYER.with(player));
	}

	public EmeraldCraft(FMLJavaModLoadingContext context) {
		ForgeMod.enableMilkFluid();
		BusGroup bus = context.getModBusGroup();
		ServerAboutToStartEvent.BUS.addListener(this::serverAboutToStart);
		ServerStartedEvent.BUS.addListener(this::serverStarted);
		OnDatapackSyncEvent.BUS.addListener(this::datapackSync);
		DeferredWorkQueue queue = DeferredWorkQueue.lookup(Optional.of(ModLoadingStage.CONSTRUCT)).orElseThrow();
		Consumer<Runnable> runLater = job -> queue.enqueueWork(
				context.getContainer(), job
		);
		ECContent.modConstruction(bus, runLater);
		if(FMLEnvironment.dist == Dist.CLIENT) {
			ClientProxy.modConstruction();
		}

		context.registerConfig(ModConfig.Type.COMMON, ECCommonConfig.SPEC);

		registerMessage(ClientboundTradeSyncPacket.class, ClientboundTradeSyncPacket::new, NetworkDirection.PLAY_TO_CLIENT);
		registerMessage(ClientboundFluidSyncPacket.class, ClientboundFluidSyncPacket::new, NetworkDirection.PLAY_TO_CLIENT);
		registerMessage(ClientboundRecipeSyncPacket.class, ClientboundRecipeSyncPacket::new, NetworkDirection.PLAY_TO_CLIENT);
		packetHandler.build();

		FMLCommonSetupEvent.getBus(bus).addListener(this::setup);
		InterModEnqueueEvent.getBus(bus).addListener(this::enqueueIMC);
	}

	public void setup(FMLCommonSetupEvent event) {
		ECTriggers.init();
		ECBrewingRecipes.init();

		event.enqueueWork(() -> {
			com.hexagram2021.emeraldcraft.mixin.accessor.VillagerTypeAccess.emeraldcraft$getByBiome().putAll(ImmutableMap.of(
					ECBiomeKeys.AZURE_DESERT.key(), VillagerType.DESERT,
					ECBiomeKeys.JADEITE_DESERT.key(), VillagerType.DESERT,
					ECBiomeKeys.XANADU.key(), VillagerType.SWAMP
			));
			appendBlocksToBlockEntities();
			ECContent.init();
			ModVanillaCompat.setup();
		});

		Villages.Trades.init();
		it.unimi.dsi.fastutil.ints.Int2ObjectMap<ItemListing[]> wanderingTraderTrades = new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>();
		wanderingTraderTrades.put(1, Villages.Trades.WANDERER_GENERIC.toArray(ItemListing[]::new));
		wanderingTraderTrades.put(2, Villages.Trades.WANDERER_RARE.toArray(ItemListing[]::new));
		TradeListingUtils.registerTradeListing(wanderingTraderTrades, EntityTypes.WANDERING_TRADER, null);
		TradeListingUtils.registerTradeListing(ECTrades.PIGLIN_CUTEY_TRADES, ECEntities.PIGLIN_CUTEY, null);
		TradeListingUtils.registerTradeListing(ECTrades.NETHER_LAMBMAN_TRADES, ECEntities.NETHER_LAMBMAN, null);
		TradeListingUtils.registerTradeListing(ECTrades.NETHER_PIGMAN_TRADES, ECEntities.NETHER_PIGMAN, null);
	}

	private void enqueueIMC(final InterModEnqueueEvent event) {
		if(ModList.isLoaded("diet")) {
			//I'm waiting for your migration!
			ECFoods.compatDiet(ECItems.CHILI.get(), ECFoods.CHILI);
			ECFoods.compatDiet(ECItems.CABBAGE.get(), ECFoods.CABBAGE);
			ECFoods.compatDiet(ECItems.AGATE_APPLE.get(), ECFoods.AGATE_APPLE);
			ECFoods.compatDiet(ECItems.JADE_APPLE.get(), ECFoods.JADE_APPLE);
			ECFoods.compatDiet(ECItems.GINKGO_NUT.get(), ECFoods.GINKGO_NUT);
			ECFoods.compatDiet(ECItems.PEACH.get(), ECFoods.PEACH);
			ECFoods.compatDiet(ECItems.GOLDEN_PEACH.get(), ECFoods.GOLDEN_PEACH);
			ECFoods.compatDiet(ECItems.COOKED_TROPICAL_FISH.get(), ECFoods.COOKED_TROPICAL_FISH);
			ECFoods.compatDiet(ECItems.POTION_COOKIE.get(), ECFoods.POTION_COOKIE);
			ECFoods.compatDiet(ECItems.COOKED_PURPURACEUS_FUNGUS.get(), ECFoods.COOKED_PURPURACEUS_FUNGUS);
			ECFoods.compatDiet(ECItems.BOILED_EGG.get(), ECFoods.BOILED_EGG);
			ECFoods.compatDiet(ECItems.CHORUS_FLOWER_EGGDROP_SOUP.get(), ECFoods.CHORUS_FLOWER_EGGDROP_SOUP);
			ECFoods.compatDiet(ECItems.CARAMELIZED_POTATO.get(), ECFoods.CARAMELIZED_POTATO);
			ECFoods.compatDiet(ECItems.ROUGAMO.get(), ECFoods.ROUGAMO);
			ECFoods.compatDiet(ECItems.BEEF_AND_POTATO_STEW.get(), ECFoods.BEEF_AND_POTATO_STEW);
			ECFoods.compatDiet(ECItems.BRAISED_CHICKEN.get(), ECFoods.BRAISED_CHICKEN);
			ECFoods.compatDiet(ECItems.SAUERKRAUT_FISH.get(), ECFoods.SAUERKRAUT_FISH);
			ECFoods.compatDiet(ECItems.HERRING.get(), ECFoods.HERRING);
			ECFoods.compatDiet(ECItems.PURPLE_SPOTTED_BIGEYE.get(), ECFoods.PURPLE_SPOTTED_BIGEYE);
			ECFoods.compatDiet(ECItems.SNAKEHEAD.get(), ECFoods.SNAKEHEAD);
			ECFoods.compatDiet(ECItems.COOKED_HERRING.get(), ECFoods.COOKED_HERRING);
			ECFoods.compatDiet(ECItems.COOKED_PURPLE_SPOTTED_BIGEYE.get(), ECFoods.COOKED_PURPLE_SPOTTED_BIGEYE);
			ECFoods.compatDiet(ECItems.COOKED_SNAKEHEAD.get(), ECFoods.COOKED_SNAKEHEAD);
			ECFoods.compatDiet(ECItems.SAUSAGE.get(), ECFoods.SAUSAGE);
			ECFoods.compatDiet(ECItems.COOKED_SAUSAGE.get(), ECFoods.COOKED_SAUSAGE);
			ECFoods.compatDiet(ECItems.GLUTEN.get(), ECFoods.GLUTEN);
			ECFoods.compatDiet(ECItems.WARDEN_HEART.get(), ECFoods.WARDEN_HEART);
			ECFoods.compatDiet(ECItems.STIR_FRIED_WARDEN_HEART.get(), ECFoods.STIR_FRIED_WARDEN_HEART);
			ECFoods.compatDiet(ECItems.APPLE_JUICE.get(), ECFoods.APPLE_JUICE);
			ECFoods.compatDiet(ECItems.BEETROOT_JUICE.get(), ECFoods.BEETROOT_JUICE);
			ECFoods.compatDiet(ECItems.CARROT_JUICE.get(), ECFoods.CARROT_JUICE);
			ECFoods.compatDiet(ECItems.MELON_JUICE.get(), ECFoods.MELON_JUICE);
			ECFoods.compatDiet(ECItems.PEACH_JUICE.get(), ECFoods.PEACH_JUICE);
			ECFoods.compatDiet(ECItems.PUMPKIN_JUICE.get(), ECFoods.PUMPKIN_JUICE);
		}
	}

	// Forge no longer fires TagsUpdatedEvent for server data loads (the hook in RecipeManager is commented out),
	// so append our structures here: this runs after the server registries are loaded but before the levels
	// (and their ChunkGeneratorStructureState, which caches the structure sets) are created.
	public void serverAboutToStart(ServerAboutToStartEvent event) {
		ECStructures.init(event.getServer().registryAccess());
		Villages.addAllStructuresToPool(event.getServer().registryAccess());
	}

	public void serverStarted(ServerStartedEvent event) {
		ServerLevel world = event.getServer().getLevel(Level.OVERWORLD);
		assert world != null;
		if(!world.isClientSide()) {
			ECSaveData worldData = world.getDataStorage().computeIfAbsent(ECSaveData.TYPE);
			ECSaveData.setInstance(worldData);
		}
		// // Run these checks when debugging:
		// com.hexagram2021.emeraldcraft.common.util.RegistryChecker.registryCheck(event.getServer().getLootData());
		// com.hexagram2021.emeraldcraft.common.util.RegistryChecker.recipeCheck(event.getServer().getLootData(), event.getServer().getRecipeManager(), event.getServer().registryAccess());
	}

	public void datapackSync(OnDatapackSyncEvent event) {
		ServerPlayer player = event.getPlayer();
		IECPacket packet = new ClientboundTradeSyncPacket(TradeShadowRecipe.getAllJobsites(), TradeShadowRecipe.getTradeRecipes(event.getPlayerList().getServer().overworld()));
		// Recipes are not sent to clients since 1.21.2, this is what the menus of our workstations need to know about them.
		IECPacket recipePacket = ClientboundRecipeSyncPacket.create(event.getPlayerList().getServer());
		if(player == null) {
			packetHandler.send(packet, PacketDistributor.ALL.noArg());
			packetHandler.send(recipePacket, PacketDistributor.ALL.noArg());
		} else {
			packetHandler.send(packet, PacketDistributor.PLAYER.with(player));
			packetHandler.send(recipePacket, PacketDistributor.PLAYER.with(player));
		}
	}

	private static void appendBlocksToBlockEntities() {
		BlockEntityTypeAccess signBuilderAccess = (BlockEntityTypeAccess)BlockEntityTypes.SIGN;
		Set<Block> signValidBlocks = new ObjectOpenHashSet<>(signBuilderAccess.ec_getValidBlocks());

		Tuple<ECBlocks.BlockEntry<StandingSignBlock>, ECBlocks.BlockEntry<WallSignBlock>> tuple_ginkgo = ECBlocks.TO_SIGN.get(ECBlocks.Plant.GINKGO_PLANKS.getId());
		Tuple<ECBlocks.BlockEntry<StandingSignBlock>, ECBlocks.BlockEntry<WallSignBlock>> tuple_palm = ECBlocks.TO_SIGN.get(ECBlocks.Plant.PALM_PLANKS.getId());
		Tuple<ECBlocks.BlockEntry<StandingSignBlock>, ECBlocks.BlockEntry<WallSignBlock>> tuple_peach = ECBlocks.TO_SIGN.get(ECBlocks.Plant.PEACH_PLANKS.getId());
		Tuple<ECBlocks.BlockEntry<StandingSignBlock>, ECBlocks.BlockEntry<WallSignBlock>> tuple_purpuraceus = ECBlocks.TO_SIGN.get(ECBlocks.Plant.PURPURACEUS_PLANKS.getId());
		signValidBlocks.add(tuple_ginkgo.getA().get());
		signValidBlocks.add(tuple_ginkgo.getB().get());
		signValidBlocks.add(tuple_palm.getA().get());
		signValidBlocks.add(tuple_palm.getB().get());
		signValidBlocks.add(tuple_peach.getA().get());
		signValidBlocks.add(tuple_peach.getB().get());
		signValidBlocks.add(tuple_purpuraceus.getA().get());
		signValidBlocks.add(tuple_purpuraceus.getB().get());

		signBuilderAccess.ec_setValidBlocks(signValidBlocks);
	}
}
