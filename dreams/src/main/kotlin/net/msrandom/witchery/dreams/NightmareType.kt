package net.msrandom.witchery.dreams

import com.mojang.datafixers.util.Either
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.advancements.critereon.LocationPredicate
import net.minecraft.advancements.critereon.StatePropertiesPredicate
import net.minecraft.core.Holder
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistryCodecs
import net.minecraft.core.Vec3i
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.RegistryFixedCodec
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.random.SimpleWeightedRandomList
import net.minecraft.util.random.Weight
import net.minecraft.util.random.WeightedEntry
import net.minecraft.util.random.WeightedRandomList
import net.minecraft.util.valueproviders.FloatProvider
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.util.listOrScalarOf
import net.msrandom.witchery.util.listOrScalarOfAllowEmpty
import org.joml.Matrix3d
import org.joml.Vector3d
import org.joml.Vector3dc
import org.joml.Vector3f
import java.util.*
import java.util.function.Function

data class GameEventPredicate(
    val gameEvent: HolderSet<GameEvent>,
    val blocks: Optional<HolderSet<Block>>,
    val properties: Optional<StatePropertiesPredicate>,
    val infectOnlyEventEntity: Boolean,
    val entity: Optional<EntityPredicate>,
    val location: LocationPredicate,
) {
    val isValid
        get() = gameEvent.size() > 0

    fun test(level: ServerLevel, event: Holder<GameEvent>, context: GameEvent.Context, pos: Vec3): Boolean {
        if (event !in gameEvent) {
            return false
        }

        val affectedState = context.affectedState()

        if (blocks.isPresent) {
            if (affectedState == null) {
                return false
            }

            if (affectedState.blockHolder !in blocks.get()) {
                return false
            }
        }

        if (properties.isPresent) {
            if (affectedState == null) {
                return false
            }

            if (!properties.get().matches(affectedState)) {
                return false
            }
        }

        val entity = context.sourceEntity()

        if (entity == null && infectOnlyEventEntity) {
            return false
        }

        if (this.entity.isPresent) {
            if (entity == null) {
                return false
            }

            if (!this.entity.get().matches(entity as ServerPlayer, entity)) {
                return false
            }
        }

        if (!location.matches(level, pos.x(), pos.y(), pos.z())) {
            return false
        }

        return true
    }

    companion object {
        @JvmField
        val DEFAULT = GameEventPredicate(
            HolderSet.empty(),
            Optional.empty(),
            Optional.empty(),
            true,
            Optional.empty(),
            LocationPredicate.Builder.location().build(),
        )

        @JvmField
        val CODEC: MapCodec<GameEventPredicate> = RecordCodecBuilder.mapCodec {
            it.group(
                RegistryCodecs.homogeneousList(Registries.GAME_EVENT).fieldOf("type")
                    .forGetter(GameEventPredicate::gameEvent),
                RegistryCodecs.homogeneousList(Registries.BLOCK).optionalFieldOf("blocks")
                    .forGetter(GameEventPredicate::blocks),
                StatePropertiesPredicate.CODEC.optionalFieldOf("properties").forGetter(GameEventPredicate::properties),
                Codec.BOOL.optionalFieldOf("infect_only_event_entity", true)
                    .forGetter(GameEventPredicate::infectOnlyEventEntity),
                EntityPredicate.CODEC.optionalFieldOf("entity").forGetter(GameEventPredicate::entity),
                LocationPredicate.CODEC.optionalFieldOf("location", DEFAULT.location)
                    .forGetter(GameEventPredicate::location),
            ).apply(it, ::GameEventPredicate)
        }
    }
}

data class SpawnParticleConfig(
    val options: ParticleOptions,
    val count: Int = 20,
    val horizontalDistance: Float = 1f,
    val verticalDistance: Float = 1f,
) {
    companion object {
        @JvmField
        val CODEC: Codec<SpawnParticleConfig> = Codec.either(
            ParticleTypes.CODEC,
            RecordCodecBuilder.create {
                it.group(
                    ParticleTypes.CODEC.fieldOf("particle").forGetter(SpawnParticleConfig::options),
                    ExtraCodecs.POSITIVE_INT.optionalFieldOf("count", 20).forGetter(SpawnParticleConfig::count),
                    ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("horizontal_distance", 1f).forGetter(SpawnParticleConfig::horizontalDistance),
                    ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("vertical_distance", 1f).forGetter(SpawnParticleConfig::verticalDistance),
                ).apply(it, ::SpawnParticleConfig)
            },
        ).xmap({
            it.map(::SpawnParticleConfig, Function.identity())
        }, {
            if (it.count == 20 && it.horizontalDistance == 1f && it.verticalDistance == 1f) {
                Either.left(it.options)
            } else {
                Either.right(it)
            }
        })
    }
}

