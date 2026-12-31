package net.msrandom.witchery.brewing.client

import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.platform.TextureUtil
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.*
import com.mojang.math.Axis
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.ShaderInstance
import net.msrandom.witchery.brewing.WitcheryBrewing
import net.msrandom.witchery.brewing.block.entity.TileEntityGasBrew
import net.neoforged.neoforge.client.event.RegisterShadersEvent
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper
import org.joml.Vector4f
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL12
import org.lwjgl.opengl.GL30
import org.lwjgl.opengl.GL32
import org.lwjgl.system.MemoryUtil
import java.util.*
import kotlin.math.log
import kotlin.math.log2
import kotlin.math.pow

object GasRenderer {
    private const val DENSITY_TEXTURE_DEPTH = 256
    private const val RESOLUTION_SCALE = 8

    var densityTextureId: Int = 0
    private var densityFramebufferId: Int = 0

    private val trianglesByteBuffer = ByteBufferBuilder(393216)

    private val triangleVertexBuffer = VertexBuffer(VertexBuffer.Usage.DYNAMIC)

    private var triangleBufferBuilder: BufferBuilder? = null

    private lateinit var densityShader: ShaderInstance

    private val occupiedPlanes = BitSet(DENSITY_TEXTURE_DEPTH)

    fun loadShaders(client: Minecraft, event: RegisterShadersEvent) {
        event.registerShader(
            ShaderInstance(
                event.resourceProvider,
                WitcheryBrewing.identifier("gas_density_field"),
                DefaultVertexFormat.POSITION_COLOR,
            ),
        ) {
            densityShader = it
        }

        reload(client.mainRenderTarget.width, client.mainRenderTarget.height)
    }

    fun reload(width: Int, height: Int) {
        initializeDensityTexture(width, height)
    }

    private fun initializeDensityTexture(width: Int, height: Int) {
        if (densityFramebufferId > 0) {
            GlStateManager._glDeleteFramebuffers(densityFramebufferId)
        }

        if (densityTextureId > 0) {
            GlStateManager._deleteTexture(densityTextureId)
        }

        densityTextureId = TextureUtil.generateTextureId()
        densityFramebufferId = GlStateManager.glGenFramebuffers()

        GL11.glBindTexture(GL12.GL_TEXTURE_3D, densityTextureId)

        GlStateManager._texParameter(GL12.GL_TEXTURE_3D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR)
        GlStateManager._texParameter(GL12.GL_TEXTURE_3D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR_MIPMAP_LINEAR)

        GlStateManager._texParameter(GL12.GL_TEXTURE_3D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE)
        GlStateManager._texParameter(GL12.GL_TEXTURE_3D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE)
        GlStateManager._texParameter(GL12.GL_TEXTURE_3D, GL12.GL_TEXTURE_WRAP_R, GL12.GL_CLAMP_TO_EDGE)
        GlStateManager._texParameter(GL12.GL_TEXTURE_3D, GL12.GL_TEXTURE_MAX_LEVEL, 6)

        val resolutionOffset = log2(RESOLUTION_SCALE.toFloat()).toInt()

        repeat(6) {
            val scale = 1 shl (resolutionOffset + it)
            val depthScale = 1 shl it

            GL12.glTexImage3D(
                GL12.GL_TEXTURE_3D,
                it,
                GL30.GL_RGBA16F,
                width / scale,
                height / scale,
                DENSITY_TEXTURE_DEPTH / depthScale,
                0,
                GL11.GL_RGBA,
                GL30.GL_HALF_FLOAT,
                MemoryUtil.NULL,
            )
        }

        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, densityFramebufferId)

        repeat(DENSITY_TEXTURE_DEPTH) {
            GL30.glFramebufferTexture3D(
                GL30.GL_FRAMEBUFFER,
                GL30.GL_COLOR_ATTACHMENT0,
                GL12.GL_TEXTURE_3D,
                densityTextureId,
                0,
                it
            )
        }

        GL11.glDrawBuffer(GL30.GL_COLOR_ATTACHMENT0)

