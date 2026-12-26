package com.minepug.neoforge;

import com.minepug.Minepug;
import com.minepug.client.PugStyle;
import com.minepug.client.PugStyleCommand;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;

/** El lado cliente en NeoForge: solo se carga en el cliente. */
@Mod(value = Minepug.MOD_ID, dist = Dist.CLIENT)
public final class MinepugNeoForgeClient {
	public MinepugNeoForgeClient(IEventBus modBus) {
		PugStyle.load(FMLPaths.CONFIGDIR.get());
		NeoForgeRenderers.init(modBus);
		NeoForge.EVENT_BUS.addListener((RegisterClientCommandsEvent event) ->
				PugStyleCommand.register(event.getDispatcher(), (source, message) -> source.sendSuccess(() -> message, false)));
	}
}
