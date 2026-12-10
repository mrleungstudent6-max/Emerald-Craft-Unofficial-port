package com.hexagram2021.emeraldcraft.common.entities;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import com.hexagram2021.emeraldcraft.common.register.ECItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.minecraft.world.level.Level;

/**
 * Legacy chest boat entity ({@code emeraldcraft:chest_boat} with a "Type" NBT string), see {@link ECBoat}.
 */
public class ECChestBoat extends ChestBoat implements IECBoat {
	public static final EntityDataAccessor<Integer> DATA_ID_ECTYPE = SynchedEntityData.defineId(ECChestBoat.class, EntityDataSerializers.INT);

	public ECChestBoat(EntityType<? extends ECChestBoat> type, Level level) {
		super(type, level, () -> ECItems.GINKGO_CHEST_BOAT.get());
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_ID_ECTYPE, ECBoat.ECBoatType.GINKGO.ordinal());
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
			IECBoat.convertLegacyBoat(this, this.getECBoatType().getChestBoat());
			return;
		}
		super.tick();
	}

	@Override
	public void setECBoatType(ECBoat.ECBoatType type) {
		this.entityData.set(DATA_ID_ECTYPE, type.ordinal());
	}

	@Override
	public ECBoat.ECBoatType getECBoatType() {
		return ECBoat.ECBoatType.byId(this.entityData.get(DATA_ID_ECTYPE));
	}
}
