package com.hexagram2021.emeraldcraft.common.crafting.serializer;

import com.hexagram2021.emeraldcraft.common.crafting.CarpentryTableRecipe;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class CarpentryTableRecipeSerializer<T extends CarpentryTableRecipe> implements RecipeSerializer<T> {
	private final CarpentryTableRecipeSerializer.Creator<T> factory;
	private final MapCodec<T> codec;
	private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

	public CarpentryTableRecipeSerializer(CarpentryTableRecipeSerializer.Creator<T> creator) {
		this.factory = creator;
		this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.STRING.optionalFieldOf("group", "").forGetter(T::getGroup),
				Ingredient.CODEC_NONEMPTY.fieldOf("ingredients").forGetter(T::getIngredient),
				ItemStack.STRICT_CODEC.fieldOf("result").forGetter(T::getResult)
		).apply(instance, creator::create));
		this.streamCodec = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8, T::getGroup,
				Ingredient.CONTENTS_STREAM_CODEC, T::getIngredient,
				ItemStack.STREAM_CODEC, T::getResult,
				creator::create
		);
	}

	@Override
	public MapCodec<T> codec() {
		return this.codec;
	}

	@Override
	public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() {
		return this.streamCodec;
	}

	public interface Creator<T extends CarpentryTableRecipe> {
		T create(String group, Ingredient ingredient, ItemStack itemStack);
	}
}
