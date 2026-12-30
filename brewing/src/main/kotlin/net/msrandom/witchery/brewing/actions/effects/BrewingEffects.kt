package net.msrandom.witchery.brewing.actions.effects

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected

object BrewingEffects : ContentRegistrar<BrewEffect>(BrewEffect.REGISTRY, WitcheryBrewing.MOD_ID) {
    init {
        register("tidal_hold", ::TidalHoldBrewEffect)
        register("lava_hold", ::LavaHoldBrewEffect)
        register("flowers", ::FlowersBrewEffect)
        register("fertilization", ::FertilizationBrewEffect)
        register("harvesting", ::HarvestingBrewEffect)
        register("tilling", ::TillingBrewEffect)
        register("planting", ::PlantingBrewEffect)
        register("pruning", ::PruningBrewEffect)
        register("felling", ::FellingBrewEffect)
        register("pulverization", ::PulverizationBrewEffect)
        register("combustion", ::CombustionBrewEffect)
        register("levelling", ::LevellingBrewEffect)
        register("grow_sapling_tree", ::GrowTreeBrewEffect)
        register("endless_water", ::EndlessWaterBrewEffect)
        register("transpose_ore", ::TransposeOreBrewEffect)
        register("raising", ::RaisingBrewEffect)
        register("ice_world", ::IceWorldBrewEffect)
        register("shifting_seasons", ::ShiftingSeasonsBrewEffect)
        register("summon_leonard", ::SummonLeonardBrewEffect)
    }
}
