package net.msrandom.witchery.client

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Gui
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen
import net.minecraft.client.model.*
import net.minecraft.client.model.geom.ModelLayers
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.*
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers
import net.minecraft.client.renderer.entity.*
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction
import net.minecraft.client.renderer.item.ItemProperties
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.client.resources.model.BlockModelRotation
import net.minecraft.client.resources.model.ModelResourceLocation
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManagerReloadListener
import net.minecraft.sounds.SoundEvents
import net.minecraft.util.FastColor
import net.minecraft.util.StringUtil
import net.minecraft.world.InteractionHand
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffectUtil
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.animal.Wolf
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.DyedItemColor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.msrandom.kotlinutils.registry.getNonDefaultedKey
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.wood.WitcheryWoodType
import net.msrandom.witchery.client.gui.GuiAltar
import net.msrandom.witchery.client.gui.book.GuiBiomesBook
import net.msrandom.witchery.client.gui.book.GuiCircleMagicBook
import net.msrandom.witchery.client.gui.book.GuiKettleBrewingBook
import net.msrandom.witchery.client.gui.inventory.GuiDistillery
import net.msrandom.witchery.client.gui.inventory.GuiWitchesOven
import net.msrandom.witchery.client.gui.medallion.GuiCreativeMedallion
import net.msrandom.witchery.client.mixin.TextureAtlasHolderSpriteInvoker
import net.msrandom.witchery.client.model.TalismanModelBaker
import net.msrandom.witchery.client.particle.ParticleCauldronBubble
import net.msrandom.witchery.client.particle.ParticleColoredSmokeFactory
import net.msrandom.witchery.client.particle.ParticleNaturePower
import net.msrandom.witchery.client.recipebook.WitcheryRecipeBookCategories
import net.msrandom.witchery.client.renderer.block.*
import net.msrandom.witchery.client.renderer.block.model.ModelGoddessStatue
import net.msrandom.witchery.client.renderer.entity.*
import net.msrandom.witchery.client.renderer.entity.layer.LayerGrotesque
import net.msrandom.witchery.client.renderer.entity.layer.LayerWolfItem
import net.msrandom.witchery.client.renderer.entity.model.*
import net.msrandom.witchery.client.resources.WitcheryShaderReloader
import net.msrandom.witchery.client.resources.WitcheryShaderReloader.bloomPostShader
import net.msrandom.witchery.client.resources.WitcheryShaderReloader.lightSourcesRenderTarget
import net.msrandom.witchery.client.shaders.WitcheryPostShader
import net.msrandom.witchery.client.shaders.WitcheryPostShaders
import net.msrandom.witchery.client.transformation.CreatureFormRenderer
import net.msrandom.witchery.client.transformation.PlayerFormRenderingRegistry
import net.msrandom.witchery.entity.EntityIllusion
import net.msrandom.witchery.init.*
import net.msrandom.witchery.init.data.recipes.WitcheryCustomRecipeTypes
import net.msrandom.witchery.init.items.WitcheryBookItems
import net.msrandom.witchery.init.items.WitcheryEquipmentItems
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.menu.WitcheryMenuTypes
import net.msrandom.witchery.network.PacketUsePoppet
import net.msrandom.witchery.network.WitcheryNetworkChannel
import net.msrandom.witchery.network.WitcheryNetworkPacket
import net.msrandom.witchery.potion.PotionInsanity
import net.msrandom.witchery.recipebook.WitcheryRecipeBookTypes
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.makeDescriptionId
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.Event
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.*
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.network.PacketDistributor
import kotlin.math.max

fun sendToServer(packet: WitcheryNetworkPacket) = PacketDistributor.sendToServer(packet)

