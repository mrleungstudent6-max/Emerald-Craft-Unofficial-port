package com.hexagram2021.emeraldcraft.common.util;

import com.mojang.serialization.Codec;
import net.minecraft.world.item.crafting.Ingredient;

public final class CodecUtil {
	/**
	 * Non-empty ingredient codec. Vanilla (and Forge) now expose it directly.
	 */
	public static final Codec<Ingredient> INGREDIENT_CODEC = Ingredient.CODEC_NONEMPTY;

	private CodecUtil() {
	}
}
