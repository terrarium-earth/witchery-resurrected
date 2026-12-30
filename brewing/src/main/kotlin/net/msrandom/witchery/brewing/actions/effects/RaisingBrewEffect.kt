package net.msrandom.witchery.brewing.actions.effects

import net.msrandom.witchery.brewing.WitcheryBrewing
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderSet
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.util.random.Weight
import net.minecraft.util.random.WeightedEntry
import net.minecraft.util.random.WeightedRandom
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.biome.Biome
import net.msrandom.witchery.brewing.actions.effects.ItemBrewEffectInstance.Companion.coerceCovenMax
import net.msrandom.witchery.brewing.potion.BrewingPotions
import net.msrandom.witchery.init.withoutLoot
import net.msrandom.witchery.potion.PotionEnslaved
import net.msrandom.witchery.tags.LateBound
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.isAir
import net.neoforged.neoforge.registries.datamaps.DataMapType
import kotlin.jvm.optionals.getOrNull
import kotlin.math.roundToInt

class RaisingBrewEffect : BrewEffect(0) {
    override fun affectBlock(
        thrower: Entity?,
        playerThrown: Boolean,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        radius: Int,
        amplifier: Int,
        duration: Int,
        stack: ItemStack
    ) {
        raiseDead(world, position.relative(side), amplifier, thrower, 0)
    }

    override fun blockRitualSideEffect(
        caster: Entity?,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        amplifier: Int,
        duration: Int,
        covenSize: Int,
        stack: ItemStack
    ) {
        raiseDead(world, position.relative(side), 0, caster, (amplifier.coerceCovenMax(covenSize) + 1) * 200)
    }

    data class RaisingSummon(
        val biome: HolderSet<Biome>,
        private val weight: Weight,
    ): WeightedEntry {
        override fun getWeight() = this.weight

        companion object {
            @JvmField
            val CODEC: Codec<RaisingSummon> = RecordCodecBuilder.create {
                it.group(
                    Biome.LIST_CODEC.fieldOf("biomes").forGetter(RaisingSummon::biome),
                    Weight.CODEC.fieldOf("weight").forGetter(RaisingSummon::getWeight)
                ).apply(it, ::RaisingSummon)
            }
        }
    }

    companion object {
        @JvmField
        val SUMMONS_DATA_MAP: DataMapType<EntityType<*>, LateBound<RaisingSummon>> = DataMapType.builder(
            WitcheryBrewing.identifier("raising_summon"),
            Registries.ENTITY_TYPE,
            LateBound.codec(RaisingSummon.CODEC),
        ).build()

        fun raiseDead(world: Level, pos: BlockPos, strength: Int, raiser: Entity?, lifetime: Int) {
            val distance = 6
            raiseUndead(world, pos, raiser, lifetime)

            var extraCount = 0

            if (strength >= 1 && world.random.nextDouble() < strength * 0.5) {
                ++extraCount
            }

            if (strength >= 2 && world.random.nextDouble() < strength * 0.25) {
                ++extraCount
            }

            if (strength >= 3 && world.random.nextDouble() < strength * 0.25) {
                ++extraCount
            }

            repeat(extraCount) {
                val dx = (world.random.nextInt(distance) - (distance - 1) * 0.5).roundToInt()
                val dz = (world.random.nextInt(distance) - (distance - 1) * 0.5).roundToInt()

                val minY = -distance
                var dy = distance
                while (dy >= minY) {
                    val p = pos.offset(dx, dy, dz)
                    val support = p.below()
                    if (world.getBlockState(support).isFaceSturdy(world, support, Direction.UP) && world.isAir(p)) {
                        raiseUndead(world, p, raiser, lifetime)
                        break
                    }
                    --dy
                }
            }
        }

        private fun raiseUndead(world: Level, pos: BlockPos, thrower: Entity?, lifetime: Int) {
            if (world.isClientSide) {
                return
            }

            val undeadEntity = createUndeadCreature(world, pos)
            undeadEntity.moveTo(pos.x + 0.5, pos.y + 0.1, pos.z + 0.5, 0.0f, 0.0f)
            if (undeadEntity is Mob) {
                undeadEntity.finalizeSpawn(
                    world as ServerLevelAccessor,
                    world.getCurrentDifficultyAt(undeadEntity.blockPosition()),
                    MobSpawnType.MOB_SUMMONED,
                    null,
                )

                undeadEntity.setPersistenceRequired()
                undeadEntity.withoutLoot()

                if (thrower is Player) {
                    PotionEnslaved.setEnslaverForMob(undeadEntity, thrower)
                }
            }

            if (undeadEntity is LivingEntity && lifetime > 0) {
                undeadEntity.addEffect(MobEffectInstance(BrewingPotions.mortalCoil, lifetime))
            }

            world.addFreshEntity(undeadEntity)
            undeadEntity.level().addNewParticles(ParticleTypes.LARGE_SMOKE, undeadEntity.x, undeadEntity.y, undeadEntity.z, xOffset = 0.5, yOffset = 2.0)
        }

        private fun createUndeadCreature(world: Level, pos: BlockPos): Entity {
            val biome = world.getBiome(pos)

            val summons = BuiltInRegistries.ENTITY_TYPE.getDataMap(SUMMONS_DATA_MAP)

            val entries = mutableListOf<WeightedEntry.Wrapper<EntityType<*>>>()
            var weight = 0

            for ((entity, data) in summons) {
                val data = data.value ?: continue

                if (biome !in data.biome) {
                    continue
                }

                val entity = BuiltInRegistries.ENTITY_TYPE.getOrThrow(entity)

                weight += data.weight.asInt()

                entries.add(WeightedEntry.Wrapper(entity, data.weight))
            }

            val entityType = WeightedRandom
                .getRandomItem(world.random, entries, weight)
                .getOrNull()
                ?.data()
                ?: EntityType.ZOMBIE

            return entityType.create(world)!!
        }
    }
}
