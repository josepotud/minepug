package com.minepug.neoforge;

import com.minepug.MinepugEntityTypes;
import com.minepug.client.render.PugRenderer;
import com.minepug.client.render.ThrownPugBallRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** En 26.3 los renderers se registran con su propio evento de NeoForge. */
final class NeoForgeRenderers {
	private NeoForgeRenderers() {
	}

	static void init(IEventBus modBus) {
		modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
			event.registerEntityRenderer(MinepugEntityTypes.PUG, PugRenderer::new);
			event.registerEntityRenderer(MinepugEntityTypes.PUG_BALL, ThrownPugBallRenderer::new);
		});
	}
}
