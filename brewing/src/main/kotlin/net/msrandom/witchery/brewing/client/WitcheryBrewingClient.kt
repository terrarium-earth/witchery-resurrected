package net.msrandom.witchery.brewing.client

import com.google.gson.JsonSyntaxException
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.shaders.Uniform
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.Minecraft
import net.minecraft.client.model.EntityModel
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.*
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers
import net.minecraft.client.renderer.entity.EntityRenderers
import net.minecraft.client.renderer.entity.LivingEntityRenderer
import net.minecraft.client.renderer.entity.NoopRenderer
import net.minecraft.client.renderer.entity.ThrownItemRenderer
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction
import net.minecraft.client.renderer.item.ItemProperties
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.FastColor
import net.minecraft.util.Mth
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockAndTintGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.FluidState
import net.msrandom.witchery.brewing.WitcheryBrewing
import net.msrandom.witchery.brewing.actions.SplashBrewData
import net.msrandom.witchery.brewing.block.BrewingBlocks
import net.msrandom.witchery.brewing.block.entity.BrewingTileEntities
import net.msrandom.witchery.brewing.block.entity.TileEntityFluidBrew
import net.msrandom.witchery.brewing.client.gui.book.BrewingBookScreen
import net.msrandom.witchery.brewing.client.gui.inventory.GuiBrewBag
import net.msrandom.witchery.brewing.client.gui.inventory.GuiLeonardsUrn
import net.msrandom.witchery.brewing.client.renderer.GasNoopBrewRenderer
import net.msrandom.witchery.brewing.client.renderer.entity.ModelLeonard
import net.msrandom.witchery.brewing.client.renderer.entity.RenderLeonard
import net.msrandom.witchery.brewing.client.renderer.layer.LayerPotionOverlay
import net.msrandom.witchery.brewing.entity.BrewingEntities
import net.msrandom.witchery.brewing.fluid.BrewingFluids
import net.msrandom.witchery.brewing.inventory.BrewingContainers
import net.msrandom.witchery.brewing.item.*
import net.msrandom.witchery.brewing.potion.BrewingPotions
import net.msrandom.witchery.client.RenderPostProcessingEffectsEvent
import net.msrandom.witchery.client.ResizePostProcessingEffectsEvent
import net.msrandom.witchery.client.WitcheryResurrectedClient
import net.msrandom.witchery.client.renderer.entity.RenderSpirit
import net.msrandom.witchery.client.setRenderer
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.item.ItemTaglockKit
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.*
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent
import net.neoforged.neoforge.client.gui.VanillaGuiLayers
import net.neoforged.neoforge.fluids.FluidStack
import org.apache.logging.log4j.LogManager
import org.joml.Matrix4f
import org.joml.Quaternionf
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL12
import org.lwjgl.opengl.GL13
import java.io.IOException
import kotlin.math.atan2

@EventBusSubscriber(value = [Dist.CLIENT], modid = WitcheryBrewing.MOD_ID)
object WitcheryBrewingClient {
    private val WATER_STILL = ResourceLocation.withDefaultNamespace("block/water_still")
    private val WATER_FLOW = ResourceLocation.withDefaultNamespace("block/water_flow")

    private val LOGGER = LogManager.getLogger()

    private var gasShader: ShaderInstance? = null

    var gasPostShader: PostChain? = null
        private set

