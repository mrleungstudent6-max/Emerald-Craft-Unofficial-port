package com.hexagram2021.emeraldcraft.client.screens;

import com.hexagram2021.emeraldcraft.common.util.FluidUtil;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.rendertype.RenderType;
import com.google.common.collect.Lists;
import com.hexagram2021.emeraldcraft.common.blocks.entity.IceMakerBlockEntity;
import com.hexagram2021.emeraldcraft.common.blocks.entity.Tank;
import com.hexagram2021.emeraldcraft.common.crafting.menu.IceMakerMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;

import java.util.List;
import java.util.Optional;

import static com.hexagram2021.emeraldcraft.EmeraldCraft.MODID;

public class IceMakerScreen extends AbstractContainerScreen<IceMakerMenu> {
	private static final Identifier BG_LOCATION = Identifier.fromNamespaceAndPath(MODID, "textures/gui/container/ice_maker.png");

	public IceMakerScreen(IceMakerMenu menu, Inventory inventory, Component component) {
		super(menu, inventory, component);
		--this.titleLabelY;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor transform) {
		super.extractBackground(transform);
		int x = transform.mouseX();
		int y = transform.mouseY();
		int left = (this.width - this.imageWidth) / 2;
		int top = (this.height - this.imageHeight) / 2;
		transform.blit(GuiPipeline.TEXTURED, BG_LOCATION, left, top, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

		int progress = this.menu.getFreezeProgress();
		transform.blit(GuiPipeline.TEXTURED, BG_LOCATION, left + 97, top + 34, 176, 8, progress + 1, 16, 256, 256);

		ScreenUtils.renderFluidFromContainer(transform, this.menu.getContainer(), 0, left + 79, top + 18, 12, 50, IceMakerBlockEntity.MAX_INGREDIENT_FLUID_LEVEL);
		ScreenUtils.renderFluidFromContainer(transform, this.menu.getContainer(), 1, left + 8, top + 64, 32, 8, IceMakerBlockEntity.MAX_CONDENSATE_FLUID_LEVEL);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor transform) {
		super.extractRenderState(transform);
		int x = transform.mouseX();
		int y = transform.mouseY();
		if(this.menu.getCarried().isEmpty() && this.getHoveredSlot() == null && this.menu.getContainer() instanceof Tank tank) {
			if(this.isHovering(79, 18, 12, 49, x, y)) {
				FluidStack fluidStack = tank.getFluidStack(0);
				if (!fluidStack.isEmpty()) {
					transform.setTooltipForNextFrame(this.font, this.getFluidTypeToolTips(fluidStack), Optional.empty(), x, y);
				}
			} else if(this.isHovering(8, 64, 32, 8, x, y)) {
				FluidStack fluidStack = tank.getFluidStack(1);
				if (!fluidStack.isEmpty()) {
					transform.setTooltipForNextFrame(this.font, this.getFluidTypeToolTips(fluidStack), Optional.empty(), x, y);
				}
			}
		}
	}

	private List<Component> getFluidTypeToolTips(FluidStack fluidStack) {
		List<Component> ret = Lists.newArrayList(fluidStack.getFluid().getFluidType().getDescription());
		if(this.minecraft != null && this.minecraft.options.advancedItemTooltips) {
			ret.add(Component.translatable("fluids.save.bucket", String.format("%.2f", fluidStack.getAmount() / (float)FluidType.BUCKET_VOLUME), FluidUtil.getBucketItem(fluidStack.getFluid()).getName(new net.minecraft.world.item.ItemStack(FluidUtil.getBucketItem(fluidStack.getFluid())))));
		}
		return ret;
	}
}
