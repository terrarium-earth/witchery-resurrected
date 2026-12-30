package net.msrandom.witchery.mutations.data.client

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.msrandom.witchery.data.client.AnimationProvider
import net.msrandom.witchery.mutations.client.NewtModel
import net.msrandom.witchery.mutations.client.ParasyticLouseModel
import net.msrandom.witchery.mutations.client.WingedMonkeyModel
import java.util.concurrent.CompletableFuture

class MutationsAnimationProvider(output: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) : AnimationProvider(output, lookupProvider) {
    override fun gather(lookupProvider: HolderLookup.Provider) {
        add(WingedMonkeyModel.IDLE_ANIMATION_ID, WingedMonkeyAnimations.IDLE)
        add(WingedMonkeyModel.WALK_ANIMATION_ID, WingedMonkeyAnimations.WALK)
        add(WingedMonkeyModel.FLY_ANIMATION_ID, WingedMonkeyAnimations.FLY)
        add(WingedMonkeyModel.FLY_HOLDING_ANIMATION_ID, WingedMonkeyAnimations.FLY_HOLDING)
        add(WingedMonkeyModel.SIT_ANIMATION_ID, WingedMonkeyAnimations.SIT)

        add(ParasyticLouseModel.IDLE_ANIMATION_ID, ParasyticLouseAnimations.IDLE)
        add(ParasyticLouseModel.WALK_ANIMATION_ID, ParasyticLouseAnimations.WALK)

        add(NewtModel.IDLE_ANIMATION_ID, NewtAnimations.IDLE)
        add(NewtModel.WALK_ANIMATION_ID, NewtAnimations.WALK)
    }
}
