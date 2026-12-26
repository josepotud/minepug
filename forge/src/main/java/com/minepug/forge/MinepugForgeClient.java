package com.minepug.forge;

import com.minepug.client.PugStyle;
import com.minepug.client.PugStyleCommand;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.loading.FMLPaths;

/** El lado cliente en Forge: solo se carga en el cliente. */
final class MinepugForgeClient {
	private MinepugForgeClient() {
	}

	static void init(BusGroup modBus) {
		PugStyle.load(FMLPaths.CONFIGDIR.get());
		ForgeRenderers.init(modBus);
		RegisterClientCommandsEvent.BUS.addListener(event ->
				PugStyleCommand.register(event.getDispatcher(), (source, message) -> source.sendSuccess(() -> message, false)));
	}
}
