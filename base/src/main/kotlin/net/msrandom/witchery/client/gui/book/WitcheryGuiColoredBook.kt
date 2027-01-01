package net.msrandom.witchery.client.gui.book

import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.WidgetSprites
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.renderer.RenderStateShard
import net.minecraft.client.renderer.RenderType
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.client.resources.WitcheryShaderReloader
import net.msrandom.witchery.util.asComponent
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions

abstract class WitcheryGuiColoredBook(protected val stack: ItemStack, private val color: Int = 0x27263D, protected val double: Boolean = false) : Screen("".asComponent) {
    companion object {
        private val SINGLE_TEXTURE = WitcheryResurrected.identifier("textures/gui/single_book.png")
        private val SINGLE_TEXTURE_LAYER = WitcheryResurrected.identifier("textures/gui/single_book_layer.png")
        val DOUBLE_TEXTURE = WitcheryResurrected.identifier("textures/gui/double_book.png")
        private val DOUBLE_TEXTURE_LAYER = WitcheryResurrected.identifier("textures/gui/double_book_layer.png")

        private val NEXT_BUTTON = WitcheryResurrected.identifier("right_arrow")
        private val NEXT_BUTTON_HIGHLIGHTED = WitcheryResurrected.identifier("right_arrow_highlighted")

        private val BACK_BUTTON = WitcheryResurrected.identifier("left_arrow")
        private val BACK_BUTTON_HIGHLIGHTED = WitcheryResurrected.identifier("left_arrow_highlighted")

        @JvmField
        protected val NEXT_BUTTON_SPRITES = WidgetSprites(NEXT_BUTTON, NEXT_BUTTON, NEXT_BUTTON_HIGHLIGHTED)

        @JvmField
        protected val BACK_BUTTON_SPRITES = WidgetSprites(BACK_BUTTON, BACK_BUTTON, BACK_BUTTON_HIGHLIGHTED)

        @JvmField
        val TEXT_BOOKMARK = WitcheryResurrected.identifier("text_bookmark")

        @JvmField
        val HIGHLIGHTED_TEXT_BOOKMARK = WitcheryResurrected.identifier("text_bookmark_highlighted")

        @JvmField
        val HAND_DRAWN_RENDER_TYPE: RenderType = RenderType.create(
            "hand_drawn_book",
            DefaultVertexFormat.BLOCK,
            VertexFormat.Mode.QUADS,
            3 shl 18,
            true,
            false,
            RenderType.CompositeState.builder()
                .setShaderState(RenderStateShard.ShaderStateShard(WitcheryShaderReloader::handDrawnBook))
                .setTextureState(RenderStateShard.BLOCK_SHEET)
                .createCompositeState(true),
        )
    }

    protected lateinit var nextPageButton: NavigationButton
    protected lateinit var previousPageButton: NavigationButton
    protected abstract var page: Int
    protected val bookWidth = if (double) 256 else 192

    override fun renderBackground(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.renderBackground(guiGraphics, mouseX, mouseY, partialTick)

        val xStart = (width - bookWidth) / 2
        guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f)
        val texture = if (double) DOUBLE_TEXTURE else SINGLE_TEXTURE
        guiGraphics.blit(texture, xStart, 2, 0, 0, bookWidth, 192)
        val red = color ushr 16 and 0xFF
        val green = color ushr 8 and 0xFF
        val blue = color and 0xFF
        guiGraphics.setColor(red / 255f, green / 255f, blue / 255f, 1.0f)
        val layerTexture = if (double) DOUBLE_TEXTURE_LAYER else SINGLE_TEXTURE_LAYER
        guiGraphics.blit(layerTexture, xStart, 2, 0, 0, bookWidth, 192)
    }

    protected fun drawItem(guiGraphics: GuiGraphics, stack: ItemStack, x: Int, y: Int, mouseX: Int, mouseY: Int): Boolean {
        val xStart = x + (width - 192) / 2 + 36
        RenderSystem.enableBlend()
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA)
        // RenderSystem.enableRescaleNormal()
        RenderSystem.enableDepthTest()
        guiGraphics.renderFakeItem(stack, xStart, y)
        guiGraphics.renderItemDecorations(IClientItemExtensions.of(stack).getFont(stack, IClientItemExtensions.FontContext.ITEM_COUNT) ?: font, stack, xStart, y, null)

        return mouseX >= xStart && mouseY >= y && mouseX < xStart + 16 && mouseY < y + 16
    }

    protected fun draw(yStart: Int, renderWidth: Float, renderHeight: Float) = draw(58 - renderWidth.toInt() / 2, yStart, renderWidth, renderHeight)

    protected fun draw(xStart: Int, yStart: Int, renderWidth: Float, renderHeight: Float) {
        val y = yStart - 10.0f
        val x = (width - 192) / 2.0f + 36 + xStart
        val buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX)
        buffer.addVertex(x, y + renderHeight, 0f).setUv(0f, 1f)
        buffer.addVertex(x + renderWidth, y + renderHeight, 0f).setUv(1f, 1f)
        buffer.addVertex(x + renderWidth, y, 0f).setUv(1f, 0f)
        buffer.addVertex(x, y, 0f).setUv(0f, 0f)
        BufferUploader.draw(buffer.buildOrThrow())
    }

    protected inner class NavigationButton(private val target: Int, x: Int, y: Int, private val sprites: WidgetSprites) : Button(x, y, 23, 13, "".asComponent, {
        page = target
        init(minecraft, width, height)
    }, DEFAULT_NARRATION) {
        override fun renderWidget(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTicks: Float) {
            if (visible) {
                val mouseOver = mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height
                guiGraphics.blitSprite(sprites.get(true, mouseOver), x, y, 23, 13)
            }
        }
    }
}
