package net.msrandom.witchery.brewing.item

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.component.ItemContainerContents
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.kotlinutils.registry.DataComponentTypeRegistrar.registering
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.brewing.actions.DrinkableBrewData
import net.msrandom.witchery.brewing.actions.SplashBrewData
import net.msrandom.witchery.brewing.dispersal.triggered.ItemBrewCurse
import net.msrandom.witchery.util.intClampingCodec

object BrewingComponents : ContentRegistrar<DataComponentType<*>>(Registries.DATA_COMPONENT_TYPE, WitcheryBrewing.MOD_ID) {
    @JvmStatic
    val endlessWaterAmount: DataComponentType<Int> by register("endless_water_amount") {
        DataComponentType.builder<Int>().persistent(intClampingCodec(0, ItemEndlessWaterBrew.CAPACITY)).build()
    }

    @JvmStatic
    val combustionBrewLevel: DataComponentType<Int> by register("combustion_brew_level") {
        DataComponentType.builder<Int>().persistent(intClampingCodec(0, 3)).build()
    }

    @JvmStatic
    val curse: DataComponentType<ItemBrewCurse> by register("curse") {
        DataComponentType.builder<ItemBrewCurse>().persistent(ItemBrewCurse.CODEC).build()
    }

    @JvmStatic
    val drinkableBrewData: DataComponentType<DrinkableBrewData> by register("drinkable_brew_data") {
        DataComponentType.builder<DrinkableBrewData>().persistent(DrinkableBrewData.CODEC).build()
    }

    @JvmStatic
    val splashBrewData: DataComponentType<SplashBrewData> by register("splash_brew_data") {
        DataComponentType.builder<SplashBrewData>().persistent(SplashBrewData.CODEC).build()
    }

    @JvmStatic
    val activePouchBrew: DataComponentType<Int> by registering<Int> {
        persistent(intClampingCodec(0, POUCH_COMPONENTS.size - 1))
    }

    @JvmStatic
    val activePouchSlot: DataComponentType<Int> by registering<Int> {
        persistent(intClampingCodec(0, 255))
    }

    @JvmField
    val POUCH_COMPONENTS = List(10) {
        register("pouch_contents_${it + 1}") {
            DataComponentType.builder<ItemContainerContents>().persistent(ItemContainerContents.CODEC).build()
        }
    }
}
