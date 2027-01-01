package net.msrandom.witchery.dreams.client

import net.minecraft.client.Minecraft
import net.minecraft.client.RecipeBookCategories
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.renderer.ItemBlockRenderTypes
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.LivingEntityRenderer
import net.minecraft.client.resources.PlayerSkin
import net.minecraft.core.SectionPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.FastColor
import net.minecraft.util.Mth
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.DyedItemColor
import net.minecraft.world.level.Level
import net.msrandom.witchery.brewing.client.gui.book.BrewingBookScreen
import net.msrandom.witchery.client.WitcheryResurrectedClient
import net.msrandom.witchery.client.WitcheryResurrectedClient.bindItemRenderer
import net.msrandom.witchery.client.setRenderer
import net.msrandom.witchery.dreams.*
import net.msrandom.witchery.dreams.block.DreamBlocks
import net.msrandom.witchery.dreams.block.entity.DreamBlockEntities
import net.msrandom.witchery.dreams.client.gui.GuiSpinningWheel
import net.msrandom.witchery.dreams.client.renderer.block.ModelSpinningWheel
import net.msrandom.witchery.dreams.client.renderer.block.RenderSpinningWheel
import net.msrandom.witchery.dreams.client.renderer.entity.*
import net.msrandom.witchery.dreams.entity.DreamEntities
import net.msrandom.witchery.dreams.fluid.DreamFluids
import net.msrandom.witchery.dreams.item.DreamItems
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.util.enums.EnumExtension
import net.msrandom.witchery.util.enums.enumExtension
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.*
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent
import net.neoforged.neoforge.client.model.DynamicFluidContainerModel
import java.util.*
import java.util.function.Consumer
import java.util.function.Supplier

@EventBusSubscriber(value = [Dist.CLIENT], modid = WitcheryDreams.MOD_ID)
object DreamsClient {
    @EnumExtension([Supplier::class], modId = WitcheryDreams.MOD_ID, name = "SPINNING_WHEEL")
    @JvmField
    val SPINNING_WHEEL_CATEGORY =
        enumExtension<RecipeBookCategories>(Supplier { listOf(DreamItems.goldenThread.asItem().defaultInstance) })

    private val WATER_STILL = ResourceLocation.withDefaultNamespace("block/water_still")
    private val WATER_FLOW = ResourceLocation.withDefaultNamespace("block/water_flow")

    private const val DISTURBANCE_REFRESH_DISTANCE = 4.0

    // Refresh when old position and new position diverge more than DISTURBANCE_REFRESH_DISTANCE blocks
    private val oldFields = hashMapOf<UUID, DisturbanceField>()

    private fun detectDisturbanceChanges(level: Level, markChange: Consumer<SectionPos>) {
        val localPlayer = Minecraft.getInstance().player ?: return

        val profiler = Minecraft.getInstance().profiler

        // TODO (release, IMPORTANT) FIX PROFILER
        profiler.push("${WitcheryDreams.MOD_ID}_update_nightmare_disturbance")
        profiler.push("collect_disturbance_changes")

        val disturbanceChanges = mutableListOf<FieldChange>()
        val seenIds = hashSetOf<UUID>()

        for (player in level.players()) {
            seenIds.add(player.uuid)

            val oldField = oldFields[player.uuid]

            val nightmareTypes = DreamsDataExtensions.NIGHTMARE_TYPES[player]

            if (nightmareTypes.isEmpty()) {
                if (oldField != null) {
                    oldFields.remove(player.uuid)
                    disturbanceChanges.add(FieldChange(oldField, null))
                }

                continue
            }

            val disturbanceRadius = nightmareTypes.maxOf { it.value().disturbanceRange }

            if (disturbanceRadius <= 0) {
                if (oldField != null) {
                    oldFields.remove(player.uuid)
                    disturbanceChanges.add(FieldChange(oldField, null))
                }

                continue
            }

            val distanceSqr = player.distanceToSqr(localPlayer)
            if (distanceSqr > 512 * 512) {
                // too far away to matter
                if (Mth.sqrt(distanceSqr.toFloat()) - disturbanceRadius > 512) {
                    continue
                }
            }

            val pos = player.blockPosition()

            val field = DisturbanceField(pos.x, pos.y, pos.z, disturbanceRadius)

            if (oldField == null) {
                oldFields[player.uuid] = field
                disturbanceChanges.add(FieldChange(null, field))
            } else if (pos.distToLowCornerSqr(oldField.x.toDouble(), oldField.y.toDouble(), oldField.z.toDouble()) < DISTURBANCE_REFRESH_DISTANCE * DISTURBANCE_REFRESH_DISTANCE) {
                // Too close to previous calculation to matter
                continue
            } else {
                oldFields[player.uuid] = field
                disturbanceChanges.add(FieldChange(oldField, field))
            }
        }

        val staleKeys = oldFields.keys - seenIds

        for (key in staleKeys) {
            val oldField = oldFields.remove(key)

            disturbanceChanges.add(FieldChange(oldField, null))
        }

        profiler.popPush("refresh_touched_sections")

        DisturbanceTracker.refreshSections(disturbanceChanges, markChange::accept)

        profiler.pop()
    }

