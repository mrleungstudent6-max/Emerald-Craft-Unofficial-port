package com.hexagram2021.emeraldcraft.common.crafting.serializer;

import com.hexagram2021.emeraldcraft.common.crafting.MelterRecipe;
import com.hexagram2021.emeraldcraft.common.util.FluidUtil;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.fluids.FluidStack;

public class MelterRecipeSerializer<T extends MelterRecipe> {
	private final int defaultMeltingTime;
	private final MelterRecipeSerializer.Creator<T> factory;
	private final MapCodec<T> codec;
	private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

	public MelterRecipeSerializer(MelterRecipeSerializer.Creator<T> creator, int meltingTime) {
		this.defaultMeltingTime = meltingTime;
		this.factory = creator;
		this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.STRING.optionalFieldOf("group", "").forGetter(T::group),
				Ingredient.CODEC.fieldOf("ingredient").forGetter(T::ingredient),
				FluidStack.CODEC.fieldOf("result").forGetter(T::resultFluid),
				Codec.INT.optionalFieldOf("meltingtime", meltingTime).forGetter(T::meltingTime)
		).apply(instance, creator::create));
		this.streamCodec = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8, T::group,
				Ingredient.CONTENTS_STREAM_CODEC, T::ingredient,
				FluidUtil.FLUID_STACK_STREAM_CODEC, T::resultFluid,
				ByteBufCodecs.VAR_INT, T::meltingTime,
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

	public interface Creator<T extends MelterRecipe> {
		T create(String group, Ingredient ingredient, FluidStack resultFluid, int meltingTime);
	}
}
