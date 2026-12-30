package net.msrandom.witchery.dreams.data

import net.msrandom.witchery.dreams.WitcheryDreams
import com.mojang.datafixers.util.Either
import net.minecraft.advancements.critereon.*
import net.minecraft.core.HolderSet
import net.minecraft.core.registries.Registries
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.resources.ResourceKey
import net.minecraft.stats.Stats
import net.minecraft.util.random.SimpleWeightedRandomList
import net.minecraft.util.random.Weight
import net.minecraft.util.random.WeightedRandomList
import net.minecraft.util.valueproviders.ConstantFloat
import net.minecraft.util.valueproviders.UniformFloat
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.level.biome.Biomes
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.gameevent.GameEvent
import net.msrandom.witchery.dreams.*
import net.msrandom.witchery.dreams.PackedNightmareProbability
import net.msrandom.witchery.dreams.PackedTerm
import net.msrandom.witchery.dreams.VariableNightmareProbabilityFactor
import net.msrandom.witchery.dreams.block.DreamBlocks
import net.msrandom.witchery.dreams.entity.DreamEntities
import net.msrandom.witchery.dreams.fluid.DreamFluids
import net.msrandom.witchery.dreams.item.DreamItems
import net.msrandom.witchery.entity.predicate.CurseSubPredicate
import net.msrandom.witchery.entity.predicate.FamiliarPresentSubPredicate
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryEntities
import org.joml.Matrix3d
import org.joml.Vector3f
import java.util.*

private const val DREAM_WEAVER_OF_NIGHTMARES_PRESENT = "dream_weaver_of_nightmares_present"
private const val BREW_OF_SLEEPING_USED = "brew_of_sleeping_used"
private const val FLOWING_SPIRIT_SOURCE_COUNT = "flowing_spirit_source_count"
private const val HOLLOW_TEARS_SOURCE_PRESENT = "hollow_tears_source_count"
private const val WISPY_COTTON_COUNT = "wispy_cotton_count"
private const val DEMON_HEART_COUNT = "demon_heart_count"
private const val FIRE_COUNT = "fire_count"
private const val DEMON_HEART_PRESENT = "demon_heart_present"

private const val FAMILIAR_PRESENT = "familiar_present"
private const val TAINTED_DREAMS_1 = "tainted_dreams_1"
private const val TAINTED_DREAMS_2 = "tainted_dreams_2"
private const val TAINTED_DREAMS_3 = "tainted_dreams_3"
private const val TAINTED_DREAMS_4 = "tainted_dreams_4"

