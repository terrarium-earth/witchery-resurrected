package net.msrandom.witchery.werewolves.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.msrandom.witchery.werewolves.WitcheryWerewolves;
import net.msrandom.witchery.werewolves.entity.EntityWolfman;

public class WolfmanModel extends HumanoidModel<EntityWolfman> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(WitcheryWerewolves.identifier("wolfman"), "main");
    private final ModelPart tail;

    public WolfmanModel(ModelPart root) {
        super(root);
        this.tail = this.body.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -6.0F, -7.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(30, 8).addBox(-4.0F, 2.0F, -7.0F, 8.0F, 4.0F, 8.0F)
                .texOffs(82, 0).addBox(-4.0F, -6.0F, 1.0F, 8.0F, 8.0F, 4.0F)
                .texOffs(30, 0).addBox(-2.0F, -2.0F, -11.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(68, 4).addBox(-2.0F, 2.0F, -11.0F, 4.0F, 1.0F, 0.0F), PartPose.offset(0.0F, -1.8889F, -5.5225F));

        PartDefinition right_ear_r1 = head.addOrReplaceChild("right_ear_r1", CubeListBuilder.create()
                .texOffs(32, 8).addBox(-1.0F, -4.0F, 0.0F, 2.0F, 5.0F, 0.0F)
                .texOffs(32, 8).mirror().addBox(5.0F, -4.0F, 0.0F, 2.0F, 5.0F, 0.0F), PartPose.offsetAndRotation(-3.0F, -6.0F, -3.95F, -0.3927F, 0.0F, 0.0F));

        PartDefinition right_ear_r2 = head.addOrReplaceChild("right_ear_r2", CubeListBuilder.create()
                .texOffs(25, 1).addBox(-1.0F, -4.0F, 0.0F, 2.0F, 5.0F, 0.0F)
                .texOffs(25, 1).mirror().addBox(5.0F, -4.0F, 0.0F, 2.0F, 5.0F, 0.0F), PartPose.offsetAndRotation(-3.0F, -6.0F, -4.0F, -0.3927F, 0.0F, 0.0F));

        PartDefinition top_fluff_r1 = head.addOrReplaceChild("top_fluff_r1", CubeListBuilder.create().texOffs(65, 7).addBox(-4.0F, -2.0F, 0.0F, 8.0F, 2.0F, 0.0F), PartPose.offsetAndRotation(0.0F, -6.0F, -7.0F, -0.7854F, 0.0F, 0.0F));

        PartDefinition right_fluff_r1 = head.addOrReplaceChild("right_fluff_r1", CubeListBuilder.create().texOffs(55, 1).addBox(-4.0F, -4.5F, 0.0F, 4.0F, 9.0F, 0.0F), PartPose.offsetAndRotation(-4.0F, -1.5F, -7.0F, 0.0F, 0.7854F, 0.0F));

        PartDefinition left_fluff_r1 = head.addOrReplaceChild("left_fluff_r1", CubeListBuilder.create().texOffs(55, 1).mirror().addBox(0.0F, -4.5F, 0.0F, 4.0F, 9.0F, 0.0F), PartPose.offsetAndRotation(4.0F, -1.5F, -7.0F, 0.0F, -0.7854F, 0.0F));

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-5.5F, 0.0F, -3.0F, 11.0F, 10.0F, 8.0F)
                .texOffs(0, 75).addBox(-5.5F, 10.0F, -3.0F, 11.0F, 3.0F, 8.0F)
                .texOffs(0, 34).addBox(-5.0F, 10.0F, -3.0F, 10.0F, 7.0F, 6.0F)
                .texOffs(26, 56).addBox(-5.0F, 17.0F, -3.0F, 10.0F, 3.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -4.0631F, -4.2262F, 0.4363F, 0.0F, 0.0F));

        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 17.0F, 3.0F, -0.1745F, 0.0F, 0.0F));

        PartDefinition tail_r1 = tail.addOrReplaceChild("tail_r1", CubeListBuilder.create().texOffs(47, 46).addBox(-1.5F, 12.2734F, -1.5251F, 3.0F, 4.0F, 3.0F)
                .texOffs(20, 47).addBox(-1.5F, 0.2734F, -1.5251F, 3.0F, 12.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -2.0F, -1.85F, 0.3927F, 0.0F, 0.0F));

        PartDefinition hat = partdefinition.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(38, 22).mirror().addBox(0.0F, -1.0F, -2.5F, 4.0F, 19.0F, 5.0F)
                .texOffs(59, 28).mirror().addBox(1.0F, 18.0F, 2.5F, 3.0F, 3.0F, 0.0F)
                .texOffs(59, 28).mirror().addBox(1.0F, 18.0F, -2.5F, 3.0F, 3.0F, 0.0F)
                .texOffs(58, 32).mirror().addBox(1.0F, 18.0F, -1.0F, 3.0F, 4.0F, 2.0F)
                .texOffs(42, 65).mirror(false).addBox(4.0F, 1.0F, -0.5F, 4.0F, 16.0F, 0.0F), PartPose.offset(5.5F, -2.2505F, -3.3809F));

        PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 47).addBox(-2.5F, 0.0F, -3.0F, 5.0F, 9.0F, 5.0F)
                .texOffs(0, 61).addBox(-2.5F, 6.0F, 2.0F, 5.0F, 9.0F, 5.0F), PartPose.offsetAndRotation(-3.0F, 10.4378F, 2.5357F, -0.6109F, 0.0F, 0.0F));

        PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(38, 22).addBox(-4.0F, -1.0F, -2.5F, 4.0F, 19.0F, 5.0F)
                .texOffs(58, 32).addBox(-4.0F, 18.0F, -1.0F, 3.0F, 4.0F, 2.0F)
                .texOffs(59, 28).addBox(-4.0F, 18.0F, -2.5F, 3.0F, 3.0F, 0.0F)
                .texOffs(59, 28).addBox(-4.0F, 18.0F, 2.5F, 3.0F, 3.0F, 0.0F)
                .texOffs(42, 65).mirror().addBox(-8.0F, 1.0F, -0.5F, 4.0F, 16.0F, 0.0F), PartPose.offsetAndRotation(-5.5F, -2.2505F, -3.3809F, 0.0F, 0.0F, 0.0F));

        PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 47).mirror().addBox(-2.5F, 0.0F, -3.0F, 5.0F, 9.0F, 5.0F)
                .texOffs(0, 61).mirror().addBox(-2.5F, 6.0F, 2.0F, 5.0F, 9.0F, 5.0F), PartPose.offsetAndRotation(3.0F, 10.4378F, 2.5357F, -0.6109F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(EntityWolfman entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        var wasRiding = riding;

        riding = entity.isSitting();
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        riding = wasRiding;

        body.xRot += 0.4363F;
        leftLeg.xRot -= 0.6109F;
        rightLeg.xRot -= 0.6109F;

        body.y -= 4.0631F;
        head.y -= 1.8889F;

        this.rightLeg.z += 2.5357F;
        this.leftLeg.z += 2.5357F;
        this.rightLeg.y -= 12f-10.4378F;
        this.leftLeg.y -= 12f-10.4378F;
        this.leftArm.y -= 4.2505F;
        this.rightArm.y -= 4.2505F;
        this.leftArm.z -= 3.3809F;
        this.rightArm.z -= 3.3809F;

        tail.xRot = -0.1745F;

        if (limbSwingAmount > 0.1) {
            tail.xRot += limbSwingAmount - 0.1f;
            tail.zRot = Mth.cos(limbSwing * 0.09f) * 0.25f + 0.05f;
        } else {
            tail.zRot = Mth.cos(limbSwing * 0.09f) * 0.15f + 0.05f;
        }
    }
}
