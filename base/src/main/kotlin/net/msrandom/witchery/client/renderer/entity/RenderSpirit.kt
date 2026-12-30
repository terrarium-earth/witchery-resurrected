package net.msrandom.witchery.client.renderer.entity

import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.VertexFormat
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderStateShard
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.util.FastColor
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.client.resources.WitcheryShaderReloader
import net.msrandom.witchery.entity.ColoredSpiritEntity
import org.joml.Vector3f

class RenderSpirit<T>(context: EntityRendererProvider.Context) : EntityRenderer<T>(context) where T : Entity, T : ColoredSpiritEntity {
    companion object {
        private val TEXTURE = WitcheryResurrected.identifier("textures/entity/spirit.png")

        private val LIGHT_RENDER_TYPE = RenderType.create(
            "spirit",
            DefaultVertexFormat.POSITION_TEX_COLOR,
            VertexFormat.Mode.QUADS,
            1536,
            true,
            true,
            RenderType.CompositeState
                .builder()
                .setShaderState(RenderStateShard.ShaderStateShard(GameRenderer::getPositionTexColorShader))
                .setOutputState(WitcheryShaderReloader.LIGHT_SOURCES_OUTPUT)
                .setTextureState(RenderStateShard.TextureStateShard(TEXTURE, false, false))
                .setTransparencyState(RenderType.TRANSLUCENT_TRANSPARENCY)
                .setCullState(RenderType.NO_CULL)
                .setDepthTestState(RenderStateShard.NO_DEPTH_TEST)
                .createCompositeState(false)
        )

        private val SOLID_RENDER_TYPE = RenderType.create(
            "spirit",
            DefaultVertexFormat.POSITION_TEX_COLOR,
            VertexFormat.Mode.QUADS,
            1536,
            true,
            true,
            RenderType.CompositeState
                .builder()
                .setShaderState(RenderStateShard.ShaderStateShard(GameRenderer::getPositionTexColorShader))
                .setTextureState(RenderStateShard.TextureStateShard(TEXTURE, false, false))
                .setTransparencyState(RenderType.TRANSLUCENT_TRANSPARENCY)
                .setCullState(RenderType.NO_CULL)
                .createCompositeState(false)
        )
    }

    private fun drawSpirit(entity: T, yaw: Float, scale: Float, partialTick: Float, poseStack: PoseStack, bufferSource: MultiBufferSource, packedLight: Int, renderType: RenderType) {
        super.render(entity, yaw, partialTick, poseStack, bufferSource, packedLight)

        val minecraft = Minecraft.getInstance()
        val buffer = bufferSource.getBuffer(renderType)

        val red = FastColor.ARGB32.red(entity.color)
        val green = FastColor.ARGB32.green(entity.color)
        val blue = FastColor.ARGB32.blue(entity.color)

        val camera = minecraft.gameRenderer.mainCamera
        val cameraPosition: Vec3 = camera.position
        val xd = (cameraPosition.x() - Mth.lerp(partialTick.toDouble(), entity.xo, entity.x))
        val yd = (cameraPosition.y() - Mth.lerp(partialTick.toDouble(), entity.yo, entity.y))
        val zd = (cameraPosition.z() - Mth.lerp(partialTick.toDouble(), entity.zo, entity.z))

        val shift = Vec3(xd, yd, zd).normalize().scale(entity.bbWidth.toDouble())

        poseStack.pushPose()
        poseStack.translate(shift.x, shift.y + 0.09375, shift.z)
        poseStack.scale(scale * 0.125f, scale * 0.125f, scale * 0.125f)
        poseStack.mulPose(camera.rotation())

        val matrix = arrayOf(
            Vector3f(-1.0f, -1.0f, 0.0f),
            Vector3f(-1.0f, 1.0f, 0.0f),
            Vector3f(1.0f, 1.0f, 0.0f),
            Vector3f(1.0f, -1.0f, 0.0f),
        )

        buffer.addVertex(poseStack.last(), matrix[0].x(), matrix[0].y(), matrix[0].z()).setUv(0.5625f, 0.625f).setColor(red, green, blue, 255)
        buffer.addVertex(poseStack.last(), matrix[1].x(), matrix[1].y(), matrix[1].z()).setUv(0.875f, 0.625f).setColor(red, green, blue, 255)
        buffer.addVertex(poseStack.last(), matrix[2].x(), matrix[2].y(), matrix[2].z()).setUv(0.875f, 0.0f).setColor(red, green, blue, 255)
        buffer.addVertex(poseStack.last(), matrix[3].x(), matrix[3].y(), matrix[3].z()).setUv(0.5625f, 0.0f).setColor(red, green, blue, 255)

        val look = entity.getViewVector(partialTick)

        poseStack.translate(-look.x * 0.4, -look.y * 0.4, -look.z * 0.4)
        buffer.addVertex(poseStack.last(), matrix[0].x(), matrix[0].y(), matrix[0].z()).setUv(0.3125f, 0.625f).setColor(red, green, blue, 255)
        buffer.addVertex(poseStack.last(), matrix[1].x(), matrix[1].y(), matrix[1].z()).setUv(0.5625f, 0.625f).setColor(red, green, blue, 255)
        buffer.addVertex(poseStack.last(), matrix[2].x(), matrix[2].y(), matrix[2].z()).setUv(0.5625f, 0.0f).setColor(red, green, blue, 255)
        buffer.addVertex(poseStack.last(), matrix[3].x(), matrix[3].y(), matrix[3].z()).setUv(0.3125f, 0.0f).setColor(red, green, blue, 255)

        poseStack.translate(entity.deltaMovement.x * -2 - look.x * 0.2, entity.deltaMovement.y * -2 - look.y * 0.2, entity.deltaMovement.z * -2 - look.z * 0.2)
        renderLastCube(buffer, poseStack, matrix, red, green, blue)
        poseStack.translate(entity.deltaMovement.x * -2, entity.deltaMovement.y * -2, entity.deltaMovement.z * -2)
        renderLastCube(buffer, poseStack, matrix, red, green, blue)

        poseStack.popPose()
    }

    override fun render(entity: T, entityYaw: Float, partialTicks: Float, poseStack: PoseStack, buffer: MultiBufferSource, packedLight: Int) {
        drawSpirit(entity, entityYaw, 1f, partialTicks, poseStack, buffer, packedLight, LIGHT_RENDER_TYPE)
        drawSpirit(entity, entityYaw, 0.5f, partialTicks, poseStack, buffer, packedLight, SOLID_RENDER_TYPE)
    }

    private fun renderLastCube(buffer: VertexConsumer, poseStack: PoseStack, matrix: Array<Vector3f>, red: Int, green: Int, blue: Int) {
        val pose = poseStack.last()

        buffer.addVertex(pose, matrix[0].x(), matrix[0].y(), matrix[0].z()).setUv(0.0f, 0.625f).setColor(red, green, blue, 255)
        buffer.addVertex(pose, matrix[1].x(), matrix[1].y(), matrix[1].z()).setUv(0.3125f, 0.625f).setColor(red, green, blue, 255)
        buffer.addVertex(pose, matrix[2].x(), matrix[2].y(), matrix[2].z()).setUv(0.3125f, 0.0f).setColor(red, green, blue, 255)
        buffer.addVertex(pose, matrix[3].x(), matrix[3].y(), matrix[3].z()).setUv(0.0f, 0.0f).setColor(red, green, blue, 255)
    }

    override fun getTextureLocation(entity: T) = TEXTURE
}
