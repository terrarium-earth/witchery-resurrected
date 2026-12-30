package net.msrandom.witchery.client.renderer.block

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.ItemBlockRenderTypes
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.util.FastColor
import net.msrandom.witchery.block.entity.FluidTileEntityWitchCauldron
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions

class RenderWitchCauldron(context: BlockEntityRendererProvider.Context) :
    BlockEntityRenderer<FluidTileEntityWitchCauldron> {
    override fun render(
        cauldron: FluidTileEntityWitchCauldron,
        partialTick: Float,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        packedLight: Int,
        packedOverlay: Int,
    ) {
        val level = cauldron.level!!

        val fluidStack = cauldron.tank.getFluidInTank(0)

        if (fluidStack.isEmpty) {
            return
        }

        val fluid = fluidStack.fluid
        val fluidState = fluid.defaultFluidState()
        val renderType = ItemBlockRenderTypes.getRenderLayer(fluidState)
        val clientFluid = IClientFluidTypeExtensions.of(fluid)

        val defaultColor = clientFluid.tintColor
        val worldColor = clientFluid.getTintColor(fluidState, level, cauldron.blockPos)
        val stackColor = clientFluid.getTintColor(fluidStack)

        // Pick whichever color isn't the default, otherwise mix them
        val fluidColor = if (stackColor == defaultColor) {
            worldColor
        } else if (worldColor == defaultColor) {
            stackColor
        } else {
            FastColor.ARGB32.multiply(worldColor, stackColor)
        }

        // Switch colors in a full second
        val brewColor = FastColor.ARGB32.lerp(
            ((level.gameTime - cauldron.lastColorTime + partialTick) * 0.05f).coerceAtMost(1f),
            FastColor.ARGB32.color(0xFF, cauldron.lastColor),
            FastColor.ARGB32.color(0xFF, cauldron.color),
        )

        val finalColor = if (cauldron.removeBaseColor) {
            brewColor
        } else {
            FastColor.ARGB32.lerp(cauldron.colorComponents / (cauldron.colorComponents + 1f), fluidColor, brewColor)
        }

        val red = FastColor.ARGB32.red(finalColor)
        val green = FastColor.ARGB32.green(finalColor)
        val blue = FastColor.ARGB32.blue(finalColor)
        val alpha = FastColor.ARGB32.alpha(fluidColor)

        val defaultTexture = clientFluid.stillTexture
        val worldTexture = clientFluid.getStillTexture(fluidState, level, cauldron.blockPos)
        val stackTexture = clientFluid.getStillTexture(fluidStack)

        // Pick whichever texture isn't default
        val fluidTexture = if (worldTexture == defaultTexture) {
            stackTexture
        } else {
            worldTexture
        }

        val blockAtlas = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
        val sprite = blockAtlas.apply(fluidTexture)

        val minHorizontal = 0.1875f
        val maxHorizontal = 0.8125f
        val rangeU = (sprite.u1 - sprite.u0) * minHorizontal
        val rangeV = (sprite.v1 - sprite.v0) * minHorizontal
        val buffer = bufferSource.getBuffer(renderType)
        val height = cauldron.fillPercentage * 0.75f + 0.0625f

        val light = LevelRenderer.getLightColor(level, cauldron.blockPos.above())

        val pose = poseStack.last()

        buffer
            .addVertex(pose, minHorizontal, height, maxHorizontal)
            .setColor(red, green, blue, alpha)
            .setUv(sprite.u0 + rangeU, sprite.v1 - rangeV)
            .setLight(light)
            .setNormal(0f, 1f, 0f)

        buffer
            .addVertex(pose, maxHorizontal, height, maxHorizontal)
            .setColor(red, green, blue, alpha)
            .setUv(sprite.u1 - rangeU, sprite.v1 - rangeV)
            .setLight(light)
            .setNormal(0f, 1f, 0f)

        buffer
            .addVertex(pose, maxHorizontal, height, minHorizontal)
            .setColor(red, green, blue, alpha)
            .setUv(sprite.u1 - rangeU, sprite.v0 + rangeV)
            .setLight(light)
            .setNormal(0f, 1f, 0f)

        buffer
            .addVertex(pose, minHorizontal, height, minHorizontal)
            .setColor(red, green, blue, alpha)
            .setUv(sprite.u0 + rangeU, sprite.v0 + rangeV)
            .setLight(packedLight)
            .setNormal(0f, 1f, 0f)
    }
}
