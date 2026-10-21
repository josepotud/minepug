package com.minepug.client.model;

import com.minepug.client.render.PugRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.util.Mth;

/**
 * Modelo del carlino al estilo del banner promocional: cabeza cuadrada y
 * grande con el hocico negro saliente (y la lengua asomando), orejas negras
 * dobladas en las esquinas, pecho plano y erguido, lomo que baja hacia la
 * cola, muslos anchos, patas cortas y gruesas y la cola enroscada.
 * <p>
 * El tórax son tres piezas: el pecho (bloque vertical con la cara delantera
 * crema), el lomo (que gira hacia abajo al sentarse) y los dos muslos.
 * <p>
 * Usa las texturas {@code pug_banner.png} / {@code pug_banner_black.png}
 * (generadas con {@code tools/gen_banner_textures.py}). El modelo clásico
 * ({@link PugModel}) sigue disponible: ver {@code PugStyle}.
 * <p>
 * Espacio del modelo: +Y hacia abajo (el suelo está en y=24) y el frente
 * hacia -Z.
 */
public class PugBannerModel extends EntityModel<WolfRenderState> {
	/** Inclinación del lomo (y de las rampas de los cuartos traseros) al sentarse. */
	private static final float SIT_SLOPE = -0.98F;

	private final ModelPart head;
	private final ModelPart chest;
	private final ModelPart body;
	private final ModelPart tail;
	private final ModelPart rightThigh;
	private final ModelPart leftThigh;
	private final ModelPart haunches;
	private final ModelPart rightHindLeg;
	private final ModelPart leftHindLeg;
	private final ModelPart rightFrontLeg;
	private final ModelPart leftFrontLeg;

	public PugBannerModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.chest = root.getChild("chest");
		this.body = root.getChild("body");
		this.tail = this.body.getChild("tail");
		this.rightThigh = root.getChild("right_thigh");
		this.leftThigh = root.getChild("left_thigh");
		this.haunches = root.getChild("haunches");
		this.rightHindLeg = root.getChild("right_hind_leg");
		this.leftHindLeg = root.getChild("left_hind_leg");
		this.rightFrontLeg = root.getChild("right_front_leg");
		this.leftFrontLeg = root.getChild("left_front_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		// Cabeza 8x7x6 con el pivote en el cuello (borde inferior trasero).
		PartDefinition head = root.addOrReplaceChild(
				"head",
				CubeListBuilder.create().texOffs(0, 19).addBox(-4.0F, -6.0F, -6.0F, 8.0F, 7.0F, 6.0F),
				PartPose.offset(0.0F, 12.0F, -6.0F)
		);
		// Hocico negro que sobresale de la mitad inferior de la cara.
		head.addOrReplaceChild(
				"muzzle",
				CubeListBuilder.create().texOffs(40, 0).addBox(-2.0F, -3.0F, -8.0F, 4.0F, 3.0F, 2.0F),
				PartPose.ZERO
		);
		// La lengua asomando por debajo del hocico.
		head.addOrReplaceChild(
				"tongue",
				CubeListBuilder.create().texOffs(40, 6).addBox(-1.0F, 0.0F, -7.5F, 2.0F, 1.0F, 1.0F),
				PartPose.ZERO
		);
		// Orejas negras dobladas sobre las esquinas superiores.
		head.addOrReplaceChild(
				"right_ear",
				CubeListBuilder.create().texOffs(40, 9).addBox(-5.0F, -6.5F, -5.0F, 2.0F, 3.0F, 3.0F),
				PartPose.ZERO
		);
		head.addOrReplaceChild(
				"left_ear",
				CubeListBuilder.create().texOffs(40, 9).addBox(3.0F, -6.5F, -5.0F, 2.0F, 3.0F, 3.0F),
				PartPose.ZERO
		);

		// Pecho: bloque vertical 7x8x5 justo bajo la cabeza, con la cara de
		// delante plana (el panel crema del banner). Pivote en su base.
		root.addOrReplaceChild(
				"chest",
				CubeListBuilder.create().texOffs(0, 40).addBox(-3.5F, -8.0F, -2.5F, 7.0F, 8.0F, 5.0F),
				PartPose.offset(0.0F, 19.0F, -3.5F)
		);

		// Lomo estrecho 6x6x7 detrás del pecho, algo más bajo que los
		// hombros. El pivote está en su borde delantero superior: al sentarse
		// gira hacia abajo formando la pendiente de la espalda.
		PartDefinition body = root.addOrReplaceChild(
				"body",
				CubeListBuilder.create().texOffs(26, 40).addBox(-3.0F, 0.0F, 0.0F, 6.0F, 6.0F, 7.0F),
				PartPose.offset(0.0F, 12.0F, -1.0F)
		);
		// Cola enroscada sobre el lomo: sube, se curva hacia delante y
		// vuelve a bajar. Es hija del lomo para seguirlo al sentarse.
		body.addOrReplaceChild(
				"tail",
				CubeListBuilder.create()
						.texOffs(12, 32).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 2.0F)
						.texOffs(20, 32).addBox(-1.0F, -4.0F, -2.5F, 2.0F, 2.0F, 3.0F)
						.texOffs(30, 32).addBox(-1.0F, -2.0F, -2.5F, 2.0F, 2.0F, 1.0F),
				PartPose.offset(0.0F, 0.0F, 6.0F)
		);

