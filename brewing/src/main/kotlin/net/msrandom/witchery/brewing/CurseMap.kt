package net.msrandom.witchery.brewing

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.UUIDUtil
import net.minecraft.core.particles.ColorParticleOption
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.WorldGenRegion
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.BedBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf
import net.minecraft.world.level.block.state.properties.Half
import net.minecraft.world.phys.AABB
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected.Companion.clientLevelEntityListAccessor
import net.msrandom.witchery.block.BlockAltar
import net.msrandom.witchery.block.ChunkPosValue
import net.msrandom.witchery.block.ChunkPosValue.Companion.get
import net.msrandom.witchery.block.ChunkPosValue.Companion.remove
import net.msrandom.witchery.block.ChunkPosValue.Companion.set
import net.msrandom.witchery.brewing.actions.SplashBrewData
import net.msrandom.witchery.brewing.actions.effects.ItemBrewEffectInstance
import net.msrandom.witchery.brewing.item.BrewingComponents
import net.msrandom.witchery.init.WitcheryParticles
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch
import net.neoforged.neoforge.registries.NeoForgeRegistries
import java.util.*
import kotlin.collections.set
import kotlin.jvm.optionals.getOrNull

object CurseMap {
    val attachmentTypeRegistrar = ContentRegistrar(NeoForgeRegistries.ATTACHMENT_TYPES, WitcheryBrewing.MOD_ID)

    private val curses by attachmentTypeRegistrar.register("triggered_curses") {
        ChunkPosValue.attachmentType(BrewCurse.CODEC).build()
    }

    // TODO Use relocation API here when updating
    private fun findConnectedBlocks(level: LevelReader, pos: BlockPos, state: BlockState): Set<BlockPos> {
        if (BlockStateProperties.HALF in state.properties) {
            return when (state.getValue(BlockStateProperties.HALF)) {
                Half.TOP -> setOf(pos, pos.below())
                Half.BOTTOM -> setOf(pos.above(), pos)
            }
        }

        if (BlockStateProperties.DOUBLE_BLOCK_HALF in state.properties) {
            return when (state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
                DoubleBlockHalf.UPPER -> setOf(pos, pos.below())
                DoubleBlockHalf.LOWER -> setOf(pos.above(), pos)
            }
        }

        if (state.block is BedBlock) {
            return setOf(pos, pos.relative(BedBlock.getConnectedDirection(state)))
        }

        if (state.block is BlockAltar) {
            (state.block as BlockAltar).findParts(level, pos)?.let {
                return it.parts.keys
            }
        }

        return setOf(pos)
    }

    fun handleBlockInteraction(level: Level, player: Player, pos: BlockPos) {
        val curse = getCurse(level, pos) ?: return

        val interactions = level.getData(WitcheryBrewing.CURRENT_TICK_INTERACTIONS)

        for (pos in findConnectedBlocks(level, pos, level.getBlockState(pos))) {
            interactions[pos] = player
        }

        curse.activate(pos, player)
    }

    fun handleItemCurses(world: Level, stack: ItemStack, player: Player) {
        val curse = stack.get(BrewingComponents.curse) ?: return

        val data = curse.data
        var count = curse.count
        val lastActivated = curse.lastActivated

        if (lastActivated != 0L && world.gameTime <= lastActivated + 100) {
            return
        }

        if (count > 0) {
            data.forEach {
                it.directlyAffectEntity(null, null, player)
            }

            world.playSound(
                null,
                player.blockPosition(),
                SoundEvents.ITEM_PICKUP,
                SoundSource.NEUTRAL,
                0.5f,
                player.randomPitch
            )

            world.addNewParticles(
                ColorParticleOption.create(WitcheryParticles.coloredSmoke, 0xFFFFFF),
                player.x,
                player.y,
                player.z,
            )
            --count
        }

        if (count > 0) {
            stack.set(BrewingComponents.curse, curse.copy(count = count, lastActivated = world.gameTime))
        } else {
            stack.remove(BrewingComponents.curse)
        }
    }

