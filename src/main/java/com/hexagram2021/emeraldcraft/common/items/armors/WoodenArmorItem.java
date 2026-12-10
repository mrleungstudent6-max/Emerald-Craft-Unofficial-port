package com.hexagram2021.emeraldcraft.common.items.armors;

import net.minecraft.util.Util;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.EnumMap;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public class WoodenArmorItem extends Item {
	private static final String name = "wooden";
	private static final int durabilityMultiplier = 4;
	private static final int enchantmentValue = 5;
	private static final float toughness = 0.5F;
	private static final float knockbackResistance = 0.0F;

	/**
	 * Models and textures are described by {@code assets/emeraldcraft/equipment/wooden.json} since 1.21.2.
	 */
	public static final ResourceKey<EquipmentAsset> ASSET_ID = ResourceKey.create(
			EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(MODID, name)
	);

	private static final EnumMap<ArmorType, Integer> PROTECTIONS_FOR_TYPE = Util.make(new EnumMap<>(ArmorType.class), map -> {
		map.put(ArmorType.BOOTS, 0);
		map.put(ArmorType.LEGGINGS, 1);
		map.put(ArmorType.CHESTPLATE, 2);
		map.put(ArmorType.HELMET, 0);
	});

	public static final ArmorMaterial mat = new ArmorMaterial(
			durabilityMultiplier, PROTECTIONS_FOR_TYPE, enchantmentValue, SoundEvents.ARMOR_EQUIP_LEATHER,
			toughness, knockbackResistance, ItemTags.PLANKS, ASSET_ID
	);

	public WoodenArmorItem(ArmorType type, Properties properties) {
		super(properties.humanoidArmor(mat, type));
	}
}
