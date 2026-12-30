package net.msrandom.witchery.item

import com.mojang.datafixers.util.Either
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistryCodecs
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.random.Weight
import net.minecraft.util.random.WeightedEntry
import net.minecraft.util.random.WeightedRandom
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.*
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.LootParams
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.minecraft.world.level.storage.loot.parameters.LootContextParams
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.tags.LateBound
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.checkPlayerPermissions
import net.msrandom.witchery.util.randomPitch
import net.neoforged.neoforge.registries.datamaps.DataMapType
import java.util.*
import kotlin.jvm.optionals.getOrNull

class ItemMutandis(private val extremis: Boolean, properties: Properties) : Item(properties) {
    override fun useOn(context: UseOnContext): InteractionResult {
        val level = context.level

        if (level.isClientSide) {
            return InteractionResult.SUCCESS
        }

        val stack = context.itemInHand
        val pos = context.clickedPos
        val player = context.player

        if (!level.checkPlayerPermissions(player, pos)) {
            return InteractionResult.PASS
        }

        val soundSource = context.player?.soundSource ?: SoundSource.PLAYERS
        val state = level.getBlockState(pos)
        val block = state.block
        val blockAbove = level.getBlockState(pos.above()).block

        if (extremis && (block === Blocks.GRASS_BLOCK || block === Blocks.MYCELIUM)) {
            if (level.random.nextBoolean()) {
                val newBlock = if (block === Blocks.GRASS_BLOCK) {
                    Blocks.MYCELIUM
                } else {
                    Blocks.GRASS_BLOCK
                }

                level.setBlockAndUpdate(pos, newBlock.defaultBlockState())
            }

            level.playSound(null, pos.x.toDouble(), (pos.y + 1).toDouble(), pos.z.toDouble(), SoundEvents.FIRE_EXTINGUISH, soundSource, 0.5f, level.randomPitch)
            level.addNewParticles(ParticleTypes.INSTANT_EFFECT, pos.x.toDouble(), pos.y + 1.0, pos.z.toDouble())
            stack.consume(1, context.player)
            return InteractionResult.CONSUME
        }

        if (extremis && block === Blocks.DIRT && blockAbove == Blocks.WATER) {
            if (level.random.nextBoolean()) {
                setBlockToClay(level, pos, player)
                setBlockToClay(level, pos.east(), player)
                setBlockToClay(level, pos.west(), player)
                setBlockToClay(level, pos.south(), player)
                setBlockToClay(level, pos.north(), player)
            } else {
                level.playSound(null, pos.x.toDouble(), (pos.y + 1).toDouble(), pos.z.toDouble(), SoundEvents.FIRE_EXTINGUISH, soundSource, 0.5f, level.randomPitch)
                level.addNewParticles(ParticleTypes.INSTANT_EFFECT, pos.x.toDouble(), pos.y + 1.0, pos.z.toDouble())
            }
            stack.consume(1, context.player)
            return InteractionResult.CONSUME
        }

        val baseMutation = state.blockHolder.getData(MutandisPlantMutation.DATA_MAP)?.value ?: return InteractionResult.PASS

        if (!baseMutation.isApplicable(level, stack)) {
            return InteractionResult.PASS
        }

        var totalWeight = 0
        var totalForcedChance = 0f
        val forcedChances = mutableListOf<Pair<BlockState, Float>>()
        val standardWeightedEntries = mutableListOf<Pair<BlockState, Weight>>()

        val lootContext = LootContext.Builder(
            LootParams
                .Builder(level as ServerLevel)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.BLOCK_STATE, state)
                .withParameter(LootContextParams.TOOL, stack)
                .withOptionalParameter(LootContextParams.BLOCK_ENTITY, level.getBlockEntity(pos))
                .withOptionalParameter(LootContextParams.THIS_ENTITY, context.player)
                .create(LootContextParamSets.BLOCK)
        ).create(Optional.empty())

        for ((key, value) in BuiltInRegistries.BLOCK.getDataMap(MutandisPlantMutation.DATA_MAP)) {
            val value = value.value ?: continue

            val block = BuiltInRegistries.BLOCK.get(key)!!

            if (state.`is`(block)) {
                continue
            }

            if (!value.isApplicable(level, state, stack)) {
                continue
            }

            val targetState = value.state(block)

            value.chance.left().getOrNull()?.let {
                val chance = it.getFloat(lootContext)

                forcedChances.add(targetState to chance)
                totalForcedChance += chance
            }

            value.chance.right().getOrNull()?.let {
                standardWeightedEntries.add(targetState to it)
                totalWeight += it.asInt()
            }
        }

