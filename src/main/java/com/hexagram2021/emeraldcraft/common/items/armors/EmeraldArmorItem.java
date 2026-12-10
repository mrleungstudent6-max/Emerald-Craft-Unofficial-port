package com.hexagram2021.emeraldcraft.common.items.armors;

import com.hexagram2021.emeraldcraft.common.register.ECItemTags;
import net.minecraft.Util;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.EnumMap;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public class EmeraldArmorItem extends ArmorItem {
	private static final String name = "emerald";
	private static final int durabilityMultiplier = 12;
	private static final int enchantmentValue = 25;
	private static final float toughness = 0.0F;
	private static final float knockbackResistance = 0.0F;

	/**
	 * Models and textures are described by {@code assets/emeraldcraft/equipment/emerald.json} since 1.21.2.
	 */
	public static final ResourceKey<EquipmentAsset> ASSET_ID = ResourceKey.create(
			EquipmentAssets.ROOT_ID, ResourceLocation.fromNamespaceAndPath(MODID, name)
	);

	private static final EnumMap<ArmorType, Integer> PROTECTIONS_FOR_TYPE = Util.make(new EnumMap<>(ArmorType.class), map -> {
		map.put(ArmorType.BOOTS, 2);
		map.put(ArmorType.LEGGINGS, 5);
		map.put(ArmorType.CHESTPLATE, 7);
		map.put(ArmorType.HELMET, 3);
	});

	public static final ArmorMaterial mat = new ArmorMaterial(
			durabilityMultiplier, PROTECTIONS_FOR_TYPE, enchantmentValue, SoundEvents.ARMOR_EQUIP_GOLD,
			toughness, knockbackResistance, ECItemTags.REPAIRS_EMERALD_ARMOR, ASSET_ID
	);

	public EmeraldArmorItem(ArmorType type, Properties properties) {
		super(mat, type, properties);
	}
}