        RenderSystem.clearColor(0f, 0f, 0f, 0f)

        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, densityFramebufferId)

        repeat(DENSITY_TEXTURE_DEPTH) { z ->
            GL30.glFramebufferTextureLayer(
                GL30.GL_DRAW_FRAMEBUFFER,
                GL30.GL_COLOR_ATTACHMENT0,
                densityTextureId,
                0,
                z
            )

            RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT, Minecraft.ON_OSX)
        }
    }

    fun clear() {
        if (occupiedPlanes.isEmpty) {
            return
        }

        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, densityFramebufferId)

        repeat(DENSITY_TEXTURE_DEPTH) { z ->
            if (occupiedPlanes.get(z)) {
                GL30.glFramebufferTextureLayer(
                    GL30.GL_DRAW_FRAMEBUFFER,
                    GL30.GL_COLOR_ATTACHMENT0,
                    densityTextureId,
                    0,
                    z
                )

                RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT, Minecraft.ON_OSX)
            }
        }

        occupiedPlanes.clear()
    }

    fun drawVolumes() {
        val meshData = triangleBufferBuilder?.build() ?: return

        triangleVertexBuffer.bind()
        triangleVertexBuffer.upload(meshData)

        triangleBufferBuilder = null

        val mainRenderTarget = Minecraft.getInstance().mainRenderTarget

        GL11.glEnable(GL32.GL_DEPTH_CLAMP)
        RenderSystem.disableCull()
        RenderSystem.disableDepthTest()
        RenderSystem.enableBlend()
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE)

        val layerCenter = densityShader.getUniform("LayerCenter")

        densityShader.MODEL_VIEW_MATRIX?.set(RenderSystem.getModelViewMatrix())
        densityShader.PROJECTION_MATRIX?.set(RenderSystem.getProjectionMatrix())

        densityShader.apply()

        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, densityFramebufferId)

        RenderSystem.viewport(
            0,
            0,
            mainRenderTarget.width / RESOLUTION_SCALE,
            mainRenderTarget.height / RESOLUTION_SCALE
        )

        val nearPlane = 0.01f
        val farPlane = Minecraft.getInstance().gameRenderer.depthFar
        val depthScale = farPlane / nearPlane

        repeat(DENSITY_TEXTURE_DEPTH) { z ->
            if (!occupiedPlanes.get(z)) {
                return@repeat
            }

            layerCenter?.run {
                set(nearPlane * depthScale.pow((z + 0.5f) / DENSITY_TEXTURE_DEPTH))
                upload()
            }

            GL30.glFramebufferTextureLayer(GL30.GL_DRAW_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, densityTextureId, 0, z)

            triangleVertexBuffer.draw()
        }

        densityShader.clear()

        GL11.glBindTexture(GL12.GL_TEXTURE_3D, densityTextureId)
        GL30.glGenerateMipmap(GL12.GL_TEXTURE_3D)

        GL11.glDisable(GL32.GL_DEPTH_CLAMP)
        RenderSystem.enableDepthTest()
        RenderSystem.disableBlend()
        RenderSystem.enableCull()

        GL11.glBindTexture(GL12.GL_TEXTURE_3D, 0)
        RenderSystem.glBindVertexArray(0)

        mainRenderTarget.bindWrite(true)
    }

    fun buildVolumes() {
        val minecraft = Minecraft.getInstance()

        val poseStack = PoseStack()
        val cameraPosition = minecraft.gameRenderer.mainCamera.position
        val nearPlane = 0.01f
        val farPlane = Minecraft.getInstance().gameRenderer.depthFar
        val depthScale = farPlane / nearPlane

        minecraft.levelRenderer.iterateVisibleBlockEntities { entity ->
            if (entity !is TileEntityGasBrew) {
                return@iterateVisibleBlockEntities
            }

            val pos = entity.blockPos
            poseStack.pushPose()
            poseStack.translate(pos.x - cameraPosition.x(), pos.y - cameraPosition.y(), pos.z - cameraPosition.z())

            val color = entity.brewData?.color ?: 0xFFFFFFFF.toInt()

            val builder = triangleBufferBuilder ?: BufferBuilder(
                trianglesByteBuffer,
                VertexFormat.Mode.QUADS,
                DefaultVertexFormat.POSITION_COLOR
            )

            val consumer = object : VertexConsumerWrapper(builder) {
                override fun addVertex(x: Float, y: Float, z: Float): VertexConsumer {
                    val transformedPos = Vector4f(x, y, z, 1f).mul(RenderSystem.getModelViewMatrix())

                    val depth = -transformedPos.z()

                    val planeIndex = (log(depth / nearPlane, depthScale) * DENSITY_TEXTURE_DEPTH).toInt()

                    if (planeIndex >= 0) {
                        occupiedPlanes.set(planeIndex)
                    }

                    return super.addVertex(x, y, z)
                }
            }

            quad(consumer, poseStack.last(), color)

            poseStack.pushPose()
            poseStack.translate(0f, 0f, 1f)
            poseStack.mulPose(Axis.YP.rotationDegrees(90f))
            quad(consumer, poseStack.last(), color)
            poseStack.popPose()

            poseStack.pushPose()
            poseStack.translate(1f, 0f, 1f)
            poseStack.mulPose(Axis.YP.rotationDegrees(180f))
            quad(consumer, poseStack.last(), color)
            poseStack.popPose()

            poseStack.pushPose()
            poseStack.translate(1f, 0f, 0f)
            poseStack.mulPose(Axis.YP.rotationDegrees(270f))
            quad(consumer, poseStack.last(), color)
            poseStack.popPose()

            poseStack.pushPose()
            poseStack.translate(0f, 1f, 0f)
            poseStack.mulPose(Axis.XP.rotationDegrees(90f))
            quad(consumer, poseStack.last(), color)
            poseStack.popPose()

            poseStack.pushPose()
            poseStack.translate(0f, 0f, 1f)
            poseStack.mulPose(Axis.XP.rotationDegrees(270f))
            quad(consumer, poseStack.last(), color)
            poseStack.popPose()

            poseStack.popPose()

            triangleBufferBuilder = builder
        }
    }

    private fun quad(buffer: VertexConsumer, pose: PoseStack.Pose, color: Int) {
        val x1 = 0f
        val x2 = 1f
        val y1 = 0f
        val y2 = 1f

        val blitOffset = 0f

        buffer
            .addVertex(pose, x1, y1, blitOffset)
            .setColor(color)

        buffer
            .addVertex(pose, x1, y2, blitOffset)
            .setColor(color)

        buffer
            .addVertex(pose, x2, y2, blitOffset)
            .setColor(color)

        buffer
            .addVertex(pose, x2, y1, blitOffset)
            .setColor(color)
    }
}
