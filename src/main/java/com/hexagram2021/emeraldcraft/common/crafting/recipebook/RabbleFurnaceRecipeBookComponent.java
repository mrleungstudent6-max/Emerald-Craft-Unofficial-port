package com.hexagram2021.emeraldcraft.common.crafting.recipebook;

import com.hexagram2021.emeraldcraft.common.blocks.entity.RabbleFurnaceBlockEntity;
import com.hexagram2021.emeraldcraft.common.crafting.display.RabbleFurnaceRecipeDisplay;
import com.hexagram2021.emeraldcraft.common.crafting.menu.RabbleFurnaceMenu;
import com.hexagram2021.emeraldcraft.common.register.ECRecipeBookTypes;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.recipebook.GhostSlots;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Method;

@OnlyIn(Dist.CLIENT)
public class RabbleFurnaceRecipeBookComponent extends RecipeBookComponent<RabbleFurnaceMenu> {
	private static final WidgetSprites FILTER_SPRITES = new WidgetSprites(
			ResourceLocation.withDefaultNamespace("recipe_book/furnace_filter_enabled"),
			ResourceLocation.withDefaultNamespace("recipe_book/furnace_filter_disabled"),
			ResourceLocation.withDefaultNamespace("recipe_book/furnace_filter_enabled_highlighted"),
			ResourceLocation.withDefaultNamespace("recipe_book/furnace_filter_disabled_highlighted")
	);
	private static final Component FILTER_NAME = Component.translatable("gui.recipebook.toggleRecipes.boilable");

	// GhostSlots#setInput and GhostSlots#setResult are protected: vanilla recipe book components live in the same package.
	private static final Method SET_INPUT = ObfuscationReflectionHelper.findMethod(GhostSlots.class, "setInput", Slot.class, ContextMap.class, SlotDisplay.class);
	private static final Method SET_RESULT = ObfuscationReflectionHelper.findMethod(GhostSlots.class, "setResult", Slot.class, ContextMap.class, SlotDisplay.class);

	public RabbleFurnaceRecipeBookComponent(RabbleFurnaceMenu menu) {
		super(menu, ECRecipeBookTypes.rabbleFurnaceTabs());
	}

	@Override
	protected void initFilterButtonTextures() {
		this.filterButton.initTextureValues(FILTER_SPRITES);
	}

	@Override
	protected boolean isCraftingSlot(Slot slot) {
		return slot.index < RabbleFurnaceMenu.SLOT_COUNT;
	}

	@Override
	protected void fillGhostRecipe(GhostSlots ghostSlots, RecipeDisplay display, ContextMap context) {
		setGhostSlot(SET_RESULT, ghostSlots, this.menu.getResultSlot(), context, display.result());
		if (display instanceof RabbleFurnaceRecipeDisplay rabbleFurnaceDisplay) {
			Slot fuelSlot = this.menu.slots.get(RabbleFurnaceBlockEntity.SLOT_FUEL);
			if (fuelSlot.getItem().isEmpty()) {
				setGhostSlot(SET_INPUT, ghostSlots, fuelSlot, context, rabbleFurnaceDisplay.fuel());
			}
			setGhostSlot(SET_INPUT, ghostSlots, this.menu.slots.get(RabbleFurnaceBlockEntity.SLOT_INPUT), context, rabbleFurnaceDisplay.ingredient());
			setGhostSlot(SET_INPUT, ghostSlots, this.menu.slots.get(RabbleFurnaceBlockEntity.SLOT_MIX1), context, rabbleFurnaceDisplay.mix1());
			setGhostSlot(SET_INPUT, ghostSlots, this.menu.slots.get(RabbleFurnaceBlockEntity.SLOT_MIX2), context, rabbleFurnaceDisplay.mix2());
		}
	}

	private static void setGhostSlot(Method method, GhostSlots ghostSlots, Slot slot, ContextMap context, SlotDisplay display) {
		try {
			method.invoke(ghostSlots, slot, context, display);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Failed to fill ghost slot of rabble furnace", e);
		}
	}

	@Override
	protected Component getRecipeFilterName() {
		return FILTER_NAME;
	}

	@Override
	protected void selectMatchingRecipes(RecipeCollection collection, StackedItemContents contents) {
		collection.selectRecipes(contents, display -> display instanceof RabbleFurnaceRecipeDisplay);
	}
}
