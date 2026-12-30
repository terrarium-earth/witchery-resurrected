package net.msrandom.witchery.werewolves.data

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.animal.WolfVariant
import net.minecraft.world.entity.animal.WolfVariants
import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.msrandom.witchery.werewolves.entity.EntityWolfman
import net.neoforged.neoforge.common.data.DataMapProvider
import java.util.concurrent.CompletableFuture

class WerewolfVariantProvider(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) : DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        val builder = builder(EntityWolfman.WerewolfVariant.DATA_MAP)

        fun add(variant: ResourceKey<WolfVariant>) {
            builder.add(
                variant,
                EntityWolfman.WerewolfVariant(
                    WitcheryWerewolves.identifier("entity/wolfman/${variant.location().path}"),
                ),
                false,
            )
        }

        add(WolfVariants.PALE)
        add(WolfVariants.SPOTTED)
        add(WolfVariants.SNOWY)
        add(WolfVariants.BLACK)
        add(WolfVariants.ASHEN)
        add(WolfVariants.RUSTY)
        add(WolfVariants.WOODS)
        add(WolfVariants.CHESTNUT)
        add(WolfVariants.STRIPED)
    }

    override fun getName() = "Werewolf Variants"
}
