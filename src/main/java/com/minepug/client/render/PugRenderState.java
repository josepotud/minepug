package com.minepug.client.render;

import net.minecraft.client.renderer.entity.state.WolfRenderState;

/**
 * Estado de render del carlino: añade si está tumbado (sploot) y si es negro.
 */
public class PugRenderState extends WolfRenderState {
	public boolean lying;
	public boolean black;
}
