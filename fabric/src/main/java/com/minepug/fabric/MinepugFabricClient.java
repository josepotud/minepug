package com.minepug.fabric;

import com.minepug.MinepugEntityTypes;
import com.minepug.client.PugStyle;
import com.minepug.client.PugStyleCommand;
import com.minepug.client.render.PugRenderer;
import com.minepug.client.render.ThrownPugBallRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.loader.api.FabricLoader;

/** El lado cliente en Fabric. */
public class MinepugFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		PugStyle.load(FabricLoader.getInstance().getConfigDir());
		FabricRenderers.register(MinepugEntityTypes.PUG_ID, MinepugEntityTypes.PUG, PugRenderer::new);
		FabricRenderers.register(MinepugEntityTypes.PUG_BALL_ID, MinepugEntityTypes.PUG_BALL, ThrownPugBallRenderer::new);
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) ->
				PugStyleCommand.register(dispatcher, FabricClientCommandSource::sendFeedback));
	}
}
