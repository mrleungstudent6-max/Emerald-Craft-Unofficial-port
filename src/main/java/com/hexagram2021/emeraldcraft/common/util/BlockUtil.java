package com.hexagram2021.emeraldcraft.common.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.ForgeEventFactory;

import javax.annotation.Nullable;

public class BlockUtil {
	@SuppressWarnings("UnusedReturnValue")
	public static boolean breakBlock(ServerPlayer player, BlockState blockState, @Nullable BlockEntity blockEntity, BlockPos pos, int exp) {
		Block block = blockState.getBlock();
		if (block instanceof GameMasterBlock && !player.canUseGameMasterBlocks()) {
			player.level().sendBlockUpdated(pos, blockState, blockState, 3);
			return false;
		}
		if (player.getMainHandItem().onBlockStartBreak(pos, player)) {
			return false;
		}
		if (player.blockActionRestricted(player.level(), pos, player.gameMode.getGameModeForPlayer())) {
			return false;
		}
		if (player.isCreative()) {
			removeBlock(player.level(), player, pos, false);
		} else {
			ItemStack itemstack = player.getMainHandItem();
			ItemStack itemstack1 = itemstack.copy();
			boolean flag1 = blockState.canHarvestBlock(player.level(), pos, player);
			itemstack.mineBlock(player.level(), blockState, pos, player);
			if (itemstack.isEmpty() && !itemstack1.isEmpty()) {
				ForgeEventFactory.onPlayerDestroyItem(player, itemstack1, InteractionHand.MAIN_HAND);
			}
			boolean flag = removeBlock(player.level(), player, pos, flag1);

			if (flag && flag1) {
				block.playerDestroy(player.level(), player, pos, blockState, blockEntity, itemstack1);
			}

			if (flag && exp > 0) {
				block.popExperience(player.level(), pos, exp);
			}
		}
		return true;
	}

	private static boolean removeBlock(Level level, ServerPlayer player, BlockPos blockPos, boolean canHarvest) {
		BlockState state = level.getBlockState(blockPos);
		boolean removed = state.onDestroyedByPlayer(level, blockPos, player, canHarvest, player.level().getFluidState(blockPos));
		if (removed) {
			state.getBlock().destroy(level, blockPos, state);
		}
		return removed;
	}

	public static int getDestroyBlockExp(ServerPlayer player, BlockState blockState, BlockPos blockPos) {
		if (!ForgeHooks.isCorrectToolForDrops(blockState, player)) {
			return 0;
		}
		HolderLookup<Enchantment> lookup = player.level().holderLookup(Registries.ENCHANTMENT);
		int fortuneLevel = EnchantmentHelper.getItemEnchantmentLevel(lookup.getOrThrow(Enchantments.FORTUNE), player.getMainHandItem());
		int silkTouchLevel = EnchantmentHelper.getItemEnchantmentLevel(lookup.getOrThrow(Enchantments.SILK_TOUCH), player.getMainHandItem());
		return blockState.getExpDrop(player.level(), player.level().getRandom(), blockPos, fortuneLevel, silkTouchLevel);
	}

	/**
	 * {@code ItemStack#getCraftingRemainder} returns a nullable {@code ItemStackTemplate} since 26.1.
	 */
	public static net.minecraft.world.item.ItemStack remainderOf(net.minecraft.world.item.ItemStack itemStack) {
		net.minecraft.world.item.ItemStackTemplate remainder = itemStack.isEmpty() ? null : itemStack.getCraftingRemainder();
		return remainder == null ? net.minecraft.world.item.ItemStack.EMPTY : remainder.create();
	}
}
