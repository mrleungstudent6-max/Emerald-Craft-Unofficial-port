package com.hexagram2021.emeraldcraft.common.crafting.serializer;

import com.hexagram2021.emeraldcraft.common.crafting.MeatGrinderRecipe;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class MeatGrinderRecipeSerializer<T extends MeatGrinderRecipe> {
	private final int defaultCookingTime;
	private final MeatGrinderRecipeSerializer.Creator<T> factory;
	private final MapCodec<T> codec;
	private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

	public MeatGrinderRecipeSerializer(MeatGrinderRecipeSerializer.Creator<T> creator, int cookingTime) {
		this.defaultCookingTime = cookingTime;
		this.factory = creator;
		// Faithful to the 1.20.1 serializer: the bonus chance was read from the "experience" key (the "bonus" key in data files was never read).
		this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.STRING.optionalFieldOf("group", "").forGetter(T::getGroup),
				Ingredient.CODEC.fieldOf("ingredient").forGetter(T::getIngredient),
				ItemStackTemplate.CODEC.fieldOf("result").forGetter(T::getResultTemplate),
				Codec.FLOAT.optionalFieldOf("experience", 0.0F).forGetter(T::getExperience),
				Codec.INT.optionalFieldOf("cookingtime", cookingTime).forGetter(T::getCookingTime)
		).apply(instance, (group, ingredient, result, experience, time) -> creator.create(group, ingredient, result, experience, time, experience)));
		this.streamCodec = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8, T::getGroup,
				Ingredient.CONTENTS_STREAM_CODEC, T::getIngredient,
				ItemStackTemplate.STREAM_CODEC, T::getResultTemplate,
				ByteBufCodecs.FLOAT, T::getExperience,
				ByteBufCodecs.VAR_INT, T::getCookingTime,
				ByteBufCodecs.FLOAT, T::getBonusChance,
				creator::create
		);
	}

	public MapCodec<T> codec() {
		return this.codec;
	}

	public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() {
		return this.streamCodec;
	}

	public RecipeSerializer<T> toSerializer() {
		return new RecipeSerializer<>(this.codec(), this.streamCodec());
	}

	public interface Creator<T extends MeatGrinderRecipe> {
		T create(String group, Ingredient ingredient, ItemStackTemplate result, float experience, int cookingtime, float bonusChance);
	}
}
