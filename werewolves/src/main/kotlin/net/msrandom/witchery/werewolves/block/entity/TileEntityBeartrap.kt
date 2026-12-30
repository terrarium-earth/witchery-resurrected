package net.msrandom.witchery.werewolves.block.entity

import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.animal.Sheep
import net.minecraft.world.entity.player.Player
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.world.phys.AABB
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.msrandom.witchery.werewolves.block.WerewolvesBlocks.wolfAltar
import net.msrandom.witchery.werewolves.client.TransformationSounds
import net.msrandom.witchery.werewolves.entity.WerewolvesEntities
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.isFullMoon
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.summonEntity
import net.msrandom.witchery.werewolves.block.BlockBeartrap
import net.msrandom.witchery.werewolves.block.WerewolvesBlocks
import net.msrandom.witchery.werewolves.entity.EntityWolfman
import java.util.*

class TileEntityBeartrap(pos: BlockPos, state: BlockState) :
    BlockEntity(TransformationTileEntities.beartrap, pos, state) {
    var owner: UUID? = null
    var setTime = 0L

    private var startTime = 0L
    private var spawnedWolfID: UUID? = null

    fun tryTrapWolf(living: LivingEntity): Boolean {
        if (living is EntityWolfman) {
            if (spawnedWolfID != null && living.uuid == spawnedWolfID) {
                level!!.playSound(null, blockPos, TransformationSounds.ENTITY_WEREWOLF_TRAPPED, living.soundSource, 1f, level!!.randomPitch)
                living.setInfectious()
                return true
            }
        }
        return false
    }

    // TODO Should this be moved to the wolf altar block entity?
    fun update(level: Level, pos: BlockPos) {
        if (spawnedWolfID != null || level.gameTime % 200 != 0L) {
            return
        }

        if (!baitFound() || !level.isFullMoon) {
            startTime = 0L
            return
        }

        val time = level.gameTime
        if (startTime <= 0L) {
            startTime = time
            return
        }

        val activateTime = startTime
        if (time <= activateTime) {
            return
        }

        level.summonEntity(WerewolvesEntities.werewolf, MobSpawnType.TRIGGERED, pos, 16, 32) {
            level().playSound(null, blockPosition(), TransformationSounds.ENTITY_WEREWOLF_AMBIENT, soundSource, 0.5f, level.randomPitch)
            level().addNewParticles(ParticleTypes.SMOKE, x, y, z, 0.0, 20, 1.0, bbHeight.toDouble())
            setPersistenceRequired()
            spawnedWolfID = this.uuid
        }
    }

    private fun baitFound(): Boolean {
        var hasAltar = false
        for (direction in Direction.Plane.HORIZONTAL) {
            if (level!!.getBlockState(blockPos.relative(direction)).block === wolfAltar) {
                hasAltar = true
                break
            }
        }
        if (!hasAltar) return false
        var foundSheep = false
        for (sheep in level!!.getEntitiesOfClass(Sheep::class.java, AABB.encapsulatingFullBlocks(blockPos.offset(-8, -8, -8), blockPos.offset(8, 8, 8)))) {
            if (blockPos.distToCenterSqr(sheep.position()) <= 64 && sheep.isLeashed) {
                foundSheep = true
                break
            }
        }
        return foundSheep
    }

    fun invisibleTo(player: Player?) =
        !blockState.getValue(BlockBeartrap.CLOSED) && owner != null && blockState.block == WerewolvesBlocks.beartrap && (player == null || player.uuid != owner)

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)
        tag.putLong("WolftrapStart", startTime)
        spawnedWolfID?.let {
            tag.putUUID("Wolf", it)
        }
        owner?.let {
            tag.putUUID("Owner", it)
        }
    }

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)
        startTime = tag.getLong("WolftrapStart")
        owner = if (tag.hasUUID("Owner")) {
            tag.getUUID("Owner")
        } else {
            null
        }
        spawnedWolfID = if (tag.contains("Wolf")) {
            tag.getUUID("Wolf")
        } else {
            null
        }
    }

    override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag = saveWithoutMetadata(registries)
    override fun getUpdatePacket(): ClientboundBlockEntityDataPacket = ClientboundBlockEntityDataPacket.create(this)
}
