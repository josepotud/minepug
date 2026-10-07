package com.minepug.client.model;

import com.minepug.client.render.PugBallRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;

/**
 * Modelo 3D de la pelota lanzada: un cubo pequeño (4x4x4 píxeles) que se
 * gira mientras vuela, en vez del objeto plano en 2D.
 */
public class PugBallModel extends EntityModel<PugBallRenderState> {

	public PugBallModel(ModelPart root) {
		super(root);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		mesh.getRoot().addOrReplaceChild(
				"ball",
				CubeListBuilder.create().texOffs(0, 4).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
				PartPose.ZERO
		);
		return LayerDefinition.create(mesh, 16, 16);
	}
}
