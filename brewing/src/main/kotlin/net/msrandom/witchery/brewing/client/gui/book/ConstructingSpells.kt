package net.msrandom.witchery.brewing.client.gui.book

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.item.Item
import net.msrandom.witchery.brewing.actions.*
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.client.gui.book.WitcheryGuiTextBook.Companion.WORD_WRAP
import net.msrandom.witchery.client.gui.book.WitcheryGuiTextBook.Companion.drawMultilineText
import net.msrandom.witchery.util.asTranslated

object ConstructingSpellsExtraPage : BrewingBookScreen.Page {
    override fun render(
        guiGraphics: GuiGraphics,
        screen: BrewingBookScreen,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        mouseX: Int,
        mouseY: Int
    ) {
        val font = Minecraft.getInstance().font

        guiGraphics.drawMultilineText(
            font,
            "${BrewingItems.witchesBrewsBook.descriptionId}.constructing_spells.2.description",
            x,
            y,
            WORD_WRAP,
            0,
        )
    }
}

class ConstructingSpells(
    capacityModifiers: List<Pair<Item, CapacityBrewAction>>,
    strengthModifiers: List<Pair<Item, UpgradeBrewAction>>,
    durationModifiers: List<Pair<Item, UpgradeBrewAction>>,
    brewModifiers: List<Pair<Item, EffectModifierBrewAction>>,
    quaffing: List<Pair<Item, QuaffingSpeedBrewAction>>,
    dispersals: List<Pair<Item, DispersalBrewAction>>,
    lingering: List<Pair<Item, UpgradeBrewAction>>,
    extent: List<Pair<Item, UpgradeBrewAction>>,
) : BrewingBookScreen.Chapter, BrewingBookScreen.Page {
    override val pages = listOf(
        this,
        ConstructingSpellsExtraPage,
        CapacityPage(capacityModifiers),
        Effects1Page(),
        Effects2Page(strengthModifiers, durationModifiers),
        ModifiersPage(brewModifiers),
        QuaffingPage(quaffing),
        DispersalsIntroPage(0),
        DispersalsIntroPage(1),
        DispersalModifiersPage(lingering, extent),
        DispersalsIntroPage(3),
        BottlingPage(),
    )

    override val title =
        "${BrewingItems.witchesBrewsBook.descriptionId}.constructing_spells".asTranslated

    override fun render(
        guiGraphics: GuiGraphics,
        screen: BrewingBookScreen,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        mouseX: Int,
        mouseY: Int
    ) {
        val font = Minecraft.getInstance().font

        guiGraphics.drawMultilineText(
            font,
            "${BrewingItems.witchesBrewsBook.descriptionId}.constructing_spells.1.description",
            x,
            y,
            WORD_WRAP,
            0,
        )
    }
}

private class CapacityPage(val capacityModifiers: List<Pair<Item, CapacityBrewAction>>) : BrewingBookScreen.Page {
    override fun render(
        guiGraphics: GuiGraphics,
        screen: BrewingBookScreen,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        mouseX: Int,
        mouseY: Int
    ) {
        val font = Minecraft.getInstance().font

        val height = guiGraphics.drawMultilineText(
            font,
            "${BrewingItems.witchesBrewsBook.descriptionId}.capacity.description",
            x,
            y,
            WORD_WRAP,
            0
        )

        val itemY = y + height + 11
        var x = x

        for ((item, _) in capacityModifiers) {
            screen.renderItem(guiGraphics, item.defaultInstance, x, itemY, mouseX, mouseY)

            x += 20
        }
    }
}

private class Effects1Page: BrewingBookScreen.Page {
    override fun render(
        guiGraphics: GuiGraphics,
        screen: BrewingBookScreen,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        mouseX: Int,
        mouseY: Int
    ) {
        val font = Minecraft.getInstance().font

        guiGraphics.drawMultilineText(
            font,
            "${BrewingItems.witchesBrewsBook.descriptionId}.effects_1",
            x,
            y,
            WORD_WRAP,
            0
        )
    }
}

private class Effects2Page(
    val strengthModifiers: List<Pair<Item, UpgradeBrewAction>>,
    val durationModifiers: List<Pair<Item, UpgradeBrewAction>>
) : BrewingBookScreen.Page {
    override fun render(
        guiGraphics: GuiGraphics,
        screen: BrewingBookScreen,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        mouseX: Int,
        mouseY: Int
    ) {
        val font = Minecraft.getInstance().font

        val height = guiGraphics.drawMultilineText(
            font,
            "${BrewingItems.witchesBrewsBook.descriptionId}.effects_2",
            x,
            y,
            WORD_WRAP,
            0
        )

        var itemY = y + height

        run {
            var x = x

            for ((item, _) in strengthModifiers) {
                screen.renderItem(guiGraphics, item.defaultInstance, x, itemY, mouseX, mouseY)

                x += 20
            }
        }

        val strengthTextHeight = guiGraphics.drawMultilineText(
            font,
            "${BrewingItems.witchesBrewsBook.descriptionId}.effect_strength",
            x,
            itemY + 20,
            WORD_WRAP,
            0
        )

        itemY += strengthTextHeight + 20

        run {
            var x = x

            for ((item, _) in durationModifiers) {
                screen.renderItem(guiGraphics, item.defaultInstance, x, itemY, mouseX, mouseY)

                x += 20
            }
        }

        guiGraphics.drawMultilineText(
            font,
            "${BrewingItems.witchesBrewsBook.descriptionId}.effect_duration",
            x,
            itemY + 20,
            WORD_WRAP,
            0,
        )
    }
}