    @SubscribeEvent
    fun initialize(event: FMLClientSetupEvent) {
        WitcheryBrewing.brewBagHandler = BrewBagClientHandler

        event.enqueueWork {
            EntityRenderers.register(BrewingEntities.leonard, ::RenderLeonard)
            EntityRenderers.register(BrewingEntities.brew, ::ThrownItemRenderer)
            EntityRenderers.register(BrewingEntities.brewSpell, ::ThrownItemRenderer)
            EntityRenderers.register(BrewingEntities.areaBrewEffectCloud, ::NoopRenderer)

            // EntityRenderers.register(BrewingEntities.droplet, ::ThrownItemRenderer)

            BlockEntityRenderers.register(BrewingTileEntities.gasBrew, ::GasNoopBrewRenderer)

            BrewingEntities.lostSoul.setRenderer(::RenderSpirit)

            WitcheryResurrectedClient.registerBookItemScreen(BrewingItems.witchesBrewsBook, ::BrewingBookScreen)

            ItemBlockRenderTypes.setRenderLayer(BrewingFluids.liquidBrew, RenderType.translucent())
            ItemBlockRenderTypes.setRenderLayer(BrewingFluids.flowingLiquidBrew, RenderType.translucent())
            ItemBlockRenderTypes.setRenderLayer(BrewingFluids.disease, RenderType.translucent())

            ItemProperties.register(
                BrewingItems.endlessWaterBrew,
                WitcheryBrewing.identifier("fullness"),
                object : ClampedItemPropertyFunction {
                    override fun unclampedCall(
                        stack: ItemStack,
                        level: ClientLevel?,
                        entity: LivingEntity?,
                        seed: Int
                    ) = 1f - (BrewingItems.endlessWaterBrew.getUsedAmount(stack) / ItemEndlessWaterBrew.CAPACITY.toFloat())
                })

            ItemProperties.register(
                BrewingItems.brewComponentPouch,
                WitcheryBrewing.identifier("open"),
                object : ClampedItemPropertyFunction {
                    override fun unclampedCall(
                        stack: ItemStack,
                        level: ClientLevel?,
                        entity: LivingEntity?,
                        seed: Int
                    ) = if (entity != null && (entity.mainHandItem == stack || entity.offhandItem == stack)) {
                        val container = ComponentPouchItem.activeContainer(stack)

                        if (container.nonEmptyItems().iterator().hasNext()) {
                            1f
                        } else {
                            0f
                        }
                    } else {
                        0f
                    }
                })

            ItemProperties.register(
                BrewingItems.playerCompass,
                WitcheryBrewing.identifier("angle"),
                object : ClampedItemPropertyFunction {
                    var rotation = 0.0
                    var rota = 0.0
                    var lastUpdateTick = 0L

                    override fun unclampedCall(
                        stack: ItemStack,
                        level: ClientLevel?,
                        entity: LivingEntity?,
                        seed: Int
                    ): Float {
                        if (entity == null && !stack.isFramed) return Math.random().toFloat()
                        val currentEntity = entity ?: stack.frame!!
                        val currentWorld = level ?: currentEntity.level()

                        return if (stack.has(WitcheryComponents.entityBinding)) {
                            var angle: Double
                            val target = ItemTaglockKit.getBoundEntity(currentWorld, stack)
                            // TODO (release, dreams)
                            if (target != null && (target.level().dimension() == currentEntity.level().dimension()/* || target.world.provider.canRespawnHere() && WitcheryDimensions.SPIRIT_WORLD.isInDimension(currentEntity)*/)) {
                                var entityRotation = currentEntity.yRot.toDouble()
                                entityRotation = Mth.positiveModulo(entityRotation / 360.0, 1.0)
                                val targetAngle = atan2(
                                    currentEntity.z - target.z,
                                    currentEntity.x - target.x
                                ) / (Math.PI * 2.0)
                                angle = 0.5 - (entityRotation - 0.25 - targetAngle)
                            } else {
                                angle = Math.random()
                            }
                            angle = wobble(currentWorld, angle)
                            Mth.positiveModulo(angle.toFloat(), 1.0f)
                        } else {
                            Mth.positiveModulo(wobble(currentWorld, Math.random()).toFloat(), 1.0f)
                        }
                    }

                    private fun wobble(world: Level, wobble: Double): Double {
                        if (world.gameTime != lastUpdateTick) {
                            lastUpdateTick = world.gameTime
                            var rotationDelta = wobble - rotation
                            rotationDelta = Mth.positiveModulo(rotationDelta + 0.5, 1.0) - 0.5
                            rota += rotationDelta * 0.1
                            rota *= 0.8
                            rotation = Mth.positiveModulo(rotation + rota, 1.0)
                        }
                        return rotation
                    }
                })
        }
    }

    @SubscribeEvent
    fun renderPlayer(event: RenderPlayerEvent.Post) {
        val player = event.entity
        if (player.hasEffect(BrewingPotions.inferno)) {
            Minecraft.getInstance().entityRenderDispatcher.renderFlame(event.poseStack, event.multiBufferSource, player, Quaternionf())
        }
    }

    @SubscribeEvent
    fun registerBlockColors(event: RegisterColorHandlersEvent.Block) {
        event.register(
            { _, world, pos, _ ->
                if (world != null && pos != null) {
                    0xFF208030u.toInt()
                } else {
                    0xFF71C35Cu.toInt()
                }
            },
            BrewingBlocks.spreadingLily,
        )
    }

