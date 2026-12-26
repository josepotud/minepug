package com.minepug.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.function.BiConsumer;
import net.minecraft.network.chat.Component;

/**
 * Comando de cliente {@code /pugstyle [banner|classic]}: elige con qué aspecto
 * se ven los carlinos (solo en este ordenador).
 */
public final class PugStyleCommand {
	private PugStyleCommand() {
	}

	/**
	 * @param feedback cómo enseña un mensaje al jugador cada gestor de mods,
	 *                 que tienen su propio tipo {@code S} para los comandos de cliente
	 */
	public static <S> void register(CommandDispatcher<S> dispatcher, BiConsumer<S, Component> feedback) {
		LiteralArgumentBuilder<S> command = LiteralArgumentBuilder.<S>literal("pugstyle")
				.executes(context -> {
					feedback.accept(context.getSource(), Component.translatable(
							"command.minepug.pugstyle.current", PugStyle.get().id()));
					return 1;
				});
		for (PugStyle style : PugStyle.values()) {
			command.then(LiteralArgumentBuilder.<S>literal(style.id())
					.executes(context -> {
						PugStyle.set(style);
						feedback.accept(context.getSource(), Component.translatable(
								"command.minepug.pugstyle.set", style.id()));
						return 1;
					}));
		}
		dispatcher.register(command);
	}
}
