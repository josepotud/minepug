package com.minepug.client.render;

import com.minepug.Minepug;
import com.minepug.ThrownPugBall;
import com.minepug.client.model.PugBallModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/**
 * Renderiza la pelota lanzada como un cubo 3D girando (estilo perla del
 * ender / bola de nieve, pero con cuerpo propio).
 */
public class ThrownPugBallRenderer extends EntityRenderer<ThrownPugBall, PugBallRenderState> {
	private static final Identifier TEXTURE = Minepug.id("textures/entity/pug_ball.png");

	private final PugBallModel model;

	public ThrownPugBallRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.model = new PugBallModel(PugBallModel.createBodyLayer().bakeRoot());
	}

	@Override
	public PugBallRenderState createRenderState() {
		return new PugBallRenderState();
	}

	@Override
	public void extractRenderState(ThrownPugBall entity, PugBallRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.spin = (entity.tickCount + partialTicks) * 24.0F;
	}

	@Override
	public void submit(PugBallRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		poseStack.pushPose();
		poseStack.rotateDegrees(Axis.YP, state.spin);
		poseStack.rotateDegrees(Axis.XP, state.spin * 0.6F);
		submitNodeCollector.order(0)
				.submitModel(
						this.model,
						state,
						poseStack,
						RenderTypes.entityCutout(TEXTURE),
						state.lightCoords,
						OverlayTexture.NO_OVERLAY,
						-1,
						null,
						state.outlineColor
				);
		poseStack.popPose();
	}
}
