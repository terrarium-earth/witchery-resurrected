package net.msrandom.witchery.brewing.inventory

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.core.registries.Registries
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.kotlinutils.registry.MenuTypeRegistrar.registering
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected

object BrewingContainers : ContentRegistrar<MenuType<*>>(Registries.MENU, WitcheryBrewing.MOD_ID) {
    @JvmStatic
    val brewBag by registering(::ContainerBrewBag)

    @JvmStatic
    val leonardsUrn by registering(::ContainerLeonardsUrn)
}
