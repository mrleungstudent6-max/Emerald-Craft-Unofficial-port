package com.hexagram2021.emeraldcraft.common.dispenser;

import com.hexagram2021.emeraldcraft.common.entities.ECBoat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;

/**
 * Same as vanilla {@link net.minecraft.core.dispenser.BoatDispenseItemBehavior}, but the entity type is looked up lazily.
 */
public class ECBoatDispenseItemBehaviour extends DefaultDispenseItemBehavior {
	private final DefaultDispenseItemBehavior defaultDispenseItemBehavior = new DefaultDispenseItemBehavior();
	private final ECBoat.ECBoatType type;
	private final boolean isChestBoat;

	@SuppressWarnings("unused")
	public ECBoatDispenseItemBehaviour(ECBoat.ECBoatType type) {
		this(type, false);
	}

	public ECBoatDispenseItemBehaviour(ECBoat.ECBoatType type, boolean withChest) {
		this.type = type;
		this.isChestBoat = withChest;
	}

	@Override
	public ItemStack execute(BlockSource block, ItemStack itemStack) {
		EntityType<? extends AbstractBoat> entityType = this.type.getEntityType(this.isChestBoat);
		Direction direction = block.state().getValue(DispenserBlock.FACING);
		ServerLevel level = block.level();
		Vec3 center = block.center();
		double multiplier = 0.5625D + (double)entityType.getWidth() / 2.0D;
		double x = center.x() + direction.getStepX() * multiplier;
		double y = center.y() + direction.getStepY() * 1.125F;
		double z = center.z() + direction.getStepZ() * multiplier;
		BlockPos blockpos = block.pos().relative(direction);

		AbstractBoat boat = entityType.create(level, EntitySpawnReason.DISPENSER);
		if (boat == null) {
			return this.defaultDispenseItemBehavior.dispense(block, itemStack);
		}
		boat.setYRot(direction.toYRot());

		double deltaY;
		if (boat.canBoatInFluid(level.getFluidState(blockpos))) {
			deltaY = 1.0D;
		} else {
			if (!level.getBlockState(blockpos).isAir() || !boat.canBoatInFluid(level.getFluidState(blockpos.below()))) {
				return this.defaultDispenseItemBehavior.dispense(block, itemStack);
			}

			deltaY = 0.0D;
		}

		boat.setInitialPos(x, y + deltaY, z);
		EntityType.<AbstractBoat>createDefaultStackConfig(level, itemStack, null).accept(boat);
		boat.setYRot(direction.toYRot());
		level.addFreshEntity(boat);
		itemStack.shrink(1);
		return itemStack;
	}

	@Override
	protected void playSound(BlockSource block) {
		block.level().levelEvent(1000, block.pos(), 0);
	}
}