private class ModifiersPage(
    val brewModifiers: List<Pair<Item, EffectModifierBrewAction>>,
) : BrewingBookScreen.Page {
    override fun render(
        guiGraphics: GuiGraphics,
        screen: BrewingBookScreen,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        mouseX: Int,
        mouseY: Int
    ) {
        val font = Minecraft.getInstance().font

        val height = guiGraphics.drawMultilineText(
            font,
            "${BrewingItems.witchesBrewsBook.descriptionId}.modifiers",
            x,
            y,
            WORD_WRAP,
            0,
        )

        val itemY = y + height + 11

        run {
            var x = x

            for ((item, _) in brewModifiers) {
                screen.renderItem(guiGraphics, item.defaultInstance, x, itemY, mouseX, mouseY)

                x += 20
            }
        }
    }
}

private class QuaffingPage(val quaffing: List<Pair<Item, QuaffingSpeedBrewAction>>) : BrewingBookScreen.Page {
    override fun render(
        guiGraphics: GuiGraphics,
        screen: BrewingBookScreen,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        mouseX: Int,
        mouseY: Int
    ) {
        val font = Minecraft.getInstance().font

        var itemY = y

        val quaffingTextHeight = guiGraphics.drawMultilineText(
            font,
            "${BrewingItems.witchesBrewsBook.descriptionId}.quaffing",
            x,
            itemY,
            WORD_WRAP,
            0,
        )

        itemY += quaffingTextHeight

        run {
            var x = x

            for ((item, _) in quaffing) {
                screen.renderItem(guiGraphics, item.defaultInstance, x, itemY, mouseX, mouseY)

                x += 20
            }
        }
    }
}

private class DispersalsIntroPage(val index: Int) : BrewingBookScreen.Page {
    override fun render(
        guiGraphics: GuiGraphics,
        screen: BrewingBookScreen,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        mouseX: Int,
        mouseY: Int
    ) {
        val font = Minecraft.getInstance().font

        guiGraphics.drawMultilineText(
            font,
            "${BrewingItems.witchesBrewsBook.descriptionId}.${index + 1}.dispersals",
            x,
            y,
            WORD_WRAP,
            0,
        )
    }
}

private class DispersalModifiersPage(
    val lingering: List<Pair<Item, UpgradeBrewAction>>,
    val extent: List<Pair<Item, UpgradeBrewAction>>
) : BrewingBookScreen.Page {
    override fun render(
        guiGraphics: GuiGraphics,
        screen: BrewingBookScreen,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        mouseX: Int,
        mouseY: Int
    ) {
        val font = Minecraft.getInstance().font

        val height = guiGraphics.drawMultilineText(
            font,
            "${BrewingItems.witchesBrewsBook.descriptionId}.3.dispersal_modifiers",
            x,
            y,
            WORD_WRAP,
            0
        )

        var itemY = y + height

        run {
            var x = x

            for ((item, _) in extent) {
                screen.renderItem(guiGraphics, item.defaultInstance, x, itemY, mouseX, mouseY)

                x += 20
            }
        }

        val extentTextHeight = guiGraphics.drawMultilineText(
            font,
            "${BrewingItems.witchesBrewsBook.descriptionId}.3.dispersal_extent",
            x,
            itemY + 20,
            WORD_WRAP,
            0
        )

        itemY += extentTextHeight + 20

        run {
            var x = x

            for ((item, _) in lingering) {
                screen.renderItem(guiGraphics, item.defaultInstance, x, itemY, mouseX, mouseY)

                x += 20
            }
        }

        guiGraphics.drawMultilineText(
            font,
            "${BrewingItems.witchesBrewsBook.descriptionId}.3.dispersal_linger",
            x,
            itemY + 20,
            WORD_WRAP,
            0,
        )
    }
}

private class BottlingPage : BrewingBookScreen.Page {
    override fun render(
        guiGraphics: GuiGraphics,
        screen: BrewingBookScreen,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        mouseX: Int,
        mouseY: Int
    ) {
        val font = Minecraft.getInstance().font

        guiGraphics.drawMultilineText(
            font,
            "${BrewingItems.witchesBrewsBook.descriptionId}.bottling",
            x,
            y,
            WORD_WRAP,
            0,
        )
    }
}
