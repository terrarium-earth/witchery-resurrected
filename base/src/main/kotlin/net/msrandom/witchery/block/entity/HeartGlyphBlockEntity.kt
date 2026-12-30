package net.msrandom.witchery.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.Tag
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.rite.Rite
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.rite.RitualCircle
import net.msrandom.witchery.rite.SacrificeFailure
import net.msrandom.witchery.rite.sacrifice.SacrificeStep
import net.msrandom.witchery.util.*
import java.util.function.Consumer

@Deprecated("To be moved into the covens module")
const val MAX_COVEN_SIZE = 6

class HeartGlyphBlockEntity(pos: BlockPos, state: BlockState) :
    BlockEntity(WitcheryTileEntities.HEART_GLYPH, pos, state) {
    private val rites = mutableListOf<ActiveRite>()
    private var abortNext = false

    @JvmField
    var active = false

    val isRitualActive: Boolean
        get() = rites.isNotEmpty()

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        val active = ListTag()
        val rites = ListTag()

        for (activeRitual in this@HeartGlyphBlockEntity.rites) {
            active.add(activeRitual.serialize(registries))
        }

        tag.put("Rites", rites)

        // TODO Send this field to the client, and nothing else
        tag.putBoolean("Active", this.active)
        super.saveAdditional(tag, registries)
    }

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)

        rites.clear()

        if (tag.contains("Rites")) {
            val rituals: ListTag = tag.getList("Rites", Tag.TAG_COMPOUND.toInt())
            for (i in rituals.indices) {
                val ritual = ActiveRite.deserialize(rituals.getCompound(i), registries)
                if (ritual != null) {
                    rites.add(ritual)
                }
            }
        }

        active = tag.getBoolean("Active")
    }

    fun serverTick() {
        val level = level!!

        val skip = hashSetOf<ActiveRite>()
        val upkeepIterator = rites.iterator()

        for (rite in upkeepIterator) {
            if (!rite.upkeepStep) {
                continue
            }

            when (rite.tickUpkeep(level, blockPos)) {
                RiteStep.UpkeepResult.Ongoing -> {
                    skip.add(rite)
                }

                RiteStep.UpkeepResult.Complete -> {
                    upkeepIterator.remove()
                }

                RiteStep.UpkeepResult.Abort -> {
                    upkeepIterator.remove()

                    level.playSound(
                        null,
                        worldPosition,
                        WitcherySounds.GENERIC_FAILURE.value(),
                        SoundSource.BLOCKS,
                        0.5f,
                        level.randomPitch,
                    )
                }
            }

            setChanged()
        }

        val startingRite = rites.firstOrNull { !it.upkeepStep && it !in skip }

        if (abortNext) {
            abortNext = false
            startingRite?.refund(level)
            rites.clear()
            setChanged()
        } else if (startingRite != null) {
            when (startingRite.processNextStep(level, blockPos)) {
                RiteStep.Result.Complete -> {
                    rites.remove(startingRite)
                }

                RiteStep.Result.Abort -> {
                    rites.remove(startingRite)
                    startingRite.refund(level)
                }

                else -> {}
            }

            setChanged()
        }

        if (active && rites.isEmpty()) {
            active = false
            sendBlockUpdated(level, worldPosition)
        }
    }

    fun deactivate(player: Player?) {
        val level = level

        if (level == null || level.isClientSide) {
            return
        }

        rites.removeAll { it.upkeepStep }

        if (rites.isNotEmpty()) {
            abortNext = true
        }

        sendBlockUpdated(level, worldPosition)
        player?.playSoundAt(WitcherySounds.GENERIC_FAILURE, SoundSource.BLOCKS, 1f, 1f)
    }

    fun queueRitual(
        level: Level,
        rite: Holder<Rite>,
        sacrificeFailure: SacrificeFailure?,
        bounds: AABB,
        steps: MutableList<RiteStep>,
        circles: List<RitualCircle>,
        player: Player?,
        covenSize: Int,
        activationAction: Consumer<ActiveRite>?,
    ) {
        val ritual = ActiveRite(
            rite,
            covenSize,
            player?.uuid,
            level.random.nextLong(),
            bounds,
            steps,
            circles,
            sacrificeFailure
        )

        ritual.starter = player
        activationAction?.accept(ritual)

        if (!level.isClientSide) {
            rites.add(ritual)
            active = true
            sendBlockUpdated(level, worldPosition)
        }
    }

    override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag = saveWithoutMetadata(registries)
    override fun getUpdatePacket(): ClientboundBlockEntityDataPacket = ClientboundBlockEntityDataPacket.create(this)
}
