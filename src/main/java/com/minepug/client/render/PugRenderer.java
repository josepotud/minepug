package com.minepug.client.render;

import com.minepug.Minepug;
import com.minepug.PugEntity;
import com.minepug.client.PugStyle;
import com.minepug.client.model.PugBannerModel;
import com.minepug.client.model.PugModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * Renderer del carlino. Tiene dos aspectos (ver {@link PugStyle}):
 * <ul>
 *   <li>el modelo estilo banner ({@link PugBannerModel}), por defecto;</li>
 *   <li>el modelo clásico ({@link PugModel}) con sus texturas originales.</li>
 * </ul>
 * Ambos usan un estado de render extendido que añade la pose de tumbado (sploot).
 */
public class PugRenderer extends MobRenderer<PugEntity, PugRenderState, EntityModel<WolfRenderState>> {
	private static final Identifier BANNER_TEXTURE = Minepug.id("textures/entity/pug_banner.png");
	private static final Identifier BANNER_BLACK_TEXTURE = Minepug.id("textures/entity/pug_banner_black.png");

	private final PugModel classicModel;
	private final PugBannerModel bannerModel;

	public PugRenderer(EntityRendererProvider.Context context) {
		this(context, new PugBannerModel(PugBannerModel.createBodyLayer().bakeRoot()));
	}

	private PugRenderer(EntityRendererProvider.Context context, PugBannerModel bannerModel) {
		super(context, bannerModel, 0.5F);
		this.bannerModel = bannerModel;
		this.classicModel = new PugModel(PugModel.createBodyLayer().bakeRoot());
	}

	@Override
	public PugRenderState createRenderState() {
		return new PugRenderState();
	}

	@Override
	public void extractRenderState(PugEntity entity, PugRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.isAngry = entity.isAngry();
		state.isSitting = entity.isInSittingPose() || entity.isVoluntarySitting();
		state.lying = entity.isVoluntaryLying();
		entity.pugRollSitPose(state.isSitting && !state.lying);
		state.sitLegs = entity.pugSitLegs();
		state.sitTall = entity.pugSitsTall();
		state.black = entity.isBlack();
		state.tailAngle = entity.getTailAngle();
		state.headRollAngle = entity.getHeadRollAngle(partialTicks);
		state.shakeAnim = entity.getShakeAnim(partialTicks);
		state.texture = entity.getTexture();
		state.wetShade = entity.getWetShade(partialTicks);
		// Sin collar ni armadura: todos los carlinos son mascotas.
		state.collarColor = null;
		state.bodyArmorItem = ItemStack.EMPTY;

		// El aspecto es global en este cliente: se elige el modelo aquí.
		this.model = PugStyle.get() == PugStyle.CLASSIC ? this.classicModel : this.bannerModel;
	}

	/** Los cachorros usan el mismo modelo, escalado por la edad. */
	@Override
	protected void scale(PugRenderState state, PoseStack poseStack) {
		poseStack.scale(state.ageScale, state.ageScale, state.ageScale);
	}

	@Override
	public Identifier getTextureLocation(PugRenderState state) {
		if (PugStyle.get() == PugStyle.CLASSIC) {
			return state.texture;
		}
		return state.black ? BANNER_BLACK_TEXTURE : BANNER_TEXTURE;
	}
}
