package com.hexagram2021.emeraldcraft.client.screens;

import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import com.hexagram2021.emeraldcraft.common.blocks.entity.ISynchronizableContainer;
import com.hexagram2021.emeraldcraft.common.blocks.entity.Tank;
import com.hexagram2021.emeraldcraft.common.crafting.menu.IFluidSyncMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;

@OnlyIn(Dist.CLIENT)
public final class ScreenUtils {
	private static final int TEXTURE_SIZE = 16;

	public static void renderFluid(GuiGraphicsExtractor transform, FluidStack fluidStack, int tankX, int tankY, int fluidWidth, int maxTankHeight, int maxTankCapability) {
		if(fluidStack.isEmpty()) {
			return;
		}
		IClientFluidTypeExtensions extensions = IClientFluidTypeExtensions.of(fluidStack.getFluid().getFluidType());
		Identifier fluidTexture = extensions.getStillTexture();
		TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(net.minecraft.data.AtlasIds.BLOCKS).getSprite(fluidTexture);
		int tintColor = extensions.getTintColor();
		int remaining = Mth.clamp((maxTankCapability - fluidStack.getAmount()) * maxTankHeight / maxTankCapability, 0, maxTankHeight - 1);
		int fluidHeight = maxTankHeight - remaining - 1;
		if(fluidWidth <= 0 || fluidHeight <= 0) {
			return;
		}
		// The fluid texture is tiled over the tank. Tiles that do not fit are cut off at the right and at the bottom.
		int left = tankX;
		int top = tankY + remaining;
		transform.enableScissor(left, top, left + fluidWidth, top + fluidHeight);
		for(int i = 0; i * TEXTURE_SIZE < fluidWidth; ++i) {
			for(int j = 0; j * TEXTURE_SIZE < fluidHeight; ++j) {
				transform.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, left + i * TEXTURE_SIZE, top + j * TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE, tintColor);
			}
		}
		transform.disableScissor();
	}

	public static void renderFluidFromContainer(GuiGraphicsExtractor transform, Container container, int tankIndex, int tankX, int tankY, int fluidWidth, int maxTankHeight, int maxTankCapability) {
		if(container instanceof Tank tank) {
			renderFluid(transform, tank.getFluidStack(tankIndex), tankX, tankY, fluidWidth, maxTankHeight, maxTankCapability);
		}
	}

	public static void handleFluidSyncPacket(List<FluidStack> fluidStacks) {
		Player player = Minecraft.getInstance().player;
		if(player != null && player.containerMenu instanceof IFluidSyncMenu menu) {
			if(menu.getContainer() instanceof ISynchronizableContainer container) {
				for(int i = 0; i < fluidStacks.size(); ++i) {
					container.setFluidStack(i, fluidStacks.get(i));
				}
			}
		}
	}

	private ScreenUtils() {
	}
}
