package net.msrandom.witchery.brewing.client.gui.book

import com.mojang.blaze3d.pipeline.TextureTarget
import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.*
import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap
import it.unimi.dsi.fastutil.objects.Object2IntMap
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.RecipeHolder
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.actions.*
import net.msrandom.witchery.cauldron.BrewItemDataManager
import net.msrandom.witchery.client.gui.book.WitcheryGuiTextBook
import net.msrandom.witchery.client.resources.WitcheryShaderReloader
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes
import net.msrandom.witchery.recipe.CauldronRecipe
import net.msrandom.witchery.util.WitcheryBookUtils
import net.msrandom.witchery.util.asComponent
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.translationComponent
import net.neoforged.bus.api.Event
import net.neoforged.bus.api.ICancellableEvent
import net.neoforged.neoforge.client.ClientHooks
import net.neoforged.neoforge.common.NeoForge
import org.joml.Matrix4f

class BrewingBookScreen(stack: ItemStack, private val hand: InteractionHand) : WitcheryGuiTextBook(stack, 0x2E2E2E) {
    override var page: Int = 0

    var time: Float = 0f
        private set

    private val itemTarget = TextureTarget(100, 100, true, Minecraft.ON_OSX)

    private val chapterStarts: Object2IntMap<Chapter> = Object2IntLinkedOpenHashMap<Chapter>()

    private val pages = buildList {
        val chapters = mutableListOf<Chapter>()

        fun addChapter(chapter: Chapter) {
            chapterStarts.put(chapter, size)

            addAll(chapter.pages)
            chapter.subchapters.forEach(::addChapter)
        }

        fun addTopLevelChapter(chapter: Chapter) {
            chapters.add(chapter)
            addChapter(chapter)
        }

        val event = LoadChaptersEvent(chapters) { addTopLevelChapter(it) }

        NeoForge.EVENT_BUS.post(event)

        if (event.isCanceled) {
            return@buildList
        }

        val recipes = Minecraft.getInstance().level!!.recipeManager.getAllRecipesFor(WitcheryCustomRecipeTypes.cauldron)

        val groupedRecipes = recipes
            .groupBy {
                it.value().recipeGroup.orElse(it.id.path)!!
            }.mapValues {
                it.value.map(RecipeHolder<CauldronRecipe>::value)
            }

        val capacityModifiers = mutableListOf<Pair<Item, CapacityBrewAction>>()
        val strengthModifiers = mutableListOf<Pair<Item, UpgradeBrewAction>>()
        val durationModifiers = mutableListOf<Pair<Item, UpgradeBrewAction>>()
        val brewModifiers = mutableListOf<Pair<Item, EffectModifierBrewAction>>()
        val quaffing = mutableListOf<Pair<Item, QuaffingSpeedBrewAction>>()
        val dispersals = mutableListOf<Pair<Item, DispersalBrewAction>>()
        val lingering = mutableListOf<Pair<Item, UpgradeBrewAction>>()
        val extent = mutableListOf<Pair<Item, UpgradeBrewAction>>()
        val effects = mutableListOf<Pair<Item, EffectBrewAction>>()

        for ((key, value) in BuiltInRegistries.ITEM.getDataMap(BrewAction.DATA_MAP)) {
            val item = BuiltInRegistries.ITEM.get(key)!!

            when (value) {
                is CapacityBrewAction -> capacityModifiers.add(item to value)

                is UpgradeBrewAction -> when (value.upgrade) {
                    UpgradeBrewAction.Type.DURATION -> durationModifiers.add(item to value)
                    UpgradeBrewAction.Type.POWER -> strengthModifiers.add(item to value)
                    UpgradeBrewAction.Type.EXTENT -> extent.add(item to value)
                    UpgradeBrewAction.Type.LINGER -> lingering.add(item to value)
                }

                is EffectModifierBrewAction -> brewModifiers.add(item to value)
                is QuaffingSpeedBrewAction -> quaffing.add(item to value)
                is DispersalBrewAction -> dispersals.add(item to value)
                is EffectBrewAction -> effects.add(item to value)
            }
        }

        add(TitlePage())
        add(TableOfContents(chapters))

        addTopLevelChapter(CraftingCharmsChapter(groupedRecipes))

        addTopLevelChapter(
            ConstructingSpells(
                capacityModifiers.sortedBy { it.second.ceiling }.sortedBy { it.second.increment },
                strengthModifiers.sortedBy { it.second.limit }.sortedBy { it.second.increase },
                durationModifiers.sortedBy { it.second.limit }.sortedBy { it.second.increase },
                brewModifiers,
                quaffing.sortedBy { it.second.speed },
                dispersals,
                lingering.sortedBy { it.second.limit }.sortedBy { it.second.increase },
                extent.sortedBy { it.second.limit }.sortedBy { it.second.increase },
            ),
        )

        addTopLevelChapter(CategorizedEffects(effects))
        addTopLevelChapter(CastingRituals())
    }

    override fun init() {
        super.init()
        nextPageButton.visible = page < pages.size - 1
        previousPageButton.visible = page > 0
        firstPageButton.visible = previousPageButton.visible

        val x = (width - 192) / 2

        var i = 0

        for ((chapter, page) in chapterStarts) {
            addRenderableWidget(
                Bookmark(
                    x + 160,
                    12 * i + 10,
                    page,
                    chapter.title,
                )
            )

            ++i
        }
    }

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        time += partialTick

        val x = (width - bookWidth) / 2 + 35
        val y = 35

