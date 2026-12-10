package com.hexagram2021.emeraldcraft.client.screens;

import net.minecraft.client.renderer.RenderPipelines;
import com.hexagram2021.emeraldcraft.common.crafting.menu.RabbleFurnaceMenu;
import com.hexagram2021.emeraldcraft.common.crafting.recipebook.RabbleFurnaceRecipeBookComponent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

@OnlyIn(Dist.CLIENT)
public class RabbleFurnaceScreen extends AbstractRecipeBookScreen<RabbleFurnaceMenu> {
	private static final Identifier BG_LOCATION = Identifier.fromNamespaceAndPath(MODID, "textures/gui/container/rabble_furnace.png");

	public RabbleFurnaceScreen(RabbleFurnaceMenu menu, Inventory inventory, Component component) {
		super(menu, new RabbleFurnaceRecipeBookComponent(menu), inventory, component);
	}

	@Override
	public void init() {
		super.init();
		this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
	}

	@Override
	protected ScreenPosition getRecipeBookButtonPosition() {
		return new ScreenPosition(this.leftPos + 84, this.height / 2 - 33);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor transform, int x, int y, float partialTicks) {
		super.extractBackground(transform, x, y, partialTicks);
		int left = this.leftPos;
		int top = this.topPos;
		transform.blit(RenderPipelines.GUI_TEXTURED, BG_LOCATION, left, top, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
		if (this.menu.isLit()) {
			int litProgress = this.menu.getLitProgress();
			transform.blit(RenderPipelines.GUI_TEXTURED, BG_LOCATION, left + 56, top + 36 + 12 - litProgress, 176.0F, 12 - litProgress, 14, litProgress + 1, 256, 256);
		}

		int progress = this.menu.getBurnProgress();
		transform.blit(RenderPipelines.GUI_TEXTURED, BG_LOCATION, left + 79, top + 34, 176.0F, 14.0F, progress + 1, 16, 256, 256);
	}
}
