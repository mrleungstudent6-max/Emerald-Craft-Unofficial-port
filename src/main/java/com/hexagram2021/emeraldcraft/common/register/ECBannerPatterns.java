package com.hexagram2021.emeraldcraft.common.register;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraftforge.eventbus.api.bus.BusGroup;

import java.util.ArrayList;
import java.util.List;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public class ECBannerPatterns {
	// Banner patterns are data-driven since 1.21, see data/emeraldcraft/banner_pattern/*.json.
	public static final List<BannerEntry> ALL_BANNERS = new ArrayList<>();

	public static final BannerEntry BEE = addBanner("bee", "bee");
	public static final BannerEntry SNOW = addBanner("snow", "snw");
	public static final BannerEntry BOTTLE = addBanner("bottle", "btl");
	public static final BannerEntry POTION = addBanner("potion", "ptn");

	public static void init(BusGroup bus) {
	}

	@SuppressWarnings("unused")
	private static BannerEntry addBanner(String name, String hashName) {
		ResourceKey<BannerPattern> pattern = ResourceKey.create(Registries.BANNER_PATTERN, Identifier.fromNamespaceAndPath(MODID, name));
		TagKey<BannerPattern> tag = TagKey.create(Registries.BANNER_PATTERN, pattern.identifier());
		ECItems.ItemEntry<Item> item = ECItems.ItemEntry.register(name + "_banner_pattern", props -> new Item(
				props.stacksTo(1).delayedComponent(DataComponents.PROVIDES_BANNER_PATTERNS, context -> context.getOrThrow(tag))
		), ECItems.ItemEntry.ItemGroupType.FUNCTIONAL_BLOCKS_AND_MATERIALS);
		BannerEntry result = new BannerEntry(pattern, tag, item);
		ALL_BANNERS.add(result);
		return result;
	}

	public record BannerEntry(
			ResourceKey<BannerPattern> pattern,
			TagKey<BannerPattern> tag,
			ECItems.ItemEntry<Item> item
	) implements ItemLike {
		@Override
		public Item asItem() {
			return this.item.asItem();
		}
	}
}
