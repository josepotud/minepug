package com.minepug.client.model;

import com.minepug.client.render.PugRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.util.Mth;

/**
 * Modelo del carlino al estilo del banner promocional: cabeza cuadrada y
 * grande con el hocico negro saliente (y la lengua asomando), orejas negras
 * dobladas en las esquinas, cuerpo compacto, patas cortas y gruesas y la
 * cola enroscada sobre el lomo.
 * <p>
 * Usa las texturas {@code pug_banner.png} / {@code pug_banner_black.png}
 * (generadas con {@code tools/gen_banner_textures.py}). El modelo clásico
 * ({@link PugModel}) sigue disponible: ver {@code PugStyle}.
 * <p>
 * Espacio del modelo: +Y hacia abajo (el suelo está en y=24) y el frente
 * hacia -Z.
 */
public class PugBannerModel extends EntityModel<WolfRenderState> {
	private final ModelPart head;
	private final ModelPart chest;
	private final ModelPart body;
	private final ModelPart tail;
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

		// Pecho plano de cuando está sentado (solo se ve entonces): un bloque
		// vertical 8x7x5 que tapa la cara delantera inclinada del cuerpo
		// girado. Su cara de delante es el panel crema del banner. Va 0.1 más
		// ancho por lado que el cuerpo para no compartir plano con él.
		root.addOrReplaceChild(
				"chest",
				CubeListBuilder.create().texOffs(0, 40)
						.addBox(-4.0F, -7.0F, -5.0F, 8.0F, 7.0F, 5.0F, new CubeDeformation(0.1F, 0.0F, 0.0F)),
				PartPose.offset(0.0F, 17.5F, -2.0F)
		);

		// Cuerpo compacto 8x7x12, sin rotar (el pivote en su centro).
		PartDefinition body = root.addOrReplaceChild(
				"body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -3.5F, -6.0F, 8.0F, 7.0F, 12.0F),
				PartPose.offset(0.0F, 15.5F, 0.0F)
		);
		// Cola enroscada sobre el lomo: sube, se curva hacia delante y
		// vuelve a bajar. Es hija del cuerpo para seguirlo al sentarse.
		body.addOrReplaceChild(
				"tail",
				CubeListBuilder.create()
						.texOffs(12, 32).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 2.0F)
						.texOffs(20, 32).addBox(-1.0F, -4.0F, -2.5F, 2.0F, 2.0F, 3.0F)
						.texOffs(30, 32).addBox(-1.0F, -2.0F, -2.5F, 2.0F, 2.0F, 1.0F),
				PartPose.offset(0.0F, -3.5F, 5.0F)
		);

		// Patas cortas y gruesas (3x5x3). Las delanteras son un pelín más
		// anchas (3.25), más largas (7, empiezan dentro del cuerpo y llegan hasta el
		// pecho de sentado) y van más separadas, a ras de los lados del cuerpo.
		CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 32).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F);
		CubeListBuilder frontLeg = CubeListBuilder.create().texOffs(28, 40).addBox(-1.625F, 0.0F, -1.5F, 3.25F, 7.0F, 3.0F);
		root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-2.0F, 19.0F, 4.5F));
		root.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(2.0F, 19.0F, 4.5F));
		root.addOrReplaceChild("right_front_leg", frontLeg, PartPose.offset(-2.325F, 17.0F, -4.0F));
		root.addOrReplaceChild("left_front_leg", frontLeg, PartPose.offset(2.325F, 17.0F, -4.0F));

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
		// El pecho plano solo se ve sentado.
		this.chest.visible = state.isSitting && !lying;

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
		this.body.zRot = state.getBodyRollAngle(-0.16F);
		this.chest.zRot = this.body.zRot;

		// Cabeza: sigue la mirada e inclina la cabeza por curiosidad.
		this.head.xRot = state.xRot * (float) (Math.PI / 180.0);
		this.head.yRot = state.yRot * (float) (Math.PI / 180.0);
		this.head.zRot = state.headRollAngle + state.getBodyRollAngle(0.0F);
	}

	/**
	 * Sentado como en el banner: el trasero en el suelo, el pecho erguido,
	 * las patas de delante rectas y las de atrás dobladas hacia delante.
	 */
	private void setSittingPose() {
		// El cuerpo se inclina ~43° (trasero abajo, pecho erguido) y baja
		// hasta que la esquina trasera toca el suelo.
		this.body.xRot = -0.75F;
		this.body.y += 1.85F;
		// La cola (hija del cuerpo) se endereza para seguir apuntando arriba.
		this.tail.xRot += 0.75F;

		// La cabeza se apoya sobre el pecho, que queda más atrás y más alto.
		this.head.y -= 1.3F;
		this.head.z += 4.0F;

		// Patas traseras dobladas hacia delante, apoyadas en el suelo.
		this.rightHindLeg.xRot = (float) (-Math.PI / 2.0);
		this.rightHindLeg.x -= 0.9F;
		this.rightHindLeg.y += 3.5F;
		this.rightHindLeg.z -= 1.5F;
		this.leftHindLeg.xRot = (float) (-Math.PI / 2.0);
		this.leftHindLeg.x += 0.9F;
		this.leftHindLeg.y += 3.5F;
		this.leftHindLeg.z -= 1.5F;

		// Patas delanteras rectas, bajo el pecho.
		// Patas delanteras rectas, a ras del pecho plano.
		this.rightFrontLeg.z -= 1.5F;
		this.leftFrontLeg.z -= 1.5F;
	}

	/**
	 * Sploot: panza en el suelo, patas de delante estiradas hacia delante
	 * (con la cabeza apoyada encima) y las de atrás estiradas hacia atrás.
	 */
	private void setSplootPose() {
		this.body.y += 5.0F;

		this.head.y += 7.5F;

		// (Las patas delanteras miden 7: el pivote va 2 más atrás para que
		// asomen lo mismo que antes.)
		this.rightFrontLeg.xRot = (float) (-Math.PI / 2.0);
		this.rightFrontLeg.y += 5.5F;
		this.rightFrontLeg.z += 1.0F;
		this.rightFrontLeg.zRot = 0.1F;
		this.leftFrontLeg.xRot = (float) (-Math.PI / 2.0);
		this.leftFrontLeg.y += 5.5F;
		this.leftFrontLeg.z += 1.0F;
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
