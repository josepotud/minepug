package com.minepug;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * Pelota de carlino: se lanza a distancia con clic derecho como una bola de
 * nieve (entidad 3D que vuela), pero no se rompe: al aterrizar queda en el
 * suelo como objeto y el carlino puede ir a buscarla y traerla.
 */
public class PugBallItem extends Item {

	public PugBallItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		var stack = player.getItemInHand(hand);
		level.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.SNOWBALL_THROW, player.getSoundSource(), 0.6F, 1.1F);

		if (!level.isClientSide()) {
			ThrownPugBall ball = new ThrownPugBall(level, player, stack.copyWithCount(1));
			ball.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
			level.addFreshEntity(ball);
		}

		stack.consume(1, player);
		return InteractionResult.SUCCESS;
	}
}
