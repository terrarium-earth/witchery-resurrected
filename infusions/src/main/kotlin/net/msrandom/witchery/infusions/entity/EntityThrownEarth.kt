package net.msrandom.witchery.infusions.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.particles.BlockParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtUtils
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.world.entity.EntityEvent
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.ThrowableProjectile
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.util.orNull
import net.msrandom.witchery.util.setValue
import java.util.*

class EntityThrownEarth : ThrowableProjectile {
    var state: BlockState? by BLOCK_STATE.orNull()
    var origin: BlockPos by ORIGIN

    constructor(entityType: EntityType<EntityThrownEarth>, level: Level) : super(entityType, level)

    constructor(level: Level, entity: LivingEntity, pos: BlockPos, state: BlockState) : super(InfusionEntities.thrownEarth, entity, level) {
        this.state = state
        this.origin = pos

        setPos(pos.x + 0.5, pos.y + 0.5, pos.z + 0.5)
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        builder.define(BLOCK_STATE, Optional.empty())
        builder.define(ORIGIN, BlockPos.ZERO)
    }

    override fun onHit(hitResult: HitResult) {
        if (!level().isClientSide) {
            if (hitResult is EntityHitResult) {
                hitResult.entity.hurt(damageSources().thrown(this, owner), 6.0f)
            }

            handleEntityEvent(EntityEvent.STOP_ATTACKING)
            discard()
        }
    }

    override fun handleEntityEvent(id: Byte) {
        if (id == EntityEvent.STOP_ATTACKING) {
            val state = state

            repeat(20) {
                level().addParticle(ParticleTypes.POOF, x + random.nextDouble() * 2 - 1, y + random.nextDouble(), z + random.nextDouble() * 2 - 1, 0.0, 0.0, 0.0)

                if (state != null) {
                    level().addParticle(
                        BlockParticleOption(ParticleTypes.BLOCK, state),
                        x + random.nextDouble() * 2 - 1,
                        y + random.nextDouble(),
                        z + random.nextDouble() * 2 - 1,
                        0.0,
                        0.0,
                        0.0,
                    )
                }
            }
        } else {
            super.handleEntityEvent(id)
        }
    }

    override fun readAdditionalSaveData(compound: CompoundTag) {
        super.readAdditionalSaveData(compound)

        if (compound.contains("BlockState")) {
            val blockGetter = registryAccess().asGetterLookup().lookupOrThrow(Registries.BLOCK)

            state = NbtUtils.readBlockState(blockGetter, compound.getCompound("BlockState"))
        }
    }

    override fun addAdditionalSaveData(compound: CompoundTag) {
        super.addAdditionalSaveData(compound)

        val state = state
        if (state != null) {
            compound.put("BlockState", NbtUtils.writeBlockState(state))
        }
    }

    companion object {
        private val BLOCK_STATE = SynchedEntityData.defineId(EntityThrownEarth::class.java, EntityDataSerializers.OPTIONAL_BLOCK_STATE)
        private val ORIGIN = SynchedEntityData.defineId(EntityThrownEarth::class.java, EntityDataSerializers.BLOCK_POS)
    }
}
