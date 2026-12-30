package net.msrandom.witchery.werewolves.block

import net.minecraft.world.level.block.SkullBlock

enum class WolfHeadType : SkullBlock.Type {
    WOLF,
    HELLHOUND,
    FOX;

    override fun getSerializedName() = name.lowercase()
}
