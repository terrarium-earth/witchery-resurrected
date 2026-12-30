package net.msrandom.witchery.block.entity

import com.mojang.logging.LogUtils
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.NbtUtils
import net.minecraft.nbt.Tag
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.entity.familiar.hasFamiliarPower
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.rite.Rite
import net.msrandom.witchery.rite.RiteStep
import net.msrandom.witchery.rite.RitualCircle
import net.msrandom.witchery.rite.SacrificeFailure
import net.msrandom.witchery.rite.effect.RiteEffect
import net.msrandom.witchery.rite.sacrifice.RiteSacrifice
import net.msrandom.witchery.rite.sacrifice.SacrificeStep
import net.msrandom.witchery.tags.FamiliarTags
import net.msrandom.witchery.util.findEntity
import net.msrandom.witchery.util.forEachCompound
import net.msrandom.witchery.util.getPlayer
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.util.playSoundAt
import net.msrandom.witchery.util.sendOverlayMessage
import java.util.UUID
import kotlin.jvm.optionals.getOrNull

class ActiveRite(
    private val riteHolder: Holder<Rite>,
    val covenSize: Int,
    val initiatingPlayerId: UUID?,
    val id: Long,
    val bounds: AABB,
    val steps: MutableList<RiteStep>,
    val circles: List<RitualCircle>,
    val sacrificeFail: SacrificeFailure?,
) {
    val rite by riteHolder

    private var position: BlockPos? = null
    var starter: Player? = null
    var stepIndex = 0
    var ticks = 0

    private var checkLocation = false

    var upkeepStep = false
        private set

    var location: BlockPos?
        get() = position
        set(pos) {
            position = pos
            checkLocation = true
        }

    /**
     * Get the player affecting this ritual with their presence (in this level)
     */
    fun getActivePlayer(level: Level): Player? {
        val player = findInitiatingPlayer(level)

        if (player == null || player.level() != level) {
            return null
        }

        return player
    }

    /**
     * Find the player from anywhere if they are online. Useful for error messages, checking permissions, etc
     */
    fun findInitiatingPlayer(level: Level): Player? {
        if (starter == null && initiatingPlayerId != null) {
            starter = level.findEntity(initiatingPlayerId) as? Player
        }

        return starter
    }

    fun hasCurseMastery(level: Level) = getActivePlayer(level).hasFamiliarPower(FamiliarTags.FAMILIAR_GRANTS_CURSE_MASTERY)

    @Suppress("UNCHECKED_CAST")
    fun <T> getContext(type: RiteSacrifice.SacrificeType<*, *, T>) =
        steps
            .asSequence()
            .filterIsInstance<SacrificeStep<*, *>>()
            .firstOrNull { it.sacrifice.type == type }
            ?.processingContext as T?

    fun tickUpkeep(level: Level, pos: BlockPos): RiteStep.UpkeepResult {
        if (stepIndex >= steps.size) {
            return RiteStep.UpkeepResult.Complete
        }

        if (ticks <= 0) {
            ++ticks
            return RiteStep.UpkeepResult.Ongoing
        }

        val step = steps[stepIndex]

        if (ticks % step.runInterval != 0) {
            ++ticks
            return RiteStep.UpkeepResult.Ongoing
        }

        val effectivePos = location ?: pos

        val stepResult = step.upkeep(level, effectivePos, ticks++, this)

        val result = if (stepResult == RiteStep.UpkeepResult.Complete) {
            ++stepIndex
            ticks = 0
            upkeepStep = true
            RiteStep.UpkeepResult.Ongoing
        } else {
            stepResult
        }

        return result
    }

    fun processNextStep(level: Level, pos: BlockPos): RiteStep.Result {
        if (stepIndex >= steps.size) {
            return RiteStep.Result.Complete
        }

        if (ticks <= 0) {
            ++ticks
            return RiteStep.Result.Ongoing
        }

        val step = if (sacrificeFail != null && stepIndex >= sacrificeFail.index) {
            RiteEffect.sendError(sacrificeFail.message, findInitiatingPlayer(level))
            ticks = 0
            return RiteStep.Result.Abort
        } else {
            steps[stepIndex]
        }

        if (ticks % step.runInterval != 0) {
            ++ticks
            return RiteStep.Result.Ongoing
        }

        val location = location

        if (checkLocation && location != null) {
            val maxDistance = covenSize * 50 + 50
            if (location.distSqr(pos) > maxDistance * maxDistance) {
                findInitiatingPlayer(level)?.sendOverlayMessage(RiteEffect.translatedError("rite_too_far"))
                return RiteStep.Result.Abort
            }
        }

        val effectivePos = location ?: pos

        val result = when (val stepResult = step.process(level, effectivePos, ticks - step.runInterval, this)) {
            RiteStep.Result.Upkeep -> {
                upkeepStep = true
                ticks = step.runInterval + 1

                when (step.upkeep(level, pos, 0, this)) {
                    RiteStep.UpkeepResult.Ongoing -> RiteStep.Result.Ongoing
                    RiteStep.UpkeepResult.Complete -> RiteStep.Result.Complete
                    RiteStep.UpkeepResult.Abort -> RiteStep.Result.Abort
                }
            }
            RiteStep.Result.Complete -> {
                ++stepIndex
                ticks = 0
                RiteStep.Result.Ongoing
            }
            else -> {
                ++ticks
                stepResult
            }
        }

        for (riteStep in steps) {
            riteStep.postProcess(level, pos, ticks, this)
        }

        return result
    }

    fun refund(level: Level) {
        val player = findInitiatingPlayer(level)

        player?.playSoundAt(WitcherySounds.GENERIC_FAILURE, SoundSource.BLOCKS, 1f, 1f)

        repeat(stepIndex + 1) {
            if (steps.size <= it) {
                return@repeat
            }

            steps[it].abort(level, this)
        }
    }

    fun serialize(registries: HolderLookup.Provider): CompoundTag {
        val ops = registries.createSerializationContext(NbtOps.INSTANCE)

        val tag = CompoundTag()
        tag.putString("Rite", riteHolder.unwrapKey().orElseThrow().location().toString())
        tag.putByte("CovenSize", covenSize.toByte())

        if (initiatingPlayerId != null) {
            tag.putUUID("Initiator", initiatingPlayerId)
        }

        tag.putLong("Id", id)
        tag.putInt("Step", stepIndex)

        writeBounds(tag)
        tag.put("Steps", RiteStep.CODEC.listOf().encodeStart(ops, steps).orThrow)
        writeCircles(tag)
        writePosition(tag)

        if (sacrificeFail != null) {
            val result = SacrificeFailure.CODEC.encodeStart(ops, sacrificeFail).orThrow

            tag.put("Failure", result)
        }

        tag.putInt("Ticks", ticks)
        tag.putBoolean("Upkeep", upkeepStep)

        return tag
    }

    private fun writeBounds(tag: CompoundTag) {
        val boundsTag = CompoundTag()
        boundsTag.put("From", NbtUtils.writeBlockPos(BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ)))
        boundsTag.put("To", NbtUtils.writeBlockPos(BlockPos.containing(bounds.maxX, bounds.maxY, bounds.maxZ)))
        tag.put("Bounds", boundsTag)
    }

    private fun writeCircles(tag: CompoundTag) {
        val circlesList = ListTag()
        for (circle in circles) {
            circlesList.add(circle.asTag())
        }
        tag.put("Circles", circlesList)
    }

    private fun writePosition(tag: CompoundTag) {
        if (position != null) {
            tag.put("Position", NbtUtils.writeBlockPos(position))
        }
    }

    companion object {
        private val LOGGER = LogUtils.getLogger()

        fun deserialize(tag: CompoundTag, registries: HolderLookup.Provider): ActiveRite? {
            val ops = registries.createSerializationContext(NbtOps.INSTANCE)
            val riteId = tag.getString("Rite")
            val id = ResourceLocation.tryParse(riteId)

            val rite = id?.let {
                registries
                    .holder(ResourceKey.create(Rite.REGISTRY, it))
                    .getOrNull()
            }

            if (rite == null) {
                LOGGER.warn("Unknown rite $riteId")
                return null
            }

            val steps = mutableListOf<RiteStep>()

            val stepIndex = tag.getInt("Step")

            val sacrificeFail = if (tag.contains("Failure")) {
                SacrificeFailure.CODEC.decode(ops, tag.getCompound("Failure"),).orThrow.first
            } else {
                null
            }

            var sacrificeFailIndexOffset = 0
            var stepIndexOffset = 0

            for ((index, step) in tag.getList("Steps", Tag.TAG_COMPOUND.toInt()).withIndex()) {
                val result = RiteStep.CODEC.decode(ops, step)
                val error = result.error().getOrNull()

                if (error != null) {
                    if (index < stepIndex) {
                        ++stepIndexOffset
                    }

                    if (sacrificeFail != null && index < sacrificeFail.index) {
                        ++sacrificeFailIndexOffset
                    }

                    LOGGER.warn("Failed to decode rite sacrifice step $stepIndex, ${error.message()}")

                    continue
                }

                steps.add(result.orThrow.first)
            }

            val initiatingPlayerId = if (tag.hasUUID("Initiator")) {
                tag.getUUID("Initiator")
            } else {
                null
            }


            val ritual = ActiveRite(
                rite,
                tag.getByte("CovenSize").toInt(),
                initiatingPlayerId,
                tag.getLong("Id"),
                readBounds(tag),
                steps,
                readCircles(tag),
                sacrificeFail?.let {
                    it.copy(index = it.index - sacrificeFailIndexOffset)
                },
            )

            ritual.position = readPosition(tag)
            ritual.stepIndex = stepIndex - stepIndexOffset
            ritual.ticks = tag.getInt("Ticks")
            ritual.upkeepStep = tag.getBoolean("Upkeep")

            return ritual
        }

        private fun readPosition(tag: CompoundTag): BlockPos? {
            return NbtUtils.readBlockPos(tag, "Position").getOrNull()
        }

        private fun readBounds(tag: CompoundTag): AABB {
            val bounds: CompoundTag = tag.getCompound("Bounds")

            return AABB.encapsulatingFullBlocks(
                NbtUtils.readBlockPos(bounds, "From").get(),
                NbtUtils.readBlockPos(bounds, "To").get()
            )
        }

        private fun readCircles(tag: CompoundTag): List<RitualCircle> {
            val circles = ArrayList<RitualCircle>()
            tag.getList("Circles", 10).forEachCompound {
                circles.add(RitualCircle.fromTag(it))
            }
            return circles
        }
    }
}
