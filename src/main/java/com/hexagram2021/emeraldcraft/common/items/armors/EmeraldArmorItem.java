package com.hexagram2021.emeraldcraft.common.items.armors;

import com.google.common.base.Suppliers;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public class EmeraldArmorItem extends ArmorItem {
	private static final String name = "emerald";
	private static final int durabilityMultiplier = 12;
	private static final int enchantmentValue = 25;
	private static final float toughness = 0.0F;
	private static final float knockbackResistance = 0.0F;

	private static final Supplier<Ingredient> repairIngredient = Suppliers.memoize(() -> Ingredient.of(Items.EMERALD));

	private static final EnumMap<Type, Integer> PROTECTIONS_FOR_TYPE = Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
		map.put(ArmorItem.Type.BOOTS, 2);
		map.put(ArmorItem.Type.LEGGINGS, 5);
		map.put(ArmorItem.Type.CHESTPLATE, 7);
		map.put(ArmorItem.Type.HELMET, 3);
	});

	private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(MODID, "textures/models/armor_emerald.png");
	private static final ResourceLocation TEXTURE_LEGS = ResourceLocation.fromNamespaceAndPath(MODID, "textures/models/armor_emerald_legs.png");

	/**
	 * Armor materials are registry objects since 1.20.5. The registry of items is filled before the registry of armor materials,
	 * so the material is registered lazily when the first armor item is constructed (all the registries are not frozen at that moment).
	 */
	public static final Supplier<Holder<ArmorMaterial>> mat = Suppliers.memoize(() -> Registry.registerForHolder(
			BuiltInRegistries.ARMOR_MATERIAL, ResourceLocation.fromNamespaceAndPath(MODID, name),
			new ArmorMaterial(
					PROTECTIONS_FOR_TYPE, enchantmentValue, SoundEvents.ARMOR_EQUIP_GOLD, repairIngredient,
					List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(MODID, name))),
					toughness, knockbackResistance
			)
	));

	public EmeraldArmorItem(ArmorItem.Type type) {
		super(mat.get(), type, new Properties().durability(type.getDurability(durabilityMultiplier)));
	}

	@Override
	public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean inner) {
		return slot == EquipmentSlot.LEGS ? TEXTURE_LEGS : TEXTURE;
	}
}
