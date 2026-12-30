package net.msrandom.witchery.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.HolderSet
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtUtils
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.StructureTags
import net.minecraft.util.Mth
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityEvent
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.level.Level
import net.minecraft.world.level.levelgen.Heightmap
import net.minecraft.world.level.levelgen.structure.BuiltinStructures
import net.minecraft.world.level.levelgen.structure.Structure
import net.msrandom.witchery.init.WitcheryParticles.naturePower
import net.msrandom.witchery.particle.NaturePowerParticleOptions
import net.msrandom.witchery.util.minus
import net.msrandom.witchery.util.plus
import net.msrandom.witchery.util.times
import net.neoforged.neoforge.registries.holdersets.OrHolderSet

class EntityVillageSpirit(type: EntityType<out EntityVillageSpirit>, world: Level) : Entity(type, world), ColoredSpiritEntity {
    private var lifetime = -1

    var target: BlockPos? = null

    fun targetStructure() {
        lifetime = 200

        val structures = registryAccess().registryOrThrow(Registries.STRUCTURE)

        val fortress = structures.getHolder(BuiltinStructures.FORTRESS)
        val villages = structures.getTag(StructureTags.VILLAGE)

        val targetStructures = fortress.map(HolderSet<Structure>::direct).map { fortressSet ->
            villages.map<HolderSet<Structure>> {
                OrHolderSet(
                    it,
                    fortressSet,
                )
            }.orElse(fortressSet)
        }.or { villages }

        if (targetStructures.isPresent) {
            val serverLevel = level() as ServerLevel

            val searchResult = serverLevel.chunkSource.generator.findNearestMapStructure(
                serverLevel,
                targetStructures.get(),
                blockPosition(),
                100,
                false,
            )

            if (searchResult != null) {
                target = serverLevel.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, searchResult.first)
            }
        }
    }

    override fun addAdditionalSaveData(tag: CompoundTag) {
        tag.putInt("Lifetime", lifetime)

        if (target != null) {
            tag.put("Target", NbtUtils.writeBlockPos(target))
        }
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        lifetime = if (tag.contains("Lifetime")) {
            tag.getInt("Lifetime")
        } else {
            -1
        }

        target = NbtUtils.readBlockPos(tag, "Target").orElse(null)
    }

    override fun handleEntityEvent(id: Byte) {
        if (id == EntityEvent.STOP_ATTACKING) {
            repeat(20) {
                level().addParticle(
                    ParticleTypes.POOF,
                    x + random.nextDouble() * 2 - 1,
                    y + random.nextDouble(),
                    z + random.nextDouble() * 2 - 1,
                    0.0,
                    0.0,
                    0.0,
                )
            }
        } else {
            super.handleEntityEvent(id)
        }
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
    }

    override fun tick() {
        super.tick()

        if (level().isClientSide) {
            addParticle()
        }

        val deltaMovement = deltaMovement
        val newPosition = position() + deltaMovement
        val horizontalDistance = deltaMovement.horizontalDistance()

        xRot = Projectile.lerpRotation(
            xRotO,
            (Math.toDegrees(Mth.atan2(deltaMovement.y, horizontalDistance))).toFloat()
        )

        yRot = Projectile.lerpRotation(
            yRotO,
            (Math.toDegrees(Mth.atan2(deltaMovement.x, deltaMovement.z))).toFloat()
        )

        val target = target
        if (!this.level().isClientSide && target != null) {
            this.deltaMovement = (target.center - newPosition).normalize() * 0.2
        }

        if (!this.level().isClientSide) {
            this.setPos(newPosition)

            if (lifetime != -1 && --lifetime == 0) {
                level().broadcastEntityEvent(this, EntityEvent.STOP_ATTACKING)
                discard()
                return
            }
        } else {
            this.setPosRaw(newPosition.x(), newPosition.y(), newPosition.z())
        }
    }

    private fun addParticle() {
        level().addParticle(
            NaturePowerParticleOptions(naturePower, color, 10, -0.1f),
            x + random.nextDouble() * bbWidth - bbWidth * 0.5,
            y + random.nextDouble() * 0.2 + 0.1,
            z + random.nextDouble() * bbWidth - bbWidth * 0.5,
            0.0, 0.0, 0.0
        )
    }

    override fun hurt(source: DamageSource, amount: Float): Boolean {
        if (isInvulnerableTo(source)) {
            return false
        }

        super.hurt(source, amount)

        discard()

        return true
    }
}
