package com.hexagram2021.emeraldcraft.client.renderers.state;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MantaRenderState extends LivingEntityRenderState {
	public float flapTime;
}
