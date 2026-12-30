package net.msrandom.witchery.network

import net.minecraft.world.entity.player.Player

interface WitcheryInlineNetworkPacket : WitcheryNetworkPacket {
    fun apply(player: Player)
}
