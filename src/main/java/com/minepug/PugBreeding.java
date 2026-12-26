package com.minepug;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.DyeColor;

/**
 * La cría de lobos y carlinos: con dos copias del gen nace un carlino y con una
 * sola, un lobo portador (ver {@link PugGene}). A veces nacen camadas (gemelos).
 * <p>
 * Está fuera de {@code AnimalMixin} a propósito: lo que se escribe en un mixin
 * acaba dentro de {@code Animal}, y el cliente de Forge no arranca si esa clase
 * menciona a {@link PugEntity}, que hereda de ella.
 */
public final class PugBreeding {
	private PugBreeding() {
	}

	/** La cría que nace de verdad, a partir de la que habría nacido sin el mod. */
	public static AgeableMob offspring(AgeableMob offspring, Animal self, ServerLevel level, AgeableMob partner) {
		if (offspring == null) {
			return null;
		}

		// El mod solo altera la cría de lobos (y carlinos, que son lobos).
		if (!(self instanceof Wolf mother) || !(partner instanceof Wolf father)) {
			return offspring;
		}

		boolean fromMother = PugGene.passesOn(mother, level.getRandom());
		boolean fromFather = PugGene.passesOn(father, level.getRandom());
		if (offspring instanceof PugEntity) {
			// Dos carlinos: la cría ya es un carlino, con la personalidad y el
			// color heredados dentro de la entidad.
			maybeSpawnTwin(level, mother, father);
			return offspring;
		}
		if (!fromMother || !fromFather) {
			// Cachorro de lobo: con una sola copia del gen es portador.
			((MinepugWolf) offspring).minepug$setCarriesPugGene(fromMother || fromFather);
			return offspring;
		}

		PugEntity pug = MinepugEntityTypes.PUG.create(level, EntitySpawnReason.BREEDING);
		if (pug == null) {
			((MinepugWolf) offspring).minepug$setCarriesPugGene(true);
			return offspring;
		}

		// El carlino hereda lo mismo que el cachorro de lobo descartado:
		// dueño, domesticación y color de collar mezclado de los padres.
		if (mother.isTame()) {
			pug.setOwnerReference(mother.getOwnerReference());
			pug.setTame(true, true);
			((MinepugWolf) pug).minepug$setCollarColor(
					DyeColor.getMixedColor(level, mother.getCollarColor(), father.getCollarColor())
			);
		}
		// Personalidad y color heredados de los padres carlinos (si los hay).
		pug.inheritFromParents(mother, father);

		maybeSpawnTwin(level, mother, father);

		return pug;
	}

	/**
	 * Camadas: probabilidad pequeña de que nazca otro carlino gemelo, mayor
	 * si los dos padres son carlinos.
	 */
	private static void maybeSpawnTwin(ServerLevel level, Wolf mother, Wolf father) {
		double twinChance = mother instanceof PugEntity && father instanceof PugEntity
				? MinepugConfig.PUG_PAIR_TWIN_CHANCE
				: MinepugConfig.TWIN_CHANCE;
		if (level.getRandom().nextDouble() >= twinChance) {
			return;
		}

		PugEntity twin = MinepugEntityTypes.PUG.create(level, EntitySpawnReason.BREEDING);
		if (twin == null) {
			return;
		}
		if (mother.isTame()) {
			twin.setOwnerReference(mother.getOwnerReference());
			twin.setTame(true, true);
			((MinepugWolf) twin).minepug$setCollarColor(
					DyeColor.getMixedColor(level, mother.getCollarColor(), father.getCollarColor())
			);
		}
		twin.inheritFromParents(mother, father);
		twin.setBaby(true);
		twin.snapTo(mother.getX(), mother.getY(), mother.getZ(), 0.0F, 0.0F);
		level.addFreshEntityWithPassengers(twin);
	}
}
