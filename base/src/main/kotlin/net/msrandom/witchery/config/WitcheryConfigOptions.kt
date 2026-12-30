package net.msrandom.witchery.config

import com.mojang.serialization.Codec
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.entity.EntityType
import net.msrandom.kotlinutils.config.ConfigModule
import net.msrandom.kotlinutils.features.FeatureConfigEntry
import net.msrandom.witchery.WitcheryResurrected
import net.neoforged.neoforge.common.util.NeoForgeExtraCodecs
import kotlin.reflect.KProperty0
import kotlin.reflect.jvm.isAccessible

object WitcheryConfigOptions {
    val CONFIG_MODULE = WitcheryResurrected.ROOT_CONFIG_MODULE["base"]

    private val GENERAL = CONFIG_MODULE["general"]()
    private val ENTITIES = CONFIG_MODULE["entities"]()

    val doubleFumeFilterChance by GENERAL(false)

    val allowGoddessStatueRecipe by GENERAL(
        FeatureConfigEntry.CODEC,
        FeatureConfigEntry.Default,
        changeLevel = ConfigModule.ChangeLevel.RELOADABLE_DATA,
    )

    val allowVoidBrambleRecipe by GENERAL(
        FeatureConfigEntry.CODEC,
        FeatureConfigEntry.Default,
        changeLevel = ConfigModule.ChangeLevel.RELOADABLE_DATA,
    )

    val allowEnchantedGoldenAppleInfusionRite by GENERAL(
        FeatureConfigEntry.CODEC,
        FeatureConfigEntry.Default,
        changeLevel = ConfigModule.ChangeLevel.WORLD_DATA,
    )

    val allowHellOnEarthFires by GENERAL(true)

    val covenWitchSpawnChance by ENTITIES(ExtraCodecs.POSITIVE_INT, 2)

    @JvmStatic
    val sleepingBuffRequirement by ENTITIES(Codec.intRange(1, 100), 100)

    val allowDeathsHoodFreezing by GENERAL(true)
    val noPvpTaglock by GENERAL(false)
    val noOpTaglock by GENERAL(false)
    // val mutandisExtras: Set<BlockState> by GENERAL(setOf(WitcheryBlocks.GLINT_WEED.defaultBlockState(), Blocks.FERN.defaultBlockState()))
    val hobgoblinGodSpawnChance by GENERAL(ExtraCodecs.NON_NEGATIVE_INT, 10)
    val allowExplodingCreeperHearts by ENTITIES(true)
    val beartrapAlpha by GENERAL(Codec.floatRange(10.0f, 100.0f), 30.0f)
    val allowVolatilityPotionBlockDamage by GENERAL(true)
    val allowCovenWitchVisits by ENTITIES(true)
    val goblinDespawns by GENERAL(false)
    val diseaseRemovalChance by GENERAL(ExtraCodecs.NON_NEGATIVE_INT, 10)
    val fairestSpawnChance by GENERAL(Codec.floatRange(1f, 100f), 1.0f)
    val predictionForcedFulfillmentProbability by GENERAL(Codec.floatRange(0f, 100f), 5.0f)
    val predictionFulfillmentProbability by GENERAL(Codec.floatRange(0f, 100f), 1.0f)
    val disallowedDreamEntities: Set<EntityType<*>> by ENTITIES(NeoForgeExtraCodecs.setOf(BuiltInRegistries.ENTITY_TYPE.byNameCodec()), setOf<EntityType<*>>(EntityType.ENDERMAN))

    val <T : Any> KProperty0<T>.configEntry: ConfigModule.CodecEntry<T>
        get() {
            isAccessible = true

            return getDelegate() as ConfigModule.CodecEntry<T>
        }

    internal fun update() {
        GENERAL.update()
    }
}
