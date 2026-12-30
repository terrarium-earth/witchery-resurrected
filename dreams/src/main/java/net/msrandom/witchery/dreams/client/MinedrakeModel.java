package net.msrandom.witchery.dreams.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.msrandom.witchery.dreams.WitcheryDreams;
import net.msrandom.witchery.dreams.entity.EntityMinedrake;
import net.neoforged.neoforge.client.entity.animation.json.AnimationHolder;
import net.neoforged.neoforge.client.entity.animation.json.AnimationLoader;

public class MinedrakeModel extends HierarchicalModel<EntityMinedrake> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(WitcheryDreams.identifier("minedrake"), "main");

	public static final String LEFT_LEG = "left_leg";
	public static final String RIGHT_LEG = "right_leg";
	public static final String BODY = "body";
	public static final String BODY_2 = "body_2";

	public static final ResourceLocation WALK_ANIMATION_ID = WitcheryDreams.identifier("minedrake/walk");
	public static final ResourceLocation IDLE_ANIMATION_ID = WitcheryDreams.identifier("minedrake/idle");

	private static final AnimationHolder WALK_ANIMATION = AnimationLoader.INSTANCE.getAnimationHolder(WALK_ANIMATION_ID);
	private static final AnimationHolder IDLE_ANIMATION = AnimationLoader.INSTANCE.getAnimationHolder(IDLE_ANIMATION_ID);

	private final ModelPart main;

	public MinedrakeModel(ModelPart root) {
		this.main = root.getChild("main");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition main = partdefinition.addOrReplaceChild("main", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition body = main.addOrReplaceChild(BODY, CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 5.0F, 6.0F, CubeDeformation.NONE), PartPose.offset(0.0F, -1.0F, 0.0F));

		PartDefinition body_2 = body.addOrReplaceChild(BODY_2, CubeListBuilder.create().texOffs(0, 12).addBox(-5.0F, -11.0F, 0.0F, 10.0F, 11.0F, 0.0F, CubeDeformation.NONE), PartPose.offset(0.0F, -5.0F, 0.0F));

		PartDefinition cube_r1 = body_2.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 12).mirror().addBox(-5.0F, -5.5F, 0.0F, 10.0F, 11.0F, 0.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, -5.5F, 0.0F, 0.0F, 1.5708F, 0.0F));

		PartDefinition right_leg = main.addOrReplaceChild(RIGHT_LEG, CubeListBuilder.create().texOffs(21, 12).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 1.0F, 2.0F, CubeDeformation.NONE), PartPose.offset(-1.5F, -1.0F, 0.0F));

		PartDefinition left_leg = main.addOrReplaceChild(LEFT_LEG, CubeListBuilder.create().texOffs(21, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 1.0F, 2.0F, CubeDeformation.NONE), PartPose.offset(1.5F, -1.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 32, 32);
	}

	@Override
	public void setupAnim(EntityMinedrake entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		root().getAllParts().forEach(ModelPart::resetPose);
		animateWalk(WALK_ANIMATION, limbSwing, limbSwingAmount, 1f, 1f);
		animate(entity.idleAnimationState, IDLE_ANIMATION, ageInTicks);
	}

	@Override
	public ModelPart root() {
		return main;
	}
}
