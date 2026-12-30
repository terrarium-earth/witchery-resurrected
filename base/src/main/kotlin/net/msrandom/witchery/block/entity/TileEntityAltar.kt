package net.msrandom.witchery.block.entity

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.LootParams
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.minecraft.world.level.storage.loot.parameters.LootContextParams
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.block.BlockAltar
import net.msrandom.witchery.block.BlockPlacedItem
import net.msrandom.witchery.common.AltarPowerEntry
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.resources.AltarArtifact
import net.msrandom.witchery.resources.ModificationType
import net.msrandom.witchery.util.sendBlockUpdated
import java.util.*
import java.util.function.Consumer
import kotlin.jvm.optionals.getOrNull

class TileEntityAltar(pos: BlockPos, state: BlockState) : BlockEntity(WitcheryTileEntities.ALTAR, pos, state), PowerSource {
    private var lastPowerUpdate: Long = 0

    private val isCore
        get() = blockState.getValue(BlockAltar.PART) == BlockAltar.Part.CORE

    private var ticks = 0L

    override var power = 0f
        private set

    private var maxPower = 0f
    private var powerScale = 0f

    var rechargeScale = 0f
        private set

    private var enhancementLevel = 1f
    private var rangeScale = 1f

    private val unwrappedLevel
        get() = getLevel()!!

    override val range: Float
        get() = rangeScale * 16f

    override val pos: BlockPos
        get() = blockPos

    override val bounds: AABB
        get() = TODO("Not yet implemented")

    fun serverTick() {
        val maxPowerScaled = maxPower * powerScale

        if (power < maxPowerScaled) {
            val basePowerPerUpdate = 10
            if (this.ticks % 20L == 0L) {
                power = (power + basePowerPerUpdate * rechargeScale).coerceAtMost(maxPowerScaled)
                sendBlockUpdated(unwrappedLevel, blockPos)
            }
        } else if (power > maxPowerScaled && this.ticks % 20L == 0L) {
            power = maxPowerScaled
            sendBlockUpdated(unwrappedLevel, blockPos)
        }

        ++ticks
    }

    fun handleModification() {
        updateArtifacts()
        updatePower(false)
    }

    fun handleInteraction() {
        updatePower(true)
    }

    override fun saveAdditional(nbtTag: CompoundTag, registries: HolderLookup.Provider) {
        nbtTag.putFloat("Power", power)
        nbtTag.putFloat("MaxPower", maxPower)
        nbtTag.putFloat("PowerScale", powerScale)
        nbtTag.putFloat("RechargeScale", rechargeScale)
        nbtTag.putFloat("RangeScale", rangeScale)
        nbtTag.putFloat("EnhancementLevel", enhancementLevel)

        super.saveAdditional(nbtTag, registries)
    }

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        power = tag.getFloat("Power")
        maxPower = tag.getFloat("MaxPower")
        powerScale = tag.getFloat("PowerScale")
        rechargeScale = tag.getFloat("RechargeScale")
        rangeScale = tag.getFloat("RangeScale")
        enhancementLevel = tag.getFloat("EnhancementLevel")

