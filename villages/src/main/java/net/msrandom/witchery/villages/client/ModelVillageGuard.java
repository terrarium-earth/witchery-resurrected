package net.msrandom.witchery.villages.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.CrossbowItem;
import net.msrandom.witchery.villages.WitcheryVillages;
import net.msrandom.witchery.villages.entity.EntityVillageGuard;

public class ModelVillageGuard extends HumanoidModel<EntityVillageGuard> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(WitcheryVillages.identifier("guard"), "main");
	public static final ModelLayerLocation OUTER_ARMOR = new ModelLayerLocation(WitcheryVillages.identifier("guard"), "outer_armor");
	public static final ModelLayerLocation INNER_ARMOR = new ModelLayerLocation(WitcheryVillages.identifier("guard"), "inner_armor");

	public ModelVillageGuard(ModelPart root) {
		super(root);
	}

	public static LayerDefinition createLayer() {
		var mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0f);
		var root = mesh.getRoot();
		PartDefinition head = root.getChild("head");

		head.addOrReplaceChild(
			"nose",
				CubeListBuilder.create()
						.texOffs(24, 0)
						.addBox(-1f, -1f, -6f, 2, 4, 2),
				PartPose.offset(0f, -2f, 0f)
		);

		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void prepareMobModel(EntityVillageGuard entity, float limbSwing, float limbSwingAmount, float partialTick) {
		super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
		this.rightArmPose = HumanoidModel.ArmPose.EMPTY;
		this.leftArmPose = HumanoidModel.ArmPose.EMPTY;

		ArmPose pose;
		if (entity.isChargingCrossbow()) {
			pose = ArmPose.CROSSBOW_CHARGE;
		} else if (entity.hasTarget() && entity.isHolding((is) -> is.getItem() instanceof CrossbowItem)) {
			pose = ArmPose.CROSSBOW_HOLD;
		} else {
			pose = ArmPose.EMPTY;
		}

		if (entity.getMainArm() == HumanoidArm.RIGHT) {
			this.rightArmPose = pose;
		} else {
			this.leftArmPose = pose;
		}
	}

	@Override
	public void setupAnim(EntityVillageGuard entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

		 this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662f) * 1.4f * limbSwingAmount * 0.5f;
		 this.leftLeg.xRot = Mth.cos(limbSwing * 0.6662f + (float) Math.PI) * 1.4f * limbSwingAmount * 0.5f; this.rightLeg.yRot = 0.0f;
		 this.leftLeg.yRot = 0.0f;
	}
}
