package net.msrandom.witchery.brewing.block.entity

import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.entity.Entity
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.component.DataComponentMap
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.entity.BlockEntityType
import net.msrandom.witchery.WitcheryResurrected.Companion.clientLevelEntityListAccessor
import net.msrandom.witchery.brewing.actions.SplashBrewData
import net.msrandom.witchery.brewing.item.BrewingComponents
import java.util.*

abstract class TileEntityFluidBrew<T : TileEntityFluidBrew<T>>(type: BlockEntityType<*>, pos: BlockPos, state: BlockState) : BlockEntity(type, pos, state) {
    var brewData: SplashBrewData? = null
        private set

    var duration = 0
        private set

    private var _thrower: Entity? = null
    private var throwerId: UUID? = null

    val thrower
        get() = _thrower ?: throwerId?.let { id ->
            val world = level!!
            if (world is ServerLevel) {
                world.getEntity(id)
            } else {
                world.getPlayerByUUID(id) ?: clientLevelEntityListAccessor(world).firstOrNull { it.uuid == id }
            }
        }

    protected abstract val lifetime: Int

    private var ticks = 0

    open fun setData(brewData: SplashBrewData, thrower: Entity?) {
        this.brewData = brewData
        this.duration = brewData.linger * brewData.linger * 5 + 5
        if (thrower != null) {
            this._thrower = thrower
            this.throwerId = thrower.uuid
        }
    }

    open fun copy(from: T) {
        brewData = from.brewData
        duration = from.duration
        throwerId = from.throwerId
        _thrower = from._thrower
    }

    fun update() = ++ticks <= lifetime

    override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag = saveWithoutMetadata(registries)
    override fun getUpdatePacket(): ClientboundBlockEntityDataPacket = ClientboundBlockEntityDataPacket.create(this)

    override fun collectImplicitComponents(components: DataComponentMap.Builder) {
        super.collectImplicitComponents(components)
        components.set(BrewingComponents.splashBrewData, brewData)
    }

    override fun applyImplicitComponents(componentInput: DataComponentInput) {
        super.applyImplicitComponents(componentInput)
        brewData = componentInput.get(BrewingComponents.splashBrewData)
    }

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)
        if (brewData != null) {
            val ops = registries.createSerializationContext(NbtOps.INSTANCE)
            val data = SplashBrewData.CODEC.encodeStart(ops, brewData).orThrow

            tag.put("BrewData", data)
        }

        tag.putInt("Duration", duration)
        throwerId?.let { tag.putUUID("Thrower", it) }
    }

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        if (tag.contains("BrewData", Tag.TAG_COMPOUND.toInt())) {
            val ops = registries.createSerializationContext(NbtOps.INSTANCE)
            brewData = SplashBrewData.CODEC.parse(ops, tag.getCompound("BrewData")).orThrow
        } else {
            brewData = null
        }

        duration = tag.getInt("Duration")

        throwerId = if (tag.contains("Thrower")) {
            tag.getUUID("Thrower")
        } else {
            null
        }
    }
}
