package com.hexagram2021.emeraldcraft.common.crafting.serializer;

import java.util.Optional;
import com.hexagram2021.emeraldcraft.common.crafting.CookstoveRecipe;
import com.hexagram2021.emeraldcraft.common.crafting.display.ICookstoveDisplay;
import com.hexagram2021.emeraldcraft.common.util.FluidUtil;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.fluids.FluidStack;

public class CookstoveRecipeSerializer<T extends CookstoveRecipe> {
	private final int defaultCookingTime;
	private final CookstoveRecipeSerializer.Creator<T> factory;
	private final MapCodec<T> codec;
	private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

	public CookstoveRecipeSerializer(CookstoveRecipeSerializer.Creator<T> factory, int cookingTime) {
		this.defaultCookingTime = cookingTime;
		this.factory = factory;
		this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Ingredient.CODEC.listOf().fieldOf("ingredients").forGetter(recipe -> recipe.ingredients()),
				FluidStack.CODEC.optionalFieldOf("fluid", FluidStack.EMPTY).forGetter(T::fluidStack),
				Ingredient.CODEC.optionalFieldOf("container").forGetter(T::container),
				ItemStackTemplate.CODEC.fieldOf("result").forGetter(T::result),
				ICookstoveDisplay.CODEC.fieldOf("display").forGetter(T::cookstoveDisplay),
				Codec.INT.optionalFieldOf("cookTime", cookingTime).forGetter(T::cookTime)
		).apply(instance, (ingredients, fluidStack, container, result, display, cookTime) -> {
			NonNullList<Ingredient> list = NonNullList.create();
			list.addAll(ingredients);
			return factory.create(list, fluidStack, container, result, display, cookTime);
		}));
		this.streamCodec = StreamCodec.of(this::toNetwork, this::fromNetwork);
	}

	private T fromNetwork(RegistryFriendlyByteBuf buf) {
		int size = buf.readVarInt();
		NonNullList<Ingredient> ingredients = NonNullList.create();
		for(int i = 0; i < size; ++i) {
			ingredients.add(Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
		}
		FluidStack fluidStack = FluidUtil.FLUID_STACK_STREAM_CODEC.decode(buf);
		Optional<Ingredient> container = ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC).decode(buf);
		ItemStackTemplate result = ItemStackTemplate.STREAM_CODEC.decode(buf);
		ICookstoveDisplay display = ICookstoveDisplay.STREAM_CODEC.decode(buf);
		int cookTime = buf.readVarInt();
		return this.factory.create(ingredients, fluidStack, container, result, display, cookTime);
	}

	private void toNetwork(RegistryFriendlyByteBuf buf, T recipe) {
		buf.writeVarInt(recipe.getIngredients().size());
		for(Ingredient ingredient: recipe.getIngredients()) {
			Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ingredient);
		}
		FluidUtil.FLUID_STACK_STREAM_CODEC.encode(buf, recipe.fluidStack());
		ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC).encode(buf, recipe.container());
		ItemStackTemplate.STREAM_CODEC.encode(buf, recipe.result());
		ICookstoveDisplay.STREAM_CODEC.encode(buf, recipe.cookstoveDisplay());
		buf.writeVarInt(recipe.cookTime());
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

	public interface Creator<T extends CookstoveRecipe> {
		T create(NonNullList<Ingredient> ingredients, FluidStack fluidStack, Optional<Ingredient> container, ItemStackTemplate result, ICookstoveDisplay display, int cookTime);
	}
}
