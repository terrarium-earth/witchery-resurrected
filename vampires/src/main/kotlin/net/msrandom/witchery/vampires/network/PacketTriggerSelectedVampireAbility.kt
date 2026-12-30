package net.msrandom.witchery.vampires.network

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.network.WitcheryInlineNetworkPacket
import net.msrandom.witchery.vampires.traits.triggerSelectedPower

object PacketTriggerSelectedVampireAbility : WitcheryInlineNetworkPacket {
    val TYPE = CustomPacketPayload.Type<PacketTriggerSelectedVampireAbility>(WitcheryVampires.identifier("trigger_selected_ability"))

    override fun apply(player: Player) = triggerSelectedPower(player)
    override fun type() = TYPE
}
