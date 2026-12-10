package com.hexagram2021.emeraldcraft.common.register;

import com.hexagram2021.emeraldcraft.common.ECContent;
import com.hexagram2021.emeraldcraft.common.entities.ECBoat;
import com.hexagram2021.emeraldcraft.common.entities.ECChestBoat;
import com.hexagram2021.emeraldcraft.common.entities.mobs.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public class ECEntities {
	public static final EntityType<PiglinCuteyEntity> PIGLIN_CUTEY = EntityType.Builder.of(PiglinCuteyEntity::new, MobCategory.MISC)
					.sized(0.6F, 1.9F)
					.eyeHeight(1.62F)
					.clientTrackingRange(8)
					.build(ResourceLocation.fromNamespaceAndPath(MODID, "piglin_cutey").toString());
	public static final EntityType<NetherPigmanEntity> NETHER_PIGMAN = EntityType.Builder.of(NetherPigmanEntity::new, MobCategory.CREATURE)
					.sized(0.6F, 1.95F)
					.eyeHeight(1.62F)
					.clientTrackingRange(10)
					.build(ResourceLocation.fromNamespaceAndPath(MODID, "nether_pigman").toString());
	public static final EntityType<NetherLambmanEntity> NETHER_LAMBMAN = EntityType.Builder.of(NetherLambmanEntity::new, MobCategory.CREATURE)
					.sized(0.6F, 1.95F)
					.eyeHeight(1.62F)
					.clientTrackingRange(10)
					.build(ResourceLocation.fromNamespaceAndPath(MODID, "nether_lambman").toString());
	public static final EntityType<HerringEntity> HERRING = EntityType.Builder.of(HerringEntity::new, MobCategory.WATER_AMBIENT)
					.sized(0.5F, 0.4F)
					.eyeHeight(0.26F)
					.clientTrackingRange(4)
					.build(ResourceLocation.fromNamespaceAndPath(MODID, "herring").toString());
	public static final EntityType<PurpleSpottedBigeyeEntity> PURPLE_SPOTTED_BIGEYE = EntityType.Builder.of(PurpleSpottedBigeyeEntity::new, MobCategory.WATER_AMBIENT)
					.sized(0.5F, 0.4F)
					.eyeHeight(0.26F)
					.clientTrackingRange(4)
					.build(ResourceLocation.fromNamespaceAndPath(MODID, "purple_spotted_bigeye").toString());
	public static final EntityType<SnakeheadEntity> SNAKEHEAD = EntityType.Builder.of(SnakeheadEntity::new, MobCategory.WATER_AMBIENT)
					.sized(0.5F, 0.4F)
					.eyeHeight(0.26F)
					.clientTrackingRange(4)
					.build(ResourceLocation.fromNamespaceAndPath(MODID, "snakehead").toString());
	public static final EntityType<WraithEntity> WRAITH = EntityType.Builder.of(WraithEntity::new, MobCategory.MONSTER)
					.sized(0.75F, 2.5F)
					.clientTrackingRange(8)
					.build(ResourceLocation.fromNamespaceAndPath(MODID, "wraith").toString());

	public static final EntityType<WombatEntity> WOMBAT = EntityType.Builder.of(WombatEntity::new, MobCategory.CREATURE)
			.sized(1.0F, 0.5F)
			.clientTrackingRange(8)
			.build(ResourceLocation.fromNamespaceAndPath(MODID, "wombat").toString());

	public static final EntityType<MantaEntity> MANTA = EntityType.Builder.of(MantaEntity::new, MobCategory.CREATURE)
					.sized(1.0F, 0.5F)
					.eyeHeight(0.3F)
					.passengerAttachments(0.625F)
					.clientTrackingRange(8)
					.build(ResourceLocation.fromNamespaceAndPath(MODID, "manta").toString());

	public static final EntityType<LumineEntity> LUMINE = EntityType.Builder.of(LumineEntity::new, MobCategory.CREATURE)
					.sized(0.35F, 0.6F)
					.eyeHeight(0.36F)
					.ridingOffset(0.04F)
					.clientTrackingRange(8)
					.build(ResourceLocation.fromNamespaceAndPath(MODID, "lumine").toString());

	public static final EntityType<ECBoat> BOAT = EntityType.Builder.<ECBoat>of(ECBoat::new, MobCategory.MISC)
					.sized(1.375F, 0.5625F)
					.eyeHeight(0.5625F)
					.clientTrackingRange(10)
					.build(ResourceLocation.fromNamespaceAndPath(MODID, "boat").toString());

	public static final EntityType<ECChestBoat> CHEST_BOAT = EntityType.Builder.<ECChestBoat>of(ECChestBoat::new, MobCategory.MISC)
					.sized(1.375F, 0.5625F)
					.eyeHeight(0.5625F)
					.clientTrackingRange(10)
					.build(ResourceLocation.fromNamespaceAndPath(MODID, "chest_boat").toString());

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
		register.accept(ResourceLocation.fromNamespaceAndPath(MODID, "boat"), BOAT);
		register.accept(ResourceLocation.fromNamespaceAndPath(MODID, "chest_boat"), CHEST_BOAT);
	}
}
