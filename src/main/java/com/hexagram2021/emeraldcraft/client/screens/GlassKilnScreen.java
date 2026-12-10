package com.hexagram2021.emeraldcraft.client.screens;

import net.minecraft.client.renderer.RenderPipelines;
import com.hexagram2021.emeraldcraft.common.crafting.menu.GlassKilnMenu;
import com.hexagram2021.emeraldcraft.common.crafting.recipebook.GlassKilnRecipeBookComponent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

@OnlyIn(Dist.CLIENT)
public class GlassKilnScreen extends AbstractRecipeBookScreen<GlassKilnMenu> {
	private static final Identifier BG_LOCATION = Identifier.fromNamespaceAndPath(MODID, "textures/gui/container/glass_kiln.png");

	public GlassKilnScreen(GlassKilnMenu menu, Inventory inventory, Component component) {
		super(menu, new GlassKilnRecipeBookComponent(menu), inventory, component);
	}

	@Override
	public void init() {
		super.init();
		this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
	}

	@Override
	protected ScreenPosition getRecipeBookButtonPosition() {
		return new ScreenPosition(this.leftPos + 20, this.height / 2 - 49);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor transform, int x, int y, float partialTicks) {
		super.extractBackground(transform, x, y, partialTicks);
		int i = this.leftPos;
		int j = this.topPos;
		transform.blit(RenderPipelines.GUI_TEXTURED, BG_LOCATION, i, j, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
		if (this.menu.isLit()) {
			int k = Mth.floor(this.menu.getLitProgress() * 13.0F);
			transform.blit(RenderPipelines.GUI_TEXTURED, BG_LOCATION, i + 56, j + 36 + 12 - k, 176.0F, 12 - k, 14, k + 1, 256, 256);
		}

		int l = Mth.floor(this.menu.getBurnProgress() * 24.0F);
		transform.blit(RenderPipelines.GUI_TEXTURED, BG_LOCATION, i + 79, j + 34, 176.0F, 14.0F, l + 1, 16, 256, 256);
	}
}