sealed interface SummonedTormentor : WeightedEntry {
    companion object {
        @JvmField
        val CODEC: Codec<SummonedTormentor> = Codec.either(
            Codec.either(
                TormentingProjectile.CODEC,
                TormentorConfig.CODEC,
            ),
            Weight.CODEC.fieldOf("weight").codec(),
        ).xmap({
            it.map(Either<*, *>::unwrap, ::NoTormentor)
        }, {
            when (it) {
                is TormentingProjectile -> Either.left(Either.left(it))
                is TormentorConfig -> Either.left(Either.right(it))
                is NoTormentor -> Either.right(it.weight)
            }
        })
    }
}

data class NoTormentor(private val weight: Weight) : SummonedTormentor {
    override fun getWeight() = weight
}

data class TormentingProjectile(
    val projectile: EntityType<*>,
    val data: CustomData,
    val horizontal: FloatProvider,
    val vertical: FloatProvider,
    val direction: Vector3f,
    val speed: Double,
    private val weight: Weight,
) : SummonedTormentor {
    override fun getWeight() = weight

    companion object {
        @JvmField
        val CODEC: Codec<TormentingProjectile> = RecordCodecBuilder.create {
            it.group(
                BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("projectile").forGetter(TormentingProjectile::projectile),
                CustomData.CODEC.optionalFieldOf("data", CustomData.EMPTY).forGetter(TormentingProjectile::data),
                FloatProvider.CODEC.fieldOf("horizontal").forGetter(TormentingProjectile::horizontal),
                FloatProvider.CODEC.fieldOf("vertical").forGetter(TormentingProjectile::vertical),
                ExtraCodecs.VECTOR3F.fieldOf("direction").forGetter(TormentingProjectile::direction),
                Codec.DOUBLE.optionalFieldOf("speed", 0.1).forGetter(TormentingProjectile::speed),
                Weight.CODEC.fieldOf("weight").forGetter(TormentingProjectile::getWeight)
            ).apply(it, ::TormentingProjectile)
        }
    }
}

data class TormentorSpawnParameters(
    val checkRadius: Int,
    val minimumSpawnDistance: Int,
    val maximumSpawnDistance: Int,
    val maxConcurrentTormentors: Int,
    val maxHostiles: Int,
    val maxSpawnedIn: Int,
    val spawnDelay: Int,
    val killGracePeriod: Int,
    val spawnSoundEvents: HolderSet<SoundEvent>,
    val spawnParticles: List<SpawnParticleConfig>,
    val spawnMobEffects: List<MobEffectInstance>,
) {
    companion object {
        private val NEGATIVE_ONE_OR_POSITIVE_INT_CODEC = Codec.INT.validate {
            if (it == -1 || it > 0) {
                DataResult.success(it)
            } else {
                DataResult.error { "max_spawned_in must be positive or -1" }
            }
        }

        @JvmField
        val CODEC: MapCodec<TormentorSpawnParameters> = RecordCodecBuilder.mapCodec {
            it.group(
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("check_radius", 18).forGetter(TormentorSpawnParameters::checkRadius),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("minimum_spawn_distance", 2).forGetter(TormentorSpawnParameters::minimumSpawnDistance),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("maximum_spawn_distance", 4).forGetter(TormentorSpawnParameters::maximumSpawnDistance),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("max_concurrent_tormentors", 1).forGetter(TormentorSpawnParameters::maxConcurrentTormentors),
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("max_hostiles", 1).forGetter(TormentorSpawnParameters::maxHostiles),
                NEGATIVE_ONE_OR_POSITIVE_INT_CODEC.optionalFieldOf("max_spawned_in", -1).forGetter(TormentorSpawnParameters::maxSpawnedIn),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("spawn_delay", 1).forGetter(TormentorSpawnParameters::spawnDelay),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("kill_grace_period", 600).forGetter(TormentorSpawnParameters::killGracePeriod),
                RegistryCodecs.homogeneousList(Registries.SOUND_EVENT, SoundEvent.DIRECT_CODEC).optionalFieldOf("spawn_sound", HolderSet.empty()).forGetter(TormentorSpawnParameters::spawnSoundEvents),
                SpawnParticleConfig.CODEC.listOrScalarOfAllowEmpty().optionalFieldOf("spawn_particles", emptyList()).forGetter(TormentorSpawnParameters::spawnParticles),
                MobEffectInstance.CODEC.listOrScalarOfAllowEmpty().optionalFieldOf("tormented_spawn_mob_effects", emptyList()).forGetter(TormentorSpawnParameters::spawnMobEffects),
            ).apply(it, ::TormentorSpawnParameters)
        }
    }
}