        super.loadAdditional(tag, registries)
    }

    override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag = saveCustomOnly(registries)
    override fun getUpdatePacket(): ClientboundBlockEntityDataPacket = ClientboundBlockEntityDataPacket.create(this)

    override fun tryUse(power: Float): Boolean {
        if (!unwrappedLevel.isClientSide && this@TileEntityAltar.power >= power) {
            this@TileEntityAltar.power -= power
            return true
        }

        return false
    }

    fun getMaxPower() = maxPower * powerScale

    private fun updatePower(interaction: Boolean) {
        if (!unwrappedLevel.isClientSide && (interaction || this.ticks - lastPowerUpdate <= 0L || this.ticks - lastPowerUpdate > 100L)) {
            lastPowerUpdate = this.ticks

            val blocksUsed = Object2IntOpenHashMap<Block>()
            var newMaxPower = 0f

            BlockPos.betweenClosed(blockPos.offset(-SCAN_DISTANCE, -SCAN_DISTANCE, -SCAN_DISTANCE), blockPos.offset(SCAN_DISTANCE, SCAN_DISTANCE, SCAN_DISTANCE)).forEach(
                Consumer { position: BlockPos? ->
                    val state = unwrappedLevel.getBlockState(position)
                    val entry = state.blockHolder.getData(AltarPowerEntry.DATA_MAP)

                    if (entry != null && blocksUsed.addTo(state.block, 1) < entry.limit * enhancementLevel) {
                        newMaxPower += entry.power
                    }
                })

            if (newMaxPower != maxPower) {
                maxPower = newMaxPower
                sendBlockUpdated(unwrappedLevel, blockPos)
            }
        }
    }

    fun updateArtifacts() {
        val visited: MutableSet<BlockPos> = HashSet()
        val toVisit: MutableList<BlockPos> = ArrayList()

        toVisit.add(blockPos)

        var newPowerScale = 1f
        var newRechargeScale = 1f
        var newRangeScale = 1f
        var newEnhancementLevel = 1f

        val powerMultiplications = mutableListOf<Float>()
        val rechargeMultiplications = mutableListOf<Float>()
        val rangeMultiplications = mutableListOf<Float>()
        val enhancementMultiplications = mutableListOf<Float>()

        val matchedGroups = hashSetOf<ResourceLocation>()
        val foundArtifacts = hashSetOf<AltarArtifact>()

        while (toVisit.isNotEmpty()) {
            val potentialArtifactPos = toVisit.removeAt(0)

            for (nextPos in arrayOf(potentialArtifactPos.north(), potentialArtifactPos.south(), potentialArtifactPos.east(), potentialArtifactPos.west())) {
                if (unwrappedLevel.getBlockState(nextPos).`is`(WitcheryBlocks.ALTAR) && !visited.contains(nextPos) && !toVisit.contains(nextPos)) {
                    toVisit.add(nextPos)
                }
            }

            visited.add(potentialArtifactPos)

            val offset = potentialArtifactPos.above()
            val state: BlockState = unwrappedLevel.getBlockState(offset)
            val block = state.block

            var artifact = if (block is BlockPlacedItem) {
                val placedItem = WitcheryTileEntities.PLACED_ITEM.getBlockEntity(level, offset)
                val stack = placedItem?.stack

                stack?.itemHolder?.getData(AltarArtifact.ITEM_DATA_MAP)?.let {
                    val parameters = LootParams.Builder(unwrappedLevel as ServerLevel)
                        .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(offset))
                        .withParameter(LootContextParams.TOOL, stack)
                        .withParameter(LootContextParams.BLOCK_STATE, state)
                        .withOptionalParameter(LootContextParams.BLOCK_ENTITY, placedItem)
                        .create(LootContextParamSets.BLOCK)

                    val lootContext = LootContext.Builder(parameters).create(Optional.empty())

                    it to lootContext
                }
            } else {
                state.blockHolder.getData(AltarArtifact.BLOCK_DATA_MAP)?.let {
                    val parameters = LootParams.Builder(unwrappedLevel as ServerLevel)
                        .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(offset))
                        .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
                        .withParameter(LootContextParams.BLOCK_STATE, state)
                        .withOptionalParameter(LootContextParams.BLOCK_ENTITY, level!!.getBlockEntity(offset))
                        .create(LootContextParamSets.BLOCK)

                    val lootContext = LootContext.Builder(parameters).create(Optional.empty())

                    it to lootContext
                }
            }

            if (artifact != null) {
                if (!artifact.first.predicate.matches(unwrappedLevel as ServerLevel, offset)) {
                    artifact = null
                }
            }

            if (artifact != null) {
                // TODO Have priority, select a better artifact if multiple are in the same group
                val group = artifact.first.group.getOrNull()
                if (group != null) {
                    if (matchedGroups.add(group)) {
                        foundArtifacts.add(artifact.first)
                    } else {
                        artifact = null
                    }
                } else if (!foundArtifacts.add(artifact.first)) {
                    artifact = null
                }
            }

            if (artifact != null) {
                val (resolvedArtifact, lootContext) = artifact

                resolvedArtifact.recharge.ifPresent {
                    val value = it.factor.getFloat(lootContext)

                    if (it.type === ModificationType.Multiplication) {
                        rechargeMultiplications.add(value)
                    } else {
                        newRechargeScale += value
                    }
                }

                resolvedArtifact.power.ifPresent {
                    val value = it.factor.getFloat(lootContext)

                    if (it.type === ModificationType.Multiplication) {
                        powerMultiplications.add(value)
                    } else {
                        newPowerScale += value
                    }
                }

                resolvedArtifact.range.ifPresent {
                    val value = it.factor.getFloat(lootContext)

                    if (it.type === ModificationType.Multiplication) {
                        rangeMultiplications.add(value)
                    } else {
                        newRangeScale += value
                    }
                }

                resolvedArtifact.enhancement.ifPresent {
                    val value = it.factor.getFloat(lootContext)

                    if (it.type === ModificationType.Multiplication) {
                        enhancementMultiplications.add(value)
                    } else {
                        newEnhancementLevel += value
                    }
                }
            }
        }

        for (factor in rechargeMultiplications) {
            newRechargeScale *= factor
        }

        for (factor in powerMultiplications) {
            newPowerScale *= factor
        }

        for (factor in rangeMultiplications) {
            newRangeScale *= factor
        }

        for (factor in enhancementMultiplications) {
            newEnhancementLevel *= factor
        }

        if (newRechargeScale != rechargeScale || newPowerScale != powerScale || newRangeScale != rangeScale || newEnhancementLevel != enhancementLevel) {
            rechargeScale = newRechargeScale
            powerScale = newPowerScale
            rangeScale = newRangeScale
            enhancementLevel = newEnhancementLevel
            if (!unwrappedLevel.isClientSide) {
                sendBlockUpdated(unwrappedLevel, blockPos)
            }
        }
    }

    companion object {
        private const val SCAN_DISTANCE = 14
    }
}
