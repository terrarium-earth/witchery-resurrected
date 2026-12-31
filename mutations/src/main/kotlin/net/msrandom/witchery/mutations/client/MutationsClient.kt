package net.msrandom.witchery.mutations.client

import net.msrandom.witchery.mutations.WitcheryMutations
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.renderer.ItemBlockRenderTypes
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRenderers
import net.minecraft.client.renderer.item.ItemProperties
import net.minecraft.util.FastColor
import net.minecraft.world.item.DyeColor
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.client.WitcheryResurrectedClient
import net.msrandom.witchery.client.WitcheryResurrectedClient.bindItemRenderer
import net.msrandom.witchery.client.setRenderer
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.mutations.WitcheryPlayerForms
import net.msrandom.witchery.mutations.block.MutationBlocks
import net.msrandom.witchery.mutations.block.entity.MutationTileEntities
import net.msrandom.witchery.mutations.client.renderer.GrassperRenderer
import net.msrandom.witchery.mutations.client.renderer.NewtFormRenderer
import net.msrandom.witchery.mutations.client.renderer.RenderLeechChest
import net.msrandom.witchery.mutations.client.renderer.RenderParasyticLouse
import net.msrandom.witchery.mutations.client.renderer.entity.NewtRenderer
import net.msrandom.witchery.mutations.client.renderer.entity.RenderOwl
import net.msrandom.witchery.mutations.client.renderer.entity.RenderWingedMonkey
import net.msrandom.witchery.mutations.client.renderer.entity.model.ModelOwl
import net.msrandom.witchery.mutations.entity.MutationEntities
import net.msrandom.witchery.mutations.item.MutationComponents
import net.msrandom.witchery.mutations.item.MutationItems
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.EntityRenderersEvent
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent

fun offsetColor(color: DyeColor, red: Float, green: Float, blue: Float, multiplier: Float): Int {
    val c = color.textureDiffuseColor
    val r = (c ushr 16 and 0xFF) / 255f
    val g = (c ushr 8 and 0xFF) / 255f
    val b = (c and 0xFF) / 255f

    return FastColor.ARGB32.colorFromFloat(
        1f,
        r * multiplier + red,
        g * multiplier + green,
        b * multiplier + blue,
    )
}

@EventBusSubscriber(value = [Dist.CLIENT], modid = WitcheryMutations.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
object MutationsClient {
    /*
        TODO (release)
        GuiHerbologyBook.PAGES.add(ItemStack(MutationBlocks.grassper))
        GuiHerbologyBook.PAGES.add(ItemStack(MutationBlocks.emptyCritterSnare))
        GuiHerbologyBook.PAGES.add(ItemStack(MutationBlocks.bloodPoppy))
         */

    @SubscribeEvent
    fun setup(event: FMLClientSetupEvent) {
        event.enqueueWork {
            EntityRenderers.register(MutationEntities.parasyticLouse, ::RenderParasyticLouse)
            EntityRenderers.register(MutationEntities.newt, ::NewtRenderer)
            EntityRenderers.register(MutationEntities.owl, ::RenderOwl)
            EntityRenderers.register(MutationEntities.wingedMonkey, ::RenderWingedMonkey)

            MutationTileEntities.leechChest.setRenderer(::RenderLeechChest)
            MutationTileEntities.grassper.setRenderer(::GrassperRenderer)

            ItemBlockRenderTypes.setRenderLayer(MutationBlocks.bloodPoppy, RenderType.cutout())
            ItemBlockRenderTypes.setRenderLayer(MutationBlocks.critterSnare, RenderType.cutout())

            WitcheryResurrectedClient.addPlayerFormRenderer(WitcheryPlayerForms.NEWT, ::NewtFormRenderer)

            WitcheryResurrectedClient.registerBookItemScreen(MutationItems.mutationsBook, ::MutationsBookScreen)

            ItemProperties.register(
                MutationBlocks.critterSnare.asItem(),
                WitcheryMutations.identifier("full")
            ) { stack, _, _, _ ->
                if (stack.has(MutationComponents.trappedCreature)) {
                    1f
                } else {
                    0f
                }
            }
        }
    }

    @SubscribeEvent
    fun registerClientExtensions(event: RegisterClientExtensionsEvent) {
        event.bindItemRenderer(MutationBlocks.grassper.asItem(), MutationTileEntities.grassper)
        event.bindItemRenderer(MutationBlocks.leechChest.asItem(), MutationTileEntities.leechChest)
    }

    @SubscribeEvent
    fun createModelLayers(event: EntityRenderersEvent.RegisterLayerDefinitions) {
        event.registerLayerDefinition(ModelLeechChest.MODEL_LAYER, ModelLeechChest::createLayer)

        event.registerLayerDefinition(ModelOwl.MODEL_LAYER) { ModelOwl.createLayer(CubeDeformation.NONE) }

        event.registerLayerDefinition(NewtModel.LAYER_LOCATION, NewtModel::createBodyLayer)

        event.registerLayerDefinition(WingedMonkeyModel.LAYER_LOCATION) { WingedMonkeyModel.createBodyLayer(CubeDeformation.NONE) }
        event.registerLayerDefinition(WingedMonkeyModel.VEST_LOCATION) { WingedMonkeyModel.createBodyLayer(CubeDeformation(0.2f)) }
        event.registerLayerDefinition(WingedMonkeyModel.FEZ_LOCATION) { WingedMonkeyModel.createFez() }

        event.registerLayerDefinition(ParasyticLouseModel.LAYER_LOCATION, ParasyticLouseModel::createBodyLayer)
    }
}
