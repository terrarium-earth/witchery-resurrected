package net.msrandom.witchery.vampires.client

import net.msrandom.witchery.vampires.WitcheryVampires
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.VertexFormat
import net.minecraft.Util
import net.minecraft.client.Minecraft
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.renderer.ItemBlockRenderTypes
import net.minecraft.client.renderer.RenderStateShard
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.BatRenderer
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManagerReloadListener
import net.minecraft.util.FastColor
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.DyedItemColor
import net.msrandom.witchery.client.WitcheryResurrectedClient
import net.msrandom.witchery.client.WitcheryResurrectedClient.bindItemRenderer
import net.msrandom.witchery.client.setRenderer
import net.msrandom.witchery.vampires.block.VampireBlocks
import net.msrandom.witchery.vampires.block.entity.TransformationTileEntities
import net.msrandom.witchery.vampires.client.gui.BloodBarRenderer
import net.msrandom.witchery.vampires.client.gui.VampireAbilitiesRenderer
import net.msrandom.witchery.vampires.client.gui.VampireBloodIndicatorOverlayRenderer
import net.msrandom.witchery.vampires.client.gui.VampireSelectedAbilityTextHighlightRenderer
import net.msrandom.witchery.vampires.client.gui.book.GuiImmortalObservationsBook
import net.msrandom.witchery.vampires.client.model.*
import net.msrandom.witchery.vampires.client.renderer.block.RenderCoffin
import net.msrandom.witchery.vampires.client.renderer.entity.RenderElle
import net.msrandom.witchery.vampires.client.renderer.entity.RenderLilith
import net.msrandom.witchery.vampires.client.renderer.entity.RenderSunGrenade
import net.msrandom.witchery.vampires.client.renderer.entity.RenderVampire
import net.msrandom.witchery.vampires.client.transformation.BatFormRenderer
import net.msrandom.witchery.vampires.entity.VampireEntities
import net.msrandom.witchery.vampires.item.VampireItems
import net.msrandom.witchery.vampires.traits.TransformationCreatureForms
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.EntityRenderersEvent
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent
import net.neoforged.neoforge.client.gui.VanillaGuiLayers

private val translucentArmorRenderType = Util.memoize { texture: ResourceLocation ->
    RenderType.create(
        "translucent_armor_cutout_no_cull",
        DefaultVertexFormat.NEW_ENTITY,
        VertexFormat.Mode.QUADS,
        1536,
        true,
        false,
        RenderType.CompositeState.builder()
            .setShaderState(RenderStateShard.RENDERTYPE_ARMOR_CUTOUT_NO_CULL_SHADER)
            .setTextureState(RenderStateShard.TextureStateShard(texture, false, false))
            .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
            .setCullState(RenderStateShard.NO_CULL)
            .setLightmapState(RenderStateShard.LIGHTMAP)
            .setOverlayState(RenderStateShard.OVERLAY)
            .setLayeringState(RenderStateShard.VIEW_OFFSET_Z_LAYERING)
            .createCompositeState(true),
    )
}

internal fun getArmorRenderType(texture: ResourceLocation) = if ("_correction" in texture.path) {
    translucentArmorRenderType.apply(texture)
} else {
    RenderType.armorCutoutNoCull(texture)
}

