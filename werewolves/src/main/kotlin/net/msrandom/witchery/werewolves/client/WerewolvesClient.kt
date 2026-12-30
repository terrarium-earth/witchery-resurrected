package net.msrandom.witchery.werewolves.client

import net.minecraft.client.model.SkullModel
import net.minecraft.client.renderer.ItemBlockRenderTypes
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer
import net.minecraft.client.renderer.entity.FoxRenderer
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.material.Fluids
import net.msrandom.witchery.client.WitcheryResurrectedClient
import net.msrandom.witchery.client.WitcheryResurrectedClient.bindItemRenderer
import net.msrandom.witchery.client.setRenderer
import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.msrandom.witchery.werewolves.block.WerewolvesBlocks
import net.msrandom.witchery.werewolves.block.WolfHeadType
import net.msrandom.witchery.werewolves.block.entity.TransformationTileEntities
import net.msrandom.witchery.werewolves.client.renderer.block.RenderBeartrap
import net.msrandom.witchery.werewolves.client.renderer.block.RenderWolfAltar
import net.msrandom.witchery.werewolves.client.renderer.block.model.ModelBeartrap
import net.msrandom.witchery.werewolves.client.renderer.block.model.ModelWolfAltar
import net.msrandom.witchery.werewolves.client.renderer.entity.RenderHellhound
import net.msrandom.witchery.werewolves.client.renderer.entity.RenderWolfman
import net.msrandom.witchery.werewolves.client.transformation.WolfFormRenderer
import net.msrandom.witchery.werewolves.client.transformation.WolfmanFormRenderer
import net.msrandom.witchery.werewolves.entity.WerewolvesEntities
import net.msrandom.witchery.werewolves.traits.WerewolvesPlayerForms
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.EntityRenderersEvent
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent

@EventBusSubscriber(value = [Dist.CLIENT], modid = WitcheryWerewolves.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
object WerewolvesClient {
    @SubscribeEvent
    fun setup(event: FMLClientSetupEvent) {
        event.enqueueWork {
            TransformationTileEntities.wolfAltar.setRenderer(::RenderWolfAltar)
            TransformationTileEntities.beartrap.setRenderer(::RenderBeartrap)

            WerewolvesEntities.hellhound.setRenderer(::RenderHellhound)
            WerewolvesEntities.werewolf.setRenderer(::RenderWolfman)

            // Default to pale texture, override in mixin
            SkullBlockRenderer.SKIN_BY_TYPE[WolfHeadType.WOLF] = ResourceLocation.withDefaultNamespace("textures/entity/wolf/wolf.png")

            SkullBlockRenderer.SKIN_BY_TYPE[WolfHeadType.HELLHOUND] = RenderHellhound.TEXTURE
            SkullBlockRenderer.SKIN_BY_TYPE[WolfHeadType.FOX] = FoxRenderer.RED_FOX_TEXTURE

            WitcheryResurrectedClient.addPlayerFormRenderer(WerewolvesPlayerForms.WOLF, ::WolfFormRenderer)
            WitcheryResurrectedClient.addPlayerFormRenderer(WerewolvesPlayerForms.WOLFMAN, ::WolfmanFormRenderer)

            ItemBlockRenderTypes.setRenderLayer(WerewolvesBlocks.silverVat, RenderType.cutout())
            ItemBlockRenderTypes.setRenderLayer(WerewolvesBlocks.wolfsbaneCrop, RenderType.cutout())
        }
    }

    @SubscribeEvent
    fun createSkullModels(event: EntityRenderersEvent.CreateSkullModels) {
        event.registerSkullModel(WolfHeadType.WOLF, SkullModel(event.entityModelSet.bakeLayer(WolfHeadModels.WOLF)))
        event.registerSkullModel(WolfHeadType.HELLHOUND, SkullModel(event.entityModelSet.bakeLayer(WolfHeadModels.HELLHOUND)))
        event.registerSkullModel(WolfHeadType.FOX, SkullModel(event.entityModelSet.bakeLayer(WolfHeadModels.FOX)))
    }

    @SubscribeEvent
    fun registerModelLayers(event: EntityRenderersEvent.RegisterLayerDefinitions) {
        event.registerLayerDefinition(HellhoundModel.LAYER_LOCATION, HellhoundModel::createBodyLayer)
        event.registerLayerDefinition(WolfmanModel.LAYER_LOCATION, WolfmanModel::createBodyLayer)

        event.registerLayerDefinition(ModelBeartrap.LAYER_ID, ModelBeartrap::createLayer)
        event.registerLayerDefinition(ModelWolfAltar.LAYER_ID, ModelWolfAltar::createLayer)

        event.registerLayerDefinition(WolfHeadModels.WOLF, WolfHeadModels::createWolfHeadLayer)
        event.registerLayerDefinition(WolfHeadModels.HELLHOUND, WolfHeadModels::createHellhoundHeadLayer)
        event.registerLayerDefinition(WolfHeadModels.FOX, WolfHeadModels::createFoxHeadLayer)
    }

    @SubscribeEvent
    fun registerClientExtensions(event: RegisterClientExtensionsEvent) {
        event.bindItemRenderer(WerewolvesBlocks.wolfAltar.asItem(), TransformationTileEntities.wolfAltar)
        event.bindItemRenderer(WerewolvesBlocks.beartrap.asItem(), TransformationTileEntities.beartrap)
        event.bindItemRenderer(WerewolvesBlocks.wolftrap.asItem(), TransformationTileEntities.beartrap)
    }

    @SubscribeEvent
    fun registerBlockColors(event: RegisterColorHandlersEvent.Block) {
        event.register({ state, level, pos, tintIndex ->
            if (tintIndex == 0) {
                val fluidType = IClientFluidTypeExtensions.of(Fluids.WATER)
                if (level != null && pos != null) {
                    fluidType.getTintColor(state.fluidState, level, pos)
                } else {
                    fluidType.tintColor
                }
            } else {
                -1
            }
        }, WerewolvesBlocks.silverVat)
    }

    @SubscribeEvent
    fun registerItemColors(event: RegisterColorHandlersEvent.Item) {
        event.register({ _, tintIndex ->
            if (tintIndex == 0) {
                IClientFluidTypeExtensions.of(Fluids.WATER).tintColor
            } else {
                -1
            }
        }, WerewolvesBlocks.silverVat)
    }
}
