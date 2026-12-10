package com.hexagram2021.emeraldcraft.client.renderers.state;

import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LumineRenderState extends ArmedEntityRenderState {
	public boolean isDancing;
	public boolean isSpinning;
	public float spinningProgress;
	public float holdingAnimationProgress;
}