		// Muslos anchos (3x5x5) a los lados, encima de las patas traseras:
		// sobresalen un poco del lomo, como los cuartos traseros del banner.
		CubeListBuilder thigh = CubeListBuilder.create().texOffs(28, 19).addBox(-1.5F, -2.5F, -2.5F, 3.0F, 5.0F, 5.0F);
		root.addOrReplaceChild("right_thigh", thigh, PartPose.offset(-3.0F, 16.5F, 4.0F));
		root.addOrReplaceChild("left_thigh", thigh, PartPose.offset(3.0F, 16.5F, 4.0F));

		// Cuartos traseros de cuando está sentado (solo se ven entonces): un
		// bloque en el suelo y, a cada lado, una rampa que sigue la pendiente
		// del lomo. De perfil forman el "pentágono" del banner: no se salen
		// por detrás y asoman un poco por delante.
		PartDefinition haunches = root.addOrReplaceChild(
				"haunches",
				CubeListBuilder.create().texOffs(0, 53).addBox(-4.5F, -6.0F, -2.0F, 9.0F, 6.0F, 5.0F),
				PartPose.offset(0.0F, 24.0F, 0.0F)
		);
		CubeListBuilder slope = CubeListBuilder.create().texOffs(28, 53).addBox(-1.5F, 0.0F, -7.0F, 3.0F, 2.0F, 7.0F);
		haunches.addOrReplaceChild("right_slope", slope, PartPose.offsetAndRotation(-3.0F, -6.0F, 3.0F, SIT_SLOPE, 0.0F, 0.0F));
		haunches.addOrReplaceChild("left_slope", slope, PartPose.offsetAndRotation(3.0F, -6.0F, 3.0F, SIT_SLOPE, 0.0F, 0.0F));

