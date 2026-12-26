package com.minepug.neoforge;

import com.minepug.MinepugEntityTypes;
import com.minepug.client.render.PugRenderer;
import com.minepug.client.render.ThrownPugBallRenderer;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Desde 26.4 los renderers son un registro más del juego, con el mismo
 * identificador que su tipo de entidad.
 */
final class NeoForgeRenderers {
	private NeoForgeRenderers() {
	}

	static void init(IEventBus modBus) {
		modBus.addListener((RegisterEvent event) -> {
			register(event, MinepugEntityTypes.PUG_ID, PugRenderer::new);
			register(event, MinepugEntityTypes.PUG_BALL_ID, ThrownPugBallRenderer::new);
		});
	}

	private static <E extends Entity> void register(RegisterEvent event, Identifier id, EntityRendererProvider<E> provider) {
		event.register(ClientRegistries.ENTITY_RENDERER, id, () -> provider);
	}
}
