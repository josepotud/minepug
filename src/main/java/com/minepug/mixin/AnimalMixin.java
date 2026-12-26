package com.minepug.mixin;

import com.minepug.PugBreeding;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Intercepta la cría de animales justo cuando se va a crear el cachorro, por si
 * tiene que nacer un carlino (ver {@link PugBreeding}).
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
		return PugBreeding.offspring(self.getBreedOffspring(level, partner), self, level, partner);
	}
}
