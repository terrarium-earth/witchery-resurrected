package net.msrandom.witchery.vampires.entity

import net.minecraft.core.particles.DustParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.util.Mth
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ambient.Bat
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.util.getOnlyEntityHitResult
import net.msrandom.witchery.util.getPlayer
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.vampires.client.TransformationSounds
import net.msrandom.witchery.util.div
import java.util.*
import kotlin.jvm.optionals.getOrNull
import kotlin.math.atan2

class EntityAttackBat(entityType: EntityType<EntityAttackBat>, world: Level) : Bat(entityType, world), OwnableEntity {
    companion object {
        private val OWNER = SynchedEntityData.defineId(EntityAttackBat::class.java, EntityDataSerializers.OPTIONAL_UUID)
    }

    private var ownerEntity: Player? = null

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(OWNER, Optional.empty())
    }

    override fun pushEntities() {
        val pushableEntities = if (level().isClientSide()) {
            level().getEntities(EntityTypeTest.forClass(Player::class.java), boundingBox, EntitySelector.pushableBy(this))
        } else {
            level().getEntities(this, boundingBox, EntitySelector.pushableBy(this))
        }

        if (pushableEntities.isNotEmpty()) {
            for (entity in pushableEntities) {
                doPush(entity)
            }
        }
    }

    override fun doPush(entity: Entity) {
        if (!level().isClientSide && entity is LivingEntity) {
            val owner = this.owner
            if (owner != null && entity !== owner && entity !is Bat && !entity.isRemoved) {
                entity.hurt(
                    damageSources().indirectMagic(this, owner),
                    getAttributeValue(Attributes.ATTACK_DAMAGE).toFloat()
                )
                level().broadcastEntityEvent(this, EntityEvent.TAMING_FAILED)
                playSound(TransformationSounds.ENTITY_VAMPIRE_BLOOD_DRINK, 0.5f, randomPitch)

                triggerOnDeathMobEffects(RemovalReason.KILLED)
                discard()
            }
        }
    }

    private fun canReach(direction: Vec3, distance: Double): Boolean {
        var box = boundingBox

        repeat(distance.toInt() - 1) {
            box = box.move(direction)
            if (!level().noCollision(this, box)) {
                return false
            }
        }

        return true
    }

    override fun customServerAiStep() {
        if (level().isClientSide) {
            super.customServerAiStep()
            return
        }

        if (tickCount > 300) {
            level().broadcastEntityEvent(this, EntityEvent.STOP_ATTACKING)
            triggerOnDeathMobEffects(RemovalReason.KILLED)
            discard()
            return
        }

        val owner = this.owner
        if (owner == null || owner.level().dimension() != level().dimension()) {
            super.customServerAiStep()
            return
        }

        val result = owner.getOnlyEntityHitResult(32.0) { it is LivingEntity && it !is Bat && owner.hasLineOfSight(it) }

        if (result == null){
            super.customServerAiStep()
            return
        }

        val diff = result.entity.position().subtract(position())
        val distance = diff.length()
        val direction = diff / distance
        var done = false

        if (canReach(direction, distance)) {
            addDeltaMovement(direction.scale(0.1))
            val f = (Math.toDegrees(atan2(deltaMovement.z, deltaMovement.x)) - Math.PI / 2).toFloat()
            val yawDifference = Mth.wrapDegrees(f - yRot)
            zza = 0.5f
            yRot += yawDifference
            done = true
        }

        val yaw = (Math.toDegrees(-atan2(deltaMovement.x, deltaMovement.z))).toFloat()
        yRot = yaw
        yBodyRot = yaw
        if (done) {
            return
        }
        super.customServerAiStep()
    }

    override fun handleEntityEvent(id: Byte) = when (id) {
        EntityEvent.STOP_ATTACKING -> repeat(20) {
            level().addParticle(
                ParticleTypes.SMOKE,
                x + random.nextDouble() - 0.5,
                y + random.nextDouble() * 0.9,
                z + random.nextDouble() - 0.5,
                0.0,
                0.0,
                0.0
            )
        }

        EntityEvent.TAMING_FAILED -> repeat(20) {
            level().addParticle(
                DustParticleOptions.REDSTONE,
                x + random.nextDouble() - 0.5,
                y + random.nextDouble() * 0.9,
                z + random.nextDouble() - 0.5,
                0.0,
                0.0,
                0.0
            )
        }

        else -> super.handleEntityEvent(id)
    }

    override fun getOwnerUUID() = entityData[OWNER].getOrNull()

    override fun getOwner(): Player? {
        if (ownerEntity == null) {
            ownerEntity = level().getPlayer(ownerUUID)
        }
        return ownerEntity
    }

    fun setOwner(player: Player) = entityData.set(OWNER, Optional.ofNullable(player.uuid))

    override fun addAdditionalSaveData(compound: CompoundTag) {
        super.addAdditionalSaveData(compound)
        this.ownerUUID?.let { compound.putUUID("Owner", it) }
    }

    override fun load(compound: CompoundTag) {
        super.load(compound)
        if (compound.contains("Owner")) entityData[OWNER] = Optional.ofNullable(compound.getUUID("Owner"))
    }
}
