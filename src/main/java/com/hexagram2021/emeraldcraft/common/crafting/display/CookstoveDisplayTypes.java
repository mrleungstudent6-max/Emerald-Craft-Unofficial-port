package com.hexagram2021.emeraldcraft.common.crafting.display;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public final class CookstoveDisplayTypes {
	public static final ICookstoveDisplayType ITEMS = register("items",
			new ICookstoveDisplayType() {
				@Override
				public MapCodec<? extends ICookstoveDisplay> codec() {
					return CookstoveItemsDisplay.CODEC;
				}

				@Override
				public StreamCodec<RegistryFriendlyByteBuf, ? extends ICookstoveDisplay> streamCodec() {
					return CookstoveItemsDisplay.STREAM_CODEC;
				}
			});
	public static final ICookstoveDisplayType BLOCK = register("block",
			new ICookstoveDisplayType() {
				@Override
				public MapCodec<? extends ICookstoveDisplay> codec() {
					return CookstoveBlockDisplay.CODEC;
				}

				@Override
				public StreamCodec<RegistryFriendlyByteBuf, ? extends ICookstoveDisplay> streamCodec() {
					return CookstoveBlockDisplay.STREAM_CODEC;
				}
			});

	private CookstoveDisplayTypes() {
	}

	public static void init() {
	}

	private static ICookstoveDisplayType register(String name, ICookstoveDisplayType type) {
		ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MODID, name);
		ICookstoveDisplayType.registerCookstoveDisplayType(id, type);
		return type;
	}
}
