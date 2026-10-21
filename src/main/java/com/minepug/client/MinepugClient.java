package com.minepug.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.network.chat.Component;

/**
 * Inicialización del lado cliente.
 * El renderer del carlino se registra mediante {@code EntityRenderersMixin}.
 * <p>
 * Añade el comando de cliente {@code /pugstyle [banner|classic]} para elegir
 * con qué aspecto se ven los carlinos (solo en este ordenador).
 */
public class MinepugClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		PugStyle.load();

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> {
			var command = ClientCommands.literal("pugstyle")
					.executes(context -> {
						context.getSource().sendFeedback(Component.translatable(
								"command.minepug.pugstyle.current", PugStyle.get().id()));
						return 1;
					});
			for (PugStyle style : PugStyle.values()) {
				command.then(ClientCommands.literal(style.id())
						.executes(context -> {
							PugStyle.set(style);
							context.getSource().sendFeedback(Component.translatable(
									"command.minepug.pugstyle.set", style.id()));
							return 1;
						}));
			}
			dispatcher.register(command);
		});
	}
}
