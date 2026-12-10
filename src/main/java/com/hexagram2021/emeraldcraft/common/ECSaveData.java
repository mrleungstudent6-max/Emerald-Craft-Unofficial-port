package com.hexagram2021.emeraldcraft.common;

import com.mojang.serialization.Codec;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import javax.annotation.Nullable;

public class ECSaveData extends SavedData {
	@Nullable
	private static ECSaveData INSTANCE;
	public static final String dataName = "EmeraldCraft-SaveData";

	public ECSaveData() {
		super();
	}

	// This save data carries no fields (yet), so it is (de)serialized as an empty compound.
	public static final Codec<ECSaveData> CODEC = Codec.unit(ECSaveData::new);
	public static final SavedDataType<ECSaveData> TYPE = new SavedDataType<>(dataName, ECSaveData::new, CODEC, null);

	public static void markInstanceDirty() {
		if(INSTANCE != null) {
			INSTANCE.setDirty();
		}
	}

	public static void setInstance(ECSaveData in) {
		INSTANCE = in;
	}
}