data class TormentorConfig(
    val spawn: SimpleWeightedRandomList<HolderSet<EntityType<*>>>,
    val matchingHostiles: HolderSet<EntityType<*>>,
    val canBeSharedBetweenTormentees: Boolean,
    val infectVictimWhenAttacking: Boolean,
    val infectAttackerWhenHurt: Boolean,
    val spawnParameters: TormentorSpawnParameters,
    private val weight: Weight,
) : SummonedTormentor {
    override fun getWeight() = weight

    companion object {
        @JvmField
        val CODEC: Codec<TormentorConfig> = RecordCodecBuilder.create {
            it.group(
                SimpleWeightedRandomList.wrappedCodec(ExtraCodecs.nonEmptyHolderSet(RegistryCodecs.homogeneousList(Registries.ENTITY_TYPE))).fieldOf("spawned").forGetter(TormentorConfig::spawn),
                RegistryCodecs.homogeneousList(Registries.ENTITY_TYPE).fieldOf("matching_hostiles").forGetter(TormentorConfig::matchingHostiles),
                Codec.BOOL.optionalFieldOf("can_be_shared_between_tormentees", false).forGetter(TormentorConfig::canBeSharedBetweenTormentees),
                Codec.BOOL.optionalFieldOf("infect_victim_when_attacking", true).forGetter(TormentorConfig::infectVictimWhenAttacking),
                Codec.BOOL.optionalFieldOf("infect_attacker_when_hurt", true).forGetter(TormentorConfig::infectAttackerWhenHurt),
                TormentorSpawnParameters.CODEC.forGetter(TormentorConfig::spawnParameters),
                Weight.CODEC.fieldOf("weight").forGetter(TormentorConfig::getWeight),
            ).apply(it, ::TormentorConfig)
        }
    }
}

class NightmareType(
    val contactInfectionRange: Float,
    val disturbanceRange: Float,
    val darknessRange: Float,
    val initialProbability: NightmareProbability,
    val infectionProbability: Optional<NightmareProbability>,
    val passiveProbability: Optional<NightmareProbability>,
    val infectionGameEvent: GameEventPredicate,
    val tormentors: WeightedRandomList<SummonedTormentor>,
    val colorMatrix: Matrix3d,
    val sortColorBefore: Optional<Holder<NightmareType>>,
    val sortColorAfter: Optional<Holder<NightmareType>>,
) {
    companion object {
        @JvmField
        val COLOR_MATRIX_CODEC: Codec<Matrix3d> = Vec3i.CODEC
            .listOf(3, 3)
            .xmap({
                fun vector(vector: Vec3i) = Vector3d(vector.x / 255.0, vector.y / 255.0, vector.z / 255.0)

                Matrix3d(
                    vector(it[0]),
                    vector(it[1]),
                    vector(it[2]),
                )
            }, {
                fun vector(vector: Vector3dc) =
                    Vec3i((vector.x() * 255).toInt(), (vector.y() * 255).toInt(), (vector.z() * 255).toInt())

                listOf(
                    vector(it.getColumn(0, Vector3d())),
                    vector(it.getColumn(1, Vector3d())),
                    vector(it.getColumn(2, Vector3d())),
                )
            })

        @JvmField
        val REGISTRY = WitcheryDreams.REGISTRIES.syncedData(
            WitcheryDreams.identifier("nightmare_type"),
            { DIRECT_CODEC },
            { DIRECT_CODEC },
        )

        @JvmField
        val CODEC: Codec<Holder<NightmareType>> = RegistryFixedCodec.create(REGISTRY)

        @JvmField
        val DIRECT_CODEC: Codec<NightmareType> = RecordCodecBuilder.create {
            it.group(
                Codec.FLOAT.fieldOf("contact_infection_range").forGetter(NightmareType::contactInfectionRange),
                ExtraCodecs.POSITIVE_FLOAT.fieldOf("disturbance_range").forGetter(NightmareType::disturbanceRange),
                ExtraCodecs.POSITIVE_FLOAT.fieldOf("darkness_range").forGetter(NightmareType::darknessRange),
                NightmareProbability.CODEC.fieldOf("initial_probability").forGetter(NightmareType::initialProbability),
                NightmareProbability.CODEC.optionalFieldOf("infection_probability").forGetter(NightmareType::infectionProbability),
                NightmareProbability.CODEC.optionalFieldOf("passive_probability").forGetter(NightmareType::passiveProbability),
                GameEventPredicate.CODEC.codec().optionalFieldOf("infection_game_event", GameEventPredicate.DEFAULT).forGetter(NightmareType::infectionGameEvent),
                SummonedTormentor.CODEC.listOrScalarOf().xmap(WeightedRandomList<*>::create, WeightedRandomList<SummonedTormentor>::unwrap).fieldOf("tormentors").forGetter(NightmareType::tormentors),
                COLOR_MATRIX_CODEC.fieldOf("color_matrix").forGetter(NightmareType::colorMatrix),
                CODEC.optionalFieldOf("sort_color_before").forGetter(NightmareType::sortColorBefore),
                CODEC.optionalFieldOf("sort_color_after").forGetter(NightmareType::sortColorAfter),
            ).apply(it, ::NightmareType)
        }
    }
}
