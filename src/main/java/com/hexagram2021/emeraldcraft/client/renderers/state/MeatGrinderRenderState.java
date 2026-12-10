package com.hexagram2021.emeraldcraft.client.renderers.state;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.Direction;

public class MeatGrinderRenderState extends BlockEntityRenderState {
	public boolean working;
	public float progress;
	public Direction facing = Direction.NORTH;
	public final ItemStackRenderState item = new ItemStackRenderState();
}
