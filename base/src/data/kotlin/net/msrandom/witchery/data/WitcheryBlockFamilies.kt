package net.msrandom.witchery.data

import net.minecraft.data.BlockFamily
import net.minecraft.world.level.block.DoorBlock
import net.msrandom.witchery.block.wood.WitcheryWoodType
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryWoodTypes

object WitcheryBlockFamilies {
    @JvmField
    val ROWAN = WitcheryWoodTypes.ROWAN.getFamily(WitcheryBlocks.ROWAN_DOOR)

    @JvmField
    val ALDER = WitcheryWoodTypes.ALDER.getFamily(WitcheryBlocks.ALDER_DOOR)

    @JvmField
    val HAWTHORN = WitcheryWoodTypes.HAWTHORN.getFamily(WitcheryBlocks.hawthornDoor)

    private fun WitcheryWoodType.getFamily(door: DoorBlock): BlockFamily = BlockFamily
        .Builder(planks)
        .fence(fence)
        .fenceGate(fenceGate)
        .slab(slab)
        .trapdoor(trapdoor)
        .pressurePlate(pressurePlate)
        .button(button)
        .sign(sign, wallSign)
        .stairs(stairs)
        .door(door)
        .trapdoor(trapdoor)
        .recipeGroupPrefix("wooden")
        .recipeUnlockedBy("has_planks")
        .family
}