    @SubscribeEvent
    fun tickSpiritWorld(event: ClientTickEvent.Pre) {
        val level = Minecraft.getInstance().level ?: return

        if (level.dimension() != WitcheryDreams.SPIRIT_WORLD) {
            return
        }

        detectDisturbanceChanges(level) {
            val minecraft = Minecraft.getInstance()
            minecraft.levelRenderer.setSectionDirty(it.x, it.y, it.z)
        }
    }

    @SubscribeEvent
    fun initialize(event: FMLClientSetupEvent) {
        event.enqueueWork {
            // GuiHerbologyBook.PAGES.add(ItemStack(DreamBlocks.wispyCotton))

            DreamBlockEntities.spinningWheel.setRenderer(::RenderSpinningWheel)

            DreamEntities.sleepingBody.setRenderer(::RenderSleepingBody)
            DreamEntities.nightmare.setRenderer(::RenderNightmare)

            DreamEntities.minedrake.setRenderer(::RenderMinedrake)

            ItemBlockRenderTypes.setRenderLayer(DreamBlocks.fastingDreamWeaver, RenderType.cutout())
            ItemBlockRenderTypes.setRenderLayer(DreamBlocks.intensityDreamWeaver, RenderType.cutout())
            ItemBlockRenderTypes.setRenderLayer(DreamBlocks.nightmaresDreamWeaver, RenderType.cutout())
            ItemBlockRenderTypes.setRenderLayer(DreamBlocks.ironArmDreamWeaver, RenderType.cutout())
            ItemBlockRenderTypes.setRenderLayer(DreamBlocks.fleetFootDreamWeaver, RenderType.cutout())

            ItemBlockRenderTypes.setRenderLayer(DreamBlocks.wispyCotton, RenderType.cutout())
            ItemBlockRenderTypes.setRenderLayer(DreamBlocks.wormwoodCrop, RenderType.cutout())
        }

        WitcheryDreams.clientPlayer = { Minecraft.getInstance().player }
    }

    @SubscribeEvent
    fun registerMenuScreens(event: RegisterMenuScreensEvent) {
        event.register(WitcheryDreams.spinningWheelContainer, ::GuiSpinningWheel)
    }

    @SubscribeEvent
    fun registerDimensionSpecialEffects(event: RegisterDimensionSpecialEffectsEvent) {
        event.register(WitcheryDreams.SPIRIT_WORLD_SPECIAL_EFFECTS, SpiritWorldSpecialEffects())
    }

    @SubscribeEvent
    fun registerModelLayers(event: EntityRenderersEvent.RegisterLayerDefinitions) {
        event.registerLayerDefinition(ModelNightmare.MODEL_LAYER, ModelNightmare::createLayer)
        event.registerLayerDefinition(ModelSpinningWheel.MODEL_LAYER, ModelSpinningWheel::createLayer)
        event.registerLayerDefinition(MinedrakeModel.LAYER_LOCATION, MinedrakeModel::createBodyLayer)
        event.registerLayerDefinition(BarkBeltModelDefinition.LAYER_LOCATION, BarkBeltModelDefinition::createBodyLayer)
    }

