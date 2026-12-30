package net.msrandom.witchery.dreams.data.client

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.msrandom.witchery.data.client.AnimationProvider
import net.msrandom.witchery.dreams.client.MinedrakeModel
import java.util.concurrent.CompletableFuture

class DreamsAnimationProvider(output: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) : AnimationProvider(output, lookupProvider) {
    override fun gather(lookupProvider: HolderLookup.Provider) {
        add(MinedrakeModel.IDLE_ANIMATION_ID, MinedrakeAnimations.IDLE)
        add(MinedrakeModel.WALK_ANIMATION_ID, MinedrakeAnimations.WALK)
    }
}
