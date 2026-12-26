package com.minepug.fabric;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

/**
 * Desde 26.4 los renderers son un registro más del juego, con el mismo
 * identificador que su tipo de entidad, y Fabric API ya no tiene el suyo.
 */
final class FabricRenderers {
	private FabricRenderers() {
	}

	static <E extends Entity> void register(Identifier id, EntityType<E> type, EntityRendererProvider<E> provider) {
		Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, id, provider);
	}
}
