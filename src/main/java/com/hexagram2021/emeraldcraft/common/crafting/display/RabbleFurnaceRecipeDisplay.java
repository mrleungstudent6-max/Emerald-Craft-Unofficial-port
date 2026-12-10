package com.hexagram2021.emeraldcraft.common.crafting.display;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;

/**
 * What a client knows about a rabble furnace recipe (recipes themselves are not sent to clients since 1.21.2).
 * It is the furnace display plus the two mix slots.
 */
public record RabbleFurnaceRecipeDisplay(SlotDisplay ingredient, SlotDisplay mix1, SlotDisplay mix2, SlotDisplay fuel,
										 SlotDisplay result, SlotDisplay craftingStation, int duration, float experience) implements RecipeDisplay {
	public static final MapCodec<RabbleFurnaceRecipeDisplay> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			SlotDisplay.CODEC.fieldOf("ingredient").forGetter(RabbleFurnaceRecipeDisplay::ingredient),
			SlotDisplay.CODEC.fieldOf("mix1").forGetter(RabbleFurnaceRecipeDisplay::mix1),
			SlotDisplay.CODEC.fieldOf("mix2").forGetter(RabbleFurnaceRecipeDisplay::mix2),
			SlotDisplay.CODEC.fieldOf("fuel").forGetter(RabbleFurnaceRecipeDisplay::fuel),
			SlotDisplay.CODEC.fieldOf("result").forGetter(RabbleFurnaceRecipeDisplay::result),
			SlotDisplay.CODEC.fieldOf("crafting_station").forGetter(RabbleFurnaceRecipeDisplay::craftingStation),
			Codec.INT.fieldOf("duration").forGetter(RabbleFurnaceRecipeDisplay::duration),
			Codec.FLOAT.fieldOf("experience").forGetter(RabbleFurnaceRecipeDisplay::experience)
	).apply(instance, RabbleFurnaceRecipeDisplay::new));
	public static final StreamCodec<RegistryFriendlyByteBuf, RabbleFurnaceRecipeDisplay> STREAM_CODEC = StreamCodec.of(
			(buf, display) -> {
				SlotDisplay.STREAM_CODEC.encode(buf, display.ingredient());
				SlotDisplay.STREAM_CODEC.encode(buf, display.mix1());
				SlotDisplay.STREAM_CODEC.encode(buf, display.mix2());
				SlotDisplay.STREAM_CODEC.encode(buf, display.fuel());
				SlotDisplay.STREAM_CODEC.encode(buf, display.result());
				SlotDisplay.STREAM_CODEC.encode(buf, display.craftingStation());
				ByteBufCodecs.VAR_INT.encode(buf, display.duration());
				ByteBufCodecs.FLOAT.encode(buf, display.experience());
			},
			buf -> new RabbleFurnaceRecipeDisplay(
					SlotDisplay.STREAM_CODEC.decode(buf),
					SlotDisplay.STREAM_CODEC.decode(buf),
					SlotDisplay.STREAM_CODEC.decode(buf),
					SlotDisplay.STREAM_CODEC.decode(buf),
					SlotDisplay.STREAM_CODEC.decode(buf),
					SlotDisplay.STREAM_CODEC.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.FLOAT.decode(buf)
			)
	);
	public static final RecipeDisplay.Type<RabbleFurnaceRecipeDisplay> TYPE = new RecipeDisplay.Type<>(MAP_CODEC, STREAM_CODEC);

	@Override
	public RecipeDisplay.Type<RabbleFurnaceRecipeDisplay> type() {
		return TYPE;
	}

	@Override
	public boolean isEnabled(FeatureFlagSet features) {
		return this.ingredient.isEnabled(features) && this.mix1.isEnabled(features) && this.mix2.isEnabled(features) &&
				this.fuel.isEnabled(features) && RecipeDisplay.super.isEnabled(features);
	}
}
