package net.msrandom.witchery.villages.world

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistryCodecs
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.ShieldItem
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.AbstractBannerBlock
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
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction.commonFields

class VillageBrandingProcessor(
    val structure: Holder<Structure>,
    val startSearchDistance: Int,
) : StructureProcessor() {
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
                Codec.intRange(0, 1024).optionalFieldOf("structure_search_distance", 256).forGetter(VillageBrandingProcessor::startSearchDistance),
            ).apply(it, ::VillageBrandingProcessor)
        }

        @JvmField
        val TYPE = StructureProcessorType(::CODEC)

        private fun findStart(level: ServerLevel, pos: BlockPos, startSearchDistance: Int, structures: HolderSet<Structure>): BlockPos {
            val start = level.chunkSource.generator
                .findNearestMapStructure(
                    level,
                    structures,
                    pos,
                    startSearchDistance,
                    false,
                )?.first

            return start ?: pos
        }

        private fun random(level: ServerLevel, pos: BlockPos, startSearchDistance: Int, structures: HolderSet<Structure>) =
            RandomSource.create(findStart(level, pos, startSearchDistance, structures).asLong() xor level.seed)

        @JvmStatic
        fun patternLayers(access: ServerLevelAccessor, pos: BlockPos, startSearchDistance: Int, structures: HolderSet<Structure>): BannerPatternLayers {
            val random = random(access.level, pos, startSearchDistance, structures)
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
        val patterns = patternLayers(serverLevel, offset, startSearchDistance, HolderSet.direct(structure))
        val ops = serverLevel.registryAccess().createSerializationContext(NbtOps.INSTANCE)
        val serializedPatterns = BannerPatternLayers.CODEC.encodeStart(ops, patterns).orThrow

        return processedBlockInfos.map {
            val modifiedState = if (it.state.block in BANNER_BLOCKS) {
                BANNER_BLOCKS[serverLevel.random.nextInt(BANNER_BLOCKS.size)]
                    .defaultBlockState()
                    .setValue(BannerBlock.ROTATION, it.state.getValue(BannerBlock.ROTATION))
            } else if (it.state.block in WALL_BANNER_BLOCKS) {
                WALL_BANNER_BLOCKS[serverLevel.random.nextInt(BANNER_BLOCKS.size)]
                    .defaultBlockState()
                    .setValue(WallBannerBlock.FACING, it.state.getValue(WallBannerBlock.FACING))
            } else {
                null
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

    override fun processEntity(
        world: LevelReader,
        seedPos: BlockPos,
        rawEntityInfo: StructureTemplate.StructureEntityInfo,
        entityInfo: StructureTemplate.StructureEntityInfo,
        placementSettings: StructurePlaceSettings,
        template: StructureTemplate
    ): StructureTemplate.StructureEntityInfo {
        val entityInfo = super.processEntity(world, seedPos, rawEntityInfo, entityInfo, placementSettings, template)

        if (!entityInfo.nbt.contains("HandItems")) {
            return entityInfo
        }

        val items = entityInfo.nbt.getList("HandItems", Tag.TAG_COMPOUND.toInt())

        if (items.isEmpty()) {
            return entityInfo
        }

        val patterns = patternLayers((world as ServerLevelAccessor), seedPos, startSearchDistance, HolderSet.direct(structure))
        val shieldId = Items.SHIELD.builtInRegistryHolder().key().location().toString()

        for ((index, item) in items.withIndex()) {
            item as CompoundTag

            if (item.isEmpty) {
                continue
            }

            val itemId = item.getString("id")

            if (itemId != shieldId) {
                continue
            }

            val stack = ItemStack.parseOptional(world.registryAccess(), item)

            if (!stack.isEmpty) {
                stack.set(DataComponents.BANNER_PATTERNS, patterns)

                items[index] = stack.save(world.registryAccess())
            }
        }

        return entityInfo
    }
}
