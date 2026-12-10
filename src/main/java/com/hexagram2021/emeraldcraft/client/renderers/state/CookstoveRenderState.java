package com.hexagram2021.emeraldcraft.client.renderers.state;

import com.hexagram2021.emeraldcraft.common.blocks.entity.CookstoveBlockEntity;
import com.hexagram2021.emeraldcraft.common.crafting.display.ICookstoveDisplay;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public class CookstoveRenderState extends BlockEntityRenderState {
	public final net.minecraft.client.renderer.block.BlockModelRenderState displayBlockModel = new net.minecraft.client.renderer.block.BlockModelRenderState();
	public final ItemStackRenderState[] ingredients = new ItemStackRenderState[CookstoveBlockEntity.COUNT_SLOTS];
	public int animateTick;
	public int lightAbove;

	@Nullable
	public TextureAtlasSprite fluidSprite;
	public int fluidTint;
	public int fluidAmount;

	@Nullable
	public ICookstoveDisplay display;
	// Used by CookstoveItemsDisplay
	public final List<ItemStackRenderState> displayItems = new ArrayList<>();
	public int resultCount;
	// Used by CookstoveBlockDisplay
	@Nullable
	public BlockState displayBlock;

	public CookstoveRenderState() {
		for(int i = 0; i < this.ingredients.length; ++i) {
			this.ingredients[i] = new ItemStackRenderState();
		}
	}
}
