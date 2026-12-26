package com.minepug.mixin;

import com.minepug.MinepugConfig;
import com.minepug.MinepugWolf;
import com.minepug.PugEntity;
import com.minepug.PugGene;
import com.mojang.serialization.Codec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Añade a los lobos el gen carlino oculto, persistido en los datos de la
 * entidad, y el resoplido que delata a los portadores. También expone el
 * setter privado del collar para copiar el color al nacer un carlino.
 */
@Mixin(Wolf.class)
public abstract class WolfMixin implements MinepugWolf {

	@Unique
	private static final String minepug$GENE_KEY = "minepug_pug_gene";
	/** Contador de generaciones de versiones anteriores del mod: solo se lee, para convertirlo. */
	@Unique
	private static final String minepug$OLD_GENERATION_KEY = "minepug_generation";

	@Unique
	private boolean minepug$pugGene;
	@Unique
	private int minepug$snortTicks;

	@Override
	@Unique
	public boolean minepug$carriesPugGene() {
		return this.minepug$pugGene;
	}

	@Override
	@Unique
	public void minepug$setCarriesPugGene(boolean carrier) {
		this.minepug$pugGene = carrier;
	}

	@Invoker("setCollarColor")
	@Override
	public abstract void minepug$setCollarColor(DyeColor color);

	/** Todo lobo nuevo sortea el gen; los cachorros y los guardados lo sobrescriben después. */
	@Inject(method = "<init>", at = @At("TAIL"))
	private void minepug$rollGene(EntityType<? extends Wolf> entityType, Level level, CallbackInfo ci) {
		Wolf self = (Wolf) (Object) this;
		this.minepug$pugGene = self.getRandom().nextDouble() < MinepugConfig.WILD_CARRIER_CHANCE;
		this.minepug$snortTicks = PugGene.nextSnortDelay(self.getRandom());
	}

	@Inject(method = "aiStep", at = @At("TAIL"))
	private void minepug$snort(CallbackInfo ci) {
		Wolf self = (Wolf) (Object) this;
		if (!this.minepug$pugGene
				|| self instanceof PugEntity
				|| !(self.level() instanceof ServerLevel level)
				|| --this.minepug$snortTicks > 0) {
			return;
		}
		this.minepug$snortTicks = PugGene.nextSnortDelay(self.getRandom());
		PugGene.snort(level, self);
	}

	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	private void minepug$saveGene(ValueOutput output, CallbackInfo ci) {
		if (!((Object) this instanceof PugEntity)) {
			output.putBoolean(minepug$GENE_KEY, this.minepug$pugGene);
		}
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void minepug$loadGene(ValueInput input, CallbackInfo ci) {
		// Perros de antes del gen: los que ya eran de criadero (generación 1 o
		// más) pasan a ser portadores; el resto se queda con el sorteo inicial.
		this.minepug$pugGene = input.read(minepug$GENE_KEY, Codec.BOOL)
				.orElseGet(() -> this.minepug$pugGene || input.getIntOr(minepug$OLD_GENERATION_KEY, 0) > 0);
	}
}
