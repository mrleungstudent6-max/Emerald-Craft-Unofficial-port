package com.hexagram2021.emeraldcraft.network;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.hexagram2021.emeraldcraft.common.config.ECCommonConfig;
import com.hexagram2021.emeraldcraft.common.crafting.TradeShadowRecipe;
import com.hexagram2021.emeraldcraft.common.register.ECRecipeSerializer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Map;

import static com.hexagram2021.emeraldcraft.common.util.RegistryHelper.getRegistryEntry;
import static com.hexagram2021.emeraldcraft.common.util.RegistryHelper.getRegistryName;

public class ClientboundTradeSyncPacket implements IECPacket {
	private final Map<VillagerProfession, List<Block>> jobsites;
	private final List<TradeShadowRecipe> recipes;

	public ClientboundTradeSyncPacket(Map<VillagerProfession, List<Block>> jobsites, List<TradeShadowRecipe> recipes) {
		this.jobsites = jobsites;
		this.recipes = recipes;
	}

	public ClientboundTradeSyncPacket(RegistryFriendlyByteBuf buf) {
		this.jobsites = Maps.newIdentityHashMap();
		int professionSize = buf.readVarInt();
		for(int i = 0; i < professionSize; ++i) {
			VillagerProfession profession = getRegistryEntry(ForgeRegistries.VILLAGER_PROFESSIONS, buf.readIdentifier());
			int blockSize = buf.readVarInt();
			List<Block> blocks = Lists.newArrayListWithCapacity(blockSize);
			for(int j = 0; j < blockSize; ++j) {
				Identifier id = buf.readIdentifier();
				blocks.add(getRegistryEntry(ForgeRegistries.BLOCKS, id));
			}
			this.jobsites.put(profession, blocks);
		}
		int recipeSize = buf.readVarInt();
		this.recipes = Lists.newArrayListWithCapacity(recipeSize);
		for(int i = 0; i < recipeSize; ++i) {
			this.recipes.add(ECRecipeSerializer.TRADE_SHADOW_SERIALIZER.get().streamCodec().decode(buf));
		}
	}

	@Override
	public void write(RegistryFriendlyByteBuf buf) {
		buf.writeVarInt(this.jobsites.size());
		this.jobsites.forEach((profession, blocks) -> {
			buf.writeIdentifier(getRegistryName(profession));
			buf.writeVarInt(blocks.size());
			blocks.forEach(block -> buf.writeIdentifier(getRegistryName(block)));
		});
		buf.writeVarInt(this.recipes.size());
		this.recipes.forEach(recipe -> ECRecipeSerializer.TRADE_SHADOW_SERIALIZER.get().streamCodec().encode(buf, recipe));
	}

	@Override
	public void handle() {
		if(ECCommonConfig.ENABLE_JEI_TRADING_SHADOW_RECIPE.get()) {
			TradeShadowRecipe.setCachedJobsites(this.jobsites);
			TradeShadowRecipe.setTradeRecipes(this.recipes);
		}
	}
}
