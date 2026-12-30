package net.msrandom.witchery.client.gui.book

import com.mojang.math.Axis
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.renderer.LightTexture
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.client.resources.model.BakedModel
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.IdMapper
import net.minecraft.core.RegistryAccess
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.RandomSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.BlockCircleGlyph
import net.msrandom.witchery.ritual.SmallRitual
import net.msrandom.witchery.client.sendToServer
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.network.book.PacketSyncCircleMagicBook
import net.msrandom.witchery.network.book.RitualPage
import net.msrandom.witchery.rite.Rite
import net.msrandom.witchery.rite.RitualCircle
import net.msrandom.witchery.util.*
import net.neoforged.neoforge.client.model.data.ModelData
import java.util.*
import kotlin.collections.component1
import kotlin.collections.component2

class GuiCircleMagicBook(stack: ItemStack, hand: InteractionHand) : WitcheryGuiDynamicBook(stack, hand, true) {
    companion object {
        private val OTHER_RITUALS = WitcheryResurrected.identifier("rite_groups/other_rituals")

        private val BOOKMARK_BUTTON = WitcheryResurrected.identifier("bookmark")
        private val BOOKMARK_BUTTON_HIGHLIGHTED = WitcheryResurrected.identifier("bookmark_highlighted")

        private var byGroup: Iterable<Pair<ResourceLocation, List<Holder<Rite>>>> = emptyList()
        private var RITES = IdMapper<Holder<Rite>>(43)

        fun reload(registryAccess: RegistryAccess) {
            RITES = IdMapper(64)
            byGroup = Iterable(Rite.sortRites(registryAccess).groupBy { it.value().group }.mapValues { it.value }
                .asSequence().map { (key, value) -> key to value }::iterator)

            for ((_, rites) in byGroup) {
                for (rite in rites) {
                    if (!rite.value().hidden) {
                        RITES.add(rite)
                    }
                }
            }
        }
    }

    private val openTime = System.currentTimeMillis().toInt()
    private var time = 0f
    override val lastPage = RITES.size() + SmallRitual.REGISTRY.count() + 1

    private val registry
        get() = minecraft!!.level!!.registryAccess().registryOrThrow(Rite.REGISTRY)

    override fun init() {
        super.init()
        val i = (width - 192) / 2
        var y = 20
        for ((group, rites) in byGroup) {
            if (!rites.all { it.value().hidden }) {
                addRenderableWidget(JumpButton(i + 214, y, RITES.getId(rites[0]), ResourceLocation.fromNamespaceAndPath(group.namespace, "rite_groups/${group.path}")))
                y += 15
            }
        }

        addRenderableWidget(JumpButton(i + 214, y, RITES.size(), null))
    }

