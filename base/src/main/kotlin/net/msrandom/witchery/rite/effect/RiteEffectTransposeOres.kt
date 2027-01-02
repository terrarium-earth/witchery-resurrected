package net.msrandom.witchery.rite.effect

import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderGetter
import net.minecraft.core.HolderLookup
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistryCodecs
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.BlockTags
import net.minecraft.tags.TagKey
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.Unit
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.block.entity.MAX_COVEN_SIZE
import net.msrandom.witchery.init.data.rites.WitcheryRiteEffectTypes
import net.msrandom.witchery.rite.RiteStep
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.registries.holdersets.AndHolderSet
import net.msrandom.witchery.util.checkPlayerPermissions
import java.util.function.Consumer
import kotlin.jvm.optionals.getOrNull

class RiteEffectTransposeOres(
    private val radius: Int,
    private val blocks: Map<Int, HolderSet<Block>>,
) : SimpleRiteEffect() {
    override val type get() = WitcheryRiteEffectTypes.oreTransposition

    override val runInterval: Int
        get() = 10

    override fun update(level: Level, pos: BlockPos, ticks: Int, ritual: ActiveRite, context: Unit): RiteStep.Result {
        return RiteStep.Result.Upkeep
    }

    override fun upkeep(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        context: Unit
    ): RiteStep.UpkeepResult {
        val stage = ticks / runInterval + 1

        val lowestBlock = level.minBuildHeight + 3
        val depthScale = level.seaLevel - lowestBlock

        val depthFactor = (ritual.covenSize + MAX_COVEN_SIZE) * depthScale
        val heightFactor = pos.y + level.seaLevel

        val depth = (depthFactor * heightFactor) / (level.seaLevel * MAX_COVEN_SIZE * 4)
        val initiatingPlayer = ritual.findInitiatingPlayer(level)
        val activePlayer = ritual.getActivePlayer(level)

        for (otherPos in BlockPos.betweenClosed(
            pos.offset(-radius, -stage, -radius),
            pos.offset(radius, -stage, radius)
        )) {
            val state = level.getBlockState(otherPos)
            for (i in ritual.covenSize downTo 0) {
                val allowedStates = blocks[i]

                if (allowedStates == null || !state.`is`(allowedStates)) {
                    continue
                }

                if (!level.checkPlayerPermissions(initiatingPlayer, pos)) {
                    continue
                }

                transposeOre(level, otherPos, state, activePlayer) {
                    val entity = ItemEntity(
                        level,
                        (pos.x - radius + level.random.nextInt(2 * radius + 1)).toDouble(),
                        (pos.y - stage + 2).toDouble(),
                        (pos.z - radius + level.random.nextInt(2 * radius + 1)).toDouble(),
                        it,
                    )

                    level.addFreshEntity(entity)
                }

                break
            }
        }

        return if (stage >= depth || pos.y - stage < lowestBlock) {
            RiteStep.UpkeepResult.Complete
        } else {
            RiteStep.UpkeepResult.Ongoing
        }
    }

    companion object {
        @JvmField
        val STRING_NON_NEGATIVE_INT: Codec<Int> = Codec.STRING.flatXmap({
            val result = it.toIntOrNull()

            if (result != null) {
                DataResult.success(result)
            } else {
                DataResult.error {
                    "Expected integer, got $it"
                }
            }
        }, {
            DataResult.success(it.toString())
        }).validate {
            if (it < 0) {
                DataResult.error {
                    "Value must be non-negative: $it"
                }
            } else {
                DataResult.success(it)
            }
        }

        @JvmField
        val CODEC: MapCodec<RiteEffectTransposeOres> = RecordCodecBuilder.mapCodec {
            it.group(
                ExtraCodecs.POSITIVE_INT.optionalFieldOf("radius", 8).forGetter(RiteEffectTransposeOres::radius),
                Codec.unboundedMap(STRING_NON_NEGATIVE_INT, RegistryCodecs.homogeneousList(Registries.BLOCK)).fieldOf("coven_size_blocks").forGetter(RiteEffectTransposeOres::blocks)
            ).apply(it, ::RiteEffectTransposeOres)
        }

        @JvmStatic
        fun replaceOreBlock(level: Level, pos: BlockPos, state: BlockState) {
            if (state.`is`(Tags.Blocks.ORES_IN_GROUND_DEEPSLATE)) {
                level.setBlock(pos, Blocks.DEEPSLATE.defaultBlockState(), Block.UPDATE_CLIENTS)
            } else if (state.`is`(Tags.Blocks.ORES_IN_GROUND_STONE)) {
                level.setBlock(pos, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS)
            } else if (state.`is`(Tags.Blocks.ORES_IN_GROUND_NETHERRACK)) {
                level.setBlock(pos, Blocks.NETHERRACK.defaultBlockState(), Block.UPDATE_CLIENTS)
            } else {
                // TODO Make this more dynamic
                level.removeBlock(pos, false)
            }
        }

        @JvmStatic
        fun transposeOre(level: Level, pos: BlockPos, state: BlockState, entity: Entity?, drop: Consumer<ItemStack>) {
            val drops = Block.getDrops(
                state,
                level as ServerLevel,
                pos,
                null,
                entity,
                ItemStack.EMPTY,
            )

            drops.forEach(drop)

            replaceOreBlock(level, pos, state)
        }

        fun defaultOreTranspose(holderGetter: HolderGetter<Block>, lookup: HolderLookup.RegistryLookup<Block>?): Array<HolderSet<Block>> {
            val data = lookup == null

            fun tag(key: TagKey<Block>) = if (data) {
                holderGetter.getOrThrow(key)
            } else {
                holderGetter.get(key).getOrNull() ?: HolderSet.empty()
            }

            val stone = AndHolderSet(
                tag(BlockTags.NEEDS_STONE_TOOL),
                tag(Tags.Blocks.ORES),
            )

            val iron = AndHolderSet(
                tag(BlockTags.NEEDS_IRON_TOOL),
                tag(Tags.Blocks.ORES),
            )

            val diamond = AndHolderSet(
                tag(BlockTags.NEEDS_DIAMOND_TOOL),
                tag(Tags.Blocks.ORES),
            )

            return arrayOf(
                stone,
                iron,
                diamond,
            )
        }
    }
}