@Suppress("unused")
@EventBusSubscriber(value = [Dist.CLIENT], modid = WitcheryResurrected.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
object WitcheryResurrectedClient {
    private val bookScreens = hashMapOf<Item, ItemStack.(hand: InteractionHand) -> Screen>()

    private lateinit var earmuffsModel: HumanoidModel<*>

    lateinit var witchClothesModel: HumanoidModel<*>
        private set

    @SubscribeEvent
    fun initialize(event: FMLClientSetupEvent) {
        WitcheryResurrected.clientLevelEntityListAccessor = {
            this as ClientLevel

            entitiesForRendering()
        }

        WitcheryResurrected.clientRegistryAccess = {
            Minecraft.getInstance().level?.registryAccess()
        }

        WitcheryResurrected.openAltarScreen = {
            Minecraft.getInstance().setScreen(GuiAltar(this))
        }

        WitcheryResurrected.openBookScreen = { stack, hand ->
            Minecraft.getInstance().setScreen(bookScreens.getValue(stack.item)(stack, hand))
        }

        WitcheryResurrected.openMedallionScreen = { hand ->
            Minecraft.getInstance().setScreen(GuiCreativeMedallion(hand))
        }

        WitcheryPostShaders.resolveClass()

        event.enqueueWork {
            PlayerForm.PLAYER_TRANSFORM_EVENT.subscribe { player, (currentForm, previousForm) ->
                val client = Minecraft.getInstance()
                if (client.player == player && client.options.cameraType == CameraType.FIRST_PERSON) {
                    val oldShader = previousForm?.let(PlayerFormRenderingRegistry::get)?.shader
                    val newShader = currentForm?.let(PlayerFormRenderingRegistry::get)?.shader
                    if (newShader != oldShader) {
                        newShader?.load() ?: WitcheryPostShader.reset()
                    }
                }
            }

            registerRenderers()
            registerPacketHandlers()
            registerItemOverrides()

            registerBlockRenderTypes(ItemBlockRenderTypes::setRenderLayer)

            for (type in WitcheryWoodType.KEY_MAPPER.values) {
                Sheets.addWoodType(type.type)
            }
        }
    }

    @SubscribeEvent
    fun registerShaders(event: RegisterShadersEvent) {
        WitcheryShaderReloader.registerShaders(event)
    }

    @SubscribeEvent
    fun modifyBakingResult(event: ModelEvent.ModifyBakingResult) {
        val bakedModel = TalismanModelBaker.bake(event.textureGetter, BlockModelRotation.X0_Y0)

        event.models[ModelResourceLocation.inventory(BuiltInRegistries.ITEM.getNonDefaultedKey(WitcheryGeneralItems.CIRCLE_TALISMAN))] = bakedModel
    }

    @SubscribeEvent
    fun registerRecipeBookCategories(event: RegisterRecipeBookCategoriesEvent) {
        event.registerBookCategories(
            WitcheryRecipeBookTypes.DISTILLERY.value,
            listOf(WitcheryRecipeBookCategories.DISTILLERY.value),
        )

        event.registerBookCategories(
            WitcheryRecipeBookTypes.WITCHES_OVEN.value,
            WitcheryRecipeBookCategories.allOvenCategories,
        )

        event.registerAggregateCategory(
            WitcheryRecipeBookCategories.OVEN_SEARCH.value,
            WitcheryRecipeBookCategories.baseOvenCategories
        )

        event.registerRecipeCategoryFinder(WitcheryCustomRecipeTypes.distillery) {
            WitcheryRecipeBookCategories.DISTILLERY.value
        }

        event.registerRecipeCategoryFinder(WitcheryCustomRecipeTypes.ovenCooking) {
            WitcheryRecipeBookCategories.OVEN_COOKING.value
        }
    }

    @SubscribeEvent
    fun registerMenuScreens(event: RegisterMenuScreensEvent) {
        event.register(WitcheryMenuTypes.witchesOven, ::GuiWitchesOven)
        event.register(WitcheryMenuTypes.distillery, ::GuiDistillery)
    }

    @SubscribeEvent
    fun addLayers(event: EntityRenderersEvent.AddLayers) {
        val entityRenderDispatcher = Minecraft.getInstance().entityRenderDispatcher
        val grotesqueModel = ModelGrotesque<LivingEntity>(event.context.bakeLayer(WitcheryModelLayers.GROTESQUE))

        @Suppress("UNCHECKED_CAST")
        val wolfRenderer = event.getRenderer(EntityType.WOLF) as LivingEntityRenderer<Wolf, WolfModel<Wolf>>

        // TODO Why is this not werewolves?
        wolfRenderer.addLayer(LayerWolfItem(wolfRenderer))

        val renderers =
            (entityRenderDispatcher.renderers.values.asSequence() + entityRenderDispatcher.playerRenderers.values).filterIsInstance<LivingEntityRenderer<LivingEntity, EntityModel<LivingEntity>>>()

        for (renderer in renderers) {
            renderer.addLayer(LayerGrotesque(renderer, grotesqueModel))
        }
    }

    @SubscribeEvent
    fun registerModelLayers(event: EntityRenderersEvent.RegisterLayerDefinitions) {
        event.registerLayerDefinition(WitcheryModelLayers.WITCHES_ROBES) { ModelWitchesRobes.createLayer() }
        event.registerLayerDefinition(WitcheryModelLayers.EARMUFFS) { ModelEarmuffs.createLayer() }

        event.registerLayerDefinition(WitcheryModelLayers.GROTESQUE) { ModelDemon.createLayer(CubeDeformation(0.5f)) }

        event.registerLayerDefinition(WitcheryModelLayers.STATUE_OF_THE_GODDESS, ModelGoddessStatue::createLayer)

        event.registerLayerDefinition(WitcheryModelLayers.BROOM, ModelBroom::createLayer)
        event.registerLayerDefinition(WitcheryModelLayers.DEMON) { ModelDemon.createLayer(CubeDeformation.NONE) }
        event.registerLayerDefinition(WitcheryModelLayers.ENT, ModelEnt::createLayer)
        event.registerLayerDefinition(WitcheryModelLayers.HORNED_HUNTSMAN, ModelHornedHuntsman::createLayer)
        event.registerLayerDefinition(WitcheryModelLayers.MANDRAKE, ModelMandrake::createLayer)

        event.registerLayerDefinition(ModelTreefyd.MODEL_LAYER, ModelTreefyd::createLayer)
    }

    @SubscribeEvent
    fun registerParticleProviders(event: RegisterParticleProvidersEvent) {
        event.registerSpriteSet(WitcheryParticles.naturePower, ParticleNaturePower::Factory)
        event.registerSpriteSet(WitcheryParticles.CAULDRON_BUBBLE, ParticleCauldronBubble::Factory)
        event.registerSpriteSet(WitcheryParticles.coloredSmoke, ::ParticleColoredSmokeFactory)
    }

    @SubscribeEvent
    fun registerReloadListeners(event: RegisterClientReloadListenersEvent) {
        val entityModels = Minecraft.getInstance().entityModels

        event.registerReloadListener(ResourceManagerReloadListener {
            earmuffsModel = ModelWitchesRobes<LivingEntity>(entityModels.bakeLayer(WitcheryModelLayers.EARMUFFS))
            witchClothesModel = ModelWitchesRobes<LivingEntity>(entityModels.bakeLayer(WitcheryModelLayers.WITCHES_ROBES))
        })
    }

    @SubscribeEvent
    fun registerClientExtensions(event: RegisterClientExtensionsEvent) {
        event.bindItemRenderer(WitcheryBlocks.DISTILLERY.asItem(), WitcheryTileEntities.DISTILLERY)
        event.bindItemRenderer(WitcheryBlocks.STATUE_GODDESS.asItem(), WitcheryTileEntities.GODDESS_STATUE)
        event.bindItemRenderer(WitcheryBlocks.BROKEN_CURSES_STATUE.asItem(), WitcheryTileEntities.AREA_RITE_PROTECTION)
        event.bindItemRenderer(
            WitcheryBlocks.OCCLUDED_SUMMONS_STATUE.asItem(),
            WitcheryTileEntities.AREA_RITE_PROTECTION
        )
        event.bindItemRenderer(WitcheryBlocks.DEMON_HEART.asItem(), WitcheryTileEntities.DEMON_HEART)

        event.registerItem(object : IClientItemExtensions {
            override fun getHumanoidArmorModel(
                entity: LivingEntity,
                stack: ItemStack,
                equipmentSlot: EquipmentSlot,
                original: HumanoidModel<*>
            ) = earmuffsModel
        }, *WitcheryEquipmentItems.EARMUFFS.values.map { it.get() }.toTypedArray())

        event.registerItem(object : IClientItemExtensions {
            override fun setupModelAnimations(
                entity: LivingEntity,
                stack: ItemStack,
                equipmentSlot: EquipmentSlot,
                model: Model,
                limbSwing: Float,
                limbSwingAmount: Float,
                partialTick: Float,
                ageInTicks: Float,
                netHeadYaw: Float,
                headPitch: Float
            ) {
                val robeFlap = witchClothesModel.body.getChild("robe_flap")

                robeFlap.xRot = max(max(witchClothesModel.leftLeg.xRot, witchClothesModel.rightLeg.xRot), 0.2182f)

                if (entity.isInvisible) {
                    witchClothesModel.setAllVisible(false)
                }
            }

            override fun getHumanoidArmorModel(
                entity: LivingEntity,
                stack: ItemStack,
                equipmentSlot: EquipmentSlot,
                original: HumanoidModel<*>
            ) = witchClothesModel

            override fun getDefaultDyeColor(stack: ItemStack): Int {
                val defaultColor = if (stack.`is`(WitcheryEquipmentItems.icySlippers)) {
                    0x77A9FF
                } else {
                    0x281A13
                }

                return FastColor.ARGB32.opaque(DyedItemColor.getOrDefault(stack, defaultColor))
            }
        }, WitcheryEquipmentItems.icySlippers, WitcheryEquipmentItems.WITCH_ROBES, WitcheryEquipmentItems.WITCH_HAT)

        event.registerMobEffect(object : IClientMobEffectExtensions {
            override fun renderInventoryIcon(
                instance: MobEffectInstance,
                screen: EffectRenderingInventoryScreen<*>,
                guiGraphics: GuiGraphics,
                x: Int,
                y: Int,
                blitOffset: Int
            ): Boolean {
                guiGraphics.blit(x, y + 7, 0, 18, 18, sprite())
                return true
            }

            override fun renderInventoryText(
                instance: MobEffectInstance,
                screen: EffectRenderingInventoryScreen<*>,
                guiGraphics: GuiGraphics,
                x: Int,
                y: Int,
                blitOffset: Int
            ): Boolean {
                val player = Minecraft.getInstance().player!!
                val tickRate = screen.minecraft.level!!.tickRateManager().tickrate()
                val effectId = PotionInsanity.getInsanityEffectId(player, tickRate)
                val effectName = PotionInsanity.insanityDescriptionId(effectId).asTranslated
                val font = screen.minecraft.font
                val durationText = StringUtil.formatTickDuration(PotionInsanity.fakeInsanityDuration(player, tickRate), 1f)

                guiGraphics.drawString(font, effectName, x + 10 + 18, y + 6, 16777215)
                guiGraphics.drawString(font, durationText, x + 10 + 18, y + 6 + 10, 8355711)

                return true
            }

            override fun renderGuiIcon(
                instance: MobEffectInstance,
                gui: Gui,
                guiGraphics: GuiGraphics,
                x: Int,
                y: Int,
                z: Float,
                alpha: Float,
            ): Boolean {
                guiGraphics.setColor(1.0f, 1.0f, 1.0f, alpha)
                guiGraphics.blit(x + 3, y + 3, 0, 18, 18, sprite())
                guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f)

                return true
            }

            private fun sprite(): TextureAtlasSprite {
                val minecraft = Minecraft.getInstance()

                val spriteId = PotionInsanity.getInsanityEffectId(minecraft.player!!, minecraft.level!!.tickRateManager().tickrate()).withPrefix("insanity/")
                val atlas = minecraft.mobEffectTextures

                return (atlas as TextureAtlasHolderSpriteInvoker).invokeGetSprite(spriteId)
            }
        }, WitcheryMobEffects.insanity)
    }

    fun resize(width: Int, height: Int) {
        bloomPostShader?.resize(width, height)
        NeoForge.EVENT_BUS.post(ResizePostProcessingEffectsEvent(width, height))
    }

    fun renderPostEffects(partialTicks: Float) {
        bloomPostShader?.process(partialTicks)
        lightSourcesRenderTarget?.clear(Minecraft.ON_OSX)

        NeoForge.EVENT_BUS.post(RenderPostProcessingEffectsEvent(partialTicks))
    }

    private fun <T : WitcheryNetworkPacket> registerClientboundPacketHandler(
        type: CustomPacketPayload.Type<T>,
        handler: T.(Player) -> Unit
    ) {
        val existingHandler = WitcheryNetworkChannel.packetHandlers[type]

        require(existingHandler == null) { "Attempted to set handler for packet type $type which already has handler" }

        WitcheryNetworkChannel.packetHandlers[type] = { packet, player ->
            @Suppress("UNCHECKED_CAST")
            (packet as T).handler(player)
        }
    }

    fun registerPacketHandlers() {
        registerClientboundPacketHandler(PacketUsePoppet.TYPE) {
            val minecraft = Minecraft.getInstance()

            minecraft.particleEngine.createTrackingEmitter(it, ParticleTypes.TOTEM_OF_UNDYING, 10)
            it.level()
                .playLocalSound(it.x, it.y, it.z, SoundEvents.EXPERIENCE_ORB_PICKUP, it.soundSource, 1.0f, 1.0f, false)
            minecraft.gameRenderer.displayItemActivation(ItemStack(poppet))
        }
    }

    fun registerItemOverrides() {
        ItemProperties.register(
            WitcheryGeneralItems.spearOfTheHuntsman,
            WitcheryResurrected.identifier("blocking")
        ) { stack, _, entity, _ ->
            if (entity != null && entity.isUsingItem && entity.useItem == stack) {
                1f
            } else {
                0f
            }
        }

        ItemProperties.register(
            WitcheryIngredientItems.DOOR_KEY,
            WitcheryResurrected.identifier("holding_key"),
            object : ClampedItemPropertyFunction {
                override fun unclampedCall(
                    stack: ItemStack,
                    level: ClientLevel?,
                    entity: LivingEntity?,
                    seed: Int
                ) = if (entity is Player) {
                    val carried = entity.containerMenu.carried

                    if (carried != stack && carried.`is`(WitcheryIngredientItems.DOOR_KEY)) {
                        1f
                    } else {
                        0f
                    }
                } else {
                    0f
                }
            })
    }

    fun registerBlockRenderTypes(setBlockRenderType: (Block, RenderType) -> Unit) {
        arrayOf(
            WitcheryBlocks.ALTAR,
            WitcheryBlocks.creativeAltar,

            WitcheryBlocks.ENDER_BRAMBLE,
            WitcheryBlocks.WILD_BRAMBLE,
            WitcheryBlocks.VOID_BRAMBLE,

            WitcheryBlocks.GLINT_WEED,
            WitcheryBlocks.EMBER_MOSS,

            WitcheryBlocks.GLYPH_RITUAL,
            WitcheryBlocks.GLYPH_OTHERWHERE,
            WitcheryBlocks.GLYPH_INFERNAL,
            WitcheryBlocks.HEART_GLYPH,

            WitcheryBlocks.KETTLE,
            WitcheryBlocks.DISTILLERY,

            WitcheryBlocks.POPPET_SHELF,

            WitcheryBlocks.artichokeCrop,
            WitcheryBlocks.belladonnaCrop,
            WitcheryBlocks.mandrakeCrop,
            WitcheryBlocks.snowbellCrop,

            WitcheryWoodTypes.ROWAN.sapling,
            WitcheryWoodTypes.ALDER.sapling,
            WitcheryWoodTypes.HAWTHORN.sapling,

            WitcheryBlocks.LEAPING_LILY,

            WitcheryBlocks.CANDELABRA_3,
            WitcheryBlocks.CANDELABRA_5,
            WitcheryBlocks.CANDELABRA_7,
            WitcheryBlocks.CANDELABRA_9,

            WitcheryBlocks.SPANISH_MOSS,

            WitcheryBlocks.ROWAN_DOOR,
        ).forEach {
            setBlockRenderType(it, RenderType.cutout())
        }

        setBlockRenderType(WitcheryBlocks.barrier, RenderType.translucent())

        for (woodType in WitcheryWoodType.KEY_MAPPER.values) {
            setBlockRenderType(woodType.pottedSapling, RenderType.cutout())
        }
    }

    fun registerItemRenderTypes(setItemRenderType: (Item, RenderType) -> Unit) {
        setItemRenderType(WitcheryGeneralItems.spearOfTheHuntsman, RenderType.cutout())
    }

    fun registerRenderers() {
        registerBookItemScreen(WitcheryBookItems.CIRCLE_MAGIC_BOOK, ::GuiCircleMagicBook)
        registerBookItemScreen(WitcheryBookItems.KETTLE_BREWING_BOOK, ::GuiKettleBrewingBook)
        registerBookItemScreen(WitcheryBookItems.biomesBook, ::GuiBiomesBook)

        WitcheryTileEntities.POPPET_SHELF.setRenderer(::RenderPoppetShelf)
        WitcheryTileEntities.DISTILLERY.setRenderer(::RenderDistillery)
        WitcheryTileEntities.GODDESS_STATUE.setRenderer(::RenderGoddess)
        WitcheryTileEntities.AREA_RITE_PROTECTION.setRenderer(::AreaRiteProtectionRenderer)

        WitcheryTileEntities.BARRIER.setRenderer(::RenderBarrier)
        WitcheryTileEntities.PLACED_ITEM.setRenderer(::RenderPlacedItem)
        WitcheryTileEntities.DEMON_HEART.setRenderer(::RenderDemonHeart)

        WitcheryTileEntities.ALDER_DOOR.setRenderer(::RenderDisguisedAlderDoor)
        WitcheryTileEntities.fluidCauldron.setRenderer(::RenderWitchCauldron)
        WitcheryTileEntities.KETTLE.setRenderer(::KettleRenderer)

        WitcheryTileEntities.candelabra.setRenderer(::CandelabraRenderer)

        WitcheryEntities.demon.setRenderer(::RenderDemon)
        WitcheryEntities.enchantedBroom.setRenderer(::RenderBroom)
        WitcheryEntities.kettleBrew.setRenderer(::ThrownItemRenderer)
        WitcheryEntities.mandrake.setRenderer(::RenderMandrake)
        WitcheryEntities.hornedHuntsman.setRenderer(::RenderHornedHuntsman)
        WitcheryEntities.ent.setRenderer(::RenderEnt)
        WitcheryEntities.wanderingSpirit.setRenderer(::RenderSpirit)
        WitcheryEntities.villageSpirit.setRenderer(::RenderSpirit)
        WitcheryEntities.spectralFamiliar.setRenderer(::RenderSpectralFamiliar)

        WitcheryEntities.illusionCreeper.setRenderer {
            RenderIllusion(
                it,
                CreeperModel(it.bakeLayer(ModelLayers.CREEPER)),
                ResourceLocation.parse("textures/entity/creeper/creeper.png")
            )
        }

        WitcheryEntities.illusionSpider.setRenderer {
            RenderIllusion(
                it,
                SpiderModel(it.bakeLayer(ModelLayers.SPIDER)),
                ResourceLocation.parse("textures/entity/spider/spider.png")
            )
        }

        WitcheryEntities.illusionZombie.setRenderer {
            RenderIllusion(it, object : AbstractZombieModel<EntityIllusion>(it.bakeLayer(ModelLayers.ZOMBIE)) {
                override fun isAggressive(entity: EntityIllusion) = entity.isAggressive
            }, ResourceLocation.parse("textures/entity/zombie/zombie.png"))
        }

        WitcheryEntities.huntsmansSpear.setRenderer(::ThrownItemRenderer)
        WitcheryEntities.spellEffect.setRenderer(::RenderSpellEffect)

        WitcheryEntities.treefyd.setRenderer(::RenderTreefyd)
    }

    fun <T : BlockEntity> RegisterClientExtensionsEvent.bindItemRenderer(
        item: Item,
        type: BlockEntityType<T>,
    ) {
        val block = if (item is BlockItem) {
            item.block
        } else {
            type.validBlocks.first()
        }

        val instance = type.create(BlockPos.ZERO, block.defaultBlockState())

        item.setBuiltInRenderer(instance!!, this)
    }

    fun addPlayerFormRenderer(creature: ResourceKey<PlayerForm>, renderer: () -> CreatureFormRenderer) {
        PlayerFormRenderingRegistry[creature] = renderer
    }

    fun registerBookItemScreen(item: Item, screenFactory: ItemStack.(hand: InteractionHand) -> Screen) {
        bookScreens[item] = screenFactory
    }

    fun quit() = WitcheryShaderReloader.cleanup()
}

