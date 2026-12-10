package com.hexagram2021.emeraldcraft.common.register;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.eventbus.api.IEventBus;

import java.util.Optional;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

/**
 * Enchantments are data-driven since 1.21, see data/emeraldcraft/enchantment/*.json.
 */
@SuppressWarnings("unused")
public class ECEnchantments {
	public static final ResourceKey<Enchantment> VEIN_MINING = key("vein_mining");
	public static final ResourceKey<Enchantment> BANE_OF_MAMMALS = key("bane_of_mammals");

	private static ResourceKey<Enchantment> key(String name) {
		return ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(MODID, name));
	}

	public static Optional<Holder.Reference<Enchantment>> getHolder(HolderLookup.Provider registries, ResourceKey<Enchantment> enchantment) {
		return registries.lookup(Registries.ENCHANTMENT).flatMap(lookup -> lookup.get(enchantment));
	}

	/**
	 * @return	The level of the enchantment on the item stack, or 0 if the item stack does not have it (or the enchantment is not present in the registries).
	 */
	public static int getEnchantmentLevel(HolderLookup.Provider registries, ResourceKey<Enchantment> enchantment, ItemStack itemStack) {
		return getHolder(registries, enchantment).map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, itemStack)).orElse(0);
	}

	public static void init(IEventBus bus) {
	}
}
