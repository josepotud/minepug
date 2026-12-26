package com.minepug.mixin;

import com.minepug.MinepugConfig;
import com.minepug.MinepugEntityTypes;
import com.minepug.MinepugWolf;
import com.minepug.PugEntity;
import com.minepug.PugGene;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.DyeColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Intercepta la cría de animales justo cuando se va a crear la cría de lobo:
 * si ambos padres son lobos (o carlinos), cada uno puede pasarle el gen carlino
 * (ver {@link PugGene}). Con dos copias la cría se cambia por un carlino y con
 * una nace un lobo portador. A veces nacen camadas (gemelos).
 */
@Mixin(Animal.class)
public abstract class AnimalMixin {

	@Redirect(
			method = "spawnChildFromBreeding",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/entity/animal/Animal;getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/AgeableMob;"
			)
	)
	private AgeableMob minepug$maybePugOffspring(Animal self, ServerLevel level, AgeableMob partner) {
		AgeableMob offspring = self.getBreedOffspring(level, partner);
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
			this.minepug$maybeSpawnTwin(level, mother, father);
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

		this.minepug$maybeSpawnTwin(level, mother, father);

		return pug;
	}

	/**
	 * Camadas: probabilidad pequeña de que nazca otro carlino gemelo, mayor
	 * si los dos padres son carlinos.
	 */
	private void minepug$maybeSpawnTwin(ServerLevel level, Wolf mother, Wolf father) {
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
