@file:EventBusSubscriber(modid = WitcheryVampires.MOD_ID, bus = EventBusSubscriber.Bus.MOD)

package net.msrandom.witchery.vampires.data

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.core.RegistrySetBuilder
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.LootTableProvider
import net.minecraft.world.damagesource.DamageEffects
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.msrandom.witchery.tags.CreatureTrait
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.vampires.VampireTags
import net.msrandom.witchery.vampires.damage.VampireDamageTypes
import net.msrandom.witchery.vampires.data.loot.VampireBlockLootSubProvider
import net.msrandom.witchery.vampires.data.loot.VampireGrassSeedLootSubProvider
import net.msrandom.witchery.vampires.data.loot.VampiresLootModifierProvider
import net.msrandom.witchery.vampires.data.loot.VampiresTornPageSubProvider
import net.msrandom.witchery.vampires.data.tags.VampiresBlockTagsProvider
import net.msrandom.witchery.vampires.data.tags.VampiresDamageTypeTagsProvider
import net.msrandom.witchery.vampires.data.tags.VampiresEntityTagsProvider
import net.msrandom.witchery.vampires.data.tags.VampiresGameEventTagsProvider
import net.msrandom.witchery.vampires.data.tags.VampiresItemTagsProvider
import net.msrandom.witchery.vampires.traits.TransformationCreatureForms
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.data.event.GatherDataEvent
import java.util.*

@SubscribeEvent
fun gatherData(event: GatherDataEvent) {
    event.createDatapackRegistryObjects(
        RegistrySetBuilder()
            .add(Registries.DAMAGE_TYPE) {
                it.register(VampireDamageTypes.SUN, DamageType("sun", 0f))
                it.register(VampireDamageTypes.VAMPIRE_FIRE, DamageType("onFire", 0f, DamageEffects.BURNING))
                it.register(VampireDamageTypes.STAKE, DamageType("stake", 0f))
            }
            .add(PlayerForm.REGISTRY) {
                it.register(TransformationCreatureForms.BAT, PlayerForm(Optional.of(EntityType.BAT.builtInRegistryHolder())))
            }
            .add(CreatureTrait.REGISTRY) {
                it.register(VampireTags.VAMPIRE, CreatureTrait())
            }
    )

    val output = event.generator.packOutput
    val lookupProvider = event.lookupProvider // Have to get lookup provider *after* registering custom registry entries
    val existingFileHelper = event.existingFileHelper

    val blockTagsProvider = VampiresBlockTagsProvider(
        output,
        lookupProvider,
        existingFileHelper,
    )

    val itemTagsProvider = VampiresItemTagsProvider(
        output,
        lookupProvider,
        blockTagsProvider.contentsGetter(),
        existingFileHelper,
    )

    event.addProvider(blockTagsProvider)
    event.addProvider(itemTagsProvider)

    event.addProvider(VampiresTraitTagsProvider(output, lookupProvider, existingFileHelper))
    event.addProvider(VampiresEntityTagsProvider(output, lookupProvider, existingFileHelper))
    event.addProvider(VampiresDamageTypeTagsProvider(output, lookupProvider, existingFileHelper))
    event.addProvider(VampiresGameEventTagsProvider(output, lookupProvider, existingFileHelper))

    event.addProvider(
        LootTableProvider(
            output,
            emptySet(),
            listOf(
                LootTableProvider.SubProviderEntry(
                    ::VampireGrassSeedLootSubProvider,
                    LootContextParamSets.BLOCK,
                ),
                LootTableProvider.SubProviderEntry(
                    ::VampireBlockLootSubProvider,
                    LootContextParamSets.BLOCK,
                ),
                LootTableProvider.SubProviderEntry(
                    ::VampiresTornPageSubProvider,
                    LootContextParamSets.ENTITY,
                )
            ),
            lookupProvider,
        )
    )

    event.addProvider(VampiresLootModifierProvider(output, lookupProvider))
    event.addProvider(VampiresRecipeProvider(output, lookupProvider))

    event.addProvider(VampiresCreatureTraitPredicateProvider(output, lookupProvider))
    event.addProvider(VampiresStatProvider(output, lookupProvider))
}
