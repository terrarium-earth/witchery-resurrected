package net.msrandom.witchery.item

import net.minecraft.world.item.Tier
import net.minecraft.world.item.Tiers

object WitcheryTiers {
    object ArthanaTier : Tier by Tiers.GOLD {
        override fun getUses() = Tiers.IRON.uses
        override fun toString() = Tiers.GOLD.toString()
    }

    object SpearOfTheHuntsmanTier : Tier by Tiers.WOOD {
        override fun getUses() = Tiers.DIAMOND.uses
        override fun toString() = Tiers.WOOD.toString()
    }
}
