package net.msrandom.witchery.infusions.client

import net.msrandom.witchery.infusions.WitcheryInfusions
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.renderer.entity.EntityRenderers
import net.minecraft.client.renderer.entity.ThrownItemRenderer
import net.minecraft.util.FastColor
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ArmorMaterial
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.DyedItemColor
import net.msrandom.witchery.client.WitcheryResurrectedClient
import net.msrandom.witchery.client.gui.medallion.GuiCreativeMedallion
import net.msrandom.witchery.client.setRenderer
import net.msrandom.witchery.infusions.entity.InfusionEntities
import net.msrandom.witchery.infusions.item.InfusionItems
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent
import net.neoforged.neoforge.client.gui.VanillaGuiLayers

@Suppress("unused")
@EventBusSubscriber(modid = WitcheryInfusions.MOD_ID, value = [Dist.CLIENT], bus = EventBusSubscriber.Bus.MOD)
object WitcheryInfusionsClient {
    @SubscribeEvent
    fun load(event: FMLClientSetupEvent) {
        event.enqueueWork {
            GuiCreativeMedallion.TABS.add(::InfusionsMedallionEntry)

            EntityRenderers.register(InfusionEntities.thrownEarth, ::RenderThrownEarth)
            InfusionEntities.shotSpiderWeb.setRenderer(::ThrownItemRenderer)
        }
    }

    @SubscribeEvent
    fun registerGuiLayers(event: RegisterGuiLayersEvent) {
        event.registerAbove(VanillaGuiLayers.FOOD_LEVEL, InfusionBarRenderer.LAYER_ID, InfusionBarRenderer::render)
        event.registerAbove(InfusionBarRenderer.LAYER_ID, CreaturePowerRenderer.LAYER_ID, CreaturePowerRenderer::render)
    }

    @SubscribeEvent
    fun registerClientExtensions(event: RegisterClientExtensionsEvent) {
        event.registerItem(object : IClientItemExtensions {
            override fun getHumanoidArmorModel(
                entity: LivingEntity,
                stack: ItemStack,
                equipmentSlot: EquipmentSlot,
                original: HumanoidModel<*>
            ) = WitcheryResurrectedClient.witchClothesModel

            override fun getDefaultDyeColor(stack: ItemStack) =
                FastColor.ARGB32.opaque(DyedItemColor.getOrDefault(stack, 0xFF226633u.toInt()))
        }, InfusionItems.seepingShoes)

        event.registerItem(object : IClientItemExtensions {
            override fun getHumanoidArmorModel(
                entity: LivingEntity,
                stack: ItemStack,
                equipmentSlot: EquipmentSlot,
                original: HumanoidModel<*>
            ) = WitcheryResurrectedClient.witchClothesModel

            override fun getArmorLayerTintColor(
                stack: ItemStack,
                entity: LivingEntity,
                layer: ArmorMaterial.Layer,
                layerIdx: Int,
                fallbackColor: Int,
            ) = if (layer.dyeable()) {
                0xFFDD0000u.toInt()
            } else {
                -1
            }
        }, InfusionItems.rubySlippers)
    }
}
