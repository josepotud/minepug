package com.minepug;

import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Minepug — cruza lobos con el gen carlino oculto para conseguir un carlino (pug).
 * <p>
 * Todo lo de {@code src/} es común a los tres gestores de mods. Lo que cada
 * uno hace a su manera (registrar, eventos, metadatos) está en {@code fabric/},
 * {@code forge/} y {@code neoforge/}.
 */
public final class Minepug {
	public static final String MOD_ID = "minepug";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private Minepug() {
	}

	public static void ready() {
		LOGGER.info("¡Minepug listo! Cruza dos lobos que resoplen para conseguir un carlino.");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
