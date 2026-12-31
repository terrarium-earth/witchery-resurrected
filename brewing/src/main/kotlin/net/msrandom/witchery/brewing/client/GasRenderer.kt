package net.msrandom.witchery.brewing.client

import com.google.gson.JsonSyntaxException
import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.platform.TextureUtil
import com.mojang.blaze3d.shaders.Uniform
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.*
import com.mojang.math.Axis
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.PostChain
import net.minecraft.client.renderer.ShaderInstance
import net.minecraft.core.Direction
import net.msrandom.witchery.brewing.WitcheryBrewing
import net.msrandom.witchery.brewing.block.entity.TileEntityGasBrew
import net.neoforged.neoforge.client.event.RegisterShadersEvent
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper
import org.apache.logging.log4j.LogManager
import org.joml.Matrix4f
import org.joml.Vector4f
import org.lwjgl.opengl.*
import org.lwjgl.system.MemoryUtil
import java.io.IOException
import java.util.*
import kotlin.math.log
import kotlin.math.log2
import kotlin.math.pow

object GasRenderer {
    private const val DENSITY_TEXTURE_DEPTH = 256
    private const val RESOLUTION_SCALE = 8
    private val LOGGER = LogManager.getLogger()

    private var densityTextureId: Int = 0
    private var densityFramebufferId: Int = 0

    private val byteBuffer = ByteBufferBuilder(393216)
    private val vertexBuffer = VertexBuffer(VertexBuffer.Usage.DYNAMIC)
    private var bufferBuilder: BufferBuilder? = null
    private var vertexConsumer: VertexConsumer? = null

    private var densityShader: ShaderInstance? = null

    private var gasPostShader: PostChain? = null

    private val occupiedLayers = BitSet(DENSITY_TEXTURE_DEPTH)

    private var modelViewMat = Matrix4f()

    val active: Boolean
        get() = false// gasPostShader != null && densityShader != null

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

        val gasPostShaderId = WitcheryBrewing.identifier("shaders/post/gas.json")

        gasPostShader?.close()

        try {
            gasPostShader =
                PostChain(client.textureManager, event.resourceProvider, client.mainRenderTarget, gasPostShaderId).apply {
                    resize(client.window.width, client.window.height)
                }
        } catch (exception: IOException) {
            LOGGER.warn("Failed to load shader: $gasPostShaderId", exception)
            gasPostShader = null
        } catch (exception: JsonSyntaxException) {
            LOGGER.warn("Failed to load shader: $gasPostShaderId", exception)
            gasPostShader = null
        }

