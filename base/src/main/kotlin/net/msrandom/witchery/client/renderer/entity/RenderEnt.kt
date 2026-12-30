package net.msrandom.witchery.client.renderer.entity

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.client.renderer.entity.layers.RenderLayer
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.RandomSource
import net.msrandom.witchery.block.wood.WitcheryWoodType
import net.msrandom.witchery.client.WitcheryModelLayers
import net.msrandom.witchery.client.renderer.entity.model.ModelEnt
import net.msrandom.witchery.entity.EntityEnt
import net.msrandom.witchery.util.lerp
import net.neoforged.neoforge.client.model.data.ModelData
import kotlin.math.abs
import kotlin.math.floor

class RenderEnt(context: EntityRendererProvider.Context) : MobRenderer<EntityEnt, ModelEnt>(
    context,
    ModelEnt(context.bakeLayer(WitcheryModelLayers.ENT)),
    0.5f,
) {
    init {
        addLayer(LeavesLayer(this))
    }

    override fun render(
        entity: EntityEnt,
        entityYaw: Float,
        partialTicks: Float,
        poseStack: PoseStack,
        buffer: MultiBufferSource,
        packedLight: Int
    ) {
        if (entity.isScreaming) {
            model.leftLeg.visible = true
            model.rightLeg.visible = true
            model.leftArm.visible = true
            model.rightArm.visible = true

            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight)

            shadowRadius = 0.5f
        } else {
            model.leftLeg.visible = false
            model.rightLeg.visible = false
            model.leftArm.visible = false
            model.rightArm.visible = false

            val pitch0 = entity.xRotO
            val pitch = entity.xRot
            val headYaw0 = entity.yHeadRotO
            val headYaw = entity.yHeadRot
            val yawOffset0 = entity.yBodyRotO
            val yawOffset = entity.yBodyRot
            entity.xRotO = 0f
            entity.xRot = 0f
            entity.yHeadRotO = 0f
            entity.yHeadRot = 0f
            entity.yBodyRotO = 0f
            entity.yBodyRot = 0f

            // Force to block boundary
            // TODO do this in tick logic instead
            val entityX = lerp(entity.xo, entity.x, partialTicks)
            val entityY = lerp(entity.yo, entity.y, partialTicks)
            val entityZ = lerp(entity.zo, entity.z, partialTicks)
            poseStack.translate(-entityX + floor(entityX) + 0.5, -entityY + floor(entityY), -entityZ + floor(entityZ) + 0.5)

            super.render(entity, 0f, partialTicks, poseStack, buffer, packedLight)
            entity.xRotO = pitch0
            entity.xRot = pitch
            entity.yHeadRotO = headYaw0
            entity.yHeadRot = headYaw
            entity.yBodyRotO = yawOffset0
            entity.yBodyRot = yawOffset

            shadowRadius = 0f
        }
    }

    override fun setupRotations(
        entity: EntityEnt,
        poseStack: PoseStack,
        ageInTicks: Float,
        yaw: Float,
        partialTicks: Float,
        scale: Float,
    ) {
        super.setupRotations(entity, poseStack, ageInTicks, yaw, partialTicks, scale)

        if (entity.isScreaming && entity.walkAnimation.speed() >= 0.01) {
            val f = entity.walkAnimation.position(partialTicks) + 6.0f
            val walkSway = (abs(f % 13 - 6.5f) - 3.25f) / 3.25f
            poseStack.mulPose(Axis.ZP.rotationDegrees(walkSway * 6.5f))
        }
    }

    override fun getTextureLocation(entity: EntityEnt) = if (entity.isScreaming) {
        SCREAMING_TEXTURES.computeIfAbsent(entity.woodType) { woodType: WitcheryWoodType? ->
            val id = WitcheryWoodType.KEY_MAPPER.inverse()[woodType]
            if (id == null) MissingTextureAtlasSprite.getLocation() else ResourceLocation.fromNamespaceAndPath(
                id.namespace,
                "textures/entity/ent/" + id.path + "_screaming.png"
            )
        }
    } else {
        IDLE_TEXTURES.computeIfAbsent(entity.woodType) { woodType: WitcheryWoodType? ->
            val id = WitcheryWoodType.KEY_MAPPER.inverse()[woodType]
            if (id == null) MissingTextureAtlasSprite.getLocation() else ResourceLocation.fromNamespaceAndPath(
                id.namespace,
                "textures/entity/ent/" + id.path + "_idle.png"
            )
        }
    }

    companion object {
        private val IDLE_TEXTURES = hashMapOf<WitcheryWoodType, ResourceLocation>()
        private val SCREAMING_TEXTURES = hashMapOf<WitcheryWoodType, ResourceLocation>()
    }

    private class LeavesLayer(renderer: RenderEnt) : RenderLayer<EntityEnt, ModelEnt>(renderer) {
        val positions = Array(68) {
            when {
                it >= 59 -> {
                    val index = it - 59
                    BlockPos(index % 3 - 1, 3, index / 3 - 1)
                }

                it >= 34 -> {
                    val index = it - 34
                    BlockPos(index % 5 - 2, 2, index / 5 - 2)
                }

                it >= 9 -> {
                    val index = it - 9
                    BlockPos(index % 5 - 2, 1, index / 5 - 2)
                }

                else -> {
                    BlockPos(it % 3 - 1, 0, it / 3 - 1)
                }
            }
        }

        override fun render(
            poseStack: PoseStack,
            buffer: MultiBufferSource,
            packedLight: Int,
            entity: EntityEnt,
            animationPosition: Float,
            animationSpeed: Float,
            partialTicks: Float,
            ageInTicks: Float,
            netHeadYaw: Float,
            headPitch: Float
        ) {
            poseStack.pushPose()
            val pos = entity.blockPosition()
            if (entity.isScreaming) {
                poseStack.translate(-0.5, 0.0, -0.5)
            } else {
                poseStack.translate(-0.5, 0.4375, -0.5)
            }

            val dispatcher = Minecraft.getInstance().blockRenderer
            val randomSource = RandomSource.create(entity.id * 4096L)

            for (position in positions) {
                val leafPos = pos.offset(position.x, position.y + 4, position.z)

                val state = entity.woodType.randomLeafGetter.getState(randomSource, leafPos)
                val model = dispatcher.getBlockModel(state)

                val seed = state.getSeed(position.offset(entity.id, 0, 4096))

                poseStack.pushPose()
                poseStack.translate(-position.x.toDouble(), -position.y - 4.0, -position.z.toDouble())

                for (renderType in model.getRenderTypes(state, RandomSource.create(seed), ModelData.EMPTY)) {
                    dispatcher.modelRenderer.tesselateWithoutAO(
                        entity.level(),
                        model,
                        state,
                        leafPos,
                        poseStack,
                        buffer.getBuffer(renderType),
                        false,
                        randomSource,
                        seed,
                        packedLight,
                        ModelData.EMPTY,
                        renderType,
                    )
                }

                poseStack.popPose()
            }

            poseStack.popPose()
        }
    }
}
