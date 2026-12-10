package com.hexagram2021.emeraldcraft.common.dispenser;

import com.hexagram2021.emeraldcraft.common.items.ECBoatItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;

import java.util.List;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

/**
 * Same as vanilla {@link net.minecraft.core.dispenser.PlaceBoatDispenseBehavior}, but the entity type is taken from the
 * {@link ECBoatItem} (looked up lazily) instead of the item's entity data component.
 */
public final class ECBoatDispenseBehavior implements DispenseBehavior {
	public static final ECBoatDispenseBehavior INSTANCE = new ECBoatDispenseBehavior();
	public static final MapCodec<ECBoatDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

	/**
	 * Behavior list defined in {@code data/emeraldcraft/dispense_behavior/boat.json}.
	 */
	public static final ResourceKey<List<DispenseBehavior>> BOAT = ResourceKey.create(Registries.DISPENSE_BEHAVIOR, Identifier.fromNamespaceAndPath(MODID, "boat"));

	private ECBoatDispenseBehavior() {
	}

	@Override
	public DispenseResult execute(BlockSource block, ItemStack itemStack) {
		if(!(itemStack.getItem() instanceof ECBoatItem boatItem)) {
			return DispenseResult.failure();
		}
		EntityType<? extends AbstractBoat> entityType = boatItem.getBoatEntityType();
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
			return DispenseResult.failure();
		}
		boat.setYRot(direction.toYRot());

		double deltaY;
		if (boat.canBoatInFluid(level.getFluidState(blockpos))) {
			deltaY = 1.0D;
		} else {
			if (!level.getBlockState(blockpos).isAir() || !boat.canBoatInFluid(level.getFluidState(blockpos.below()))) {
				return DispenseResult.failure();
			}

			deltaY = 0.0D;
		}

		boat.setInitialPos(x, y + deltaY, z);
		EntityType.<AbstractBoat>createDefaultStackConfig(level, itemStack, null).apply(boat);
		boat.setYRot(direction.toYRot());
		level.addFreshEntity(boat);
		itemStack.shrink(1);
		return DispenseResult.success(itemStack);
	}

	@Override
	public MapCodec<ECBoatDispenseBehavior> codec() {
		return MAP_CODEC;
	}
}
