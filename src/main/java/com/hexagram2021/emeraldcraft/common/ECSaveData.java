package com.hexagram2021.emeraldcraft.common;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;

public class ECSaveData extends SavedData {
	@Nullable
	private static ECSaveData INSTANCE;
	public static final String dataName = "EmeraldCraft-SaveData";

	public ECSaveData() {
		super();
	}

	public static final Factory<ECSaveData> FACTORY = new Factory<>(ECSaveData::new, ECSaveData::new, null);

	public ECSaveData(CompoundTag nbt, HolderLookup.Provider registries) {
		this();
	}

	@Override
	public CompoundTag save(CompoundTag nbt, HolderLookup.Provider registries) {
		return nbt;
	}

	public static void markInstanceDirty() {
		if(INSTANCE != null) {
			INSTANCE.setDirty();
		}
	}

	public static void setInstance(ECSaveData in) {
		INSTANCE = in;
	}
}
