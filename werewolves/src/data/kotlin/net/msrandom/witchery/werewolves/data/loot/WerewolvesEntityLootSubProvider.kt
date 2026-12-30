package net.msrandom.witchery.werewolves.data.loot

import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.EntityLootSubProvider
import net.minecraft.world.entity.EntityType
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.item.enchantment.Enchantments
import net.msrandom.witchery.data.loot.dogTongueLootPool
import net.msrandom.witchery.werewolves.block.WerewolvesBlocks
import net.msrandom.witchery.werewolves.entity.WerewolvesEntities
import java.util.stream.Stream

class WerewolvesEntityLootSubProvider(registries: HolderLookup.Provider) :
    EntityLootSubProvider(FeatureFlags.DEFAULT_FLAGS, registries) {
    override fun generate() {
        val enchantments = registries.lookupOrThrow(Registries.ENCHANTMENT)
        val looting = enchantments.getOrThrow(Enchantments.LOOTING)

        add(WerewolvesEntities.hellhound, dogHeadLootTable(looting, WerewolvesBlocks.hellhoundHead).withPool(dogTongueLootPool(looting)))
    }

    override fun getKnownEntityTypes(): Stream<EntityType<*>> =
        Stream.of(WerewolvesEntities.hellhound)
    // TODO StreamSupport.stream(WitcheryEntities.entries.spliterator(), false)
}
