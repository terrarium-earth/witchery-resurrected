package net.msrandom.witchery.symbology.client

import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat
import net.msrandom.witchery.symbology.WitcherySymbology
import net.minecraft.world.item.ItemStack
import net.minecraft.world.InteractionHand
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.client.gui.book.WitcheryGuiDynamicBook
import net.msrandom.witchery.spell.SpellEffect
import net.msrandom.witchery.symbology.spell.MysticBranchDirection
import net.msrandom.witchery.symbology.spell.SpellSymbol
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.makeDescriptionId

class GuiSymbologyBook(stack: ItemStack, hand: InteractionHand) : WitcheryGuiDynamicBook(stack, hand) {
    private val symbols = Minecraft.getInstance()
        .level!!
        .registryAccess()
        .registryOrThrow(SpellSymbol.REGISTRY)
        .asSequence()
        .sortedBy { it.level }
        .filter { !it.isHidden }
        .distinctBy { it.result }
        .toList()

    override val lastPage get() = symbols.size

    override fun init() {
        super.init()

  /*      if (page > 0) {
            val spell = symbols[page - 1]

            MysticBranchClientHandler.prepareStatic(spell)
        }*/
    }

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.render(guiGraphics, mouseX, mouseY, partialTick)
        val xStart = width / 2 - 96
        if (page == 0) {
            val name = stack.hoverName
            val height = font.wordWrapHeight(name, 116)
            guiGraphics.drawWordWrap(font, name, xStart + 36, 34, 98, 0)
            guiGraphics.drawWordWrap(font, "${stack.descriptionId}.description".asTranslated, xStart + 36, 42 + height, 116, 0)
        } else {
            var y = 28
            val spell = symbols[page - 1]
            SpellEffect.REGISTRY.getKey(spell.result)?.let {
                val descriptionId = makeDescriptionId("spell", it)
                val description = Component.empty().append(descriptionId.asTranslated.withStyle(ChatFormatting.UNDERLINE))
                description.append("\n\n")
                description.append(("$descriptionId.info").asTranslated)
                description.append("\n\n")
                val textOffset = font.wordWrapHeight(description, 116)
                guiGraphics.drawWordWrap(font, description, xStart + 36, y, 116, 0)
                y += textOffset
            }

            var count = 1

            fun renderStroke(direction: MysticBranchDirection) {
                val strokeText = "spell_symbol.${WitcherySymbology.MOD_ID}.${direction.serializedName}".asTranslated

                val text = if (count != 1) {
                    strokeText.append(" (x$count)")
                } else {
                    strokeText
                }

                guiGraphics.drawString(font, text, xStart + 36, y, 0, false)
            }

            for ((index, direction) in spell.strokes.withIndex().drop(1)) {
                if (spell.strokes[index - 1] != direction) {
                    val previousStroke = spell.strokes[index - 1]

                    renderStroke(previousStroke)
                    y += 9
                    count = 1
                    continue
                }

                ++count
            }

            renderStroke(spell.strokes.last())

            /*            val buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR)
            guiGraphics.pose().pushPose()
            guiGraphics.pose().translate(xStart.toFloat(), y.toFloat(), 0.0f)
            MysticBranchClientHandler.render(buffer, guiGraphics.pose())
            guiGraphics.pose().popPose()*/
        }
    }
}