@EventBusSubscriber(value = [Dist.CLIENT], modid = WitcheryVampires.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
object WitcheryVampiresClient {
    private lateinit var metallicVampireArmorModel: HumanoidModel<*>

    @SubscribeEvent
    fun setup(event: FMLClientSetupEvent) {
        event.enqueueWork {
            TransformationTileEntities.coffin.setRenderer(::RenderCoffin)

            VampireEntities.vampire.setRenderer(::RenderVampire)
            VampireEntities.lilith.setRenderer(::RenderLilith)
            VampireEntities.elle.setRenderer(::RenderElle)
            VampireEntities.attackBat.setRenderer(::BatRenderer)
            VampireEntities.sunGrenade.setRenderer(::RenderSunGrenade)

            WitcheryResurrectedClient.registerBookItemScreen(
                VampireItems.immortalObservationsBook,
                ::GuiImmortalObservationsBook,
            )

            WitcheryResurrectedClient.addPlayerFormRenderer(TransformationCreatureForms.BAT, ::BatFormRenderer)

            ItemBlockRenderTypes.setRenderLayer(VampireBlocks.garlic, RenderType.cutout())
            ItemBlockRenderTypes.setRenderLayer(VampireBlocks.garlicGarland, RenderType.cutout())
        }
    }

    @SubscribeEvent
    fun registerReloadListeners(event: RegisterClientReloadListenersEvent) {
        val entityModels = Minecraft.getInstance().entityModels

        event.registerReloadListener(ResourceManagerReloadListener {
            MasculineVampireArmor.SET.bakeModels(entityModels)
            FeminineVampireArmor.SET.bakeModels(entityModels)

            metallicVampireArmorModel = MetallicVampireArmor(entityModels.bakeLayer(MetallicVampireArmor.LAYER))
        })
    }

    @SubscribeEvent
    fun registerModelLayers(event: EntityRenderersEvent.RegisterLayerDefinitions) {
        MasculineVampireArmor.SET.registerLayers(event)
        FeminineVampireArmor.SET.registerLayers(event)

        event.registerLayerDefinition(MetallicVampireArmor.LAYER, MetallicVampireArmor::createLayer)

        event.registerLayerDefinition(ModelVampire.LAYER, ModelVampire::createLayer)
        event.registerLayerDefinition(RenderElle.MODEL_LAYER, RenderElle::createLayer)

        event.registerLayerDefinition(ModelCoffin.Head.LAYER_LOCATION, ModelCoffin.Head::createLayer)
        event.registerLayerDefinition(ModelCoffin.Foot.LAYER_LOCATION, ModelCoffin.Foot::createLayer)

        event.registerLayerDefinition(ModelLilith.Naga.LAYER_LOCATION, ModelLilith.Naga::createLayer)
        event.registerLayerDefinition(ModelLilith.Human.LAYER_LOCATION, ModelLilith.Human::createLayer)
    }

    @SubscribeEvent
    fun registerGuiLayers(event: RegisterGuiLayersEvent) {
        event.registerAbove(VanillaGuiLayers.FOOD_LEVEL, BloodBarRenderer.LAYER_ID, BloodBarRenderer::render)
        event.registerAbove(
            VanillaGuiLayers.OVERLAY_MESSAGE,
            VampireBloodIndicatorOverlayRenderer.LAYER_ID,
            VampireBloodIndicatorOverlayRenderer::render
        )
        event.registerAbove(
            VanillaGuiLayers.OVERLAY_MESSAGE,
            VampireSelectedAbilityTextHighlightRenderer.LAYER_ID,
            VampireSelectedAbilityTextHighlightRenderer::render
        )
        event.registerAbove(
            VanillaGuiLayers.HOTBAR,
            VampireAbilitiesRenderer.LAYER_ID,
            VampireAbilitiesRenderer::render
        )
    }

    @SubscribeEvent
    fun registerClientExtensions(event: RegisterClientExtensionsEvent) {
        for (coffin in VampireBlocks.COFFINS) {
            val item = coffin.value.get().asItem()

            event.bindItemRenderer(item, TransformationTileEntities.coffin)
        }

        fun color(stack: ItemStack) =
            FastColor.ARGB32.opaque(DyedItemColor.getOrDefault(stack, 0xFFCC0000u.toInt()))

        event.registerItem(
            object : IClientItemExtensions {
                override fun getHumanoidArmorModel(
                    entity: LivingEntity,
                    stack: ItemStack,
                    equipmentSlot: EquipmentSlot,
                    original: HumanoidModel<*>,
                ): HumanoidModel<*> {
                    return MasculineVampireArmor.SET.getModel(entity)
                }

                override fun getDefaultDyeColor(stack: ItemStack) = color(stack)
            },
            VampireItems.vampireTopHat,
            VampireItems.vampireWaistCoat,
            VampireItems.vampirePants,
            VampireItems.vampireShoes,
        )

        event.registerItem(
            object : IClientItemExtensions {
                override fun getHumanoidArmorModel(
                    entity: LivingEntity,
                    stack: ItemStack,
                    equipmentSlot: EquipmentSlot,
                    original: HumanoidModel<*>
                ): HumanoidModel<*> {
                    return FeminineVampireArmor.SET.getModel(entity)
                }

                override fun getDefaultDyeColor(stack: ItemStack) = color(stack)
            },
            VampireItems.vampireVeilHat,
            VampireItems.vampireCorset,
            VampireItems.vampireSkirt,
            VampireItems.vampireHeels,
        )

        event.registerItem(
            object : IClientItemExtensions {
                override fun getHumanoidArmorModel(
                    entity: LivingEntity,
                    stack: ItemStack,
                    equipmentSlot: EquipmentSlot,
                    original: HumanoidModel<*>
                ): HumanoidModel<*> {
                    return metallicVampireArmorModel
                }

                override fun getDefaultDyeColor(stack: ItemStack) = color(stack)
            },
            VampireItems.vampireHelmet,
            VampireItems.vampireChestplate,
            VampireItems.vampireLeggings,
            VampireItems.vampireBoots,
        )
    }

    @SubscribeEvent
    fun onRegisterBlockColors(event: RegisterColorHandlersEvent.Block) {
        // TODO Move to texture
        event.register({ _, _, _, _ ->
            0xFFFF0000u.toInt()
        }, VampireBlocks.bloodCrucible)
    }

    @SubscribeEvent
    fun onRegisterItemColors(event: RegisterColorHandlersEvent.Item) {
        event.register(
            { stack, tintIndex ->
                if (tintIndex == 0) {
                    IClientItemExtensions.of(stack).getDefaultDyeColor(stack)
                } else {
                    -1
                }
            },
            /*            TransformationItems.dawnHunterHat,
                        TransformationItems.dawnHunterCoat,
                        TransformationItems.dawnHunterLeggings,
                        TransformationItems.dawnHunterBoots,*/
            VampireItems.vampireTopHat,
            VampireItems.vampireHelmet,
            VampireItems.vampireWaistCoat,
            VampireItems.vampireCorset,
            VampireItems.vampireChestplate,
            VampireItems.vampirePants,
            VampireItems.vampireSkirt,
            VampireItems.vampireShoes
        )
        /*
                event.register(
                    { stack, tintIndex ->
                        if (tintIndex == 0 && stack.hasTag() && stack.getOrCreateTag().contains("Color")) stack.getOrCreateTag()
                            .getInt("Color") else -1
                    },
                    VampireItems.sunGrenade
                )
                */
    }
}
