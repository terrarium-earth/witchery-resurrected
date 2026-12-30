package net.msrandom.witchery.covens.data

import net.msrandom.witchery.covens.WitcheryCovens
import net.minecraft.core.HolderSet
import net.minecraft.core.registries.Registries
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.biome.Biomes
import net.minecraft.world.level.biome.MobSpawnSettings
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.world.BiomeModifier
import net.neoforged.neoforge.common.world.BiomeModifiers.AddSpawnsBiomeModifier
import net.neoforged.neoforge.registries.NeoForgeRegistries

fun provideBiomeModifiers(context: BootstrapContext<BiomeModifier>) {
    val biomes = context.lookup(Registries.BIOME)

    context.register(
        ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, WitcheryCovens.identifier("spawns/coven_witch_swamp")),
        AddSpawnsBiomeModifier.singleSpawn(
            HolderSet.direct(biomes.getOrThrow(Biomes.SWAMP)),
            MobSpawnSettings.SpawnerData(WitcheryCovens.covenWitch, 2, 1, 1),
        ),
    )
    context.register(
        ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, WitcheryCovens.identifier("spawns/coven_witch_forest")),
        AddSpawnsBiomeModifier.singleSpawn(
            biomes.getOrThrow(Tags.Biomes.IS_FOREST),
            MobSpawnSettings.SpawnerData(WitcheryCovens.covenWitch, 1, 1, 1),
        ),
    )
}
