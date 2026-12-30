package net.msrandom.witchery.werewolves.client;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.model.ColorableAgeableListModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.msrandom.witchery.util.WitcheryUtils;
import net.msrandom.witchery.werewolves.WitcheryWerewolves;
import net.msrandom.witchery.werewolves.entity.EntityHellhound;
import org.jetbrains.annotations.NotNull;

// Made by Coda, Izen, and RebelT
public class HellhoundModel extends ColorableAgeableListModel<EntityHellhound> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(WitcheryWerewolves.identifier("hellhound"), "main");
    private final ModelPart leftFrontLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart body;
    private final ModelPart leftHindLeg;
    private final ModelPart rightHindLeg;
    private final ModelPart upperBody;
    private final ModelPart head;
    private final ModelPart realHead;
    private final ModelPart tail;
    private final ModelPart realTail;

    public HellhoundModel(ModelPart root) {
        this.leftFrontLeg = root.getChild("left_front_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.body = root.getChild("body");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.upperBody = root.getChild("upper_body");
        this.head = root.getChild("head");
        this.realHead = this.head.getChild("real_head");
        this.tail = root.getChild("tail");
        this.realTail = this.tail.getChild("real_tail");
    }

    public static void createHead(String name, @NotNull PartDefinition root, float xOffset, float yOffset, float zOffset, PartPose pose) {
        root.addOrReplaceChild(name, CubeListBuilder.create()
                .texOffs(0, 15).addBox(xOffset - 4.0F, yOffset - 1.375F, zOffset - 0.5F, 6.0F, 6.0F, 4.0F, CubeDeformation.NONE)
                .texOffs(34, 25).mirror().addBox(xOffset - 0.1F, yOffset - 3.375F, zOffset + 1.5F, 2.0F, 2.0F, 1.0F, CubeDeformation.NONE)
                .texOffs(40, 25).addBox(xOffset - 3.9F, yOffset - 3.375F, zOffset + 1.5F, 2.0F, 2.0F, 1.0F, CubeDeformation.NONE)
                .texOffs(20, 25).addBox(xOffset - 2.5F, yOffset + 1.625F, zOffset - 3.5F, 3.0F, 3.0F, 4.0F, CubeDeformation.NONE),
                pose
        );
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return ImmutableList.of(this.head);
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of(this.body, this.rightHindLeg, this.leftHindLeg, this.rightFrontLeg, this.leftFrontLeg, this.tail, this.upperBody);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition left_front_leg = partdefinition.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(20, 15).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE), PartPose.offset(-2.0F, 16.0F, -4.0F));

        PartDefinition right_front_leg = partdefinition.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(28, 15).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE), PartPose.offset(2.0F, 16.0F, -4.0F));

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.4F, -0.7F, -2.7F, 6.0F, 6.0F, 9.0F, CubeDeformation.NONE), PartPose.offset(1.4F, 11.7F, 2.2F));

        PartDefinition fur_r1 = body.addOrReplaceChild("fur_r1", CubeListBuilder.create().texOffs(0, 25).addBox(-0.5F, -4.5F, -2.5F, 1.0F, 5.0F, 5.0F, new CubeDeformation(-0.5F)), PartPose.offsetAndRotation(-0.6F, 0.3F, 0.2F, -0.166F, 0.349F, 0.503F));

        PartDefinition left_hind_leg = partdefinition.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(36, 15).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE), PartPose.offset(-1.5F, 16.0F, 7.0F));

        PartDefinition right_hind_leg = partdefinition.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(44, 15).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE), PartPose.offset(1.5F, 16.0F, 7.0F));

        PartDefinition upper_body = partdefinition.addOrReplaceChild("upper_body", CubeListBuilder.create().texOffs(30, 0).addBox(-4.2F, -1.25F, -2.0F, 8.0F, 7.0F, 6.0F, CubeDeformation.NONE), PartPose.offset(0.2F, 11.25F, -4.0F));

        PartDefinition fur_r2 = upper_body.addOrReplaceChild("fur_r2", CubeListBuilder.create().texOffs(52, 15).addBox(-0.5F, -2.5F, -2.5F, 1.0F, 5.0F, 5.0F, new CubeDeformation(-0.5F)), PartPose.offsetAndRotation(-2.8F, -1.85F, 1.0F, 0.1463F, 0.1817F, -0.5345F));

        PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(1.0F, 13.875F, -7.5F));

        createHead("real_head", head, 0f, 0f, 0f, PartPose.offset(0.0F, -2.0F, -1.4F));

        PartDefinition tail = partdefinition.addOrReplaceChild("tail", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 13.0F, 8.5F, 0.9599F, 0.0F, 0.0F));

        PartDefinition real_tail = tail.addOrReplaceChild("real_tail", CubeListBuilder.create().texOffs(12, 25).addBox(-2.0F, -4.0F, 0.0F, 2.0F, 8.0F, 2.0F, CubeDeformation.NONE), PartPose.offset(1.0F, 3.0F, -1.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

	@Override
	public void prepareMobModel(EntityHellhound entity, float limbSwing, float limbSwingAmount, float partialTick) {
		super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
		this.tail.xRot = entity.isConverting()? 2.0f : 0.59184116f;

		if (entity.getTarget() != null) {
			tail.xRot = 0f;
		} else {
			tail.xRot += 1.5f * limbSwingAmount - 0.1f;
		}

		this.rightHindLeg.xRot = Mth.cos(limbSwing * 0.6662f) * 1.4f * limbSwingAmount;
		this.rightFrontLeg.xRot = Mth.cos(limbSwing * 0.6662f + Mth.PI) * 1.4f * limbSwingAmount;
		this.leftHindLeg.xRot = Mth.cos(limbSwing * 0.6662f + Mth.PI) * 1.4f * limbSwingAmount;
		this.leftFrontLeg.xRot = Mth.cos(limbSwing * 0.6662f) * 1.4f * limbSwingAmount;
		this.realHead.zRot = entity.getShakeAngle(partialTick, 0.0f);
		this.upperBody.zRot = entity.getShakeAngle(partialTick, -0.08f);
		this.body.zRot = entity.getShakeAngle(partialTick, -0.16f);
		this.realTail.zRot = entity.getShakeAngle(partialTick, -0.2f);
	}

	@Override
    public void setupAnim(EntityHellhound entity, float limbSwing, float limbSwingAmount, float tailAngle, float netHeadYaw, float headPitch) {
		var conversionAngle = entity.isConverting() ? 0.15f : 0.0f;

		this.head.xRot = WitcheryUtils.asRadians(headPitch) + conversionAngle;
		this.head.yRot = WitcheryUtils.asRadians(netHeadYaw);
		this.tail.xRot = tailAngle;
    }
}