        if (gasPostShader != null) {
            initializeDensityTexture(client.mainRenderTarget.width, client.mainRenderTarget.height)
        }
    }

    fun reload(width: Int, height: Int) {
        if (active) {
            initializeDensityTexture(width, height)
            gasPostShader!!.resize(width, height)
        }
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
                it,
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

    private fun getBuffer(): VertexConsumer {
        if (bufferBuilder == null) {
            bufferBuilder = BufferBuilder(
                byteBuffer,
                VertexFormat.Mode.QUADS,
                DefaultVertexFormat.POSITION_COLOR,
            )
        }

        if (vertexConsumer == null) {
            vertexConsumer = object : VertexConsumerWrapper(bufferBuilder!!) {
                val nearPlane = 0.01f
                val depthScale = 64f / nearPlane

                override fun addVertex(x: Float, y: Float, z: Float): VertexConsumer {
                    val transformedPos = Vector4f(x, y, z, 1f).mul(RenderSystem.getModelViewMatrix())

                    val depth = -transformedPos.z()

                    val planeIndex = (log(depth / nearPlane, depthScale) * DENSITY_TEXTURE_DEPTH).toInt()

                    if (planeIndex >= 0) {
                        occupiedLayers.set(planeIndex)
                    }

                    return super.addVertex(x, y, z)
                }
            }
        }

        return vertexConsumer!!
    }

    fun post(partialTick: Float) {
        if (!active || occupiedLayers.isEmpty) {
            return
        }

        gasPostShader?.passes?.get(0)?.effect?.let {
            val gameRenderer = Minecraft.getInstance().gameRenderer

            it.safeGetUniform("WorldProjMat").set(Matrix4f(RenderSystem.getProjectionMatrix()))
            it.safeGetUniform("WorldModelViewMat").set(Matrix4f(modelViewMat))
            it.safeGetUniform("CameraPosition").set(gameRenderer.mainCamera.position.toVector3f())
            it.safeGetUniform("FarPlane").set(gameRenderer.depthFar)
            it.safeGetUniform("GameTime").set(RenderSystem.getShaderGameTime())

            val textureIndex = it.samplerNames.indexOf("DensityFieldSampler")

            if (textureIndex >= 0) {
                val samplerLocation = it.samplerLocations[textureIndex]

                it.apply()
                RenderSystem.activeTexture(GL13.GL_TEXTURE0 + textureIndex)
                GL11.glBindTexture(GL12.GL_TEXTURE_3D, densityTextureId)
                Uniform.uploadInteger(samplerLocation, textureIndex)
            }
        }

        gasPostShader?.process(partialTick)

        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, densityFramebufferId)

        repeat(DENSITY_TEXTURE_DEPTH) { z ->
            if (occupiedLayers.get(z)) {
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

        occupiedLayers.clear()
        Minecraft.getInstance().mainRenderTarget.bindWrite(true)
    }

    fun drawVolumes() {
        if (!active) {
            return
        }

        val densityShader = densityShader!!

        modelViewMat = RenderSystem.getModelViewMatrix()

        val meshData = bufferBuilder?.build() ?: return

        vertexBuffer.bind()
        vertexBuffer.upload(meshData)

        bufferBuilder = null
        vertexConsumer = null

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
            mainRenderTarget.viewWidth / RESOLUTION_SCALE,
            mainRenderTarget.viewHeight / RESOLUTION_SCALE,
        )

        val nearPlane = 0.01f
        val farPlane = 64f
        val depthScale = farPlane / nearPlane

        repeat(DENSITY_TEXTURE_DEPTH) { z ->
            if (!occupiedLayers.get(z)) {
                return@repeat
            }

            layerCenter?.run {
                set(nearPlane * depthScale.pow((z + 0.5f) / DENSITY_TEXTURE_DEPTH))
                upload()
            }

            GL30.glFramebufferTextureLayer(GL30.GL_DRAW_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, densityTextureId, 0, z)

            vertexBuffer.draw()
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
        if (!active) {
            return
        }

        val minecraft = Minecraft.getInstance()

        val poseStack = PoseStack()
        val cameraPosition = minecraft.gameRenderer.mainCamera.position

        minecraft.levelRenderer.iterateVisibleBlockEntities { entity ->
            if (entity !is TileEntityGasBrew) {
                return@iterateVisibleBlockEntities
            }

            val pos = entity.blockPos
            poseStack.pushPose()
            poseStack.translate(pos.x - cameraPosition.x(), pos.y - cameraPosition.y(), pos.z - cameraPosition.z())

            val color = entity.brewData?.color ?: 0xFFFFFFFF.toInt()

            fun renderFace(direction: Direction): Boolean {
                val other = entity.level!!.getBlockEntity(pos.relative(direction))

                return other !is TileEntityGasBrew || other.brewData != entity.brewData
            }

            if (renderFace(Direction.NORTH)) {
                quad(poseStack.last(), color)
            }

            if (renderFace(Direction.WEST)) {
                poseStack.pushPose()
                poseStack.translate(0f, 0f, 1f)
                poseStack.mulPose(Axis.YP.rotationDegrees(90f))
                quad(poseStack.last(), color)
                poseStack.popPose()
            }

            if (renderFace(Direction.SOUTH)) {
                poseStack.pushPose()
                poseStack.translate(1f, 0f, 1f)
                poseStack.mulPose(Axis.YP.rotationDegrees(180f))
                quad(poseStack.last(), color)
                poseStack.popPose()
            }

            if (renderFace(Direction.EAST)) {
                poseStack.pushPose()
                poseStack.translate(1f, 0f, 0f)
                poseStack.mulPose(Axis.YP.rotationDegrees(270f))
                quad(poseStack.last(), color)
                poseStack.popPose()
            }

            if (renderFace(Direction.UP)) {
                poseStack.pushPose()
                poseStack.translate(0f, 1f, 0f)
                poseStack.mulPose(Axis.XP.rotationDegrees(90f))
                quad(poseStack.last(), color)
                poseStack.popPose()
            }

            if (renderFace(Direction.DOWN)) {
                poseStack.pushPose()
                poseStack.translate(0f, 0f, 1f)
                poseStack.mulPose(Axis.XP.rotationDegrees(270f))
                quad(poseStack.last(), color)
                poseStack.popPose()
            }

            poseStack.popPose()
        }
    }

    private fun quad(pose: PoseStack.Pose, color: Int) {
        val buffer = getBuffer()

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

