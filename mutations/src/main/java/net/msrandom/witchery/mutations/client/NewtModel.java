package net.msrandom.witchery.mutations.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.msrandom.witchery.mutations.WitcheryMutations;
import net.msrandom.witchery.mutations.entity.Newt;
import net.neoforged.neoforge.client.entity.animation.json.AnimationHolder;
import net.neoforged.neoforge.client.entity.animation.json.AnimationLoader;

public class NewtModel extends HierarchicalModel<Newt> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(WitcheryMutations.identifier("newt"), "main");

	public static final String MAIN = "main";
	public static final String LEFT_ARM = "left_arm";
	public static final String LEFT_LEG = "left_leg";
	public static final String BODY = "body";
	public static final String HEAD = "head";
	public static final String TAIL = "tail";
	public static final String RIGHT_LEG = "right_leg";
	public static final String RIGHT_ARM = "right_arm";

	public static final ResourceLocation WALK_ANIMATION_ID = WitcheryMutations.identifier("newt/walk");
	public static final ResourceLocation IDLE_ANIMATION_ID = WitcheryMutations.identifier("newt/idle");

	private static final AnimationHolder WALK_ANIMATION = AnimationLoader.INSTANCE.getAnimationHolder(WALK_ANIMATION_ID);
	private static final AnimationHolder IDLE_ANIMATION = AnimationLoader.INSTANCE.getAnimationHolder(IDLE_ANIMATION_ID);

	private final ModelPart main;

	public NewtModel(ModelPart root) {
		this.main = root.getChild("main");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition main = partdefinition.addOrReplaceChild("main", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition left_arm = main.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(27, 0).addBox(-0.4F, 0.2F, -1.5F, 5.0F, 0.0F, 3.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(1.6F, -0.3F, -2.5F, 0.0F, 0.3927F, 0.0F));

		PartDefinition right_arm = main.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(27, 0).mirror().addBox(-4.6F, 0.2F, -1.5F, 5.0F, 0.0F, 3.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.6F, -0.3F, -2.5F, 0.0F, -0.3927F, 0.0F));

		PartDefinition left_leg = main.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(27, 4).addBox(-0.4F, 0.2F, -1.5F, 5.0F, 0.0F, 3.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(1.6F, -0.3F, 1.0F, 0.0F, -0.3927F, 0.0F));

		PartDefinition right_leg = main.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(27, 4).mirror().addBox(-4.6F, 0.2F, -1.5F, 5.0F, 0.0F, 3.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.6F, -0.3F, 1.0F, 0.0F, 0.3927F, 0.0F));

		PartDefinition body = main.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -3.5F, -7.0F, 5.0F, 4.0F, 8.0F, CubeDeformation.NONE), PartPose.offset(0.0F, -0.5F, 3.0F));

		PartDefinition head_rotation = body.addOrReplaceChild("head_rotation", CubeListBuilder.create(), PartPose.offset(1.0F, -3.6F, -8.0F));

		PartDefinition head = head_rotation.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 13).addBox(-3.0F, -2.0F, -6.0F, 6.0F, 4.0F, 7.0F, CubeDeformation.NONE)
		.texOffs(0, 36).addBox(1.0F, -3.0F, -5.0F, 2.0F, 1.0F, 5.0F, CubeDeformation.NONE)
		.texOffs(0, 36).mirror().addBox(-3.0F, -3.0F, -5.0F, 2.0F, 1.0F, 5.0F, CubeDeformation.NONE), PartPose.offset(-1.0F, 1.1F, 1.0F));

		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 25).addBox(-1.5F, 0.0F, 0.0F, 4.0F, 3.0F, 6.0F, CubeDeformation.NONE)
		.texOffs(21, 25).addBox(-1.0F, 0.0F, 6.0F, 3.0F, 3.0F, 5.0F, CubeDeformation.NONE), PartPose.offset(-0.5F, -2.5F, 1.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void setupAnim(Newt entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		root().getAllParts().forEach(ModelPart::resetPose);
		animateWalk(WALK_ANIMATION, limbSwing, limbSwingAmount, 2.5f, 1.5f);
		animate(entity.idleAnimationState, IDLE_ANIMATION, ageInTicks, 0.15f);
	}

	@Override
	public ModelPart root() {
		return main;
	}
}