    @SubscribeEvent
    fun registerRenderLayers(event: EntityRenderersEvent.AddLayers) {
        val barkModel = event.entityModels.bakeLayer(BarkBeltModelDefinition.LAYER_LOCATION)
        for (model in PlayerSkin.Model.entries) {
            val renderer = event.getSkin<LivingEntityRenderer<Player, HumanoidModel<Player>>>(model)!!
            renderer.addLayer(BarkBeltLayer(renderer, BarkBeltModel(barkModel)))
        }
    }

    @SubscribeEvent
    fun registerClientExtensions(event: RegisterClientExtensionsEvent) {
        event.bindItemRenderer(DreamBlocks.spinningWheel.asItem(), DreamBlockEntities.spinningWheel)

        event.registerItem(object : IClientItemExtensions {
            override fun getHumanoidArmorModel(
                entity: LivingEntity,
                stack: ItemStack,
                equipmentSlot: EquipmentSlot,
                original: HumanoidModel<*>,
            ) = WitcheryResurrectedClient.witchClothesModel

            override fun getDefaultDyeColor(stack: ItemStack?) =
                FastColor.ARGB32.opaque(DyedItemColor.getOrDefault(stack, 0xff281a13u.toInt()))
        }, DreamItems.bitingBelt)

        event.registerFluidType(object : IClientFluidTypeExtensions {
            override fun getTintColor() = 0xFF000A3Fu.toInt()
            override fun getFlowingTexture() = WATER_FLOW
            override fun getStillTexture() = WATER_STILL
        }, DreamFluids.hollowTears.fluidType)

        event.registerFluidType(object : IClientFluidTypeExtensions {
            override fun getTintColor() = 0xFF2AEA8Cu.toInt()
            override fun getFlowingTexture() = WATER_FLOW
            override fun getStillTexture() = WATER_STILL
        }, DreamFluids.spirit.fluidType)
    }

    @SubscribeEvent
    fun registerRecipeBookCategories(event: RegisterRecipeBookCategoriesEvent) {
        event.registerBookCategories(
            SpinningWheelRecipe.RECIPE_BOOK_TYPE.value,
            listOf(SPINNING_WHEEL_CATEGORY.value),
        )

        event.registerRecipeCategoryFinder(WitcheryDreams.spinningWheelType) {
            SPINNING_WHEEL_CATEGORY.value
        }
    }

    @SubscribeEvent
    fun registerBlockColors(event: RegisterColorHandlersEvent.Block) {
        event.register({ _, _, pos, _ ->
            if (pos == null) {
                return@register -1
            }

            val minecraft = Minecraft.getInstance()
            val level = minecraft.level!!
            val partialTick = minecraft.timer.getGameTimeDeltaPartialTick(false)

            if (level.nightmareEffectStrength(pos.center, partialTick, NightmareType::disturbanceRange) > 0) {
                return@register 0x9c508b
            }

            return@register -1
        }, DreamBlocks.wispyCotton)

        event.register({ _, _, _, _ -> 0x00FF66 }, DreamBlocks.spiritPortal)
    }

    @SubscribeEvent
    fun registerItemColors(event: RegisterColorHandlersEvent.Item) {
        event.register(DynamicFluidContainerModel.Colors(), DreamItems.hollowTearsBucket, DreamItems.flowingSpiritBucket)
    }

    @SubscribeEvent
    fun registerReloaders(event: RegisterClientReloadListenersEvent) {
        event.registerReloadListener(DreamFogColorMatrixReloader)
    }

    @SubscribeEvent
    fun handleDreamwalkerGuide(event: BrewingBookScreen.LoadChaptersEvent) {
        val player = Minecraft.getInstance().player!!

        if (player.level().dimension() == WitcheryDreams.SPIRIT_WORLD) {
/*            event.addChapter(IntroductionChapter())
            event.addChapter(TableOfContentsChapter(event.chapters))
            event.addChapter(StandardChapter("getting_started", 4))
            event.addChapter(StandardChapter("brewing_spirit", 4))
            event.addChapter(StandardChapter("astral_projection", 5))
            event.addChapter(StandardChapter("avoiding_nightmares", 7))
            event.addChapter(StandardChapter("misc_entries", 7))*/
        }
    }
}
