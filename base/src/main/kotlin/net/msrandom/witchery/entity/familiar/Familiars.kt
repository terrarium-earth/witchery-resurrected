@file:Suppress("UNCHECKED_CAST")
@file:JvmName("Familiars")

package net.msrandom.witchery.entity.familiar

import net.minecraft.core.Holder
import net.minecraft.core.HolderSet
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.*
import net.minecraft.world.entity.player.Player
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryDataExtensions
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.findEntity
import net.msrandom.witchery.util.randomPitch
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent
import java.util.*
import kotlin.jvm.optionals.getOrNull

val FAMILIAR_BUFFS_MODIFIER_ID = WitcheryResurrected.identifier("bound_familiar_buffs")

val Holder<EntityType<*>>.familiarInfo
    get() = getData(FamiliarInfo.DATA_MAP)

val Entity.familiarInfo
    get() = type.builtInRegistryHolder().familiarInfo

@get:JvmName("canBeFamiliar")
val Entity.canBeFamiliar
    get() = familiarInfo != null

val Entity.isFamiliar
    get() = WitcheryDataExtensions.IS_FAMILIAR[this]

val <T> T.familiarOwner: LivingEntity? where T : Entity, T : OwnableEntity get() {
    if (!level().isClientSide && isFamiliar) {
        return ownerUUID?.let { id ->
            level().server?.playerList?.players?.firstOrNull {
                it.gameProfile.id == id
            }
        }
    }

    return owner
}

val Player.boundFamiliar
    get() = WitcheryDataExtensions.BOUND_FAMILIAR[this].getOrNull()

val Player.familiarId
    get() = boundFamiliar?.id

val Player.boundFamiliarEntity: Entity?
    get() = getBoundFamiliarEntityById(this, familiarId)

fun Entity.saveFamiliarData(): CompoundTag {
    val data = saveWithoutId(CompoundTag())

    data.remove("UUID")
    data.remove("CustomName")

    return data
}

fun <T> T.dismiss(): Player? where T : Entity, T : OwnableEntity {
    val owner = familiarOwner ?: return null

    if (owner !is Player) {
        return null
    }

    val boundFamiliar = WitcheryDataExtensions.BOUND_FAMILIAR[owner].getOrNull() ?: return null

    if (boundFamiliar.id != uuid) {
        return null
    }

    level().addNewParticles(ParticleTypes.INSTANT_EFFECT, x - 1, y, z - 1, 0.0, 20, 2.0, 1.0)
    playSound(SoundEvents.ENDERMAN_TELEPORT, 0.5f, randomPitch)
    discard()

    val id = uuid
    val name = customName

    WitcheryDataExtensions.BOUND_FAMILIAR[owner] = Optional.of(
        FamiliarInstance(
            type,
            id,
            saveFamiliarData(),
            false,
        )
    )

    WitcheryDataExtensions.FAMILIAR_NAME[owner] = Optional.ofNullable(name)

    return owner
}

fun getBoundFamiliarEntityById(player: Player, uuidFamiliar: UUID?): Entity? {
    if (uuidFamiliar == null) {
        return null
    }

    return player.level().findEntity(uuidFamiliar)
}

fun Player?.hasFamiliarPower(power: TagKey<EntityType<*>>?): Boolean {
    if (this == null) {
        return false
    }

    if (power == null) {
        return true
    }

    val familiarType = activeFamiliarType

    return familiarType != null && familiarType.`is`(power)
}

fun Player?.hasFamiliarPower(power: HolderSet<EntityType<*>>): Boolean {
    if (this == null) {
        return false
    }

    val familiarType = activeFamiliarType

    return familiarType != null && familiarType.`is`(power)
}

val Player.activeFamiliarType: EntityType<*>?
    get() {
        val instance = WitcheryDataExtensions.BOUND_FAMILIAR[this].getOrNull() ?: return null

        if (level().isClientSide) {
            if (!instance.isSummoned) {
                return null
            }

            return instance.entityType
        }

        val worldType = getBoundFamiliarEntityById(this, instance.id)?.type

        if (worldType != null) {
            return worldType
        }

        if (!instance.isSummoned) {
            return null
        }

        return instance.entityType
    }

fun handleFamiliarOwnerHurt(event: LivingDamageEvent.Pre, player: Player) {
    val world = event.entity.level()

    if (world.isClientSide) {
        return
    }

    val totalDamage = event.newDamage
    var redirectedDamage = totalDamage * 0.01f

    val instance = WitcheryDataExtensions.BOUND_FAMILIAR[player].getOrNull() ?: return

    val entity = getBoundFamiliarEntityById(player, instance.id)

    if (entity != null) {
        if (entity.distanceToSqr(player) <= 576.0f) {
            redirectedDamage = totalDamage * 0.1f
        }

        if (redirectedDamage >= 1.0f) {
            entity.hurt(event.source, redirectedDamage)
        }
    }

    event.newDamage -= redirectedDamage
}

fun handleLivingDeath(event: LivingDeathEvent) {
    val victim = event.entity

    val level = victim.level()
    if (level.isClientSide || event.isCanceled) {
        return
    }

    if (victim is Player) {
        val familiar = victim.boundFamiliarEntity
        familiar?.let {
            if (!it.isRemoved && it is OwnableEntity) {
                it.dismiss()
            }
        }
    } else if (victim is OwnableEntity && victim.isFamiliar) {
        val owner = victim.familiarOwner

        if (owner is ServerPlayer && victim.uuid == owner.familiarId) {
            owner.hurt(level.damageSources().magic(), owner.maxHealth * 2.0f)
            victim.dismiss()
            event.isCanceled = true
        } else {
            victim.health = 1.0f
            event.isCanceled = true
        }
    }
}

fun Player.summonFamiliar(info: FamiliarInstance, x: Double, y: Double, z: Double): Entity? {
    val existingEntity = boundFamiliarEntity

    if (info.isSummoned && existingEntity == null) {
        return null
    }

    existingEntity?.discard()

    val type = info.entityType
    val entity = type.create(level())!!

    entity.moveTo(x, y, z, 0.0f, 0.0f)

    if (entity is LivingEntity) {
        entity.health = entity.maxHealth
    }

    if (entity is TamableAnimal) {
        entity.setTame(true, false)
        entity.ownerUUID = this.uuid
    }

    level().addFreshEntity(entity)
    level().broadcastEntityEvent(entity, EntityEvent.TAMING_SUCCEEDED)

    WitcheryDataExtensions.BOUND_FAMILIAR[this] = Optional.of(info.copy(isSummoned = true))

    entity.playSound(SoundEvents.ENDERMAN_TELEPORT, 0.5f, randomPitch)

    return entity
}

fun isFamiliarFireImmune(entity: Entity) = entity.isFamiliar