    fun remove(level: LevelReader, pos: BlockPos) {
        curses.remove(level, pos)
    }

    fun checkBlockChange(level: Level, pos: BlockPos) {
        val interactionPlayer = level.getData(WitcheryBrewing.CURRENT_TICK_INTERACTIONS).remove(pos)

        if (interactionPlayer != null) {
            // An interaction would already be covered so skip
            return
        }

        val curse = getCurse(level, pos) ?: return

        val bounds = AABB.encapsulatingFullBlocks(pos, pos).inflate(1.0)
        val entities = level.getEntitiesOfClass(LivingEntity::class.java, bounds)

        if (entities.isNotEmpty()) {
            val victim = entities.minBy {
                it.distanceToSqr(pos.x + 0.5, pos.y.toDouble(), pos.z + 0.5)
            }

            curse.activate(pos, victim)
        }
    }

    private fun getCurse(level: LevelReader, pos: BlockPos) = curses[level, pos]

    fun curseBlock(
        level: LevelReader,
        pos: BlockPos,
        state: BlockState,
        data: SplashBrewData,
        caster: Entity?,
    ) {
        var curse = getCurse(level, pos)

        if (curse == null || curse.data != data) {
            curse = BrewCurse(caster, data.effects)

            for (pos in findConnectedBlocks(level, pos, state)) {
                curses[level, pos] = curse
            }

            level.getChunk(pos).isUnsaved = true

            return
        }

        for (connected in findConnectedBlocks(level, pos, state)) {
            if (pos == connected) {
                ++curse.count
            } else {
                ++getCurse(level, connected)?.count
            }
        }

        level.getChunk(pos).isUnsaved = true
    }

    class BrewCurse(
        val casterId: Optional<UUID>,
        val data: List<ItemBrewEffectInstance>,
        var count: Int,
    ) {
        private var _caster: Entity? = null

        private fun caster(level: Level) = _caster ?: casterId.getOrNull()?.let { id ->
            _caster = if (level is ServerLevel) {
                level.getEntity(id)
            } else {
                level.getPlayerByUUID(id) ?: clientLevelEntityListAccessor(level).firstOrNull { it.uuid == id }
            }
            _caster
        }

        constructor(thrower: Entity?, data: List<ItemBrewEffectInstance>, count: Int = 1) : this(
            Optional.ofNullable(thrower?.uuid),
            data,
            count
        )

        fun activate(position: BlockPos, victim: LivingEntity): Boolean {
            if (count <= 0) {
                for (pos in findConnectedBlocks(victim.level(), position, victim.level().getBlockState(position))) {
                    curses.remove(victim.level(), pos)
                }

                return false
            }

            data.forEach {
                it.directlyAffectEntity(null, caster(victim.level()), victim)
            }

            victim.level().playSound(
                null,
                victim.blockPosition(),
                SoundEvents.ITEM_PICKUP,
                SoundSource.BLOCKS,
                0.5f,
                victim.randomPitch,
            )

            victim.level().addNewParticles(
                ColorParticleOption.create(WitcheryParticles.coloredSmoke, 0xFFFFFF),
                victim.x,
                victim.y,
                victim.z,
            )

            for (pos in findConnectedBlocks(victim.level(), position, victim.level().getBlockState(position))) {
                val count = if (pos == position) {
                    --count
                } else {
                    --getCurse(victim.level(), pos)?.count
                }

                if (count != null && count <= 0) {
                    curses.remove(victim.level(), pos)
                }
            }

            return true
        }

        companion object {
            @JvmField
            val CODEC: Codec<BrewCurse> = RecordCodecBuilder.create {
                it.group(
                    UUIDUtil.CODEC.optionalFieldOf("Caster").forGetter(BrewCurse::casterId),
                    ItemBrewEffectInstance.CODEC.listOf().fieldOf("Data").forGetter(BrewCurse::data),
                    ExtraCodecs.POSITIVE_INT.optionalFieldOf("Count", 1).forGetter(BrewCurse::count),
                ).apply(it, ::BrewCurse)
            }
        }
    }
}
