package com.hexagram2021.emeraldcraft.common.crafting.serializer;

import java.util.Optional;
import com.hexagram2021.emeraldcraft.common.crafting.RabbleFurnaceRecipe;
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

public class RabbleFurnaceRecipeSerializer<T extends RabbleFurnaceRecipe> {
	private final int defaultCookingTime;
	private final RabbleFurnaceRecipeSerializer.Creator<T> factory;
	private final MapCodec<T> codec;
	private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

	public RabbleFurnaceRecipeSerializer(RabbleFurnaceRecipeSerializer.Creator<T> creator, int cookingTime) {
		this.defaultCookingTime = cookingTime;
		this.factory = creator;
		// Faithful to the 1.20.1 serializer: the category was read from the "group" key (the "category" key in data files was never read).
		// "mix2" is only read when "mix1" is present, as before.
		this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.STRING.optionalFieldOf("group", "").forGetter(T::group),
				Ingredient.CODEC.fieldOf("ingredient").forGetter(T::ingredient),
				Ingredient.CODEC.optionalFieldOf("mix1").forGetter(T::mix1),
				Ingredient.CODEC.optionalFieldOf("mix2").forGetter(T::mix2),
				ItemStackTemplate.CODEC.fieldOf("result").forGetter(T::result),
				Codec.FLOAT.optionalFieldOf("experience", 0.0F).forGetter(T::experience),
				Codec.INT.optionalFieldOf("cookingtime", cookingTime).forGetter(T::rabblingTime)
		).apply(instance, (group, ingredient, mix1, mix2, result, experience, time) ->
				creator.create(group, group, ingredient, mix1, mix1.isEmpty() ? Optional.empty() : mix2, result, experience, time)));
		this.streamCodec = StreamCodec.of(this::toNetwork, this::fromNetwork);
	}

	private T fromNetwork(RegistryFriendlyByteBuf buf) {
		String group = buf.readUtf();
		String category = buf.readUtf();
		Ingredient ingredient = Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
		Optional<Ingredient> mix1 = ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC).decode(buf);
		Optional<Ingredient> mix2 = ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC).decode(buf);
		ItemStackTemplate itemstack = ItemStackTemplate.STREAM_CODEC.decode(buf);
		float xp = buf.readFloat();
		int time = buf.readVarInt();
		return this.factory.create(group, category, ingredient, mix1, mix2, itemstack, xp, time);
	}

	private void toNetwork(RegistryFriendlyByteBuf buf, T recipe) {
		buf.writeUtf(recipe.group());
		buf.writeUtf(recipe.category());
		Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.ingredient());
		ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC).encode(buf, recipe.mix1());
		ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC).encode(buf, recipe.mix2());
		ItemStackTemplate.STREAM_CODEC.encode(buf, recipe.result());
		buf.writeFloat(recipe.experience());
		buf.writeVarInt(recipe.rabblingTime());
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

	public interface Creator<T extends RabbleFurnaceRecipe> {
		T create(String group, String category, Ingredient ingredient, Optional<Ingredient> mix1, Optional<Ingredient> mix2,
				 ItemStackTemplate result, float experience, int cookingTime);
	}
}
