package com.hexagram2021.emeraldcraft.common.register;

import com.hexagram2021.emeraldcraft.common.ECContent;
import com.hexagram2021.emeraldcraft.common.entities.ECBoat;
import com.hexagram2021.emeraldcraft.common.entities.ECChestBoat;
import com.hexagram2021.emeraldcraft.common.entities.mobs.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public class ECEntities {
	public static final EntityType<PiglinCuteyEntity> PIGLIN_CUTEY = EntityType.Builder.of(PiglinCuteyEntity::new, MobCategory.MISC)
					.sized(0.6F, 1.9F)
					.eyeHeight(1.62F)
					.clientTrackingRange(8)
					.build(key("piglin_cutey"));
	public static final EntityType<NetherPigmanEntity> NETHER_PIGMAN = EntityType.Builder.of(NetherPigmanEntity::new, MobCategory.CREATURE)
					.sized(0.6F, 1.95F)
					.eyeHeight(1.62F)
					.clientTrackingRange(10)
					.build(key("nether_pigman"));
	public static final EntityType<NetherLambmanEntity> NETHER_LAMBMAN = EntityType.Builder.of(NetherLambmanEntity::new, MobCategory.CREATURE)
					.sized(0.6F, 1.95F)
					.eyeHeight(1.62F)
					.clientTrackingRange(10)
					.build(key("nether_lambman"));
	public static final EntityType<HerringEntity> HERRING = EntityType.Builder.of(HerringEntity::new, MobCategory.WATER_AMBIENT)
					.sized(0.5F, 0.4F)
					.eyeHeight(0.26F)
					.clientTrackingRange(4)
					.build(key("herring"));
	public static final EntityType<PurpleSpottedBigeyeEntity> PURPLE_SPOTTED_BIGEYE = EntityType.Builder.of(PurpleSpottedBigeyeEntity::new, MobCategory.WATER_AMBIENT)
					.sized(0.5F, 0.4F)
					.eyeHeight(0.26F)
					.clientTrackingRange(4)
					.build(key("purple_spotted_bigeye"));
	public static final EntityType<SnakeheadEntity> SNAKEHEAD = EntityType.Builder.of(SnakeheadEntity::new, MobCategory.WATER_AMBIENT)
					.sized(0.5F, 0.4F)
					.eyeHeight(0.26F)
					.clientTrackingRange(4)
					.build(key("snakehead"));
	public static final EntityType<WraithEntity> WRAITH = EntityType.Builder.of(WraithEntity::new, MobCategory.MONSTER)
					.sized(0.75F, 2.5F)
					.clientTrackingRange(8)
					.build(key("wraith"));

	public static final EntityType<WombatEntity> WOMBAT = EntityType.Builder.of(WombatEntity::new, MobCategory.CREATURE)
			.sized(1.0F, 0.5F)
			.clientTrackingRange(8)
			.build(key("wombat"));

	public static final EntityType<MantaEntity> MANTA = EntityType.Builder.of(MantaEntity::new, MobCategory.CREATURE)
					.sized(1.0F, 0.5F)
					.eyeHeight(0.3F)
					.passengerAttachments(0.625F)
					.clientTrackingRange(8)
					.build(key("manta"));

	public static final EntityType<LumineEntity> LUMINE = EntityType.Builder.of(LumineEntity::new, MobCategory.CREATURE)
					.sized(0.35F, 0.6F)
					.eyeHeight(0.36F)
					.ridingOffset(0.04F)
					.clientTrackingRange(8)
					.build(key("lumine"));

	public static final EntityType<Boat> GINKGO_BOAT = boat("ginkgo_boat", () -> ECItems.GINKGO_BOAT.get());
	public static final EntityType<Boat> PALM_BOAT = boat("palm_boat", () -> ECItems.PALM_BOAT.get());
	public static final EntityType<Boat> PEACH_BOAT = boat("peach_boat", () -> ECItems.PEACH_BOAT.get());
	public static final EntityType<ChestBoat> GINKGO_CHEST_BOAT = chestBoat("ginkgo_chest_boat", () -> ECItems.GINKGO_CHEST_BOAT.get());
	public static final EntityType<ChestBoat> PALM_CHEST_BOAT = chestBoat("palm_chest_boat", () -> ECItems.PALM_CHEST_BOAT.get());
	public static final EntityType<ChestBoat> PEACH_CHEST_BOAT = chestBoat("peach_chest_boat", () -> ECItems.PEACH_CHEST_BOAT.get());

	/**
	 * Legacy boat entity types. Before 1.21.4 all Emerald Craft boats shared these two entity types and stored their
	 * wood type in NBT. They are kept registered so that old worlds still load; the entities convert themselves into
	 * the per-wood entity types above as soon as they tick.
	 */
	public static final EntityType<ECBoat> BOAT = EntityType.Builder.<ECBoat>of(ECBoat::new, MobCategory.MISC)
					.noLootTable()
					.sized(1.375F, 0.5625F)
					.eyeHeight(0.5625F)
					.clientTrackingRange(10)
					.build(key("boat"));

	public static final EntityType<ECChestBoat> CHEST_BOAT = EntityType.Builder.<ECChestBoat>of(ECChestBoat::new, MobCategory.MISC)
					.noLootTable()
					.sized(1.375F, 0.5625F)
					.eyeHeight(0.5625F)
					.clientTrackingRange(10)
					.build(key("chest_boat"));

	private static ResourceKey<EntityType<?>> key(String name) {
		return ResourceKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(MODID, name));
	}

	private static EntityType<Boat> boat(String name, Supplier<Item> dropItem) {
		return EntityType.Builder.<Boat>of((type, level) -> new Boat(type, level, dropItem), MobCategory.MISC)
				.noLootTable()
				.sized(1.375F, 0.5625F)
				.eyeHeight(0.5625F)
				.clientTrackingRange(10)
				.build(key(name));
	}

	private static EntityType<ChestBoat> chestBoat(String name, Supplier<Item> dropItem) {
		return EntityType.Builder.<ChestBoat>of((type, level) -> new ChestBoat(type, level, dropItem), MobCategory.MISC)
				.noLootTable()
				.sized(1.375F, 0.5625F)
				.eyeHeight(0.5625F)
				.clientTrackingRange(10)
				.build(key(name));
	}

	private ECEntities() { }

	public static void init(ECContent.RegisterConsumer<EntityType<?>> register) {
		register.accept(ResourceLocation.fromNamespaceAndPath(MODID, "piglin_cutey"), PIGLIN_CUTEY);
		register.accept(ResourceLocation.fromNamespaceAndPath(MODID, "nether_pigman"), NETHER_PIGMAN);
		register.accept(ResourceLocation.fromNamespaceAndPath(MODID, "nether_lambman"), NETHER_LAMBMAN);
		register.accept(ResourceLocation.fromNamespaceAndPath(MODID, "herring"), HERRING);
		register.accept(ResourceLocation.fromNamespaceAndPath(MODID, "purple_spotted_bigeye"), PURPLE_SPOTTED_BIGEYE);
		register.accept(ResourceLocation.fromNamespaceAndPath(MODID, "snakehead"), SNAKEHEAD);
		register.accept(ResourceLocation.fromNamespaceAndPath(MODID, "wraith"), WRAITH);
		register.accept(ResourceLocation.fromNamespaceAndPath(MODID, "wombat"), WOMBAT);
		register.accept(ResourceLocation.fromNamespaceAndPath(MODID, "manta"), MANTA);
		register.accept(ResourceLocation.fromNamespaceAndPath(MODID, "lumine"), LUMINE);
		register.accept(ResourceLocation.fromNamespaceAndPath(MODID, "ginkgo_boat"), GINKGO_BOAT);
		register.accept(ResourceLocation.fromNamespaceAndPath(MODID, "palm_boat"), PALM_BOAT);
		register.accept(ResourceLocation.fromNamespaceAndPath(MODID, "peach_boat"), PEACH_BOAT);
		register.accept(ResourceLocation.fromNamespaceAndPath(MODID, "ginkgo_chest_boat"), GINKGO_CHEST_BOAT);
		register.accept(ResourceLocation.fromNamespaceAndPath(MODID, "palm_chest_boat"), PALM_CHEST_BOAT);
		register.accept(ResourceLocation.fromNamespaceAndPath(MODID, "peach_chest_boat"), PEACH_CHEST_BOAT);
		register.accept(ResourceLocation.fromNamespaceAndPath(MODID, "boat"), BOAT);
		register.accept(ResourceLocation.fromNamespaceAndPath(MODID, "chest_boat"), CHEST_BOAT);
	}
}
