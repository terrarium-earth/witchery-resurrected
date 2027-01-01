package net.msrandom.witchery.villages.world

import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.HolderSet
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.item.DyeColor
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.BannerBlock
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.WallBannerBlock
import net.minecraft.world.level.block.entity.BannerPattern
import net.minecraft.world.level.block.entity.BannerPatternLayers
import net.minecraft.world.level.block.entity.BannerPatterns
import net.minecraft.world.level.levelgen.structure.Structure
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate

class VillageBrandingProcessor(val structure: Holder<Structure>) : StructureProcessor() {
    companion object {
        private val LIGHT_COLORS = arrayOf(DyeColor.MAGENTA, DyeColor.YELLOW, DyeColor.LIME)
        private val DARK_COLORS = arrayOf(DyeColor.GRAY, DyeColor.LIGHT_GRAY, DyeColor.BLACK)

        private val MAIN_PATTERNS = arrayOf(
            BannerPatterns.CROSS, BannerPatterns.STRIPE_DOWNLEFT, BannerPatterns.STRIPE_DOWNRIGHT,
            BannerPatterns.STRIPE_MIDDLE, BannerPatterns.STRIPE_CENTER, BannerPatterns.STRAIGHT_CROSS
        )

        private val BANNER_BLOCKS = listOf(
            Blocks.WHITE_BANNER,
            Blocks.ORANGE_BANNER,
            Blocks.MAGENTA_BANNER,
            Blocks.LIGHT_BLUE_BANNER,
            Blocks.YELLOW_BANNER,
            Blocks.LIME_BANNER,
            Blocks.PINK_BANNER,
            Blocks.GRAY_BANNER,
            Blocks.LIGHT_GRAY_BANNER,
            Blocks.CYAN_BANNER,
            Blocks.PURPLE_BANNER,
            Blocks.BLUE_BANNER,
            Blocks.BROWN_BANNER,
            Blocks.GREEN_BANNER,
            Blocks.RED_BANNER,
            Blocks.BLACK_BANNER,
        )

        private val WALL_BANNER_BLOCKS = listOf(
            Blocks.WHITE_WALL_BANNER,
            Blocks.ORANGE_WALL_BANNER,
            Blocks.MAGENTA_WALL_BANNER,
            Blocks.LIGHT_BLUE_WALL_BANNER,
            Blocks.YELLOW_WALL_BANNER,
            Blocks.LIME_WALL_BANNER,
            Blocks.PINK_WALL_BANNER,
            Blocks.GRAY_WALL_BANNER,
            Blocks.LIGHT_GRAY_WALL_BANNER,
            Blocks.CYAN_WALL_BANNER,
            Blocks.PURPLE_WALL_BANNER,
            Blocks.BLUE_WALL_BANNER,
            Blocks.BROWN_WALL_BANNER,
            Blocks.GREEN_WALL_BANNER,
            Blocks.RED_WALL_BANNER,
            Blocks.BLACK_WALL_BANNER,
        )

        private val CODEC = RecordCodecBuilder.mapCodec {
            it.group(
                Structure.CODEC.fieldOf("structure").forGetter(VillageBrandingProcessor::structure),
            ).apply(it, ::VillageBrandingProcessor)
        }

        @JvmField
        val TYPE = StructureProcessorType(::CODEC)

        private fun findStart(level: ServerLevel, pos: BlockPos, structures: HolderSet<Structure>): BlockPos? {
            val start = level.chunkSource.generator
                .findNearestMapStructure(
                    level,
                    structures,
                    pos,
                    0,
                    false,
                )?.first

            return start
        }

        private fun random(level: ServerLevel, pos: BlockPos, structures: HolderSet<Structure>) =
            RandomSource.create((findStart(level, pos, structures) ?: pos).asLong() xor level.seed)

        @JvmStatic
        fun optionalPatternLayers(level: ServerLevel, pos: BlockPos, structures: HolderSet<Structure>): BannerPatternLayers? {
            val start = findStart(level, pos, structures) ?: return null
            val random = RandomSource.create(start.asLong() xor level.seed)

            return patternLayers(level, random)
        }

        @JvmStatic
        fun patternLayers(access: ServerLevelAccessor, pos: BlockPos, structures: HolderSet<Structure>): BannerPatternLayers {
            return patternLayers(access, random(access.level, pos, structures))
        }

        @JvmStatic
        fun patternLayers(access: ServerLevelAccessor, random: RandomSource): BannerPatternLayers {
            val layers = mutableListOf<BannerPatternLayers.Layer>()

            fun append(pattern: ResourceKey<BannerPattern>, dark: Boolean = false) {
                val color = if (dark) {
                    DARK_COLORS[random.nextInt(3)]
                } else {
                    LIGHT_COLORS[random.nextInt(3)]
                }

                val pattern = access.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN).getOrThrow(pattern)

                layers.add(BannerPatternLayers.Layer(pattern, color))
            }

            when (random.nextInt(3)) {
                0 -> append(BannerPatterns.GRADIENT)
                1 -> append(BannerPatterns.GRADIENT_UP)
                else -> {
                }
            }

            append(MAIN_PATTERNS[random.nextInt(MAIN_PATTERNS.size)], true)

            if (random.nextBoolean()) {
                append(MAIN_PATTERNS[random.nextInt(MAIN_PATTERNS.size)], true)
            }

            when (random.nextInt(3)) {
                0 -> append(BannerPatterns.RHOMBUS_MIDDLE)
                1 -> append(BannerPatterns.CIRCLE_MIDDLE)
                else -> {
                }
            }

            return BannerPatternLayers(layers)
        }
    }

    override fun getType() = TYPE

    override fun finalizeProcessing(
        serverLevel: ServerLevelAccessor,
        offset: BlockPos,
        pos: BlockPos,
        originalBlockInfos: List<StructureTemplate.StructureBlockInfo>,
        processedBlockInfos: List<StructureTemplate.StructureBlockInfo>,
        settings: StructurePlaceSettings,
    ): List<StructureTemplate.StructureBlockInfo> {
        val random = random(serverLevel.level, pos, HolderSet.direct(structure))
        val patterns = patternLayers(serverLevel, random)

        val ops = serverLevel.registryAccess().createSerializationContext(NbtOps.INSTANCE)
        val serializedPatterns = BannerPatternLayers.CODEC.encodeStart(ops, patterns).orThrow

        return processedBlockInfos.map {
            val modifiedState = when (it.state.block) {
                in BANNER_BLOCKS -> {
                    BANNER_BLOCKS[random.nextInt(BANNER_BLOCKS.size)]
                        .defaultBlockState()
                        .setValue(BannerBlock.ROTATION, it.state.getValue(BannerBlock.ROTATION))
                }
                in WALL_BANNER_BLOCKS -> {
                    WALL_BANNER_BLOCKS[random.nextInt(BANNER_BLOCKS.size)]
                        .defaultBlockState()
                        .setValue(WallBannerBlock.FACING, it.state.getValue(WallBannerBlock.FACING))
                }
                else -> {
                    null
                }
            }

            if (modifiedState != null) {
                StructureTemplate.StructureBlockInfo(
                    it.pos(),
                    modifiedState,
                    (it.nbt()?.copy() ?: CompoundTag()).apply {
                        put("patterns", serializedPatterns)
                    }
                )
            } else {
                it
            }
        }
    }
}