    // TODO (release) render lines separately to allow more control over rendering
    private fun Holder<Rite>.getDescription(time: Float): Component {
        val riteId = key!!.location()

        var description = "".asComponent.append(
            value().nameKey.format(
                riteId,
                value(),
                false
            ).asTranslated.withStyle(ChatFormatting.UNDERLINE)
        )
            .append("\n\n")
            .append(value().descriptionKey.format(riteId, value(), true).asTranslated)
            .append("\n\n")

        for (sacrifice in value().sacrifices) {
            for (component in sacrifice.getDescription(time)) {
                description = description.append(component).append("\n")
            }
        }

        return description
    }

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.render(guiGraphics, mouseX, mouseY, partialTick)
        time += partialTick
        val xStart = (width - 256) / 2
        if (page == 0) {
            val name = stack.hoverName
            val height = font.wordWrapHeight(name.string, 98)
            guiGraphics.drawWordWrap(font, name, xStart + 20, 18, 98, 0)

            guiGraphics.drawWordWrap(
                font, translationComponent(stack.descriptionId + ".description", "\n"), xStart + 20, 27 + height, 98, 0
            )

            guiGraphics.drawWordWrap(
                font, translationComponent(stack.descriptionId + ".chalks", "\n"), xStart + 142, 127, 98, 0
            )

            drawCircle(guiGraphics, RitualCircle.ritualBig(WitcheryBlocks.GLYPH_RITUAL), false)
            drawCircle(guiGraphics, RitualCircle.ritualMedium(WitcheryBlocks.GLYPH_RITUAL), false)
            drawCircle(guiGraphics, RitualCircle.ritualSmall(WitcheryBlocks.GLYPH_RITUAL), true)
        } else if (page > RITES.size()) {
            val relativePage = page - RITES.size() - 1
            if (relativePage == 0) {
                guiGraphics.drawWordWrap(font, translationComponent(stack.descriptionId + ".other_rituals", "\n"), xStart + 20, 18, 98, 0)
            } else {
                SmallRitual.REGISTRY.byId(relativePage - 1)?.let { ritual ->
                    val circle = ritual.circle
                    drawCircle(guiGraphics, circle, false)
                    val radius = circle.size * 2 + 3
                    val formatting = (circle.glyph as? BlockCircleGlyph)?.textFormatting ?: ChatFormatting.GRAY

                    val radiusText = radius.toString()

                    val circleText = radiusText.asComponent.append("x").append(radiusText).withStyle(formatting)
                    val textWidth = font.width(circleText)
                    guiGraphics.drawString(font, circleText, xStart + 192 - textWidth / 2, 127, 0)
                    val id = SmallRitual.REGISTRY.getKey(ritual)
                    if (id != null) {
                        val descriptionId = "small_ritual." + id.namespace + "." + id.path

                        var text = "".asComponent.append(descriptionId.asTranslated.withStyle(ChatFormatting.UNDERLINE))
                            .append("\n\n")
                            .append(translationComponent("${descriptionId}.description", "\n"))
                            .append("\n\n> ")

                        var started = false

                        for (item in ritual.items) {
                            if (started) {
                                text = text.append(" ").append(OR_TRANSLATION_KEY.asTranslated.withStyle(ChatFormatting.BOLD)).append(" ")
                            }

                            text = text.append(item().description)

                            started = true
                        }

                        guiGraphics.drawWordWrap(
                            font,
                            text,
                            xStart + 20,
                            18,
                            98,
                            0
                        )
                    }
                }
            }
        } else {
            val rite = RITES.byId(page - 1)!!

            val circlesText = if (rite.value().circles.isEmpty()) {
                (stack.descriptionId + ".any_circles").asTranslated
            } else {
                var component: MutableComponent = "".asComponent

                for ((index, circle) in rite.value().circles.withIndex()) {
                    val formatting = (circle.glyph as? BlockCircleGlyph)?.textFormatting ?: ChatFormatting.GRAY
                    drawCircle(guiGraphics, circle, index == 0)
                    val radius = (circle.size * 2 + 3).toString()
                    component = component.append(radius.asComponent.append("x").append(radius).withStyle(formatting))
                    if (index != rite.value().circles.lastIndex) {
                        component = component.append(", ")
                    }
                }

                component
            }

            guiGraphics.drawWordWrap(font, rite.getDescription(time), xStart + 20, 18, 98, 0)
            val textWidth = font.width(circlesText)
            if (textWidth < 90) {
                guiGraphics.drawString(font, circlesText, xStart + 192 - textWidth / 2, 127, 0)
            } else {
                guiGraphics.drawWordWrap(font, circlesText, xStart + 142, 127, 98, 0)
            }
        }
    }

    private fun drawCircle(guiGraphics: GuiGraphics, circle: RitualCircle, withHeart: Boolean) {
        val y = 70.0
        val x = (width - 256) / 2.0 + 185

        val poseStack = guiGraphics.pose()
        val bufferSource = Minecraft.getInstance().renderBuffers().bufferSource()

        guiGraphics.setColor(1f, 1f, 1f, 1f)
        poseStack.pushPose()
        poseStack.translate(x, y, 0.0)
        poseStack.scale(6f, 6f, 6f)
        poseStack.translate(0.0, 0.0, 0.0625)
        poseStack.mulPose(Axis.XN.rotationDegrees(90f))

        val state = WitcheryBlocks.HEART_GLYPH.defaultBlockState()
        val minecraft = Minecraft.getInstance()
        val dispatcher = minecraft.blockRenderer

        val light = LightTexture.FULL_BRIGHT

        if (withHeart) {
            val model: BakedModel = dispatcher.getBlockModel(state)

            for (renderType in model.getRenderTypes(state, RandomSource.create(page * 42L), ModelData.EMPTY)) {
                dispatcher.modelRenderer
                    .renderModel(
                        poseStack.last(),
                        bufferSource.getBuffer(renderType),
                        state,
                        model,
                        1f,
                        1f,
                        1f,
                        light,
                        OverlayTexture.NO_OVERLAY,
                        ModelData.EMPTY,
                        renderType,
                    )
            }
        }

        findCircleBlocks(BlockPos.ZERO, circle.size) {
            poseStack.pushPose()
            poseStack.translate(it.x.toDouble(), 0.0, it.z.toDouble())

            val states = circle.glyph.stateDefinition.possibleStates
            val random = RandomSource.create(BlockPos.asLong(it.x * 2, page xor openTime, it.z * 2))
            val state = states[random.nextInt(states.size)]

            val model: BakedModel = dispatcher.getBlockModel(state)
            val color: Int = minecraft.blockColors.getColor(state, null, null, 0)

            val red = (color shr 16 and 0xFF).toFloat() / 255.0f
            val blue = (color shr 8 and 0xFF).toFloat() / 255.0f
            val green = (color and 0xFF).toFloat() / 255.0f

            for (renderType in model.getRenderTypes(state, random, ModelData.EMPTY)) {
                dispatcher.modelRenderer
                    .renderModel(
                        poseStack.last(),
                        bufferSource.getBuffer(renderType),
                        state,
                        model,
                        red,
                        blue,
                        green,
                        light,
                        OverlayTexture.NO_OVERLAY,
                        ModelData.EMPTY,
                        renderType,
                    )
            }

            poseStack.popPose()
            true
        }

        bufferSource.endBatch()

        poseStack.popPose()
    }

    override fun removed() {
        if (page == RITES.size() + 1) {
            ++page
        }

        val page = when {
            page == 0 -> null
            page <= RITES.size() -> RitualPage.left(RITES.byIdOrThrow(page - 1))
            page > RITES.size() -> RitualPage.right(SmallRitual.REGISTRY.byIdOrThrow(page - RITES.size() - 2))
            else -> null
        }

        sendToServer(PacketSyncCircleMagicBook(hand, Optional.ofNullable(page)))
    }

    override fun getPage(stack: ItemStack): Int {
        val page = stack.get(WitcheryComponents.ritualPage) ?: return 0

        return page.map({
            RITES.getId(it) + 1
        }, {
            RITES.size() + SmallRitual.REGISTRY.getId(it) + 2
        })
    }

    private inner class JumpButton(x: Int, y: Int, val nextPage: Int, val texture: ResourceLocation?) :
        Button(x, y, 16, 8, "".asComponent, {
            page = nextPage + 1
            init(minecraft, width, height)
        }, DEFAULT_NARRATION) {

        override fun renderWidget(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
            if (visible) {
                val mouseOver = mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height
                guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f)

                val bookmarkTexture: ResourceLocation
                val offset: Int

                if (mouseOver) {
                    bookmarkTexture = BOOKMARK_BUTTON_HIGHLIGHTED
                    offset = 1
                } else {
                    bookmarkTexture = BOOKMARK_BUTTON
                    offset = 0
                }

                guiGraphics.blitSprite(bookmarkTexture, x, y, 12 + offset * 2, 8)
                guiGraphics.blitSprite(texture ?: OTHER_RITUALS, x + offset, y, 8, 8)
            }
        }
    }
}