        super.render(guiGraphics, mouseX, mouseY, partialTick)

        guiGraphics.setColor(1f, 1f, 1f, 1f)
        pages[page].render(guiGraphics, this, x, y, bookWidth, 300, mouseX, mouseY)
    }

    internal fun renderItem(guiGraphics: GuiGraphics, stack: ItemStack, x: Int, y: Int, mouseX: Int, mouseY: Int) {
        guiGraphics.renderFakeItem(stack, x, y)

        if (mouseX > x && mouseY > y && mouseX < x + 16 && mouseY < y + 16) {
            val tooltipComponents = getTooltipFromItem(this.minecraft, stack).toMutableList()

            val action = BrewAction.forItem(stack.item)

            val powerRequired = BrewItemDataManager.getPower(stack.item)
            val heatSourcesRequired = BrewItemDataManager.requiredHeatSources(stack.item)

            if (powerRequired > 0) {
                tooltipComponents.add(
                    translationComponent(
                        "${this.stack.descriptionId}.tooltip.power",
                        powerRequired,
                        (powerRequired * AbstractTileEntityWitchCauldron.RITUAL_POWER_COST_FACTOR).toInt(),
                    )
                )
            }

            if (heatSourcesRequired != null) {
                val heatSourceDescription = WitcheryBookUtils.getCurrentName(heatSourcesRequired.map { { it.value().descriptionId.asTranslated } }, time)

                tooltipComponents.add(
                    translationComponent(
                        "${this.stack.descriptionId}.tooltip.heat_source",
                        heatSourceDescription,
                    )
                )
            }

            if (action is EffectBrewAction) {
                tooltipComponents.add(action.description)
            }

            guiGraphics.renderTooltip(font, tooltipComponents, stack.getTooltipImage(), stack, mouseX, mouseY)
        }
    }

    companion object {
        internal fun defaultNumberFormat(number: Int) = (number + 1).toString().asComponent
    }

    interface Page {
        fun render(
            guiGraphics: GuiGraphics,
            screen: BrewingBookScreen,
            x: Int,
            y: Int,
            width: Int,
            height: Int,
            mouseX: Int,
            mouseY: Int,
        )
    }

    interface Chapter {
        val pages: Iterable<Page>
            get() = emptyList()

        val subchapters: List<Chapter>
            get() = emptyList()

        val title: Component

        fun formatNumber(number: Int) = defaultNumberFormat(number)
    }

    private fun __renderHandDrawnShaderItem(guiGraphics: GuiGraphics) {
        val xStart = (width - bookWidth) / 2 + 50
        val yStart = (height - 100) / 2

        RenderSystem.runAsFancy {
            val oldProjMatrix = RenderSystem.getProjectionMatrix()
            val oldVertexSorting = RenderSystem.getVertexSorting()
            val matrix4f = Matrix4f().setOrtho(
                0.0F,
                100f,
                100f,
                0.0F,
                1000.0F,
                ClientHooks.getGuiFarPlane(),
            )

            RenderSystem.setProjectionMatrix(matrix4f, VertexSorting.ORTHOGRAPHIC_Z)
            itemTarget.setClearColor(0f, 0f, 0f, 0f)
            itemTarget.clear(Minecraft.ON_OSX)
            itemTarget.bindWrite(true)
            guiGraphics.setColor(1f, 1f, 1f, 1f)
            guiGraphics.pose().pushPose()
            guiGraphics.pose().translate(20f, 15f, 0f)
            guiGraphics.pose().scale(3f, 3f, 3f)
            guiGraphics.renderFakeItem(ItemStack(Items.GOLDEN_APPLE), 0, 0)
            guiGraphics.pose().popPose()
            guiGraphics.bufferSource().endBatch()
            RenderSystem.setProjectionMatrix(oldProjMatrix, oldVertexSorting)
        }

        val minecraftTarget = minecraft!!.mainRenderTarget
        minecraftTarget.bindWrite(true)
        RenderSystem.setShaderTexture(0, itemTarget.colorTextureId)
        RenderSystem.setShader(WitcheryShaderReloader::handDrawnBook)
        WitcheryShaderReloader.handDrawnBook.safeGetUniform("InSize").setSafe(100f, 100f, 0f, 0f)
        RenderSystem.enableBlend()
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA)
        val width = 50f
        val height = 50f
        val matrix4f: Matrix4f = guiGraphics.pose().last().pose()
        val bufferbuilder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX)
        bufferbuilder.addVertex(matrix4f, xStart.toFloat(), yStart.toFloat(), 0f).setUv(0f, 1f)
        bufferbuilder.addVertex(matrix4f, xStart.toFloat(), yStart + height, 0f).setUv(0f, 0f)
        bufferbuilder.addVertex(matrix4f, xStart + width, yStart + height, 0f).setUv(1f, 0f)
        bufferbuilder.addVertex(matrix4f, xStart + width, yStart.toFloat(), 0f).setUv(1f, 1f)
        BufferUploader.drawWithShader(bufferbuilder.buildOrThrow())
    }

    class LoadChaptersEvent(val chapters: List<Chapter>, private val callback: (Chapter) -> Unit): Event(), ICancellableEvent {
        fun addChapter(chapter: Chapter) {
            isCanceled = true

            callback(chapter)
        }
    }

    private inner class Bookmark(x: Int, y: Int, val page: Int, label: Component) :
        Button(x, y, font.width(label) + 3, 11, label, {
            this@BrewingBookScreen.page = page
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
