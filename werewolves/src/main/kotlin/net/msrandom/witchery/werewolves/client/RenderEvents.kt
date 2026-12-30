package net.msrandom.witchery.werewolves.client

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen
import net.minecraft.client.gui.screens.inventory.InventoryScreen
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.BlockItem
import net.minecraft.world.level.block.AbstractSkullBlock
import net.msrandom.witchery.init.currentForm
import net.msrandom.witchery.werewolves.PlayerWerewolfInventory
import net.msrandom.witchery.werewolves.block.BlockBeartrap
import net.msrandom.witchery.werewolves.block.WolfHeadType
import net.msrandom.witchery.werewolves.traits.WerewolvesPlayerForms
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.EventPriority
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent
import net.neoforged.neoforge.client.event.RenderHighlightEvent
import net.neoforged.neoforge.client.event.RenderPlayerEvent
import net.neoforged.neoforge.client.event.ScreenEvent
import net.neoforged.neoforge.client.gui.VanillaGuiLayers

@EventBusSubscriber(value = [Dist.CLIENT], modid = WitcheryWerewolves.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
object RenderEvents {
    private var pushed = false

    @SubscribeEvent
    fun onDrawBlockHighlight(event: RenderHighlightEvent.Block) {
        val player = Minecraft.getInstance().player ?: return
        val target = event.target

        if (BlockBeartrap.checkForHiddenTrap(player, target)) {
            event.isCanceled = true
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun renderInventory(event: RenderGuiLayerEvent.Pre) {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player ?: return

        if (player.isSpectator) {
            return
        }

        val form = player.currentForm
        if (form == null || !form.`is`(WerewolvesPlayerForms.WOLFMAN)) {
            return
        }

        if (event.name == VanillaGuiLayers.HOTBAR) {
            minecraft.gui.rightHeight = 20
            minecraft.gui.leftHeight = 20
        }

        if (event.name == VanillaGuiLayers.HOTBAR || event.name == VanillaGuiLayers.SELECTED_ITEM_NAME) {
            event.isCanceled = true
        }

        if (event.name == VanillaGuiLayers.EXPERIENCE_BAR || event.name == VanillaGuiLayers.EXPERIENCE_LEVEL) {
            pushed = true
            val pose = event.guiGraphics.pose()
            pose.pushPose()
            pose.translate(0f, 20f, 0f)
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    fun postRenderExperience(event: RenderGuiLayerEvent.Post) {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player ?: return

        if (player.isSpectator) {
            return
        }

        val form = player.currentForm
        if (form == null || !form.`is`(WerewolvesPlayerForms.WOLFMAN)) {
            return
        }

        if (event.name == VanillaGuiLayers.EXPERIENCE_BAR || event.name == VanillaGuiLayers.EXPERIENCE_LEVEL) {
            if (pushed) {
                event.guiGraphics.pose().popPose()
                pushed = false
            }
        }
    }

    @SubscribeEvent
    fun registerMenuScreens(event: RegisterMenuScreensEvent) {
        event.register(PlayerWerewolfInventory.wolfInventory, ::WolfInventoryScreen)
    }

    @SubscribeEvent
    fun renderPlayerEvent(event: RenderPlayerEvent.Pre) {
        val head = event.entity.getItemBySlot(EquipmentSlot.HEAD).item

        if (head !is BlockItem) {
            return
        }

        val block = head.block
        if (block is AbstractSkullBlock && block.type is WolfHeadType) {
            event.renderer.model.head.visible = false
        }
    }

    @SubscribeEvent
    fun onInventoryGuiInit(event: ScreenEvent.Init.Post) {
        val screen = event.screen

        if (screen is InventoryScreen || screen is CreativeModeInventoryScreen) {
 /*           val gui = screen as AbstractContainerScreen<*>
            val isCreative = screen is CreativeModeInventoryScreen
            val x: Int = offsets.getA()
            val y: Int = offsets.getB()
            val size = if (isCreative) 8 else 10
            val yOffset = if (isCreative) 67 else 81
            event.addListener(
                top.theillusivec4.curios.client.gui.CuriosButton(
                    gui, gui.getGuiLeft() + x - 2, gui.getGuiTop() + y + yOffset, size, size,
                    if (isCreative) top.theillusivec4.curios.client.gui.CuriosButton.SMALL else top.theillusivec4.curios.client.gui.CuriosButton.BIG
                )
            )*/
        }
    }
}
