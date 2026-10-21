package com.minepug;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/**
 * Pelota de carlino lanzada: vuela como la bola de nieve o la perla del ender
 * (entidad 3D), pero al aterrizar se convierte en el objeto en el suelo para
 * que el carlino pueda ir a buscarla.
 */
public class ThrownPugBall extends ThrowableItemProjectile {

	public ThrownPugBall(EntityType<? extends ThrownPugBall> entityType, Level level) {
		super(entityType, level);
	}

	public ThrownPugBall(Level level, LivingEntity shooter, ItemStack stack) {
		super(MinepugEntityTypes.PUG_BALL, shooter, level, stack);
	}

	@Override
	protected Item getDefaultItem() {
		return MinepugItems.PUG_BALL;
	}

	@Override
	protected void onHit(HitResult result) {
		super.onHit(result);
		if (!this.level().isClientSide()) {
			// Al aterrizar (o chocar) deja la pelota en el suelo, entera
			// (conservando su nombre si se lo has puesto en el yunque).
			ItemEntity dropped = new ItemEntity(
					this.level(), this.getX(), this.getY(), this.getZ(),
					this.getItem().copyWithCount(1)
			);
			dropped.setPickUpDelay(10);
			this.level().addFreshEntity(dropped);
			this.discard();
		}
	}
}
