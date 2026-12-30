package net.msrandom.witchery.client.renderer.entity.model

import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.entity.EntityDemon
import net.msrandom.witchery.util.asRadians

class ModelGrotesque<E : LivingEntity>(root: ModelPart) : HumanoidModel<E>(root) {
    override fun headParts() = setOf(head)
    override fun bodyParts() = emptyList<ModelPart>()

    override fun setupAnim(entity: E, animationPosition: Float, animationSpeed: Float, ageInTicks: Float, netHeadYaw: Float, headPitch: Float) {
        super.setupAnim(entity, animationPosition, animationSpeed, ageInTicks, netHeadYaw, headPitch)

        head.yRot = netHeadYaw.asRadians()
        head.xRot = headPitch.asRadians()

        if (crouching) {
            head.y *= 3f
        }
    }
}
