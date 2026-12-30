package net.msrandom.witchery.mutations.entity.ai

import net.msrandom.witchery.mutations.WitcheryMutations
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.schedule.Activity
import net.msrandom.kotlinutils.registry.ContentRegistrar

object MutationActivities : ContentRegistrar<Activity>(Registries.ACTIVITY, WitcheryMutations.MOD_ID) {
    @JvmStatic
    val sitting by registering {
        Activity("${WitcheryMutations.MOD_ID}_sitting")
    }

    @JvmStatic
    val delivering by registering {
        Activity("${WitcheryMutations.MOD_ID}_delivering")
    }
}
