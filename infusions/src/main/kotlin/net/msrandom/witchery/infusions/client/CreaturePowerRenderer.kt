package net.msrandom.witchery.infusions.client

import net.msrandom.witchery.infusions.WitcheryInfusions
import com.mojang.blaze3d.pipeline.TextureTarget
import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.platform.Lighting
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.*
import com.mojang.math.Axis
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.LightTexture
import net.minecraft.util.Mth
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.HumanoidArm
import net.minecraft.world.entity.LivingEntity
import net.msrandom.witchery.client.resources.WitcheryShaderReloader
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.infusions.entity.InfusionsDataExtensions
import net.neoforged.neoforge.client.ClientHooks
import org.joml.Matrix4f
import java.util.*
import kotlin.jvm.optionals.getOrNull
import kotlin.math.max

object CreaturePowerRenderer {
    val LAYER_ID = WitcheryInfusions.identifier("creature_power")

    private val entityBuffers = Int2ObjectOpenHashMap<TextureTarget>()
    private val renderEntities = hashMapOf<EntityType<*>, LivingEntity?>()

    fun render(guiGraphics: GuiGraphics, deltaTracker: DeltaTracker) {
        val client = Minecraft.getInstance()

        if (client.player == null || client.options.hideGui || client.player!!.isSpectator) {
            return
        }

        val player = client.player!!

        val data = InfusionsDataExtensions.CREATURE_POWER[player].getOrNull() ?: return

        val power = data.power

        val entity = renderEntities.computeIfAbsent(data.entityType) {
            it.create(Minecraft.getInstance().level!!) as? LivingEntity
        } ?: return

        val box = entity.boundingBoxForCulling
        val entityWidth = max(box.maxX - box.minX, box.maxZ - box.minZ).toFloat() + (power?.extraRenderWidth ?: 0f)
        val entityHeight = (box.maxY - box.minY).toFloat() + (power?.extraRenderHeight ?: 0f) + 1f

        val maxSize = 75f
        val aspectRatio = entityWidth / entityHeight

        val guiWidth: Float
        val guiHeight: Float

        if (entityHeight > entityWidth) {
            guiWidth = maxSize * aspectRatio
            guiHeight = maxSize
        } else {
            guiWidth = maxSize
            guiHeight = maxSize / aspectRatio
        }

        val x = if (player.mainArm == HumanoidArm.RIGHT) {
            10.0f
        } else {
            guiGraphics.guiWidth() - guiWidth - 10.0f
        }

        val y = guiGraphics.guiHeight() - guiHeight - 10f

        val renderDispatcher = Minecraft.getInstance().entityRenderDispatcher

        // Render with max possible gui scale to make sure the quality is as best as it can be
        val targetWidth = guiWidth * 12
        val targetHeight = guiHeight * 12

        val sizeId = Objects.hash(entityWidth, entityHeight)

        val framebufferWidth = Mth.ceil(targetWidth)
        val framebufferHeight = Mth.ceil(targetHeight)

        var target = entityBuffers.computeIfAbsent(sizeId) {
            TextureTarget(
                framebufferWidth,
                framebufferHeight,
                true,
                Minecraft.ON_OSX,
            )
        }

        if (target.width != framebufferWidth || target.height != framebufferHeight) {
            val iterator = entityBuffers.iterator()

            while (iterator.hasNext()) {
                iterator.next().value.destroyBuffers()
                iterator.remove()
            }

            target = TextureTarget(framebufferWidth, framebufferHeight, true, Minecraft.ON_OSX)
            entityBuffers[sizeId] = target
        }

        target.setClearColor(0f, 0f, 0f, 0f)
        target.clear(Minecraft.ON_OSX)
        target.bindWrite(true)

        val oldProjMatrix = RenderSystem.getProjectionMatrix()
        val oldVertexSorting = RenderSystem.getVertexSorting()

        val angle = if (player.mainArm == HumanoidArm.RIGHT) {
            15
        } else {
            -15
        }

        // ++entity.tickCount
        entity.yBodyRot = 180.0F + angle
        entity.yRot = 180.0F + angle * 3f
        entity.yHeadRot = entity.yRot
        entity.yHeadRotO = entity.yRot

        val entityPoseStack = PoseStack()

        val scale = if ((targetWidth / targetHeight) >= aspectRatio) {
            (targetHeight / entityHeight)
        } else {
            (targetWidth / entityWidth)
        } * 0.8f

        entityPoseStack.translate(
            targetWidth / 2.0,
            targetHeight / 2.0 + (entityHeight * scale) / 2.0,
            50.0
        )

        entityPoseStack.scale(scale, scale, -scale)

        entityPoseStack.mulPose(Axis.ZP.rotationDegrees(180f))

        Lighting.setupForEntityInInventory()

        renderDispatcher.setRenderShadow(false)

        val matrix4f = Matrix4f().setOrtho(
            0.0F,
            targetWidth,
            targetHeight,
            0.0F,
            1000.0F,
            ClientHooks.getGuiFarPlane(),
        )

        RenderSystem.setProjectionMatrix(matrix4f, VertexSorting.ORTHOGRAPHIC_Z)

        RenderSystem.runAsFancy {
            renderDispatcher.render(
                entity,
                0.0,
                0.0,
                0.0,
                0.0f,
                1.0f,
                entityPoseStack,
                guiGraphics.bufferSource(),
                LightTexture.FULL_BRIGHT,
            )
        }

        guiGraphics.flush()
        renderDispatcher.setRenderShadow(true)
        Lighting.setupFor3DItems()

        RenderSystem.setProjectionMatrix(oldProjMatrix, oldVertexSorting)

        RenderSystem.enableBlend()
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA)
        Minecraft.getInstance().mainRenderTarget.bindWrite(true)
        RenderSystem.setShaderTexture(0, target.colorTextureId)
        RenderSystem.setShader(WitcheryShaderReloader::creatureSacrificeShader)
        WitcheryShaderReloader.creatureSacrificeShader.safeGetUniform("Charges").set(data.charges / 20f)

        val tesselator = Tesselator.getInstance()
        val buffer = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX)

        val matrix = guiGraphics.pose().last().pose()

        buffer.addVertex(matrix, x, y, 1000f).setUv(1f, 1f)
        buffer.addVertex(matrix, x, y + guiHeight, 1000f).setUv(1f, 0f)
        buffer.addVertex(matrix, x + guiWidth, y + guiHeight, 1000f).setUv(0f, 0f)
        buffer.addVertex(matrix, x + guiWidth, y, 1000f).setUv(0f, 1f)

        BufferUploader.drawWithShader(buffer.buildOrThrow())
        RenderSystem.disableBlend()
        RenderSystem.defaultBlendFunc()
    }
}
