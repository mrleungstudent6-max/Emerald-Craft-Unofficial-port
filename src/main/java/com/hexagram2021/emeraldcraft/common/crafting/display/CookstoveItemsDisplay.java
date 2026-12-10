package com.hexagram2021.emeraldcraft.common.crafting.display;

import net.minecraft.util.Unit;
import com.hexagram2021.emeraldcraft.common.blocks.entity.CookstoveBlockEntity;
import com.hexagram2021.emeraldcraft.common.util.CodecUtil;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ARGB;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public record CookstoveItemsDisplay(Background background, Ingredient ingredient) implements ICookstoveDisplay {
	public static final MapCodec<CookstoveItemsDisplay> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Background.CODEC.fieldOf("background").forGetter(CookstoveItemsDisplay::background),
			CodecUtil.INGREDIENT_CODEC.fieldOf("ingredient").forGetter(CookstoveItemsDisplay::ingredient)
	).apply(instance, CookstoveItemsDisplay::new));

	public static final Identifier COOKSTOVE_ATLAS = Identifier.fromNamespaceAndPath(MODID, "textures/atlas/cookstove_shapes.png");

	public static final StreamCodec<RegistryFriendlyByteBuf, CookstoveItemsDisplay> STREAM_CODEC = StreamCodec.composite(
			Background.STREAM_CODEC, CookstoveItemsDisplay::background,
			Ingredient.CONTENTS_STREAM_CODEC, CookstoveItemsDisplay::ingredient,
			CookstoveItemsDisplay::new
	);

	@Override
	public ICookstoveDisplayType type() {
		return CookstoveDisplayTypes.ITEMS;
	}

	public record Background(int color, Identifier shape) {
		public static final Codec<Background> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.INT.fieldOf("color").forGetter(Background::color),
				Identifier.CODEC.fieldOf("shape").forGetter(Background::shape)
		).apply(instance, Background::new));

		public static final StreamCodec<ByteBuf, Background> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_INT, Background::color,
				Identifier.STREAM_CODEC, Background::shape,
				Background::new
		);
	}
}
