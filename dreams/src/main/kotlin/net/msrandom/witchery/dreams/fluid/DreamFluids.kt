package net.msrandom.witchery.dreams.fluid

import net.msrandom.witchery.dreams.WitcheryDreams
import net.minecraft.core.registries.Registries
import net.minecraft.world.level.material.FlowingFluid
import net.minecraft.world.level.material.Fluid
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.CustomLevelLiquidBlock
import net.msrandom.witchery.dreams.block.DreamBlocks
import net.msrandom.witchery.dreams.item.DreamItems
import net.neoforged.neoforge.fluids.BaseFlowingFluid
import net.neoforged.neoforge.fluids.FluidType
import net.neoforged.neoforge.registries.NeoForgeRegistries

object DreamFluids : ContentRegistrar<Fluid>(Registries.FLUID, WitcheryDreams.MOD_ID) {
    val typeRegistrar = ContentRegistrar(NeoForgeRegistries.FLUID_TYPES, WitcheryDreams.MOD_ID)

    private val flowingSpiritType = typeRegistrar.register("flowing_spirit") {
        FluidType(FluidType.Properties.create().density(500).viscosity(200))
    }

    private val hollowTearsType = typeRegistrar.register("hollow_tears") {
        FluidType(FluidType.Properties.create().density(100).viscosity(1500))
    }

    val spirit: SpiritFluid by registering {
        SpiritFluid(
            true,
            DreamBlocks::flowingSpirit,
            BaseFlowingFluid
                .Properties(flowingSpiritType, ::spirit, ::flowingSpirit)
                .bucket(DreamItems::flowingSpiritBucket),
        )
    }

    val flowingSpirit: SpiritFluid by registering {
        SpiritFluid(
            false,
            DreamBlocks::flowingSpirit,
            BaseFlowingFluid
                .Properties(flowingSpiritType, ::spirit, ::flowingSpirit)
                .bucket(DreamItems::flowingSpiritBucket),
        )
    }

    val hollowTears: SpiritFluid by registering {
        SpiritFluid(
            true,
            DreamBlocks::hollowTears,
            BaseFlowingFluid
                .Properties(hollowTearsType, ::hollowTears, ::flowingHollowTears)
                .bucket(DreamItems::hollowTearsBucket),
        )
    }

    val flowingHollowTears: SpiritFluid by registering {
        SpiritFluid(
            false,
            DreamBlocks::hollowTears,
            BaseFlowingFluid
                .Properties(hollowTearsType, ::hollowTears, ::flowingHollowTears)
                .bucket(DreamItems::hollowTearsBucket),
        )
    }
}
