@file:EventBusSubscriber(modid = WitcheryBrewing.MOD_ID, bus = EventBusSubscriber.Bus.MOD)

package net.msrandom.witchery.brewing.data

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.core.RegistrySetBuilder
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.LootTableProvider
import net.minecraft.data.tags.TagsProvider
import net.minecraft.resources.ResourceKey
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.msrandom.witchery.brewing.block.BlockDisease
import net.msrandom.witchery.brewing.data.client.BrewingModelProvider
import net.msrandom.witchery.brewing.entity.LostSoul
import net.msrandom.witchery.brewing.potions.PotionMortalCoil
import net.msrandom.witchery.data.HeatSourceProvider
import net.msrandom.witchery.tags.CreatureTrait
import net.msrandom.witchery.transformation.PlayerForm
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.data.event.GatherDataEvent
import net.neoforged.neoforge.registries.holdersets.AndHolderSet
import net.neoforged.neoforge.registries.holdersets.NotHolderSet
import java.util.concurrent.CompletableFuture

private val FIRE_LOST_SOUL = ResourceKey.create(LostSoul.Type.REGISTRY, WitcheryBrewing.identifier("fire"))
private val MAGICAL_LOST_SOUL = ResourceKey.create(LostSoul.Type.REGISTRY, WitcheryBrewing.identifier("magical"))

@SubscribeEvent
fun gatherData(event: GatherDataEvent) {
    event.createDatapackRegistryObjects(
        RegistrySetBuilder()
            .add(Registries.DAMAGE_TYPE) {
                it.register(PotionMortalCoil.DAMAGE_TYPE, DamageType("${WitcheryBrewing.MOD_ID}.mortal_coil", 10f))
            }
            .add(CreatureTrait.REGISTRY) {
                it.register(BlockDisease.IMMUNE_TO_DISEASE, CreatureTrait())
            }
            .add(PlayerForm.REGISTRY) {}
            .add(LostSoul.Type.REGISTRY) {
                val damageTypes = it.lookup(Registries.DAMAGE_TYPE)
                val physicalDamage = damageTypes.getOrThrow(DamageTypes.MOB_ATTACK)
                val fireDamage = damageTypes.getOrThrow(DamageTypes.IN_FIRE)
                val magicalDamage = damageTypes.getOrThrow(DamageTypes.INDIRECT_MAGIC)

                val hurtsPhysical = damageTypes.getOrThrow(HURTS_PHYSICAL_LOST_SOUL)
                val physicalImmune = damageTypes.getOrThrow(PHYSICAL_LOST_SOUL_IMMUNE)
                val hurtsFire = damageTypes.getOrThrow(HURTS_FIRE_LOST_SOUL)
                val hurtsMagical = damageTypes.getOrThrow(HURTS_MAGICAL_LOST_SOUL)

                val resolvedHurtsPhysical = AndHolderSet(hurtsPhysical, NotHolderSet(null, physicalImmune))

                it.register(LostSoul.Type.PHYSICAL_SOUL_TYPE, LostSoul.Type(physicalDamage, resolvedHurtsPhysical, 0x00FF00))
                it.register(FIRE_LOST_SOUL, LostSoul.Type(fireDamage, hurtsFire, 0xFF0000))
                it.register(MAGICAL_LOST_SOUL, LostSoul.Type(magicalDamage, hurtsMagical, 0x0000FF))
            }
    )

    val packOutput = event.generator.packOutput
    val lookupProvider = event.lookupProvider
    val existingFileHelper = event.existingFileHelper

    event.addProvider(BrewingDamageTypeTagsProvider(packOutput, lookupProvider, existingFileHelper))
    event.addProvider(BrewingItemTagsProvider(packOutput, lookupProvider, CompletableFuture.completedFuture(TagsProvider.TagLookup.empty()), existingFileHelper))
    event.addProvider(WitcheryBrewingEntityTagsProvider(packOutput, lookupProvider, existingFileHelper))
    event.addProvider(WitcheryBrewingFormTagsProvider(packOutput, lookupProvider, existingFileHelper))
    event.addProvider(WitcheryBrewingTraitTagsProvider(packOutput, lookupProvider, existingFileHelper))
    event.addProvider(BrewingCreatureTraitPredicateProvider(packOutput, lookupProvider))
    event.addProvider(BrewingDataMapProvider(packOutput, lookupProvider))
    event.addProvider(BrewingRecipeProvider(packOutput, lookupProvider))

    event.addProvider(LootTableProvider(
        packOutput,
        emptySet(),
        listOf(
            LootTableProvider.SubProviderEntry(::BrewingBlockLootSubProvider, LootContextParamSets.BLOCK),
            LootTableProvider.SubProviderEntry(::BrewingEntityLootSubProvider, LootContextParamSets.ENTITY),
        ),
        lookupProvider,
    ))

    event.generator.addProvider(event.includeClient(), BrewingModelProvider(packOutput))
}
