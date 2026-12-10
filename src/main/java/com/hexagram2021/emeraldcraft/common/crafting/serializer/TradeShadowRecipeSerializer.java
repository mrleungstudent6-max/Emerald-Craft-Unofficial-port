package com.hexagram2021.emeraldcraft.common.crafting.serializer;

import com.hexagram2021.emeraldcraft.common.crafting.TradeShadowRecipe;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class TradeShadowRecipeSerializer<T extends TradeShadowRecipe> {
	private final TradeShadowRecipeSerializer.Creator<T> factory;
	private final MapCodec<T> codec;
	private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

	public TradeShadowRecipeSerializer(TradeShadowRecipeSerializer.Creator<T> creator) {
		this.factory = creator;
		this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
				ItemStack.OPTIONAL_CODEC.fieldOf("costA").forGetter(T::costA),
				ItemStack.OPTIONAL_CODEC.fieldOf("costB").forGetter(T::costB),
				ItemStack.OPTIONAL_CODEC.fieldOf("result").forGetter(T::result),
				BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("entityType").forGetter(T::entityType),
				BuiltInRegistries.VILLAGER_PROFESSION.byNameCodec().optionalFieldOf("profession").forGetter(recipe -> Optional.ofNullable(recipe.profession())),
				Codec.INT.fieldOf("villagerLevel").forGetter(T::villagerLevel),
				Codec.INT.fieldOf("xp").forGetter(T::xp)
		).apply(instance, (costA, costB, result, entityType, profession, villagerLevel, xp) ->
				creator.create(costA, costB, result, entityType, profession.orElse(BuiltInRegistries.VILLAGER_PROFESSION.getValue(VillagerProfession.NONE)), villagerLevel, xp)));
		this.streamCodec = StreamCodec.of(this::toNetwork, this::fromNetwork);
	}

	private T fromNetwork(RegistryFriendlyByteBuf buf) {
		ItemStack costA = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
		ItemStack costB = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
		ItemStack result = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
		EntityType<?> entityType = ByteBufCodecs.registry(Registries.ENTITY_TYPE).decode(buf);
		VillagerProfession profession = ByteBufCodecs.registry(Registries.VILLAGER_PROFESSION).decode(buf);
		int villagerLevel = buf.readVarInt();
		int xp = buf.readVarInt();
		return this.factory.create(costA, costB, result, entityType, profession, villagerLevel, xp);
	}

	private void toNetwork(RegistryFriendlyByteBuf buf, T recipe) {
		ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, recipe.costA());
		ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, recipe.costB());
		ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, recipe.result());
		ByteBufCodecs.registry(Registries.ENTITY_TYPE).encode(buf, recipe.entityType());
		ByteBufCodecs.registry(Registries.VILLAGER_PROFESSION).encode(buf, Objects.requireNonNullElse(recipe.profession(), BuiltInRegistries.VILLAGER_PROFESSION.getValue(VillagerProfession.NONE)));
		buf.writeVarInt(recipe.villagerLevel());
		buf.writeVarInt(recipe.xp());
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

	public interface Creator<T extends TradeShadowRecipe> {
		T create(ItemStack costA, ItemStack costB, ItemStack result, EntityType<?> entityType, VillagerProfession profession, int villagerLevel, int xp);
	}
}
