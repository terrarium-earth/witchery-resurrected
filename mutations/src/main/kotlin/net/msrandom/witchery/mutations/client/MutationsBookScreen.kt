package net.msrandom.witchery.mutations.client

import com.mojang.blaze3d.platform.Lighting
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import com.mojang.math.Transformation
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.ItemBlockRenderTypes
import net.minecraft.client.renderer.LightTexture
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockAndTintGetter
import net.minecraft.world.level.ColorResolver
import net.minecraft.world.level.LightLayer
import net.minecraft.world.level.biome.Biomes
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.chunk.LightChunkGetter
import net.minecraft.world.level.lighting.LevelLightEngine
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.level.material.Fluids
import net.msrandom.witchery.client.gui.book.WitcheryGuiDynamicBook
import net.msrandom.witchery.client.gui.book.WitcheryGuiTextBook.Companion.WORD_WRAP
import net.msrandom.witchery.client.gui.book.WitcheryGuiTextBook.Companion.drawMultilineText
import net.msrandom.witchery.mutations.MutationPattern
import net.msrandom.witchery.mutations.MutationPattern.MatchingBlockPredicate
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.makeDescriptionId
import net.neoforged.neoforge.client.model.data.ModelData
import net.neoforged.neoforge.client.model.pipeline.TransformingVertexPipeline
import kotlin.jvm.optionals.getOrNull

class MutationsBookScreen(stack: ItemStack, hand: InteractionHand) : WitcheryGuiDynamicBook(stack, hand, true), BlockAndTintGetter {
    private val mutations = Minecraft.getInstance()
        .level!!
        .registryAccess()
        .registryOrThrow(MutationPattern.REGISTRY)

    private val entityCache = hashMapOf<EntityType<*>, Entity?>()
    private val blockEntityCache = hashMapOf<BlockState, BlockEntity?>()
    private val grid = mutableMapOf<BlockPos, Cell>()

    override val lastPage: Int
        get() = mutations.size()

    override fun init() {
        super.init()

        grid.clear()

        if (page <= 0) {
            return
        }

        val pattern = mutations.byIdOrThrow(page - 1)
        val compounds = hashMapOf<MutationPattern.CompoundBlockPredicate, MutableList<MatchingBlockPredicate>>()

        for (layer in 0..<3) {
            val matrix = pattern.matrix[layer] ?: continue

            for ((index, element) in matrix.withIndex()) {
                val predicate = element.predicate.getOrNull() ?: continue

                val matchingPredicate = if (predicate is MutationPattern.CompoundBlockPredicate) {
                    val remaining = compounds.computeIfAbsent(predicate) { it.predicates.toMutableList() }

                    remaining.removeLast()
                } else {
                    predicate as MatchingBlockPredicate
                }

                val x = index % 3
                val z = index / 3

                val entities = if (layer == 1 && index == 4) {
                    (matchingPredicate.representationEntities.asSequence() + pattern.representationEntities.asSequence()).toList()
                } else {
                    matchingPredicate.representationEntities
                }

                val pos = BlockPos(x - 1, layer, z - 1)

                val fluid = matchingPredicate.representationFluid

                val block = matchingPredicate.representationBlock?.let { (state, nbt) ->
                    var state = state

                    if (state == state.block.defaultBlockState() && BlockStateProperties.NORTH in state.properties) {
                        val directionX = Direction.fromDelta(pos.x, 0, 0)
                        val directionZ = Direction.fromDelta(0, 0, pos.z)

                        when (directionX) {
                            Direction.WEST -> state = state.setValue(BlockStateProperties.WEST, true)
                            Direction.EAST -> state = state.setValue(BlockStateProperties.EAST, true)
                            else -> {}
                        }

                        when (directionZ) {
                            Direction.NORTH -> state = state.setValue(BlockStateProperties.NORTH, true)
                            Direction.SOUTH -> state = state.setValue(BlockStateProperties.SOUTH, true)
                            else -> {}
                        }
                    }

                    state to nbt
                }

                grid[pos] = Cell(
                    entities,
                    block,
                    fluid,
                )

                val hasBlockBelow = pos.y != 0 && grid[pos.below()].let {
                    it != null && (it.fluid != null || it.state != null)
                }

                if (!hasBlockBelow && ((block != null && !block.first.isSolid) || (block == null && fluid != null))) {
                    grid[pos.below()] = Cell(
                        emptyList(),
                        Blocks.DIRT.defaultBlockState() to null,
                        null,
                    )
                }
            }
        }
    }

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.render(guiGraphics, mouseX, mouseY, partialTick)