    @SubscribeEvent
    fun registerItemColors(event: RegisterColorHandlersEvent.Item) {
        event.register(
            { stack, tintIndex ->
                if (tintIndex == 0) ItemCombustionBrew.COLORS[ItemCombustionBrew.getLevel(stack)] else -1
            },
            BrewingItems.combustionBrew
        )

        event.register(
            { _, tintIndex ->
                if (tintIndex == 1) {
                    0xFF0000FFu.toInt()
                } else {
                    -1
                }
            },
            BrewingItems.endlessWaterBrew
        )

        event.register(
            { stack, _ -> IClientItemExtensions.of(stack).getDefaultDyeColor(stack) },
            BrewingItems.brewBag
        )

        event.register(
            { stack, index ->
                if (index != 0) {
                    return@register -1
                }

                stack.get(BrewingComponents.drinkableBrewData)?.color ?: -1
            },
            BrewingItems.brew,
        )

        event.register(
            { stack, index ->
                if (index != 0) {
                    return@register -1
                }

                stack.get(BrewingComponents.splashBrewData)?.color ?: -1
            },
            BrewingItems.splashBrew,
            BrewingItems.lingeringBrew,
        )
    }

    @SubscribeEvent
    fun addLayers(event: EntityRenderersEvent.AddLayers) {
        val entityRenderDispatcher = Minecraft.getInstance().entityRenderDispatcher

        val vinesTexture = WitcheryBrewing.identifier("textures/entities/vine_overlay.png")
        val thornsTexture = WitcheryBrewing.identifier("textures/entities/cactus_overlay.png")
        val diseaseTexture = WitcheryBrewing.identifier("textures/entities/disease_overlay.png")

        val renderers =
            (entityRenderDispatcher.renderers.values.asSequence() + entityRenderDispatcher.playerRenderers.values).filterIsInstance<LivingEntityRenderer<LivingEntity, EntityModel<LivingEntity>>>()

        for (renderer in renderers) {
            renderer.addLayer(LayerPotionOverlay(renderer, BrewingPotions.vines, vinesTexture))
            renderer.addLayer(LayerPotionOverlay(renderer, BrewingPotions.thorns, thornsTexture))
            renderer.addLayer(LayerPotionOverlay(renderer, BrewingPotions.disease, diseaseTexture))
        }
    }

    @SubscribeEvent
    fun registerGuiLayers(event: RegisterGuiLayersEvent) {
        event.registerAbove(VanillaGuiLayers.FOOD_LEVEL, BrewBagSlotRenderer.LAYER_ID, BrewBagSlotRenderer::render)
    }

    @SubscribeEvent
    fun registerModelLayers(event: EntityRenderersEvent.RegisterLayerDefinitions) {
        event.registerLayerDefinition(ModelLeonard.MODEL_LAYER, ModelLeonard::createLayer)
    }

    @SubscribeEvent
    fun registerScreens(event: RegisterMenuScreensEvent) {
        event.register(BrewingContainers.brewBag, ::GuiBrewBag)
        event.register(BrewingContainers.leonardsUrn, ::GuiLeonardsUrn)
    }

    @SubscribeEvent
    fun register(event: RegisterClientExtensionsEvent) {
        fun brewColor(splashBrewData: SplashBrewData?, fallback: Int) =
            splashBrewData?.color?.let {
                FastColor.ARGB32.color(0xFF, it)
            } ?: fallback

        event.registerFluidType(object : IClientFluidTypeExtensions {
            override fun getTintColor() = 0xFF6A2300u.toInt()
            override fun getFlowingTexture() = WATER_FLOW
            override fun getStillTexture() = WATER_STILL
        }, BrewingFluids.diseaseType)

        event.registerFluidType(object : IClientFluidTypeExtensions {
            override fun getTintColor() = 0xFF33AA33u.toInt()

            override fun getTintColor(state: FluidState, getter: BlockAndTintGetter, pos: BlockPos) =
                brewColor((getter.getBlockEntity(pos) as? TileEntityFluidBrew<*>)?.brewData, tintColor)

            override fun getTintColor(stack: FluidStack) =
                brewColor(stack.get(BrewingComponents.splashBrewData), tintColor)

            override fun getFlowingTexture() = WATER_FLOW
            override fun getStillTexture() = WATER_STILL

            override fun renderFluid(
                fluidState: FluidState,
                getter: BlockAndTintGetter,
                pos: BlockPos,
                vertexConsumer: VertexConsumer,
                blockState: BlockState,
            ) = true
        }, BrewingFluids.gasBrewType)

        event.registerFluidType(object : IClientFluidTypeExtensions {
            override fun getTintColor() = 0xFF000044u.toInt()

            override fun getTintColor(state: FluidState, getter: BlockAndTintGetter, pos: BlockPos) =
                brewColor((getter.getBlockEntity(pos) as? TileEntityFluidBrew<*>)?.brewData, tintColor)

            override fun getTintColor(stack: FluidStack) =
                brewColor(stack.get(BrewingComponents.splashBrewData), tintColor)

            override fun getFlowingTexture() = WATER_FLOW
            override fun getStillTexture() = WATER_STILL
        }, BrewingFluids.liquidBrewType)

        event.registerItem(object : IClientItemExtensions {
            private val renderer = ComponentPouchRenderer()

            override fun getCustomRenderer() = renderer
        }, BrewingItems.brewComponentPouch)
    }

