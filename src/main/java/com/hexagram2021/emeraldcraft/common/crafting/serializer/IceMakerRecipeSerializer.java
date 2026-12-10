package com.hexagram2021.emeraldcraft.common.crafting.serializer;

import com.hexagram2021.emeraldcraft.common.crafting.IceMakerRecipe;
import com.hexagram2021.emeraldcraft.common.util.FluidUtil;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.fluids.FluidStack;

public class IceMakerRecipeSerializer<T extends IceMakerRecipe> {
	private final int defaultFreezingTime;
	private final IceMakerRecipeSerializer.Creator<T> factory;
	private final MapCodec<T> codec;
	private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

	public IceMakerRecipeSerializer(IceMakerRecipeSerializer.Creator<T> creator, int freezingTime) {
		this.defaultFreezingTime = freezingTime;
		this.factory = creator;
		this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.STRING.optionalFieldOf("group", "").forGetter(T::group),
				FluidStack.CODEC.fieldOf("ingredient").forGetter(T::inputFluid),
				ItemStackTemplate.CODEC.fieldOf("result").forGetter(T::result),
				Codec.INT.optionalFieldOf("freezingtime", freezingTime).forGetter(T::freezingTime)
		).apply(instance, creator::create));
		this.streamCodec = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8, T::group,
				FluidUtil.FLUID_STACK_STREAM_CODEC, T::inputFluid,
				ItemStackTemplate.STREAM_CODEC, T::result,
				ByteBufCodecs.VAR_INT, T::freezingTime,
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

	public interface Creator<T extends IceMakerRecipe> {
		T create(String group, FluidStack inputFluid, ItemStackTemplate result, int freezingTime);
	}
}
