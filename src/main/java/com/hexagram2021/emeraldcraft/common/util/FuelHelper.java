package com.hexagram2021.emeraldcraft.common.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;

import javax.annotation.Nullable;
import java.util.Optional;

/**
 * Cooking fuel values are data-driven ({@link DataComponents#COOKING_FUEL}) since 26.3.
 */
public final class FuelHelper {
	private FuelHelper() {}

	public static boolean isFuel(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
		return itemStack.has(DataComponents.COOKING_FUEL) || ForgeEventFactory.getItemBurnTime(itemStack, 0, recipeType) > 0;
	}

	public static <T extends BlockEntity & Container> int burnDuration(@Nullable Level level, T blockEntity, ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
		if(itemStack.isEmpty() || !(level instanceof ServerLevel serverLevel)) {
			return 0;
		}
		int vanilla = ResolvableInt.getFromItem(itemStack, DataComponents.COOKING_FUEL, CookingFuel::burnTime, lootContext(serverLevel, blockEntity), 0);
		return ForgeEventFactory.getItemBurnTime(itemStack, vanilla, recipeType);
	}

	private static <T extends BlockEntity & Container> LootContext lootContext(ServerLevel level, T blockEntity) {
		return new LootContext.Builder(
				new LootParams.Builder(level)
						.withParameter(LootContextParams.BLOCK_STATE, blockEntity.getBlockState())
						.withParameter(LootContextParams.BLOCK_ENTITY, blockEntity)
						.withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(blockEntity.getBlockPos()))
						.withParameter(LootContextParams.CONTAINER, blockEntity)
						.create(LootContextParamSets.CONTAINER_PROCESS)
		).create(Optional.empty());
	}
}
