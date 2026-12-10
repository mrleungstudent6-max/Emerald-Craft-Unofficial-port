package com.hexagram2021.emeraldcraft.common.crafting.serializer;

import java.util.Optional;
import com.hexagram2021.emeraldcraft.common.crafting.CookedDumplingCookstoveRecipe;
import com.hexagram2021.emeraldcraft.common.crafting.display.ICookstoveDisplay;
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

public class CookedDumplingCookstoveRecipeSerializer<T extends CookedDumplingCookstoveRecipe> {
	private final int defaultCookingTime;
	private final CookedDumplingCookstoveRecipeSerializer.Creator<T> factory;
	private final MapCodec<T> codec;
	private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

	public CookedDumplingCookstoveRecipeSerializer(CookedDumplingCookstoveRecipeSerializer.Creator<T> factory, int cookingTime) {
		this.defaultCookingTime = cookingTime;
		this.factory = factory;
		this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
				FluidStack.CODEC.optionalFieldOf("fluid", FluidStack.EMPTY).forGetter(T::fluidStack),
				Ingredient.CODEC.optionalFieldOf("container").forGetter(T::container),
				ICookstoveDisplay.CODEC.fieldOf("display").forGetter(T::cookstoveDisplay),
				Codec.INT.optionalFieldOf("cookTime", cookingTime).forGetter(T::cookTime)
		).apply(instance, factory::create));
		this.streamCodec = StreamCodec.composite(
				FluidUtil.FLUID_STACK_STREAM_CODEC, T::fluidStack,
				ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC), T::container,
				ICookstoveDisplay.STREAM_CODEC, T::cookstoveDisplay,
				ByteBufCodecs.VAR_INT, T::cookTime,
				factory::create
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

	public interface Creator<T extends CookedDumplingCookstoveRecipe> {
		T create(FluidStack fluidStack, Optional<Ingredient> container, ICookstoveDisplay display, int cookTime);
	}
}
