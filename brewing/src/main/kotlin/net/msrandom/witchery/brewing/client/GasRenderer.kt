package net.msrandom.witchery.brewing.client

import com.github.quickhull3d.QuickHull3D
import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.platform.TextureUtil
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.ByteBufferBuilder
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.VertexBuffer
import com.mojang.blaze3d.vertex.VertexFormat
import it.unimi.dsi.fastutil.doubles.DoubleArrayList
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.ShaderInstance
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.BlockAndTintGetter
import net.msrandom.witchery.brewing.WitcheryBrewing
import net.msrandom.witchery.brewing.block.entity.BrewingTileEntities
import net.msrandom.witchery.brewing.block.entity.TileEntityGasBrew
import net.neoforged.neoforge.client.event.RegisterShadersEvent
import org.joml.Vector4f
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL12
import org.lwjgl.opengl.GL30
import org.lwjgl.opengl.GL32
import org.lwjgl.system.MemoryUtil
import java.util.Arrays
import java.util.BitSet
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

    private val quickhull = QuickHull3D().apply {
        explicitDistanceTolerance = 0.0
    }

    private val occupiedPlanes = BitSet(DENSITY_TEXTURE_DEPTH)

    private fun connects(
        getter: BlockAndTintGetter,
        pos: BlockPos,
        otherPos: BlockPos,
        direction: Direction?,
        otherEntity: TileEntityGasBrew?,
    ): Boolean {
        if (otherEntity != null) {
            val brew = BrewingTileEntities.gasBrew.getBlockEntity(getter, pos)?.brewData

            return brew == otherEntity.brewData
        }

        val otherState = getter.getBlockState(otherPos)

        return if (direction == null) {
            otherState.isSolid
        } else {
            otherState.isFaceSturdy(getter, otherPos, direction.opposite)
        }
    }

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
            GL30.glFramebufferTexture3D(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL12.GL_TEXTURE_3D, densityTextureId, 0, it)
        }

        GL11.glDrawBuffer(GL30.GL_COLOR_ATTACHMENT0)

        RenderSystem.clearColor(0f, 0f, 0f, 0f)
        RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT, Minecraft.ON_OSX)
    }

    fun clear() {
        if (occupiedPlanes.isEmpty) {
            return
        }

        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, densityFramebufferId)

        repeat(DENSITY_TEXTURE_DEPTH) { z ->
            if (occupiedPlanes.get(z)) {
                GL30.glFramebufferTextureLayer(GL30.GL_DRAW_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, densityTextureId, 0, z)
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
        RenderSystem.viewport(0, 0, mainRenderTarget.width / RESOLUTION_SCALE, mainRenderTarget.height / RESOLUTION_SCALE)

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

        val profiler = minecraft.profiler
        profiler.push("triangulate_gas_brew_density_fields")

        val cameraPos = minecraft.gameRenderer.mainCamera.position
        val visited = hashSetOf<BlockPos>()
        val points = DoubleArrayList()
        val modelViewMatrix = RenderSystem.getModelViewMatrix()
        val nearPlane = 0.01f
        val farPlane = Minecraft.getInstance().gameRenderer.depthFar
        val depthScale = farPlane / nearPlane

        minecraft.levelRenderer.iterateVisibleBlockEntities { entity ->
            if (entity !is TileEntityGasBrew) {
                return@iterateVisibleBlockEntities
            }

            val pos = entity.blockPos

            if (pos in visited) {
                return@iterateVisibleBlockEntities
            }

            val level = entity.level!!

            visited.add(pos)

            fun visitNeighbors(start: BlockPos) {
                points.add(start.x - cameraPos.x + 0.5)
                points.add(start.y - cameraPos.y + 0.5)
                points.add(start.z - cameraPos.z + 0.5)

                for (x in -1..1) {
                    for (y in -1..1) {
                        for (z in -1..1) {
                            if (x == 0 && y == 0 && z == 0) {
                                continue
                            }

                            val direction = Direction.fromDelta(x, y, z)
                            val otherPos = start.offset(x, y, z)

                            if (otherPos in visited) {
                                continue
                            }

                            val blockEntity = BrewingTileEntities.gasBrew.getBlockEntity(level, otherPos)

                            if (!connects(level, start, otherPos, direction, blockEntity)) {
                                continue
                            }

                            visited.add(otherPos)

                            points.add(start.x - cameraPos.x + x * 0.5 + 0.5)
                            points.add(start.y - cameraPos.y + y * 0.5 + 0.5)
                            points.add(start.z - cameraPos.z + z * 0.5 + 0.5)

                            if (blockEntity != null) {
                                visitNeighbors(otherPos)
                            }
                        }
                    }
                }
            }

            visitNeighbors(pos)

            val color = entity.brewData?.color ?: 0xFFFFFFFF.toInt()

            if (points.size < 12) {
                if (points.size < 9) {
                    points.clear()
                    return@iterateVisibleBlockEntities
                }

                val builder = triangleBufferBuilder ?: BufferBuilder(trianglesByteBuffer, VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR)

                for (i in 0..<3) {
                    val offset = i * 3

                    val x = points.getDouble(offset).toFloat()
                    val y = points.getDouble(offset + 1).toFloat()
                    val z = points.getDouble(offset + 2).toFloat()

                    val depth = -(Vector4f(x, y, z, 1f).mul(modelViewMatrix).z())

                    val planeIndex = (log(depth / nearPlane, depthScale) * DENSITY_TEXTURE_DEPTH).toInt()

                    if (planeIndex >= 0) {
                        occupiedPlanes.set(planeIndex)
                    }

                    builder.addVertex(x, y, z).setColor(color)
                }

                points.clear()
                triangleBufferBuilder = builder

                return@iterateVisibleBlockEntities
            }

            quickhull.build(points.elements(), points.size / 3)
            points.size(quickhull.numVertices * 3)

            Arrays.fill(points.elements(), 0, points.size, 0.0)

            quickhull.triangulate()
            quickhull.getVertices(points.elements())

            val builder = triangleBufferBuilder ?: BufferBuilder(trianglesByteBuffer, VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR)

            val faces = quickhull.faces

            for (face in faces) {
                for (index in face) {
                    val offset = index * 3

                    val x = points.getDouble(offset).toFloat()
                    val y = points.getDouble(offset + 1).toFloat()
                    val z = points.getDouble(offset + 2).toFloat()

                    val depth = -(Vector4f(x, y, z, 1f).mul(modelViewMatrix).z())

                    val planeIndex = (log(depth / nearPlane, depthScale) * DENSITY_TEXTURE_DEPTH).toInt()

                    if (planeIndex >= 0) {
                        occupiedPlanes.set(planeIndex)
                    }

                    builder.addVertex(x, y, z).setColor(color)
                }
            }

            points.clear()
            triangleBufferBuilder = builder
        }

        profiler.pop()
    }
}
