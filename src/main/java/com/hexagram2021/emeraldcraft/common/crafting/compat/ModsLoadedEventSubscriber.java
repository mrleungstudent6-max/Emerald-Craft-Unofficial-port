package com.hexagram2021.emeraldcraft.common.crafting.compat;

import com.hexagram2021.emeraldcraft.common.crafting.compat.example.EmeraldCraftContinuousMinerBlocks;
import net.minecraftforge.fml.ModList;

public class ModsLoadedEventSubscriber {
	public static boolean CREATE = false;
	public static boolean IE = false;
	public static boolean TERRABLENDER = false;

	public static void compatModLoaded() {
		if(ModList.isLoaded("create")) {
			CREATE = true;
		}
		if(ModList.isLoaded( "immersiveengineering")) {
			IE = true;
		}
		if(ModList.isLoaded("terrablender")) {
			TERRABLENDER = true;
		}
	}

	public static void solveCompat() {
		EmeraldCraftContinuousMinerBlocks.init();
	}
	
	public static void solveTerraBlender() {
		// TerraBlender integration is not available for this port (no TerraBlender build for this Minecraft version); biomes are not injected.
	}
}
