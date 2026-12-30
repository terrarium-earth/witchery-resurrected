package net.msrandom.witchery.rite

import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.msrandom.witchery.REGISTRIES
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.init.WitcheryComponents

abstract class RiteAction {
    companion object {
        @JvmField
        val REGISTRY = REGISTRIES.builtIn<RiteAction>(WitcheryResurrected.identifier("rite_action"))
    }

    /**
     * returns true if the item should be retained
     */
    abstract fun perform(world: Level, stack: ItemStack, ritual: ActiveRite): Boolean
}

object KeepRiteAction : RiteAction() {
    override fun perform(world: Level, stack: ItemStack, ritual: ActiveRite) = true
}

object SetLocationRiteAction : RiteAction() {
    override fun perform(world: Level, stack: ItemStack, ritual: ActiveRite): Boolean {
        val location = stack.get(WitcheryComponents.locationBinding) ?: return false

        if (location.dimension() != world.dimension()) {
            return false
        }

        ritual.location = location.pos()
        return true
    }
}
