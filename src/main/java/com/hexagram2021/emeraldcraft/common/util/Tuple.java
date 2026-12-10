package com.hexagram2021.emeraldcraft.common.util;

/**
 * Minimal replacement for {@code net.minecraft.util.Tuple}, which was removed in Minecraft 26.2.
 */
public class Tuple<A, B> {
	private final A a;
	private final B b;

	public Tuple(A a, B b) {
		this.a = a;
		this.b = b;
	}

	public A getA() {
		return this.a;
	}

	public B getB() {
		return this.b;
	}
}