fun provideNightmareTypes(context: BootstrapContext<NightmareType>) {
    val biomes = context.lookup(Registries.BIOME)
    val entities = context.lookup(Registries.ENTITY_TYPE)

    val deepDark = biomes.getOrThrow(Biomes.DEEP_DARK)

    val lookup = context.lookup(NightmareType.REGISTRY)

    val nightmareDreamWeaverPresent = VariableNightmareProbabilityFactor.CountLocations(
        LocationPredicate.Builder.location()
            .setBlock(BlockPredicate.Builder.block().of(DreamBlocks.nightmaresDreamWeaver)), 1
    )
    val sleepingBrewUsed = VariableNightmareProbabilityFactor.ItemUsed(
        ItemPredicate.Builder.item().of(DreamItems.sleepingBrew).build()
    )

    val flowingSpiritSources = VariableNightmareProbabilityFactor.CountLocations(
        LocationPredicate.Builder.location().setFluid(FluidPredicate.Builder.fluid().of(DreamFluids.spirit)),
        3,
    )

    val hollowTearsPresent = VariableNightmareProbabilityFactor.CountLocations(
        LocationPredicate.Builder.location().setFluid(FluidPredicate.Builder.fluid().of(DreamFluids.hollowTears)),
        1,
    )

    val wispyCottonPresent = VariableNightmareProbabilityFactor.CountLocations(
        LocationPredicate.Builder.location()
            .setBlock(BlockPredicate.Builder.block().of(DreamBlocks.wispyCotton)),
        2,
    )

    fun taintedDreams(level: Int) = VariableNightmareProbabilityFactor.SleepingPlayer(
        EntityPredicate.Builder
            .entity()
            .subPredicate(
                CurseSubPredicate(
                    HolderSet.direct(WitcheryDreams.taintedDreams),
                    MinMaxBounds.Ints.exactly(level),
                ),
            )
            .build()
    )

    val taintedDreams1 = taintedDreams(1)
    val taintedDreams2 = taintedDreams(2)
    val taintedDreams3 = taintedDreams(3)
    val taintedDreams4 = taintedDreams(4)

    val familiarPreset = VariableNightmareProbabilityFactor.SleepingPlayer(
        EntityPredicate.Builder
            .entity()
            .subPredicate(
                FamiliarPresentSubPredicate(
                    entities.getOrThrow(FAMILIAR_REDUCES_NIGHTMARES),
                ),
            )
            .build()
    )

    val demonHeartPredicate = LocationPredicate.Builder.location().setBlock(
        BlockPredicate.Builder.block().of(WitcheryBlocks.DEMON_HEART, WitcheryBlocks.WALL_DEMON_HEART)
    )

    val fireCount = VariableNightmareProbabilityFactor.CountLocations(
        LocationPredicate.Builder.location().setBlock(BlockPredicate.Builder.block().of(Blocks.FIRE)), 3
    )

    val demonHeartCount = VariableNightmareProbabilityFactor.CountLocations(demonHeartPredicate, 2)
    val demonHeartPresent = VariableNightmareProbabilityFactor.CountLocations(demonHeartPredicate, 1)

    val spiritual = PackedNightmareProbability(
        mapOf(
            DREAM_WEAVER_OF_NIGHTMARES_PRESENT to nightmareDreamWeaverPresent,
            BREW_OF_SLEEPING_USED to sleepingBrewUsed,
            FLOWING_SPIRIT_SOURCE_COUNT to flowingSpiritSources,
            WISPY_COTTON_COUNT to wispyCottonPresent,
        ),
        listOf(
            listOf(Either.right(1f)),
            listOf(
                Either.right(-0.5f),
                Either.left(DREAM_WEAVER_OF_NIGHTMARES_PRESENT),
                Either.left(BREW_OF_SLEEPING_USED),
            ),
            listOf(
                Either.right(-0.1f),
                Either.left(FLOWING_SPIRIT_SOURCE_COUNT),
                Either.left(DREAM_WEAVER_OF_NIGHTMARES_PRESENT),
                Either.left(BREW_OF_SLEEPING_USED),
            ),
            listOf(
                Either.right(-0.1f),
                Either.left(WISPY_COTTON_COUNT),
                Either.left(DREAM_WEAVER_OF_NIGHTMARES_PRESENT),
                Either.left(BREW_OF_SLEEPING_USED),
            ),
            listOf(
                Either.right(-0.002f),
                Either.left(BREW_OF_SLEEPING_USED),
            ),
        )
    ).unpack().result().get()

    val demonic = PackedNightmareProbability(
        mapOf(
            DREAM_WEAVER_OF_NIGHTMARES_PRESENT to nightmareDreamWeaverPresent,
            HOLLOW_TEARS_SOURCE_PRESENT to hollowTearsPresent,
            BREW_OF_SLEEPING_USED to sleepingBrewUsed,
            DEMON_HEART_COUNT to demonHeartCount,
            DEMON_HEART_PRESENT to demonHeartPresent,
            FIRE_COUNT to fireCount,
        ),
        listOf(
            listOf(
                Either.right(0.35f),
                Either.left(DEMON_HEART_COUNT),
                Either.left(DEMON_HEART_PRESENT),
                Either.left(BREW_OF_SLEEPING_USED),
                Either.left(HOLLOW_TEARS_SOURCE_PRESENT),
            ),
            listOf(
                Either.right(0.1f),
                Either.left(FIRE_COUNT),
                Either.left(DEMON_HEART_PRESENT),
                Either.left(BREW_OF_SLEEPING_USED),
                Either.left(HOLLOW_TEARS_SOURCE_PRESENT),
            ),
            listOf(
                Either.right(-0.5f),
                Either.left(DREAM_WEAVER_OF_NIGHTMARES_PRESENT),
            ),
        )
    ).unpack().orThrow

    val demonicNightmareKey = ResourceKey.create(NightmareType.REGISTRY, WitcheryDreams.identifier("demonic"))
    val sculkKey = ResourceKey.create(NightmareType.REGISTRY, WitcheryDreams.identifier("sculk"))

    val spiritualNightmare = context.register(
        ResourceKey.create(NightmareType.REGISTRY, WitcheryDreams.identifier("spiritual")),
        NightmareType(
            18f,
            36f,
            36f,
            spiritual,
            Optional.empty(),
            //Optional.of(tainted dreams),
            Optional.empty(),
            GameEventPredicate.DEFAULT,
            WeightedRandomList.create(
                TormentorConfig(
                    spawn = SimpleWeightedRandomList.single(HolderSet.direct(DreamEntities.nightmare.builtInRegistryHolder())),
                    matchingHostiles = HolderSet.empty(),
                    canBeSharedBetweenTormentees = false,
                    infectVictimWhenAttacking = true,
                    infectAttackerWhenHurt = true,
                    spawnParameters = TormentorSpawnParameters(
                        checkRadius = 18,
                        minimumSpawnDistance = 2,
                        maximumSpawnDistance = 4,
                        maxConcurrentTormentors = 1,
                        maxHostiles = 1,
                        maxSpawnedIn = -1,
                        spawnDelay = 1,
                        killGracePeriod = 600,
                        spawnSoundEvents = HolderSet.empty(),
                        spawnParticles = emptyList(),
                        spawnMobEffects = emptyList(),
                    ),
                    weight = Weight.of(1),
                ),
            ),
            SPIRITUAL_MATRIX,
            Optional.of(lookup.get(sculkKey).orElseThrow()),
            Optional.empty(),
        )
    )

    val sculkNightmare = context.register(
        sculkKey,
        NightmareType(
            18f,
            36f,
            36f,
            PackedNightmareProbability(mapOf("in_deep_dark" to VariableNightmareProbabilityFactor.CountLocations(
                LocationPredicate.Builder.inBiome(deepDark), 1, 0)), listOf(listOf(Either.left("in_deep_dark")))
            ).unpack().orThrow,
            Optional.of(PackedNightmareProbability(emptyMap(), listOf(listOf(Either.right(1f)))).unpack().orThrow),
            Optional.empty(),
            GameEventPredicate(
                HolderSet.direct(GameEvent.SHRIEK),
                Optional.empty(),
                Optional.empty(),
                true,
                Optional.empty(),
                LocationPredicate.Builder.location().build(),
            ),
            WeightedRandomList.create(
                TormentorConfig(
                    spawn = SimpleWeightedRandomList.single(HolderSet.direct(EntityType.WARDEN.builtInRegistryHolder())),
                    matchingHostiles = HolderSet.empty(),
                    canBeSharedBetweenTormentees = false,
                    infectVictimWhenAttacking = true,
                    infectAttackerWhenHurt = true,
                    spawnParameters = TormentorSpawnParameters(
                        checkRadius = 18,
                        minimumSpawnDistance = 4,
                        maximumSpawnDistance = 8,
                        maxConcurrentTormentors = 10,
                        maxHostiles = 10,
                        maxSpawnedIn = -1,
                        spawnDelay = 0,
                        killGracePeriod = 0,
                        spawnSoundEvents = HolderSet.empty(),
                        spawnParticles = emptyList(),
                        spawnMobEffects = listOf(MobEffectInstance(MobEffects.DARKNESS, 260, 0, false, false)),
                    ),
                    weight = Weight.of(1),
                ),
            ),
            SCULK_MATRIX,
            Optional.of(lookup.get(demonicNightmareKey).orElseThrow()),
            Optional.of(spiritualNightmare),
        )
    )

    context.register(
        demonicNightmareKey,
        NightmareType(
            100_000_000f,
            100_000_000f,
            100_000_000f,
            demonic,
            Optional.of(
                PackedNightmareProbability(
                    emptyMap(),
                    listOf(listOf(Either.right(1f)))
                ).unpack().orThrow
            ),
            Optional.empty(),
            GameEventPredicate.DEFAULT,
            WeightedRandomList.create(
                TormentingProjectile(
                    EntityType.SMALL_FIREBALL,
                    CustomData.EMPTY,
                    UniformFloat.of(-2f, 2f),
                    ConstantFloat.of(15f),
                    Vector3f(0f, -0.2f, 0f),
                    0.1,
                    Weight.of(10),
                ),
                TormentingProjectile(
                    EntityType.FIREBALL,
                    CustomData.EMPTY,
                    UniformFloat.of(-2f, 2f),
                    ConstantFloat.of(15f),
                    Vector3f(0f, -0.2f, 0f),
                    0.1,
                    Weight.of(3),
                ),
                TormentorConfig(
                    spawn = SimpleWeightedRandomList.single(HolderSet.direct(WitcheryEntities.demon.builtInRegistryHolder())),
                    matchingHostiles = entities.getOrThrow(SATISFIES_DEMONIC_NIGHTMARE_HOSTILE_COUNT),
                    canBeSharedBetweenTormentees = true,
                    infectVictimWhenAttacking = true,
                    infectAttackerWhenHurt = true,
                    spawnParameters = TormentorSpawnParameters(
                        checkRadius = 18,
                        minimumSpawnDistance = 4,
                        maximumSpawnDistance = 8,
                        maxConcurrentTormentors = 2,
                        maxHostiles = 10,
                        maxSpawnedIn = -1,
                        spawnDelay = 0,
                        killGracePeriod = 0,
                        spawnSoundEvents = HolderSet.empty(),
                        spawnParticles = emptyList(),
                        spawnMobEffects = emptyList(),
                    ),
                    weight = Weight.of(2),
                ),
                NoTormentor(Weight.of(5))
            ),
            DEMONIC_MATRIX,
            Optional.empty(),
            Optional.of(sculkNightmare),
        )
    )

    context.register(
        ResourceKey.create(NightmareType.REGISTRY, WitcheryDreams.identifier("phantom")),
        NightmareType(
            0f,
            36f,
            36f,
            PackedNightmareProbability(
                mapOf("insomnia" to VariableNightmareProbabilityFactor.StatValue(Stats.CUSTOM.get(Stats.TIME_SINCE_REST), MinMaxBounds.Ints.atLeast(1))),
                listOf(
                    PackedTerm(listOf(Either.left("insomnia"), Either.right(-1.3888889E-5f)), true),
                    PackedTerm(listOf(Either.right(1f)), false),
                )
            ).unpack().orThrow,
            Optional.of(PackedNightmareProbability(emptyMap(), listOf(listOf(Either.right(0f)))).unpack().orThrow),
            Optional.empty(),
            GameEventPredicate.DEFAULT,
            WeightedRandomList.create(
                TormentorConfig(
                    spawn = SimpleWeightedRandomList.single(HolderSet.direct(EntityType.PHANTOM.builtInRegistryHolder())),
                    matchingHostiles = HolderSet.empty(),
                    canBeSharedBetweenTormentees = false,
                    infectVictimWhenAttacking = false,
                    infectAttackerWhenHurt = false,
                    spawnParameters = TormentorSpawnParameters(
                        checkRadius = 18,
                        minimumSpawnDistance = 6,
                        maximumSpawnDistance = 8,
                        maxConcurrentTormentors = 10,
                        maxHostiles = 10,
                        maxSpawnedIn = 10,
                        spawnDelay = 100,
                        killGracePeriod = 0,
                        spawnSoundEvents = HolderSet.empty(),
                        spawnParticles = emptyList(),
                        spawnMobEffects = emptyList(),
                    ),
                    weight = Weight.of(1),
                ),
            ),
            Matrix3d(),
            Optional.empty(),
            Optional.empty(),
        )
    )
}