        val mutation = if (totalForcedChance >= 1f) {
            // Ignore any standard chance one, construct a weighted list using the forced chances
            var totalForcedWeight = 0
            val weightedList = mutableListOf<WeightedEntry.Wrapper<BlockState>>()

            for ((state, chance) in forcedChances) {
                val weight = (chance * 100000).toInt()
                weightedList.add(WeightedEntry.wrap(state, weight))
                totalForcedWeight += weight
            }

            WeightedRandom.getRandomItem(level.random, weightedList, totalForcedWeight)
        } else {
            val totalForcedWeight = (totalWeight * totalForcedChance) / (1f - totalForcedChance)
            val chanceScale = 1f / totalForcedChance

            var totalDerivedWeight = 0
            val weightedList = mutableListOf<WeightedEntry.Wrapper<BlockState>>()

            for ((state, chance) in forcedChances) {
                val relativeWeight = chance * chanceScale * totalForcedWeight;
                val weight = (relativeWeight * 100000).toInt()

                weightedList.add(WeightedEntry.wrap(state, weight))
                totalDerivedWeight += weight
            }

            for ((state, weight) in standardWeightedEntries) {
                val weight = weight.asInt() * 100000

                weightedList.add(WeightedEntry.wrap(state, weight))
                totalDerivedWeight += weight
            }

            WeightedRandom.getRandomItem(level.random, weightedList, totalDerivedWeight)
        }

        if (mutation.isPresent) {
            level.setBlockAndUpdate(pos, mutation.get().data())
            level.playSound(null, pos.x.toDouble(), pos.y.toDouble(), pos.z.toDouble(), SoundEvents.FIRE_EXTINGUISH, soundSource, 0.5f, level.randomPitch)
            level.addNewParticles(ParticleTypes.INSTANT_EFFECT, pos.x.toDouble(), pos.y.toDouble(), pos.z.toDouble())
            stack.consume(1, context.player)
        }

        return InteractionResult.SUCCESS
    }

    private companion object {
        private fun setBlockToClay(world: Level, pos: BlockPos, player: Player?) {
            val block = world.getBlockState(pos).block
            val blockAbove = world.getBlockState(pos.above()).block

            if (block != Blocks.DIRT || blockAbove != Blocks.WATER || !world.checkPlayerPermissions(player, pos)) {
                return
            }

            world.setBlockAndUpdate(pos, Blocks.CLAY.defaultBlockState())

            if (world.isClientSide) {
                return
            }

            world.playSound(
                null,
                pos.x + 0.5,
                pos.y + 1.5,
                pos.z + 0.5,
                SoundEvents.SLIME_JUMP,
                SoundSource.PLAYERS,
                0.5f,
                world.randomPitch
            )
            world.addNewParticles(ParticleTypes.INSTANT_EFFECT, pos.x + 0.5, pos.y + 1.5, pos.z + 0.5)
        }
    }

    data class MutandisPlantMutation(
        val state: Optional<BlockState>,
        val dimension: Optional<ResourceKey<Level>>,
        val items: HolderSet<Item>, // TODO Run mutation logic in event to allow custom mutation items
        val blocks: Optional<HolderSet<Block>>,
        val chance: Either<NumberProvider, Weight>,
    ) {
        fun state(block: Block): BlockState = state.orElseGet(block::defaultBlockState)

        fun isApplicable(level: Level, state: BlockState, mutator: ItemStack) =
            (blocks.isEmpty || state.`is`(blocks.get())) &&
            isApplicable(level, mutator)

        fun isApplicable(level: Level, mutator: ItemStack) =
            (dimension.isEmpty || level.dimension() == dimension.get()) && mutator.`is`(items)

        companion object {
            @JvmField
            val CODEC: Codec<MutandisPlantMutation> = RecordCodecBuilder.create { instance ->
                instance.group(
                    BlockState.CODEC.optionalFieldOf("state").forGetter(MutandisPlantMutation::state),
                    ResourceKey.codec(Registries.DIMENSION).optionalFieldOf("dimension").forGetter(MutandisPlantMutation::dimension),
                    RegistryCodecs.homogeneousList(Registries.ITEM).fieldOf("mutating_items").forGetter(MutandisPlantMutation::items),
                    RegistryCodecs.homogeneousList(Registries.BLOCK).optionalFieldOf("mutated_blocks").forGetter(MutandisPlantMutation::blocks),
                    Codec.mapEither(NumberProviders.CODEC.fieldOf("forced_chance"), Weight.CODEC.fieldOf("weight")).forGetter(MutandisPlantMutation::chance),
                ).apply(instance, ::MutandisPlantMutation)
            }

            @JvmField
            val DATA_MAP: DataMapType<Block, LateBound<MutandisPlantMutation>> = DataMapType.builder(WitcheryResurrected.identifier("mutatable"), Registries.BLOCK, LateBound.codec(CODEC)).build()
        }
    }
}
