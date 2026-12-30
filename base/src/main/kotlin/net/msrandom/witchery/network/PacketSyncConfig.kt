package net.msrandom.witchery.network

import net.minecraft.network.FriendlyByteBuf

class PacketSyncConfig(val nameplateMasquerading: Boolean, val beartrapOpacity: Float) {
    constructor(buffer: FriendlyByteBuf) : this(buffer.readBoolean(), buffer.readFloat())
}
