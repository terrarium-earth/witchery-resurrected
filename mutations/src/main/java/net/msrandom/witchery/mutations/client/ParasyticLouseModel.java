package net.msrandom.witchery.mutations.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.msrandom.witchery.mutations.WitcheryMutations;
import net.msrandom.witchery.mutations.entity.EntityParasyticLouse;
import net.neoforged.neoforge.client.entity.animation.json.AnimationHolder;
import net.neoforged.neoforge.client.entity.animation.json.AnimationLoader;

public class ParasyticLouseModel extends HierarchicalModel<EntityParasyticLouse> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(WitcheryMutations.identifier("parasytic_louse"), "main");

	public static final ResourceLocation IDLE_ANIMATION_ID = WitcheryMutations.identifier("parasytic_louse/idle");
	public static final ResourceLocation WALK_ANIMATION_ID = WitcheryMutations.identifier("parasytic_louse/walk");

	private static final AnimationHolder IDLE_ANIMATION = AnimationLoader.INSTANCE.getAnimationHolder(IDLE_ANIMATION_ID);
	private static final AnimationHolder WALK_ANIMATION = AnimationLoader.INSTANCE.getAnimationHolder(WALK_ANIMATION_ID);

	public static final String LEFT_MANDIBLE = "left_mandible";
	public static final String RIGHT_ANTENNAE = "right_antennae";
	public static final String LEFT_ANTENNAE = "left_antennae";
	public static final String HEAD = "head";
	public static final String RIGHT_MANDIBLE = "right_mandible";
	public static final String BODY = "body";
	public static final String BODY_2 = "body_2";
	public static final String BODY_3 = "body_3";
	
	private final ModelPart main;

	public ParasyticLouseModel(ModelPart root) {
		super(RenderType::entityCutout);

		this.main = root.getChild("main");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition main = partdefinition.addOrReplaceChild("main", CubeListBuilder.create(), PartPose.offset(0.0F, 23.0F, 0.0F));

		PartDefinition body = main.addOrReplaceChild(BODY, CubeListBuilder.create().texOffs(0, 14).addBox(-4.0F, -5.0F, -3.5F, 8.0F, 5.0F, 7.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 1.0F, -1.5F));

		PartDefinition head = body.addOrReplaceChild(HEAD, CubeListBuilder.create().texOffs(32, 27).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 4.0F, 3.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 0.0F, -3.5F));

		PartDefinition left_mandible = head.addOrReplaceChild(LEFT_MANDIBLE, CubeListBuilder.create().texOffs(0, 39).mirror().addBox(-1.0F, -1.0F, -2.5F, 3.0F, 2.0F, 3.0F, CubeDeformation.NONE)
		.texOffs(31, 35).mirror().addBox(-1.0F, -1.0F, -6.5F, 4.0F, 2.0F, 4.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(1.5F, -1.0F, -2.5F, 0.0F, -0.2182F, 0.0F));

		PartDefinition right_mandible = head.addOrReplaceChild(RIGHT_MANDIBLE, CubeListBuilder.create().texOffs(0, 39).addBox(-2.0F, -1.0F, -2.5F, 3.0F, 2.0F, 3.0F, CubeDeformation.NONE)
		.texOffs(31, 35).addBox(-3.0F, -1.0F, -6.5F, 4.0F, 2.0F, 4.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.5F, -1.0F, -2.5F, 0.0F, 0.2182F, 0.0F));

		PartDefinition left_antennae = head.addOrReplaceChild(LEFT_ANTENNAE, CubeListBuilder.create().texOffs(40, 43).mirror().addBox(0.0F, -7.0F, -9.0F, 0.0F, 9.0F, 10.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(1.0F, -4.0F, -3.0F, -0.2182F, -0.3927F, 0.0F));

		PartDefinition right_antennae = head.addOrReplaceChild(RIGHT_ANTENNAE, CubeListBuilder.create().texOffs(40, 43).addBox(0.0F, -7.0F, -9.0F, 0.0F, 9.0F, 10.0F, CubeDeformation.NONE), PartPose.offsetAndRotation(-1.0F, -4.0F, -3.0F, -0.2182F, 0.3927F, 0.0F));

		PartDefinition body_2 = body.addOrReplaceChild(BODY_2, CubeListBuilder.create().texOffs(31, 14).addBox(-3.0F, -4.0F, 0.0F, 6.0F, 4.0F, 7.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 0.0F, 3.5F));

		PartDefinition body_3 = body_2.addOrReplaceChild(BODY_3, CubeListBuilder.create().texOffs(43, 4).addBox(-2.0F, -1.5F, 0.0F, 4.0F, 3.0F, 4.0F, CubeDeformation.NONE), PartPose.offset(0.0F, -1.5F, 7.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void setupAnim(EntityParasyticLouse entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		root().getAllParts().forEach(ModelPart::resetPose);
		animateWalk(WALK_ANIMATION, limbSwing, limbSwingAmount, 1f, 1f);
		animate(entity.idleAnimationState, IDLE_ANIMATION, ageInTicks);
	}

	@Override
	public ModelPart root() {
		return main;
	}
}
