package com.minepug.client;

import com.minepug.Minepug;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

/**
 * Aspecto con el que se dibujan los carlinos en este cliente:
 * <ul>
 *   <li>{@link #BANNER}: el modelo nuevo, parecido al del banner (por defecto).</li>
 *   <li>{@link #CLASSIC}: el modelo y la textura originales (MorePugMod).</li>
 * </ul>
 * Es solo visual y de cada jugador: se cambia con {@code /pugstyle} y se
 * guarda en {@code config/minepug-client.properties}.
 */
public enum PugStyle {
	BANNER,
	CLASSIC;

	private static final String FILE_NAME = "minepug-client.properties";
	private static final String KEY = "pug_style";

	private static PugStyle current = BANNER;
	private static Path file;

	public static PugStyle get() {
		return current;
	}

	public static void set(PugStyle style) {
		current = style;
		save();
	}

	public String id() {
		return this.name().toLowerCase(Locale.ROOT);
	}

	public static PugStyle byId(String id) {
		for (PugStyle style : values()) {
			if (style.id().equals(id)) {
				return style;
			}
		}
		return null;
	}

	/** Lee el aspecto guardado. Cada gestor de mods dice dónde está su carpeta de configuración. */
	public static void load(Path configDir) {
		file = configDir.resolve(FILE_NAME);
		Path path = file;
		if (!Files.exists(path)) {
			return;
		}
		Properties properties = new Properties();
		try (Reader reader = Files.newBufferedReader(path)) {
			properties.load(reader);
			PugStyle style = byId(properties.getProperty(KEY, "").trim().toLowerCase(Locale.ROOT));
			if (style != null) {
				current = style;
			}
		} catch (IOException e) {
			Minepug.LOGGER.warn("No se pudo leer {}", path, e);
		}
	}

	private static void save() {
		Path path = file;
		Properties properties = new Properties();
		properties.setProperty(KEY, current.id());
		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(path)) {
				properties.store(writer, "Minepug (cliente): pug_style = banner | classic");
			}
		} catch (IOException e) {
			Minepug.LOGGER.warn("No se pudo guardar {}", path, e);
		}
	}
}
