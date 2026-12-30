package net.msrandom.witchery.init

import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.ai.village.poi.PoiType
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.BlockAltar
import net.msrandom.witchery.block.entity.MAX_AREA_PROTECTION_RANGE

object WitcheryPointsOfInterest : ContentRegistrar<PoiType>(Registries.POINT_OF_INTEREST_TYPE, WitcheryResurrected.MOD_ID) {
    val occludedSummons = register("occluded_summons") {
        PoiType(
            WitcheryBlocks.OCCLUDED_SUMMONS_STATUE.stateDefinition.possibleStates.toSet(),
            0,
            2,
        )
    }

    val brokenCurses = register("broken_curses") {
        PoiType(
            WitcheryBlocks.BROKEN_CURSES_STATUE.stateDefinition.possibleStates.toSet(),
            0,
            2,
        )
    }

    val powerSource = register("power_source") {
        PoiType(
            buildSet {
                for (state in WitcheryBlocks.ALTAR.stateDefinition.possibleStates) {
                    if (state.getValue(BlockAltar.PART) == BlockAltar.Part.CORE) {
                        add(state)
                    }
                }

                add(WitcheryBlocks.creativeAltar.defaultBlockState())
            },
            0,
            3,
        )
    }

    val powerNullifier = register("power_nullifier") {
        PoiType(
            WitcheryBlocks.VOID_BRAMBLE.stateDefinition.possibleStates.toSet(),
            0,
            2,
        )
    }

    val witchCauldron = register("witch_cauldron") {
        PoiType(
            WitcheryBlocks.fluidCauldron.stateDefinition.possibleStates.toSet(),
            6,
            6,
        )
    }

    val areaProtectionPointsOfInterest = listOf(occludedSummons, brokenCurses)
}
