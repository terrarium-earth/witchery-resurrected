package net.msrandom.witchery.brewing.actions

import net.minecraft.core.HolderSet
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.init.WitcheryComponents

class AddTargetBrewAction(nullifiers: HolderSet<Item>, yieldPenalty: Int, hidden: Boolean) : BrewAction(nullifiers, yieldPenalty, hidden) {
    override val type get() = BrewingActionSerializers.setLocation

    override fun augmentBrew(brewBuilder: BrewBuilder, stack: ItemStack) {
        super.augmentBrew(brewBuilder, stack)

        val binding = stack.get(WitcheryComponents.locationBinding)

        if (binding != null) {
            brewBuilder.ritualTargets.add(binding)
        }
    }
}
