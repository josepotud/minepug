package com.minepug.client.render;

import net.minecraft.client.renderer.entity.state.WolfRenderState;

/**
 * Estado de render del carlino: añade si está tumbado (sploot), si es negro
 * y cómo pone las patas traseras sentado.
 */
public class PugRenderState extends WolfRenderState {
	public boolean lying;
	public boolean black;
	/** Sentado: 0 = las dos patas traseras rectas, 1 = la derecha abierta, 2 = la izquierda. */
	public int sitLegs;
}