        val margin = 15
        val baseX = (width - bookWidth) / 2 + margin
        val baseY = 20
        val font = minecraft!!.font

        val offScreenX = baseX + bookWidth / 2

        if (page <= 0) {
            guiGraphics.drawMultilineText(font, "${stack.descriptionId}.intro1", baseX, baseY + 9, 100, 0)
            guiGraphics.drawMultilineText(font, "${stack.descriptionId}.intro2", offScreenX, baseY + 9, 100, 0)

            return
        }

        val pattern = mutations.byIdOrThrow(page - 1)
        val key = mutations.getKey(pattern)!!
        val descriptionId = makeDescriptionId("mutation", key)
        val title = descriptionId.asTranslated

        val titleWidth = font.width(title)
        val usableWidth = bookWidth / 2 - margin * 2
        guiGraphics.drawString(font, title, baseX + (usableWidth - titleWidth) / 2, baseY, 0, false)

        guiGraphics.drawMultilineText(font, "$descriptionId.description", baseX, baseY + font.lineHeight * 2 - 3, 100, 0)

        val x = offScreenX + 45 - margin
        val y = baseY + 75

        val poseStack = guiGraphics.pose()
        poseStack.pushPose()
        poseStack.translate(x.toFloat(), y.toFloat(), 0f)
        poseStack.scale(24.0f, -24.0f, 24.0f)
        poseStack.mulPose(Axis.XP.rotationDegrees(45f))
        poseStack.mulPose(Axis.YP.rotationDegrees(22.5f))
        renderPattern(guiGraphics, partialTick)
        poseStack.popPose()
    }

    private fun renderPattern(guiGraphics: GuiGraphics, partialTick: Float) {
        for ((pos, cell) in grid) {
            renderBlock(
                guiGraphics,
                pos,
                cell.entities,
                cell.state,
                cell.fluid,
                partialTick,
            )
        }
    }

    private fun renderBlock(
        guiGraphics: GuiGraphics,
        pos: BlockPos,
        entities: List<Pair<EntityType<*>, CompoundTag?>>,
        block: Pair<BlockState, CompoundTag?>?,
        fluid: FluidState?,
        partialTick: Float,
    ) {
        val poseStack = guiGraphics.pose()
        val buffer = guiGraphics.bufferSource()

        poseStack.pushPose()

        for ((index, entity) in entities.withIndex()) {
            val (type, nbt) = entity

            poseStack.pushPose()
            poseStack.translate(pos.x.toDouble(), pos.y.toDouble(), pos.z.toDouble())

            if (entities.size == 1) {
                poseStack.translate(0.5, 0.0, 0.5)
            } else {
                val angle = index / entities.size.toFloat() * Mth.TWO_PI

                val x = Mth.cos(angle) * 0.5 + 0.5
                val z = Mth.sin(angle) * 0.5 + 0.5

                poseStack.translate(x, 0.0, z)
            }

            renderEntity(guiGraphics, type, nbt)

            poseStack.popPose()
        }

        if (fluid != null) {
            renderFluid(
                fluid,
                block?.first,
                poseStack,
                buffer,
                pos,
            )
        }

        if (block != null) {
            val (state) = block

            poseStack.pushPose()
            poseStack.translate(pos.x.toDouble(), pos.y.toDouble(), pos.z.toDouble())

            renderBlock(
                state,
                guiGraphics,
                pos,
                partialTick,
            )

            poseStack.popPose()
        }

        poseStack.popPose()
    }

    private fun renderFluid(
        state: FluidState,
        blockState: BlockState?,
        poseStack: PoseStack,
        buffer: MultiBufferSource,
        pos: BlockPos,
    ) {
        val minecraft = minecraft!!
        val blockRenderer = minecraft.blockRenderer
        val renderType = ItemBlockRenderTypes.getRenderLayer(state)

        // Normalize position to be between 0 and 15 so it doesn't cross "chunk" boundaries
        poseStack.pushPose()
        poseStack.translate(-1.0, 0.0, -1.0)
        val transformation = Transformation(poseStack.last().pose())
        val vertexConsumer = TransformingVertexPipeline(buffer.getBuffer(renderType), transformation)

        val blockState = blockState ?: state.createLegacyBlock()
        blockRenderer.renderLiquid(pos.offset(1, 0, 1), this, vertexConsumer, blockState, state)

        poseStack.popPose()
    }

    private fun renderBlock(
        state: BlockState,
        guiGraphics: GuiGraphics,
        pos: BlockPos,
        partialTick: Float,
    ) {
        val minecraft = minecraft!!
        val blockRenderer = minecraft.blockRenderer
        val blockEntityRenderer = minecraft.blockEntityRenderDispatcher

        val model = blockRenderer.getBlockModel(state)
        val seed = state.getSeed(pos)
        for (type in model.getRenderTypes(state, RandomSource.create(seed), ModelData.EMPTY)) {
            blockRenderer.modelRenderer.tesselateWithoutAO(
                this,
                model,
                state,
                pos,
                guiGraphics.pose(),
                guiGraphics.bufferSource().getBuffer(type),
                false,
                RandomSource.create(),
                seed,
                OverlayTexture.NO_OVERLAY,
                ModelData.EMPTY,
                type,
            )
        }

        val blockEntity = getBlockEntity(pos) ?: return

        if (!state.hasBlockEntity()) {
            return
        }

        Lighting.setupForFlatItems()

        blockEntityRenderer.getRenderer(blockEntity)?.render(
            blockEntity,
            partialTick,
            guiGraphics.pose(),
            guiGraphics.bufferSource(),
            LightTexture.FULL_BRIGHT,
            OverlayTexture.NO_OVERLAY,
        )

        guiGraphics.flush()

        Lighting.setupFor3DItems()
    }

    private fun renderEntity(
        guiGraphics: GuiGraphics,
        entityType: EntityType<*>,
        nbt: CompoundTag?,
    ) {
        val minecraft = minecraft!!
        val entityRenderer = minecraft.entityRenderDispatcher

        val entity = entityCache.computeIfAbsent(entityType) {
            it.create(minecraft.level!!)
        } ?: return

        if (nbt != null) {
            val fullData = entity.saveWithoutId(CompoundTag())
            val uuid = entity.getUUID()
            fullData.merge(nbt)
            entity.load(fullData)
            entity.setUUID(uuid)
        }

        Lighting.setupForEntityInInventory()

        entityRenderer.setRenderShadow(false)

        RenderSystem.runAsFancy {
            entityRenderer.render(
                entity,
                0.0,
                0.0,
                0.0,
                0.0f,
                1.0f,
                guiGraphics.pose(),
                guiGraphics.bufferSource(),
                LightTexture.FULL_BRIGHT,
            )
        }

        guiGraphics.flush()
        entityRenderer.setRenderShadow(true)
        Lighting.setupFor3DItems()
    }

    override fun getShade(direction: Direction, shade: Boolean) = 1f

    override fun getBrightness(lightType: LightLayer, blockPos: BlockPos): Int {
        return 15
    }

    override fun getRawBrightness(blockPos: BlockPos, amount: Int): Int {
        return 15
    }

    override fun getLightEngine() = LevelLightEngine(
        object : LightChunkGetter {
            override fun getChunkForLighting(chunkX: Int, chunkZ: Int) = null

            override fun getLevel() = this@MutationsBookScreen
        },
        false,
        false,
    )

    override fun getBlockTint(
        blockPos: BlockPos,
        colorResolver: ColorResolver,
    ): Int {
        val biomes = minecraft!!.level!!.registryAccess().registryOrThrow(Registries.BIOME)

        val biome = biomes.getHolder(Biomes.PLAINS).or(biomes::getAny).orElseThrow()

        return colorResolver.getColor(biome.value(), 0.0, 0.0)
    }

    override fun getBlockEntity(pos: BlockPos): BlockEntity? {
        return grid[pos]?.state?.let { (state, nbt) ->
            if (!state.hasBlockEntity()) {
                return null
            }

            val minecraft = minecraft!!

            val entity = blockEntityCache.computeIfAbsent(state) {
                (state.block as EntityBlock).newBlockEntity(pos, state)
            }

            if (entity != null && nbt != null) {
                entity.loadCustomOnly(nbt, minecraft.level!!.registryAccess())
            }

            entity
        }
    }

    override fun getBlockState(pos: BlockPos): BlockState {
        val realState = grid[pos]?.state?.first

        if (realState != null) {
            return realState
        }

        return Blocks.GLASS.defaultBlockState()
    }

    override fun getFluidState(pos: BlockPos): FluidState = grid[pos]?.fluid ?: Fluids.EMPTY.defaultFluidState()

    override fun getHeight() = 4

    override fun getMinBuildHeight() = -1

    private class Cell(
        val entities: List<Pair<EntityType<*>, CompoundTag?>>,
        val state: Pair<BlockState, CompoundTag?>?,
        val fluid: FluidState?,
    )
}
