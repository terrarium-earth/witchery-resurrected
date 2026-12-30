package net.msrandom.witchery.menu

import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.kotlinutils.registry.MenuTypeRegistrar.registering
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected

object WitcheryMenuTypes : ContentRegistrar<MenuType<*>>(Registries.MENU, WitcheryResurrected.MOD_ID) {
    @JvmStatic
    val witchesOven by registering(::WitchesOvenMenu)

    @JvmStatic
    val distillery by registering(::DistilleryMenu)
}
