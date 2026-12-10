package com.hexagram2021.emeraldcraft.common.crafting.serializer;

import com.hexagram2021.emeraldcraft.common.crafting.GlassKilnRecipe;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class GlassKilnRecipeSerializer<T extends GlassKilnRecipe> implements RecipeSerializer<T> {
	private final int defaultCookingTime;
	private final GlassKilnRecipeSerializer.Creator<T> factory;
	private final MapCodec<T> codec;
	private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

	public GlassKilnRecipeSerializer(GlassKilnRecipeSerializer.Creator<T> creator, int cookingTime) {
		this.defaultCookingTime = cookingTime;
		this.factory = creator;
		this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.STRING.optionalFieldOf("group", "").forGetter(T::getGroup),
				Codec.STRING.optionalFieldOf("category", "").forGetter(T::getCategory),
				Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(T::getIngredient),
				ItemStack.STRICT_CODEC.fieldOf("result").forGetter(T::getResult),
				Codec.FLOAT.optionalFieldOf("experience", 0.0F).forGetter(T::getExperience),
				Codec.INT.optionalFieldOf("cookingtime", cookingTime).forGetter(T::getCookingTime)
		).apply(instance, creator::create));
		this.streamCodec = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8, T::getGroup,
				ByteBufCodecs.STRING_UTF8, T::getCategory,
				Ingredient.CONTENTS_STREAM_CODEC, T::getIngredient,
				ItemStack.STREAM_CODEC, T::getResult,
				ByteBufCodecs.FLOAT, T::getExperience,
				ByteBufCodecs.VAR_INT, T::getCookingTime,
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

	public interface Creator<T extends GlassKilnRecipe> {
		T create(String group, String category, Ingredient ingredient, ItemStack result, float experience, int cookingtime);
	}
}
