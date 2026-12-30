package net.msrandom.witchery.brewing.fluid

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.level.material.Fluid
import net.minecraft.world.level.pathfinder.PathType
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.block.CustomLevelLiquidBlock
import net.msrandom.witchery.brewing.block.BrewingBlocks
import net.msrandom.witchery.util.getValue
import net.neoforged.neoforge.common.NeoForgeMod
import net.neoforged.neoforge.fluids.BaseFlowingFluid
import net.neoforged.neoforge.fluids.FluidType
import net.neoforged.neoforge.registries.NeoForgeRegistries

object BrewingFluids : ContentRegistrar<Fluid>(Registries.FLUID, WitcheryBrewing.MOD_ID) {
    val fluidTypeRegistrar = ContentRegistrar(NeoForgeRegistries.FLUID_TYPES, WitcheryBrewing.MOD_ID)

    @JvmStatic
    val diseaseType by fluidTypeRegistrar.register("disease") {
        FluidType(FluidType.Properties.create().density(50).viscosity(3000))
    }

    @JvmStatic
    val liquidBrewType by fluidTypeRegistrar.register("liquid_brew") {
        FluidType(FluidType.Properties.create())
    }

    @JvmStatic
    val gasBrewType by fluidTypeRegistrar.register("gas_brew") {
        object : FluidType(Properties.create().density(-1000).canSwim(false).canPushEntity(false).canDrown(false).pathType(PathType.OPEN)) {
            override fun setItemMovement(entity: ItemEntity) {
                NeoForgeMod.EMPTY_TYPE.value().setItemMovement(entity)
            }
        }
    }

    @JvmStatic
    val gasBrew by register("gas_brew") {
        GasBrewFluid()
    }

    @JvmStatic
    val liquidBrew: LiquidBrewFluid by register("liquid_brew") {
        LiquidBrewFluid(
            true,
            BrewingBlocks::liquidBrew,
            BaseFlowingFluid.Properties(::liquidBrewType, ::liquidBrew, ::flowingLiquidBrew),
        )
    }

    @JvmStatic
    val flowingLiquidBrew: LiquidBrewFluid by register("flowing_liquid_brew") {
        LiquidBrewFluid(
            false,
            BrewingBlocks::liquidBrew,
            BaseFlowingFluid.Properties(::liquidBrewType, ::liquidBrew, ::flowingLiquidBrew),
        )
    }

    @JvmStatic
    val disease: DiseaseFluid by register("disease") {
        DiseaseFluid()
    }
}
