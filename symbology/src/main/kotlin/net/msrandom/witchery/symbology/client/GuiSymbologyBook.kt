package net.msrandom.witchery.symbology.client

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
import net.msrandom.witchery.symbology.spell.SpellSymbol
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.makeDescriptionId

class GuiSymbologyBook(stack: ItemStack, hand: InteractionHand) : WitcheryGuiDynamicBook(stack, hand) {
    private val symbols = Minecraft.getInstance().level!!.registryAccess().registryOrThrow(SpellSymbol.REGISTRY)

    override val lastPage get() = symbols.size()

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.render(guiGraphics, mouseX, mouseY, partialTick)
        val xStart = width / 2 - 96
        if (page == 0) {
            val name = stack.hoverName
            val height = font.wordWrapHeight(name, 116)
            guiGraphics.drawWordWrap(font, name, xStart + 36, 34, 98, 0)
            guiGraphics.drawWordWrap(font, "${stack.descriptionId}.description".asTranslated, xStart + 36, 42 + height, 116, 0)
        } else {
            var y = 34
            val spell = symbols.byId(page - 1)!!
            SpellEffect.REGISTRY.getKey(spell.result)?.let {
                val descriptionId = makeDescriptionId("spell", it)
                val description = Component.empty().append(descriptionId.asTranslated.withStyle(ChatFormatting.UNDERLINE))
                description.append("\n\n")
                description.append(("$descriptionId.info").asTranslated)
                description.append("\n\n")
                description.append(("${WitcherySymbology.MOD_ID}.book.symbology.symbol").asTranslated.withStyle(ChatFormatting.DARK_GRAY))
                description.append("\n")
                val textOffset = font.wordWrapHeight(description, 116)
                guiGraphics.drawWordWrap(font, description, xStart + 36, y, 116, 0)
                y += textOffset
            }

            // TODO draw symbol
        }
    }
}