fun Item.setBuiltInRenderer(instance: BlockEntity, event: RegisterClientExtensionsEvent) {
    val minecraft = Minecraft.getInstance()

    event.registerItem(object : IClientItemExtensions {
        override fun getCustomRenderer(): BlockEntityWithoutLevelRenderer {
            return object :
                BlockEntityWithoutLevelRenderer(minecraft.blockEntityRenderDispatcher, minecraft.entityModels) {
                override fun renderByItem(
                    stack: ItemStack,
                    displayContext: ItemDisplayContext,
                    poseStack: PoseStack,
                    buffer: MultiBufferSource,
                    packedLight: Int,
                    packedOverlay: Int
                ) {
                    val minecraft = Minecraft.getInstance()

                    instance.applyComponentsFromItemStack(stack)
                    minecraft.blockEntityRenderDispatcher.renderItem(instance, poseStack, buffer, packedLight, packedOverlay)
                }
            }
        }
    }, this)
}

fun <T : BlockEntity> BlockEntityType<T>.setRenderer(renderer: (context: BlockEntityRendererProvider.Context) -> BlockEntityRenderer<T>) {
    BlockEntityRenderers.register(this, renderer)
}

fun <T : Entity> EntityType<out T>.setRenderer(renderer: (context: EntityRendererProvider.Context) -> EntityRenderer<T>) {
    EntityRenderers.register(this, renderer)
}

class RenderPostProcessingEffectsEvent(val partialTick: Float) : Event()
class ResizePostProcessingEffectsEvent(val width: Int, val height: Int) : Event()
