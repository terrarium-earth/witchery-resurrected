package net.msrandom.witchery.mutations.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.msrandom.witchery.mutations.WitcheryMutations;
import net.msrandom.witchery.mutations.entity.WingedMonkey;
import net.neoforged.neoforge.client.entity.animation.json.AnimationHolder;
import net.neoforged.neoforge.client.entity.animation.json.AnimationLoader;

public class WingedMonkeyModel extends HierarchicalModel<WingedMonkey> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(WitcheryMutations.identifier("winged_monkey"), "main");
	public static final ModelLayerLocation VEST_LOCATION = new ModelLayerLocation(WitcheryMutations.identifier("winged_monkey"), "vest");
	public static final ModelLayerLocation FEZ_LOCATION = new ModelLayerLocation(WitcheryMutations.identifier("winged_monkey"), "fez");

	public static final ResourceLocation IDLE_ANIMATION_ID = WitcheryMutations.identifier("winged_monkey/idle");
	public static final ResourceLocation WALK_ANIMATION_ID = WitcheryMutations.identifier("winged_monkey/walk");
	public static final ResourceLocation FLY_ANIMATION_ID = WitcheryMutations.identifier("winged_monkey/fly");
	public static final ResourceLocation FLY_HOLDING_ANIMATION_ID = WitcheryMutations.identifier("winged_monkey/fly_holding");
	public static final ResourceLocation SIT_ANIMATION_ID = WitcheryMutations.identifier("winged_monkey/sit");

	private static final AnimationHolder IDLE_ANIMATION = AnimationLoader.INSTANCE.getAnimationHolder(IDLE_ANIMATION_ID);
	private static final AnimationHolder WALK_ANIMATION = AnimationLoader.INSTANCE.getAnimationHolder(WALK_ANIMATION_ID);
	private static final AnimationHolder FLY_ANIMATION = AnimationLoader.INSTANCE.getAnimationHolder(FLY_ANIMATION_ID);
	private static final AnimationHolder FLY_HOLDING_ANIMATION = AnimationLoader.INSTANCE.getAnimationHolder(FLY_HOLDING_ANIMATION_ID);
	private static final AnimationHolder SIT_ANIMATION = AnimationLoader.INSTANCE.getAnimationHolder(FLY_HOLDING_ANIMATION_ID);

	public static final String TAIL_1 = "tail_1";
	public static final String LEFT_WING_1 = "left_wing_1";
	public static final String LEFT_WING_2 = "left_wing_2";
	public static final String BODY = "body";
	public static final String TAIL_2 = "tail_2";
	public static final String MAIN = "main";
	public static final String RIGHT_WING_1 = "right_wing_1";
	public static final String RIGHT_WING_2 = "right_wing_2";
	public static final String LEFT_ARM = "left_arm";
	public static final String RIGHT_ARM = "right_arm";
	public static final String LEFT_LEG = "left_leg";
	public static final String RIGHT_LEG = "right_leg";
	public static final String HEAD_ANIMATION = "head_animation";
	public static final String HEAD = "head";
	public static final String BODY_2 = "body_2";

	private final ModelPart main;

	public WingedMonkeyModel(ModelPart root) {
		this.main = root.getChild(MAIN);
	}

	public static LayerDefinition createFez() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition main = partdefinition.addOrReplaceChild(MAIN, CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition body = main.addOrReplaceChild(BODY, CubeListBuilder.create(), PartPose.offset(0.0F, -5.5F, 4.0F));

		PartDefinition body_2 = body.addOrReplaceChild(BODY_2, CubeListBuilder.create(), PartPose.offset(0.0F, -2.0F, -3.0F));

		PartDefinition head_animation = body_2.addOrReplaceChild(HEAD_ANIMATION, CubeListBuilder.create(), PartPose.offset(0.0F, -4.5F, -6.0F));

		head_animation.addOrReplaceChild(HEAD, CubeListBuilder.create().texOffs(0, 103).addBox(-2.5F, -9.0F, -2.6F, 5.0F, 4.0F, 5.0F, CubeDeformation.NONE), PartPose.ZERO);

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	public static LayerDefinition createBodyLayer(CubeDeformation deformation) {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition main = partdefinition.addOrReplaceChild(MAIN, CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition body = main.addOrReplaceChild(BODY, CubeListBuilder.create(), PartPose.offset(0.0F, -5.5F, 4.0F));

		PartDefinition body_2 = body.addOrReplaceChild(BODY_2, CubeListBuilder.create(), PartPose.offset(0.0F, -2.0F, -3.0F));

		PartDefinition cube_r1 = body_2.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 30).addBox(-4.0F, -5.0F, -6.0F, 8.0F, 8.0F, 11.0F, deformation), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.5236F, 0.0F, 0.0F));

		PartDefinition tail_1 = body_2.addOrReplaceChild(TAIL_1, CubeListBuilder.create().texOffs(0, 50).addBox(-1.5F, -1.0F, -3.0F, 3.0F, 3.0F, 10.0F, deformation), PartPose.offsetAndRotation(0.0F, 0.0F, 7.0F, -0.2182F, 0.0F, 0.0F));

		PartDefinition tail_2 = tail_1.addOrReplaceChild(TAIL_2, CubeListBuilder.create().texOffs(73, 0).addBox(-0.5F, -7.0F, -0.1F, 3.0F, 9.0F, 3.0F, deformation)
		.texOffs(72, 47).addBox(-0.5F, -7.0F, -3.1F, 3.0F, 3.0F, 3.0F, deformation), PartPose.offset(-1.0F, 0.0F, 7.1F));

		PartDefinition left_wing_1 = body_2.addOrReplaceChild(LEFT_WING_1, CubeListBuilder.create().texOffs(39, 47).addBox(-1.0F, -1.5F, -2.0F, 12.0F, 3.0F, 4.0F, deformation)
		.texOffs(0, 17).addBox(-1.0F, -0.5F, 2.0F, 12.0F, 0.0F, 12.0F, deformation), PartPose.offsetAndRotation(3.0F, -4.5F, 0.0F, -0.7854F, 0.0F, -0.7854F));

		PartDefinition left_wing_2 = left_wing_1.addOrReplaceChild(LEFT_WING_2, CubeListBuilder.create().texOffs(49, 17).addBox(0.0F, 0.0F, 0.0F, 12.0F, 3.0F, 3.0F, deformation)
		.texOffs(0, 0).addBox(0.0F, 1.0F, 0.0F, 20.0F, 0.0F, 16.0F, deformation), PartPose.offsetAndRotation(11.0F, -1.5F, -2.0F, 0.0F, 0.0F, 0.7854F));

		PartDefinition head_animation = body_2.addOrReplaceChild(HEAD_ANIMATION, CubeListBuilder.create(), PartPose.offset(0.0F, -4.5F, -6.0F));

		PartDefinition head = head_animation.addOrReplaceChild(
			HEAD,
			CubeListBuilder.create()
				.texOffs(69, 55).addBox(-3.5F, -1.0F, -6.0F, 7.0F, 4.0F, 2.0F, deformation)
				.texOffs(39, 30).addBox(-4.5F, -5.0F, -4.0F, 9.0F, 8.0F, 8.0F, deformation)
				.texOffs(0, 77).addBox(-3.5F, -7.0F, -3.0F, 7.0F, 2.0F, 3.0F, deformation)
				.texOffs(74, 24).addBox(4.5F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F, deformation)
				.texOffs(74, 32).addBox(-6.5F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F, deformation),
			PartPose.ZERO
		);

		PartDefinition right_wing_1 = body_2.addOrReplaceChild(RIGHT_WING_1, CubeListBuilder.create().texOffs(39, 47).mirror().addBox(-11.0F, -1.5F, -2.0F, 12.0F, 3.0F, 4.0F, deformation)
		.texOffs(0, 17).mirror().addBox(-11.0F, -0.5F, 2.0F, 12.0F, 0.0F, 12.0F, deformation), PartPose.offsetAndRotation(-3.0F, -4.5F, 0.0F, -0.7854F, 0.0F, 0.7854F));

		PartDefinition right_wing_2 = right_wing_1.addOrReplaceChild(RIGHT_WING_2, CubeListBuilder.create().texOffs(49, 17).mirror().addBox(-12.0F, 0.0F, 0.0F, 12.0F, 3.0F, 3.0F, deformation)
		.texOffs(0, 0).mirror().addBox(-20.0F, 1.0F, 0.0F, 20.0F, 0.0F, 16.0F, deformation), PartPose.offsetAndRotation(-11.0F, -1.5F, -2.0F, 0.0F, 0.0F, -0.7854F));

		PartDefinition left_arm = body.addOrReplaceChild(LEFT_ARM, CubeListBuilder.create().texOffs(0, 64).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 8.0F, 4.0F, deformation), PartPose.offset(3.0F, -1.5F, -7.0F));

		PartDefinition right_arm = body.addOrReplaceChild(RIGHT_ARM, CubeListBuilder.create().texOffs(59, 67).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 8.0F, 4.0F, deformation), PartPose.offset(-3.0F, -1.5F, -7.0F));

		PartDefinition left_leg = main.addOrReplaceChild(LEFT_LEG, CubeListBuilder.create().texOffs(27, 55).addBox(-2.0F, -1.25F, -2.5F, 4.0F, 5.0F, 6.0F, deformation)
		.texOffs(17, 67).addBox(-2.0F, 3.75F, -3.5F, 4.0F, 2.0F, 6.0F, deformation), PartPose.offset(3.0F, -5.75F, 4.5F));

		PartDefinition right_leg = main.addOrReplaceChild(RIGHT_LEG, CubeListBuilder.create().texOffs(48, 55).addBox(-2.0F, -1.25F, -2.5F, 4.0F, 5.0F, 6.0F, deformation)
		.texOffs(38, 67).addBox(-2.0F, 3.75F, -3.5F, 4.0F, 2.0F, 6.0F, deformation), PartPose.offset(-3.0F, -5.75F, 4.5F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	@Override
	public void setupAnim(WingedMonkey entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		root().getAllParts().forEach(ModelPart::resetPose);

		if (!entity.isFlying()) {
			if (entity.isInSittingPose()) {
				animateWalk(SIT_ANIMATION, limbSwing, limbSwingAmount, 1f, 1f);
			} else {
				animateWalk(WALK_ANIMATION, limbSwing, limbSwingAmount, 2.25f, 2f);
			}
		}

		if (!entity.getPassengers().isEmpty()) {
			animate(entity.flyAnimationState, FLY_HOLDING_ANIMATION, ageInTicks, 0.6f);
		} else {
			animate(entity.flyAnimationState, FLY_ANIMATION, ageInTicks, 0.6f);
		}

		animate(entity.idleAnimationState, IDLE_ANIMATION, ageInTicks, 0.15f);
	}

	@Override
	public ModelPart root() {
		return main;
	}
}
