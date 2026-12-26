package com.minepug.forge;

import com.minepug.MinepugEntityTypes;
import com.minepug.client.render.PugRenderer;
import com.minepug.client.render.ThrownPugBallRenderer;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** En 26.3 los renderers se registran con su propio evento de Forge. */
final class ForgeRenderers {
	private ForgeRenderers() {
	}

	static void init(BusGroup modBus) {
		EntityRenderersEvent.RegisterRenderers.BUS.addListener(event -> {
			event.registerEntityRenderer(MinepugEntityTypes.PUG, PugRenderer::new);
			event.registerEntityRenderer(MinepugEntityTypes.PUG_BALL, ThrownPugBallRenderer::new);
		});
	}
}
