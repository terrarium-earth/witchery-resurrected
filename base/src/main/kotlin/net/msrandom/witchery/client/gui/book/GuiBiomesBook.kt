package net.msrandom.witchery.client.gui.book

import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.tags.BiomeTags
import net.minecraft.tags.TagKey
import net.minecraft.world.InteractionHand
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.biome.Biome
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.client.sendToServer
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.network.book.PacketSyncBiomesBook
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.makeDescriptionId
import net.msrandom.witchery.util.translationComponent
import net.neoforged.neoforge.common.Tags
import java.util.Comparator
import kotlin.collections.iterator
import kotlin.jvm.optionals.getOrNull

class GuiBiomesBook(stack: ItemStack, private val hand: InteractionHand) : WitcheryGuiColoredBook(stack, 0x522E10) {
    private val biomes = mutableListOf<Holder<Biome>>()
    private val typePages = Object2IntLinkedOpenHashMap<TagKey<Biome>>()
    private val biomePages = Object2IntLinkedOpenHashMap<Holder<Biome>>()

    init {
        var i = 0
        for (tag in arrayOf(
            BiomeTags.IS_BEACH,
            BiomeTags.IS_FOREST,
            BiomeTags.IS_BADLANDS,
            BiomeTags.IS_MOUNTAIN,
            Tags.Biomes.IS_PLAINS,
            BiomeTags.IS_SAVANNA,
            Tags.Biomes.IS_SANDY,
            Tags.Biomes.IS_SNOWY,
            Tags.Biomes.IS_SWAMP,
            BiomeTags.IS_RIVER,
            BiomeTags.IS_OCEAN,
            Tags.Biomes.IS_CAVE,
        )) {
            if (i >= 999) {
                break
            }

            val biomeRegistry = Minecraft.getInstance().level!!.registryAccess().registryOrThrow(Registries.BIOME)

            typePages[tag] = i
            for (biome in biomeRegistry.getTag(tag).getOrNull()?.sortedWith(Comparator.comparingInt { biomeRegistry.getId(it.key!!) }) ?: emptyList()) {
                if (biome !in biomePages) {
                    biomePages[biome] = i++
                    biomes.add(biome)
                }
            }
        }
    }

    override var page = biomePages.getInt(stack.get(WitcheryComponents.biome))

    override fun init() {
        super.init()
        clearWidgets()

        val x = (width - 192) / 2
        nextPageButton = NavigationButton(page + 1, x + 120, 156, NEXT_BUTTON_SPRITES).apply { visible = page < biomes.lastIndex }
        previousPageButton = NavigationButton(page - 1, x + 38, 156, BACK_BUTTON_SPRITES).apply { visible = page > 0 }

        var i = 0

        for ((type, _) in typePages) {
            addRenderableWidget(
                Bookmark(
                    x + 160,
                    12 * i + 10,
                    type,
                    Tags.getTagTranslationKey(type).asTranslated,
                )
            )

            ++i
        }

        addRenderableWidget(nextPageButton)
        addRenderableWidget(previousPageButton)
    }

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.render(guiGraphics, mouseX, mouseY, partialTick)
        val holder = biomes[page]
        val biome = holder.value()
        val k = (width - 192) / 2
        val pageIndicator = translationComponent("book.pageIndicator", page + 1, biomes.size)
        val i = font.width(pageIndicator)

        guiGraphics.drawString(font, pageIndicator, k - i + if (double) 208 else 148, 18, 0, false)

        var height = 34
        guiGraphics.drawString(font, makeDescriptionId("biome", holder.key?.location()).asTranslated, k + 36, 34, 0, false)

        height += font.lineHeight * 2

        guiGraphics.drawString(font, translationComponent(stack.descriptionId + ".rainfall", biome.modifiedClimateSettings.downfall()), k + 36, height, 0, false)

        height += font.lineHeight

        val temperature = translationComponent(
            if (biome.modifiedClimateSettings.downfall > 0.85f) {
                stack.descriptionId + ".humid_temperature"
            } else {
                stack.descriptionId + ".temperature"
            },
            biome.baseTemperature
        )

        guiGraphics.drawWordWrap(
            font,
            temperature,
            k + 36,
            height,
            98,
            0,
        )

        height += font.wordWrapHeight(temperature, 98)

        guiGraphics.drawString(
            font,
            translationComponent(stack.descriptionId + ".snows", formatBool(biome.hasPrecipitation() && biome.baseTemperature < 0.15F)),
            k + 36,
            height,
            0,
            false,
        )

        height += font.lineHeight

        guiGraphics.drawString(
            font,
            translationComponent(stack.descriptionId + ".lightning", formatBool(biome.hasPrecipitation() && biome.baseTemperature >= 0.15F)),
            k + 36,
            height,
            0,
            false,
        )
    }

    private fun formatBool(boolValue: Boolean) =
        if (boolValue) {
            "${WitcheryResurrected.MOD_ID}.yes".asTranslated
        } else {
            "${WitcheryResurrected.MOD_ID}.no".asTranslated
        }

    override fun removed() {
        super.removed()
        sendToServer(PacketSyncBiomesBook(hand, biomes[page]))
    }

    private inner class Bookmark(x: Int, y: Int, val nextPage: TagKey<Biome>, label: Component) :
        Button(x, y, font.width(label) + 3, 11, label, {
            page = typePages.getInt(nextPage)
            init()
        }, DEFAULT_NARRATION) {

        override fun renderWidget(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
            if (!visible) {
                return
            }

            val hovered = mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height
            guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f)

            if (hovered) {
                guiGraphics.blitSprite(HIGHLIGHTED_TEXT_BOOKMARK, x, y, width, height)
            } else {
                guiGraphics.blitSprite(TEXT_BOOKMARK, x, y, width, height)
            }

            guiGraphics.drawString(Minecraft.getInstance().font, message, x + 2, y + 2, 0, false)
        }
    }
}
