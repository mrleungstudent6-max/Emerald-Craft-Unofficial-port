package com.hexagram2021.emeraldcraft.common.items;

import com.hexagram2021.emeraldcraft.common.dispenser.ECBoatDispenseItemBehaviour;
import com.hexagram2021.emeraldcraft.common.entities.ECBoat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Same as vanilla {@link net.minecraft.world.item.BoatItem}, but the entity type is looked up lazily (items are
 * registered before entity types).
 */
public class ECBoatItem extends Item {
	private final ECBoat.ECBoatType type;
	private final boolean hasChest;

	public ECBoatItem(boolean hasChest, ECBoat.ECBoatType type, Item.Properties properties) {
		super(properties);
		this.hasChest = hasChest;
		this.type = type;
		DispenserBlock.registerBehavior(this, new ECBoatDispenseItemBehaviour(type, hasChest));
	}

	public EntityType<? extends AbstractBoat> getBoatEntityType() {
		return this.type.getEntityType(this.hasChest);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack itemstack = player.getItemInHand(hand);
		HitResult hitresult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
		if (hitresult.getType() == HitResult.Type.MISS) {
			return InteractionResult.PASS;
		} else {
			Vec3 vec3 = player.getViewVector(1.0F);
			List<Entity> list = level.getEntities(player, player.getBoundingBox().expandTowards(vec3.scale(5.0D)).inflate(1.0D), EntitySelector.CAN_BE_PICKED);
			if (!list.isEmpty()) {
				Vec3 vec31 = player.getEyePosition();

				for(Entity entity : list) {
					AABB aabb = entity.getBoundingBox().inflate(entity.getPickRadius());
					if (aabb.contains(vec31)) {
						return InteractionResult.PASS;
					}
				}
			}

			if (hitresult.getType() == HitResult.Type.BLOCK) {
				AbstractBoat boat = this.getBoat(level, hitresult, itemstack, player);
				if (boat == null) {
					return InteractionResult.FAIL;
				}
				boat.setYRot(player.getYRot());
				if (!level.noCollision(boat, boat.getBoundingBox())) {
					return InteractionResult.FAIL;
				} else {
					if (!level.isClientSide()) {
						level.addFreshEntity(boat);
						level.gameEvent(player, GameEvent.ENTITY_PLACE, hitresult.getLocation());
						itemstack.consume(1, player);
					}

					player.awardStat(Stats.ITEM_USED.get(this));
					return InteractionResult.SUCCESS;
				}
			} else {
				return InteractionResult.PASS;
			}
		}
	}

	@Nullable
	private AbstractBoat getBoat(Level level, HitResult hitResult, ItemStack itemStack, Player player) {
		AbstractBoat boat = this.getBoatEntityType().create(level, EntitySpawnReason.SPAWN_ITEM_USE);
		if (boat != null) {
			Vec3 vec3 = hitResult.getLocation();
			boat.setInitialPos(vec3.x, vec3.y, vec3.z);
			if (level instanceof ServerLevel serverLevel) {
				EntityType.<AbstractBoat>createDefaultStackConfig(serverLevel, itemStack, player).accept(boat);
			}
		}

		return boat;
	}
}
