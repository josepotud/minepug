package com.minepug;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.phys.Vec3;

/**
 * El gen carlino: un gen recesivo, como el de los pandas marrones.
 * <p>
 * Cada perro tiene dos copias de un gen y pasa una al azar a cada cachorro:
 * <ul>
 *   <li>Dos copias carlinas: es un {@link PugEntity}.</li>
 *   <li>Una copia: parece un lobo normal, pero es <b>portador</b> y de vez en
 *       cuando resopla como un carlino.</li>
 *   <li>Ninguna: lobo normal.</li>
 * </ul>
 * Dos portadores tienen un carlino en uno de cada cuatro cachorros (algo más
 * por la mutación) y dos carlinos siempre tienen carlinos.
 */
public final class PugGene {
	private static final Identifier SNORT_SOUND = Identifier.withDefaultNamespace("entity.wolf.pant");

	private PugGene() {
	}

	/** ¿Le pasa este padre el gen carlino al cachorro? */
	public static boolean passesOn(Wolf parent, RandomSource random) {
		if (parent instanceof PugEntity) {
			return true;
		}
		if (((MinepugWolf) parent).minepug$carriesPugGene() && random.nextBoolean()) {
			return true;
		}
		return random.nextDouble() < MinepugConfig.MUTATION_CHANCE;
	}

	/** Ticks hasta el próximo resoplido de un portador. */
	public static int nextSnortDelay(RandomSource random) {
		return MinepugConfig.SNORT_MIN_TICKS + random.nextInt(MinepugConfig.SNORT_EXTRA_TICKS);
	}

	/** La pista de los portadores: un resoplido grave con una nubecita en el hocico. */
	public static void snort(ServerLevel level, Wolf wolf) {
		level.registryAccess().lookupOrThrow(Registries.SOUND_EVENT)
				.get(SNORT_SOUND)
				.ifPresent(holder -> wolf.playSound(holder.value(), 0.8F, wolf.isBaby() ? 0.9F : 0.65F));
		Vec3 nose = wolf.getEyePosition().add(wolf.getLookAngle().scale(wolf.getBbWidth()));
		level.sendParticles(ParticleTypes.CLOUD, nose.x, nose.y, nose.z, 3, 0.05D, 0.03D, 0.05D, 0.01D);
	}
}
