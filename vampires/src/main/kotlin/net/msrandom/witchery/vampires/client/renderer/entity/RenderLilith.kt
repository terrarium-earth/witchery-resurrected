package net.msrandom.witchery.vampires.client.renderer.entity

import net.msrandom.witchery.vampires.WitcheryVampires
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.client.renderer.entity.EntityRenderDispatcher
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.resources.ResourceLocation
import net.msrandom.witchery.vampires.client.model.ModelLilith
import net.msrandom.witchery.vampires.client.model.ModelLilith.Human
import net.msrandom.witchery.vampires.client.model.ModelLilith.Naga
import net.msrandom.witchery.vampires.entity.EntityLilith

class RenderLilith(context: EntityRendererProvider.Context) :
    MobRenderer<EntityLilith, ModelLilith>(context, Naga(context.bakeLayer(Naga.LAYER_LOCATION)), 0.5f) {
    companion object {
        private val NAGA_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(WitcheryVampires.MOD_ID, "textures/entity/lilith/naga.png")
        private val HUMAN_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(WitcheryVampires.MOD_ID, "textures/entity/lilith/human.png")
    }

    private val nagaModel = model
    private val humanModel = Human(context.bakeLayer(Human.LAYER_LOCATION))

    override fun render(
        entity: EntityLilith,
        entityYaw: Float,
        partialTicks: Float,
        poseStack: PoseStack,
        buffer: MultiBufferSource,
        packedLight: Int
    ) {
        model = if (entity.isFriendly) {
            humanModel
        } else {
            nagaModel
        }

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight)
    }

    override fun getTextureLocation(entity: EntityLilith): ResourceLocation = if (entity.isFriendly) {
        HUMAN_TEXTURE
    } else {
        NAGA_TEXTURE
    }
}
