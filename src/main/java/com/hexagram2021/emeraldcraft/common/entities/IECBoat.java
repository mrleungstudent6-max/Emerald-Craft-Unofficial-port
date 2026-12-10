package com.hexagram2021.emeraldcraft.common.entities;

import com.mojang.logging.LogUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.boat.AbstractChestBoat;

import java.util.List;

/**
 * Implemented by the legacy (pre-1.21.4) boat entities, which stored their wood type in a "Type" NBT string.
 * Since 1.21.2 every wood type has its own entity type, so legacy boats convert themselves on their first server tick.
 */
public interface IECBoat {
	void setECBoatType(ECBoat.ECBoatType type);
	ECBoat.ECBoatType getECBoatType();

	/**
	 * Replace the legacy boat with a boat of the per-wood entity type, keeping position, rotation, custom name,
	 * chest contents (or loot table) and passengers.
	 */
	static void convertLegacyBoat(AbstractBoat legacy, EntityType<? extends AbstractBoat> newType) {
		if(!(legacy.level() instanceof ServerLevel serverLevel) || legacy.isRemoved()) {
			return;
		}
		AbstractBoat newBoat = newType.create(serverLevel, EntitySpawnReason.CONVERSION);
		if(newBoat == null) {
			return;
		}
		try(ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(legacy.problemPath(), LogUtils.getLogger())) {
			TagValueOutput output = TagValueOutput.createWithContext(reporter, legacy.registryAccess());
			legacy.saveWithoutId(output);
			CompoundTag nbt = output.buildResult();
			nbt.remove("UUID");
			nbt.remove("Passengers");
			nbt.remove("Type");
			newBoat.load(TagValueInput.create(reporter, legacy.registryAccess(), nbt));
		}

		List<Entity> passengers = List.copyOf(legacy.getPassengers());
		if(legacy instanceof AbstractChestBoat chestBoat) {
			// Contents were copied through nbt, make sure that they are not dropped (or the loot table rolled) by the legacy entity.
			chestBoat.setContainerLootTable(null);
			chestBoat.clearItemStacks();
		}
		legacy.ejectPassengers();
		legacy.discard();
		serverLevel.addFreshEntity(newBoat);
		for(Entity passenger: passengers) {
			passenger.startRiding(newBoat, true, true);
		}
	}
}
