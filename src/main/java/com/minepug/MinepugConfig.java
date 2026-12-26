package com.minepug;

/**
 * Ajustes de la cría del mod. Las reglas están en {@link PugGene}.
 */
public final class MinepugConfig {
	/** Probabilidad de que un lobo salvaje lleve el gen carlino oculto (1 de cada 3). */
	public static final double WILD_CARRIER_CHANCE = 1.0D / 3.0D;

	/**
	 * Probabilidad de que un padre pase el gen carlino aunque no le tocara
	 * (la misma mutación que tienen los pandas de vanilla: 1 de cada 32).
	 */
	public static final double MUTATION_CHANCE = 1.0D / 32.0D;

	/** Probabilidad de que un carlino nazca con un gemelo. */
	public static final double TWIN_CHANCE = 0.10D;
	/** Lo mismo cuando los dos padres son carlinos. */
	public static final double PUG_PAIR_TWIN_CHANCE = 0.25D;

	/** Un portador resopla cada {@code MIN} a {@code MIN + EXTRA} ticks (30 a 90 segundos). */
	public static final int SNORT_MIN_TICKS = 600;
	public static final int SNORT_EXTRA_TICKS = 1200;

	private MinepugConfig() {
	}
}