		// Patas cortas y gruesas (3x5x3): las delanteras bajo el pecho y las
		// traseras bajo los muslos.
		CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 32).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F);
		root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-3.0F, 19.0F, 4.0F));
		root.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(3.0F, 19.0F, 4.0F));
		root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-2.0F, 19.0F, -3.5F));
		root.addOrReplaceChild("left_front_leg", leg, PartPose.offset(2.0F, 19.0F, -3.5F));

		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(WolfRenderState state) {
		super.setupAnim(state);

		float animationPos = state.walkAnimationPos;
		float animationSpeed = state.walkAnimationSpeed;

		// La cola enroscada se menea de lado a lado al andar.
		this.tail.yRot = Mth.cos(animationPos * 0.6662F) * 0.6F * animationSpeed;
		// Con poca vida la cola se desenrosca un poco hacia atrás (en el lobo,
		// tailAngle baja de 0.55·π a medida que pierde vida).
		this.tail.xRot = -Math.max(0.0F, 0.55F * (float) Math.PI - state.tailAngle) * 0.8F;

		boolean lying = state instanceof PugRenderState pugState && pugState.lying;
		boolean sitting = state.isSitting && !lying;
		// Sentado se ven los cuartos traseros; si no, los muslos.
		this.haunches.visible = sitting;
		this.rightThigh.visible = !sitting;
		this.leftThigh.visible = !sitting;

		if (lying) {
			this.setSplootPose();
		} else if (state.isSitting) {
			this.setSittingPose();
		} else {
			this.rightHindLeg.xRot = Mth.cos(animationPos * 0.6662F) * 1.4F * animationSpeed;
			this.leftHindLeg.xRot = Mth.cos(animationPos * 0.6662F + (float) Math.PI) * 1.4F * animationSpeed;
			this.rightFrontLeg.xRot = Mth.cos(animationPos * 0.6662F + (float) Math.PI) * 1.4F * animationSpeed;
			this.leftFrontLeg.xRot = Mth.cos(animationPos * 0.6662F) * 1.4F * animationSpeed;
		}

		// Sacudida al salir del agua.
		float roll = state.getBodyRollAngle(-0.16F);
		this.chest.zRot = roll;
		this.body.zRot = roll;
		this.rightThigh.zRot = roll;
		this.haunches.zRot = roll;
		this.leftThigh.zRot = roll;

		// Cabeza: sigue la mirada e inclina la cabeza por curiosidad.
		this.head.xRot = state.xRot * (float) (Math.PI / 180.0);
		this.head.yRot = state.yRot * (float) (Math.PI / 180.0);
		this.head.zRot = state.headRollAngle + state.getBodyRollAngle(0.0F);
	}

	/**
	 * Sentado como en el banner: el pecho sigue erguido con las patas de
	 * delante rectas, el lomo baja en pendiente hasta los cuartos traseros
	 * y las patas de atrás quedan dobladas hacia delante.
	 */
	private void setSittingPose() {
		// El lomo baja en pendiente desde los hombros hasta la parte de
		// arriba de los cuartos traseros (que dibujan el pentágono).
		this.body.xRot = SIT_SLOPE;
		// La cola (hija del lomo) se endereza para seguir apuntando arriba.
		this.tail.xRot -= SIT_SLOPE;

		// Patas traseras dobladas hacia delante, apoyadas en el suelo: las
		// patitas asoman por delante de los cuartos traseros.
		this.rightHindLeg.xRot = (float) (-Math.PI / 2.0);
		this.rightHindLeg.x -= 0.5F;
		this.rightHindLeg.y += 3.5F;
		this.rightHindLeg.z -= 2.0F;
		this.leftHindLeg.xRot = (float) (-Math.PI / 2.0);
		this.leftHindLeg.x += 0.5F;
		this.leftHindLeg.y += 3.5F;
		this.leftHindLeg.z -= 2.0F;
	}
	/**
	 * Sploot: panza en el suelo (el pecho plano también), patas de delante
	 * estiradas hacia delante con la cabeza apoyada encima y las de atrás
	 * estiradas hacia atrás.
	 */
	private void setSplootPose() {
		this.chest.y += 5.0F;
		this.body.y += 6.0F;
		this.rightThigh.y += 5.0F;
		this.leftThigh.y += 5.0F;

		this.head.y += 7.5F;

		this.rightFrontLeg.xRot = (float) (-Math.PI / 2.0);
		this.rightFrontLeg.y += 3.5F;
		this.rightFrontLeg.z -= 1.0F;
		this.rightFrontLeg.zRot = 0.1F;
		this.leftFrontLeg.xRot = (float) (-Math.PI / 2.0);
		this.leftFrontLeg.y += 3.5F;
		this.leftFrontLeg.z -= 1.0F;
		this.leftFrontLeg.zRot = -0.1F;

		this.rightHindLeg.xRot = (float) (Math.PI / 2.0);
		this.rightHindLeg.y += 3.5F;
		this.rightHindLeg.z += 0.5F;
		this.rightHindLeg.zRot = 0.2F;
		this.leftHindLeg.xRot = (float) (Math.PI / 2.0);
		this.leftHindLeg.y += 3.5F;
		this.leftHindLeg.z += 0.5F;
		this.leftHindLeg.zRot = -0.2F;
	}
}