    @SubscribeEvent
    fun registerShaders(event: RegisterShadersEvent) {
        val gasShaderId = WitcheryBrewing.identifier("gas")

/*
        try {
            val shader =
                ShaderInstance(event.resourceProvider, gasShaderId, DefaultVertexFormat.BLOCK)

            event.registerShader(shader) {
                gasShader = it
            }
        } catch (exception: IOException) {
            LOGGER.warn("Failed to load shader: $gasShaderId", exception)
            gasShader = null
        } catch (exception: JsonSyntaxException) {
            LOGGER.warn("Failed to load shader: $gasShaderId", exception)
            gasShader = null
        }

*/
        val client = Minecraft.getInstance()

        GasRenderer.loadShaders(client, event)

        val gasPostShaderId = WitcheryBrewing.identifier("shaders/post/gas.json")

        gasPostShader?.close()

        try {
            gasPostShader =
                PostChain(client.textureManager, event.resourceProvider, client.mainRenderTarget, gasPostShaderId).apply {
                    resize(client.window.width, client.window.height)
                }
        } catch (exception: IOException) {
            LOGGER.warn("Failed to load shader: $gasPostShaderId", exception)
            gasPostShader = null
        } catch (exception: JsonSyntaxException) {
            LOGGER.warn("Failed to load shader: $gasPostShaderId", exception)
            gasPostShader = null
        }
    }

    private var modelViewMat = Matrix4f()

    @SubscribeEvent
    fun renderGasFluids(event: RenderLevelStageEvent) {
        when (event.stage) {
            RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES -> {
                GasRenderer.buildVolumes()
            }
            RenderLevelStageEvent.Stage.AFTER_PARTICLES -> {
                GasRenderer.drawVolumes()
                modelViewMat = RenderSystem.getModelViewMatrix()
            }
        }
    }

    @SubscribeEvent
    fun resize(event: ResizePostProcessingEffectsEvent) {
        GasRenderer.reload(event.width, event.height)
        gasPostShader?.resize(event.width, event.height)
    }

    @SubscribeEvent
    fun blitGases(event: RenderPostProcessingEffectsEvent) {
        gasPostShader?.passes?.get(0)?.effect?.let {
            val gameRenderer = Minecraft.getInstance().gameRenderer

            it.safeGetUniform("WorldProjMat").set(Matrix4f(RenderSystem.getProjectionMatrix()))
            it.safeGetUniform("WorldModelViewMat").set(Matrix4f(modelViewMat))
            it.safeGetUniform("CameraPosition").set(gameRenderer.mainCamera.position.toVector3f())
            it.safeGetUniform("FarPlane").set(gameRenderer.depthFar)
            it.safeGetUniform("GameTime").set(RenderSystem.getShaderGameTime())

            val textureIndex = it.samplerNames.indexOf("DensityFieldSampler")

            if (textureIndex >= 0) {
                val samplerLocation = it.samplerLocations[textureIndex]

                it.apply()
                RenderSystem.activeTexture(GL13.GL_TEXTURE0 + textureIndex)
                GL11.glBindTexture(GL12.GL_TEXTURE_3D, GasRenderer.densityTextureId)
                Uniform.uploadInteger(samplerLocation, textureIndex)
            }
        }

        //gasPostShader?.process(event.partialTick)

        GasRenderer.clear()
    }

    @SubscribeEvent
    fun registerAdditionalModels(event: ModelEvent.RegisterAdditional) {
        event.register(ComponentPouchRenderer.closedModel)
        event.register(ComponentPouchRenderer.layer1Model)
        event.register(ComponentPouchRenderer.layer2Model)
    }

    @SubscribeEvent
    fun registerTooltips(event: RegisterClientTooltipComponentFactoriesEvent) {
        event.register(ComponentPouchItem.PouchTooltipComponent::class.java, ::ClientPouchTooltip)
    }
}
