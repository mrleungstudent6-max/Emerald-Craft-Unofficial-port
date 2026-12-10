package com.hexagram2021.emeraldcraft.common.crafting.recipebook;

import com.hexagram2021.emeraldcraft.common.crafting.menu.GlassKilnMenu;
import com.hexagram2021.emeraldcraft.common.register.ECRecipeBookTypes;
import net.minecraft.client.gui.screens.recipebook.FurnaceRecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Glass kiln recipes are shown to clients as furnace recipe displays, so the vanilla furnace recipe book does everything.
 */
@OnlyIn(Dist.CLIENT)
public class GlassKilnRecipeBookComponent extends FurnaceRecipeBookComponent {
	private static final Component FILTER_NAME = Component.translatable("gui.recipebook.toggleRecipes.kilnable");

	public GlassKilnRecipeBookComponent(GlassKilnMenu menu) {
		super(menu, FILTER_NAME, ECRecipeBookTypes.glassKilnTabs());
	}
}
