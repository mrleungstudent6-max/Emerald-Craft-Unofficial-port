package com.hexagram2021.emeraldcraft.common.entities;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import com.hexagram2021.emeraldcraft.common.register.ECBlocks;
import com.hexagram2021.emeraldcraft.common.register.ECEntities;
import com.hexagram2021.emeraldcraft.common.register.ECItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.Arrays;

/**
 * Legacy boat entity ({@code emeraldcraft:boat} with a "Type" NBT string). Only exists so that boats saved by
 * versions before 1.21.4 still load: it turns into the matching per-wood boat (see {@link ECBoatType#getBoat()})
 * on its first server tick. New boats are plain vanilla {@link Boat}s with their own entity types.
 */
public class ECBoat extends Boat implements IECBoat {
	public static final EntityDataAccessor<Integer> DATA_ID_ECTYPE = SynchedEntityData.defineId(ECBoat.class, EntityDataSerializers.INT);

	public ECBoat(EntityType<? extends ECBoat> type, Level level) {
		super(type, level, () -> ECItems.GINKGO_BOAT.get());
		this.blocksBuilding = true;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_ID_ECTYPE, ECBoatType.GINKGO.ordinal());
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putString("Type", this.getECBoatType().getName());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput nbt) {
		super.readAdditionalSaveData(nbt);
		if (nbt.getString("Type").isPresent()) {
			this.entityData.set(DATA_ID_ECTYPE, ECBoat.ECBoatType.byName(nbt.getStringOr("Type", "")).ordinal());
		}
	}

	@Override
	public void tick() {
		if(!this.level().isClientSide()) {
			IECBoat.convertLegacyBoat(this, this.getECBoatType().getBoat());
			return;
		}
		super.tick();
	}

	@Override
	public void setECBoatType(ECBoatType type) {
		this.entityData.set(DATA_ID_ECTYPE, type.ordinal());
	}

	@Override
	public ECBoatType getECBoatType() {
		return ECBoatType.byId(this.entityData.get(DATA_ID_ECTYPE));
	}

	public enum ECBoatType {
		GINKGO("ginkgo", ECBlocks.Plant.GINKGO_PLANKS.get()),
		PALM("palm", ECBlocks.Plant.PALM_PLANKS.get()),
		PEACH("peach", ECBlocks.Plant.PEACH_PLANKS.get());

		private final String name;
		private final Block planks;

		ECBoatType(String name, Block planks) {
			this.name = name;
			this.planks = planks;
		}

		public String getName() {
			return this.name;
		}

		public Block getPlanks() {
			return this.planks;
		}

		public EntityType<? extends AbstractBoat> getBoat() {
			return switch (this) {
				case GINKGO -> ECEntities.GINKGO_BOAT;
				case PALM -> ECEntities.PALM_BOAT;
				case PEACH -> ECEntities.PEACH_BOAT;
			};
		}

		public EntityType<? extends AbstractBoat> getChestBoat() {
			return switch (this) {
				case GINKGO -> ECEntities.GINKGO_CHEST_BOAT;
				case PALM -> ECEntities.PALM_CHEST_BOAT;
				case PEACH -> ECEntities.PEACH_CHEST_BOAT;
			};
		}

		public EntityType<? extends AbstractBoat> getEntityType(boolean hasChest) {
			return hasChest ? this.getChestBoat() : this.getBoat();
		}

		public Item getBoatItem() {
			return switch (this) {
				case GINKGO -> ECItems.GINKGO_BOAT.get();
				case PALM -> ECItems.PALM_BOAT.get();
				case PEACH -> ECItems.PEACH_BOAT.get();
			};
		}

		public Item getChestBoatItem() {
			return switch (this) {
				case GINKGO -> ECItems.GINKGO_CHEST_BOAT.get();
				case PALM -> ECItems.PALM_CHEST_BOAT.get();
				case PEACH -> ECItems.PEACH_CHEST_BOAT.get();
			};
		}

		public String toString() {
			return this.name;
		}

		public static ECBoatType byId(int id) {
			ECBoatType[] type = values();
			return type[id >= 0 && id < type.length ? id : 0];
		}

		public static ECBoatType byName(String aName) {
			ECBoatType[] types = values();
			return Arrays.stream(types).filter((t) -> t.getName().equals(aName)).findFirst().orElse(types[0]);
		}
	}
}
