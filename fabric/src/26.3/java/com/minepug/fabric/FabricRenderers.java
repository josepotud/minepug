package com.minepug.fabric;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

/** En 26.3 los renderers se registran con Fabric API. */
final class FabricRenderers {
	private FabricRenderers() {
	}

	static <E extends Entity> void register(Identifier id, EntityType<E> type, EntityRendererProvider<E> provider) {
		EntityRendererRegistry.register(type, provider);
	}
}
