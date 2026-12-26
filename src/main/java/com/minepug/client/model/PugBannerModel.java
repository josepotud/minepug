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
 * Tiene la cara del modelo clásico (ojos grandes y morro con brillos, en la
 * textura) y sus proporciones bajas: la cabeza va baja, metida en el pecho
 * y unida al lomo por un cuello ancho, y el cuerpo y las patas son cortos.
 * <p>
 * Sentado se apoya con todo el culo en el suelo (un bloque plano que solo
 * se ve entonces, como el pecho) y estira las patas de atrás hacia delante:
 * unas veces las dos rectas y otras una abierta hacia un lado. Unas veces se
 * queda agachado ({@link Sit#LOW}) y otras erguido ({@link Sit#TALL}), pero
 * nunca es más alto que de pie.
 * <p>
 * Usa las texturas {@code pug_banner.png} / {@code pug_banner_black.png}
 * (generadas con {@code tools/gen_banner_textures.py}). El modelo clásico
 * ({@link PugModel}) sigue disponible: ver {@code PugStyle}.
 * <p>
 * Espacio del modelo: +Y hacia abajo (el suelo está en y=24) y el frente
 * hacia -Z.
 */
public class PugBannerModel extends EntityModel<WolfRenderState> {
	/**
	 * Lo que se mueve cada pieza al sentarse, respecto a la postura de pie. De
	 * pie, las orejas llegan a 15,5 píxeles del suelo.
	 *
	 * @param tilt      lo que se inclina el cuerpo (trasero abajo, pecho erguido)
	 * @param bodyY     lo que baja el cuerpo para que su esquina trasera toque el suelo
	 * @param headY     lo que baja la cabeza: es lo que decide la altura
	 * @param headZ     lo que va atrás la cabeza, apoyada en los hombros
	 * @param neckY     lo que baja el cuello para enlazar la nuca con el lomo
	 * @param neckTilt  la inclinación del cuello
	 * @param chestY    lo que baja el pecho plano, hasta la esquina del lomo
	 */
	private record Sit(float tilt, float bodyY, float headY, float headZ, float neckY, float neckTilt, float chestY) {
		/** Agachado: 14,5 píxeles, uno menos que de pie. */
		private static final Sit LOW = new Sit(0.58F, 1.558F, 1.0F, 1.8F, 1.0F, -0.9F, 0.837F);
		/** Erguido: 15,5 píxeles, lo mismo que de pie. */
		private static final Sit TALL = new Sit(0.72F, 1.242F, 0.0F, 2.2F, 1.2F, -1.05F, 0.204F);
	}

	private final ModelPart head;
	private final ModelPart neck;
	private final ModelPart chest;
	private final ModelPart haunch;
	private final ModelPart body;
	private final ModelPart tail;
	private final ModelPart rightHindLeg;
	private final ModelPart leftHindLeg;
	private final ModelPart rightFrontLeg;
	private final ModelPart leftFrontLeg;

	public PugBannerModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.neck = this.head.getChild("neck");
		this.chest = root.getChild("chest");
		this.haunch = root.getChild("haunch");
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
		// Va baja (su centro casi a ras del lomo) y 1.5 metida en el pecho,
		// pegada al cuerpo como en el clásico.
		PartDefinition head = root.addOrReplaceChild(
				"head",
				CubeListBuilder.create().texOffs(0, 19).addBox(-4.0F, -6.0F, -6.0F, 8.0F, 7.0F, 6.0F),
				PartPose.offset(0.0F, 15.0F, -4.0F)
		);
		// Cuello ancho de carlino (7.6 de ancho, casi como la cabeza),
		// inclinado ~37°: sale de detrás de la cabeza, 1 por debajo de su parte
		// de arriba, y baja en rampa hasta el lomo (llega justo a él a 4 de la
		// cabeza), así la línea de la espalda pasa suave de la cabeza al cuerpo.
		// Es hijo de la cabeza para girar con ella sin que se abra un hueco.
		head.addOrReplaceChild(
				"neck",
				CubeListBuilder.create().texOffs(0, 52)
						.addBox(-4.0F, 0.0F, -1.5F, 8.0F, 5.0F, 7.0F, new CubeDeformation(-0.2F, 0.0F, 0.0F)),
				PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, -0.6435F, 0.0F, 0.0F)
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
		// Orejas negras dobladas sobre las esquinas superiores, 2 por detrás
		// de la cara para que quede pelaje entre la oreja y el ojo.
		head.addOrReplaceChild(
				"right_ear",
				CubeListBuilder.create().texOffs(40, 9).addBox(-5.0F, -6.5F, -4.0F, 2.0F, 3.0F, 3.0F),
				PartPose.ZERO
		);
		head.addOrReplaceChild(
				"left_ear",
				CubeListBuilder.create().texOffs(40, 9).addBox(3.0F, -6.5F, -4.0F, 2.0F, 3.0F, 3.0F),
				PartPose.ZERO
		);

		// Pecho plano de cuando está sentado (solo se ve entonces): un bloque
		// vertical 8x7x5 que tapa la cara delantera inclinada del cuerpo
		// girado. Su cara de delante es el panel crema del banner. Va 0.1 más
		// ancho por lado que el cuerpo para no compartir plano con él. Al
		// sentarse baja hasta la esquina delantera del lomo inclinado.
		root.addOrReplaceChild(
				"chest",
				CubeListBuilder.create().texOffs(0, 40)
						.addBox(-4.0F, -7.0F, -5.0F, 8.0F, 7.0F, 5.0F, new CubeDeformation(0.1F, 0.0F, 0.0F)),
				PartPose.offset(0.0F, 18.4F, -1.5F)
		);

		// Culo plano de sentado (solo se ve entonces): un bloque 9x5x8 apoyado
		// en el suelo que tapa la parte de atrás del cuerpo inclinado, para que
		// se siente con todo el trasero en el suelo. Es un poco más ancho que el
		// cuerpo (los muslos) y va 0.1 más alto por arriba y por abajo.
		root.addOrReplaceChild(
				"haunch",
				CubeListBuilder.create().texOffs(28, 18)
						.addBox(-4.5F, -5.0F, -8.0F, 9.0F, 5.0F, 8.0F, new CubeDeformation(0.0F, 0.1F, 0.0F)),
				PartPose.offset(0.0F, 23.9F, 6.5F)
		);

		// Cuerpo compacto 8x7x11, sin rotar (el pivote en su centro).
		PartDefinition body = root.addOrReplaceChild(
				"body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -3.5F, -5.5F, 8.0F, 7.0F, 11.0F),
				PartPose.offset(0.0F, 16.5F, 0.0F)
		);
		// Cola enroscada sobre el lomo: sube, se curva hacia delante y
		// vuelve a bajar. Es hija del cuerpo para seguirlo al sentarse.
		body.addOrReplaceChild(
				"tail",
				CubeListBuilder.create()
						.texOffs(12, 32).addBox(-1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 2.0F)
						.texOffs(20, 32).addBox(-1.0F, -4.0F, -2.5F, 2.0F, 2.0F, 3.0F)
						.texOffs(30, 32).addBox(-1.0F, -2.0F, -2.5F, 2.0F, 2.0F, 1.0F),
				PartPose.offset(0.0F, -3.5F, 4.5F)
		);

		// Patas cortas y gruesas (3x4x3), como las del clásico. Las delanteras
		// son un pelín más anchas (3.25), más largas (6, empiezan dentro del
		// cuerpo y llegan hasta el pecho de sentado) y van más separadas, a ras
		// de los lados del cuerpo. De pie asoman 4 bajo el cuerpo.
		CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 32).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F);
		CubeListBuilder frontLeg = CubeListBuilder.create().texOffs(28, 40).addBox(-1.625F, 0.0F, -1.5F, 3.25F, 6.0F, 3.0F);
		root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-2.0F, 20.0F, 4.0F));
		root.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(2.0F, 20.0F, 4.0F));
		root.addOrReplaceChild("right_front_leg", frontLeg, PartPose.offset(-2.325F, 18.0F, -3.5F));
		root.addOrReplaceChild("left_front_leg", frontLeg, PartPose.offset(2.325F, 18.0F, -3.5F));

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

		PugRenderState pugState = state instanceof PugRenderState s ? s : null;
		boolean lying = pugState != null && pugState.lying;
		// El pecho y el culo planos solo se ven sentado.
		boolean sitting = state.isSitting && !lying;
		this.chest.visible = sitting;
		this.haunch.visible = sitting;

		if (lying) {
			this.setSplootPose();
		} else if (sitting) {
			this.setSittingPose(pugState != null && pugState.sitTall ? Sit.TALL : Sit.LOW, pugState != null ? pugState.sitLegs : 0);
		} else {
			this.rightHindLeg.xRot = Mth.cos(animationPos * 0.6662F) * 1.4F * animationSpeed;
			this.leftHindLeg.xRot = Mth.cos(animationPos * 0.6662F + (float) Math.PI) * 1.4F * animationSpeed;
			this.rightFrontLeg.xRot = Mth.cos(animationPos * 0.6662F + (float) Math.PI) * 1.4F * animationSpeed;
			this.leftFrontLeg.xRot = Mth.cos(animationPos * 0.6662F) * 1.4F * animationSpeed;
		}

		// Sacudida al salir del agua.
		this.body.zRot = state.getBodyRollAngle(-0.16F);
		this.chest.zRot = this.body.zRot;
		this.haunch.zRot = this.body.zRot;

		// Cabeza: sigue la mirada e inclina la cabeza por curiosidad.
		this.head.xRot = state.xRot * (float) (Math.PI / 180.0);
		this.head.yRot = state.yRot * (float) (Math.PI / 180.0);
		this.head.zRot = state.headRollAngle + state.getBodyRollAngle(0.0F);
	}

	/**
	 * Sentado como en el banner, el pecho erguido y las patas de delante
	 * rectas, pero con todo el culo apoyado en el suelo y las patas de atrás
	 * estiradas hacia delante, como se sientan los carlinos: las dos rectas
	 * ({@code legs} = 0) o una abierta hacia un lado (1 = la derecha,
	 * 2 = la izquierda).
	 */
	private void setSittingPose(Sit sit, int legs) {
		// El cuerpo se inclina (trasero abajo, pecho erguido) y baja hasta que
		// la esquina trasera toca el suelo; el culo plano la tapa.
		this.body.xRot = -sit.tilt;
		this.body.y += sit.bodyY;
		this.body.z -= 0.3F;
		// La cola (hija del cuerpo) se endereza para seguir apuntando arriba.
		this.tail.xRot += sit.tilt;

		// La cabeza se apoya sobre el pecho, encajada en los hombros. No sube:
		// sentado no puede quedar más alto que de pie.
		this.head.y += sit.headY;
		this.head.z += sit.headZ;
		// El cuello se inclina más para enlazar la nuca con el lomo inclinado
		// sin escalón.
		this.neck.y += sit.neckY;
		this.neck.xRot = sit.neckTilt;

		// El pecho plano llega hasta la esquina delantera del lomo.
		this.chest.y += sit.chestY;
		this.chest.z -= 0.36F;

		// Patas traseras estiradas hacia delante, tumbadas en el suelo y con
		// la planta mirando al frente.
		this.setStretchedHindLeg(this.rightHindLeg, -1.0F, legs == 1);
		this.setStretchedHindLeg(this.leftHindLeg, 1.0F, legs == 2);

		// Patas delanteras rectas, un pelo por delante del pecho plano para no
		// compartir plano con él.
		this.rightFrontLeg.z -= 1.92F;
		this.leftFrontLeg.z -= 1.92F;
	}

	/**
	 * Pata trasera de sentado, estirada en el suelo y saliendo del culo plano.
	 * Recta: hacia delante por fuera de la pata delantera y algo abierta.
	 * Abierta: girada casi del todo hacia su lado.
	 *
	 * @param side -1 para la derecha (x negativa), 1 para la izquierda
	 */
	private void setStretchedHindLeg(ModelPart leg, float side, boolean splayed) {
		leg.x = side * (splayed ? 4.2F : 4.6F);
		leg.y = 22.5F;
		leg.z = splayed ? 1.5F : -0.5F;
		leg.xRot = (float) (-Math.PI / 2.0);
		// Con yRot positivo la pata gira hacia la x negativa (la derecha).
		leg.yRot = -side * (splayed ? 1.35F : 0.2F);
	}

	/**
	 * Sploot: panza en el suelo, patas de delante estiradas hacia delante
	 * (con la cabeza apoyada encima) y las de atrás estiradas hacia atrás.
	 */
	private void setSplootPose() {
		// La panza baja hasta el suelo.
		this.body.y += 4.0F;

		// La cabeza baja hasta apoyarse sobre las patas delanteras.
		this.head.y += 4.5F;

		// Patas delanteras estiradas hacia delante, planas en el suelo y por
		// debajo de la cabeza.
		this.rightFrontLeg.xRot = (float) (-Math.PI / 2.0);
		this.rightFrontLeg.y += 4.5F;
		this.rightFrontLeg.z += 1.0F;
		this.rightFrontLeg.zRot = 0.1F;
		this.leftFrontLeg.xRot = (float) (-Math.PI / 2.0);
		this.leftFrontLeg.y += 4.5F;
		this.leftFrontLeg.z += 1.0F;
		this.leftFrontLeg.zRot = -0.1F;

		// Patas traseras estiradas hacia atrás.
		this.rightHindLeg.xRot = (float) (Math.PI / 2.0);
		this.rightHindLeg.y += 2.5F;
		this.rightHindLeg.z += 0.5F;
		this.rightHindLeg.zRot = 0.2F;
		this.leftHindLeg.xRot = (float) (Math.PI / 2.0);
		this.leftHindLeg.y += 2.5F;
		this.leftHindLeg.z += 0.5F;
		this.leftHindLeg.zRot = -0.2F;
	}
}
