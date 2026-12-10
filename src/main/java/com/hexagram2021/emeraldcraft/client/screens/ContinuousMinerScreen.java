package com.hexagram2021.emeraldcraft.client.screens;

import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.rendertype.RenderType;
import com.google.common.collect.Lists;
import com.hexagram2021.emeraldcraft.common.blocks.entity.ContinuousMinerBlockEntity;
import com.hexagram2021.emeraldcraft.common.blocks.entity.Tank;
import com.hexagram2021.emeraldcraft.common.crafting.menu.ContinuousMinerMenu;
import com.hexagram2021.emeraldcraft.common.register.ECFluids;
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

public class ContinuousMinerScreen extends AbstractContainerScreen<ContinuousMinerMenu> {
	private static final Identifier BG_LOCATION = Identifier.fromNamespaceAndPath(MODID, "textures/gui/container/continuous_miner.png");

	public ContinuousMinerScreen(ContinuousMinerMenu menu, Inventory inventory, Component component) {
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
		ScreenUtils.renderFluidFromContainer(transform, this.menu.getContainer(), 0, left + 119, top + 20, 12, 50, ContinuousMinerBlockEntity.MAX_FLUID_LEVEL);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor transform) {
		super.extractRenderState(transform);
		int x = transform.mouseX();
		int y = transform.mouseY();
		if(this.menu.getCarried().isEmpty() && this.getHoveredSlot() == null && this.isHovering(119, 20, 12, 49, x, y)) {
			if(this.menu.getContainer() instanceof Tank tank) {
				FluidStack fluidStack = tank.getFluidStack(0);
				if(!fluidStack.isEmpty()) {
					transform.setTooltipForNextFrame(this.font, this.getFluidTypeToolTips(fluidStack.getAmount()), Optional.empty(), x, y);
				}
			}
		}
	}

	private List<Component> getFluidTypeToolTips(int fluidLevel) {
		List<Component> ret = Lists.newArrayList(ECFluids.MELTED_EMERALD.getStill().getFluidType().getDescription());
		if(this.minecraft != null && this.minecraft.options.advancedItemTooltips) {
			ret.add(Component.translatable("fluids.save.bucket", String.format("%.2f", fluidLevel / (float)FluidType.BUCKET_VOLUME), ECFluids.MELTED_EMERALD.getBucket().getName(new net.minecraft.world.item.ItemStack(ECFluids.MELTED_EMERALD.getBucket()))));
		}
		return ret;
	}
}
