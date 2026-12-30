package net.msrandom.witchery.entity

import net.minecraft.core.particles.ColorParticleOption
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityEvent
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile
import net.minecraft.world.entity.projectile.ProjectileDeflection
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.msrandom.events.priority.CancellableEventArgs
import net.msrandom.events.priority.PriorityEventHandler
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.spell.ProjectileSpellEffect
import net.msrandom.witchery.spell.SpellEffect
import net.msrandom.witchery.util.*
import kotlin.math.max

class EntitySpellEffect : AbstractHurtingProjectile {
    private var lifetime: Int

    var playerCast = false

    var effectLevel = 0
        private set

    var effect: ProjectileSpellEffect?
        get() = SpellEffect.REGISTRY.byId(entityData[EFFECT]) as? ProjectileSpellEffect
        set(effect) {
            entityData.set(EFFECT, SpellEffect.REGISTRY.getId(effect))
        }

    constructor(type: EntityType<out EntitySpellEffect>, world: Level) : super(type, world) {
        lifetime = -1
    }

    constructor(
        world: Level,
        thrower: LivingEntity,
        movement: Vec3,
        effect: ProjectileSpellEffect,
        effectLevel: Int,
    ) : super(WitcheryEntities.spellEffect, thrower, movement, world) {
        this.lifetime = -1
        this.owner = thrower
        this.effectLevel = effectLevel
        this.effect = effect
    }

    fun setLifetime(ticks: Int) {
        lifetime = ticks
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        builder.define(EFFECT, 0)
    }

    override fun shouldRenderAtSqrDistance(distance: Double): Boolean {
        val weight = getViewScale()
        setViewScale(4.0)
        val inRange = super.shouldRenderAtSqrDistance(distance)
        setViewScale(weight)
        return inRange
    }

    override fun tick() {
        val effect = effect
        if (effect == null) {
            this.discard()
        } else {
            if (effect.heavy && effectLevel == 1) {
                accelerationPower *= 0.8
                setDeltaMovement(deltaMovement.x, deltaMovement.y - 0.05, deltaMovement.z)
            }

            super.tick()

            if (effect.isCurse) {
                this.level().addParticle(ParticleTypes.FLAME, this.x, this.y + 0.5, this.z, 0.0, 0.0, 0.0)
            }
        }
    }

    override fun getTrailParticle(): ParticleOptions = if (effect?.isCurse == true) {
        ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0)
    } else {
        ParticleTypes.ITEM_SLIME
    }

    override fun onHit(hit: HitResult) {
        super.onHit(hit)
        if (!this.level().isClientSide) {
            val effect = effect
            if (effect != null) {
                // TODO subtitles
                if (effect.isCurse) {
                    playSound(SoundEvents.ENDER_DRAGON_HURT, 0.5f, randomPitch)
                    this.level().broadcastEntityEvent(this, EntityEvent.START_ATTACKING)
                } else {
                    playSound(SoundEvents.SLIME_JUMP_SMALL, 0.5f, randomPitch)
                    this.level().broadcastEntityEvent(this, EntityEvent.STOP_ATTACKING)
                }

                if (hit.type != HitResult.Type.MISS) {
                    effect.onCollision(this.level(), hit, this)
                }
            }
        }
        this.discard()
    }

    override fun handleEntityEvent(id: Byte) {
        when (id) {
            EntityEvent.START_ATTACKING -> repeat(20) {
                level().addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0), x + random.nextDouble() * 2 - 1, y + random.nextDouble(), z + random.nextDouble() * 2 - 1, 0.0, 0.0, 0.0)
            }
            EntityEvent.STOP_ATTACKING -> repeat(20) {
                level().addParticle(ParticleTypes.ITEM_SLIME, x + random.nextDouble() * 2 - 1, y + random.nextDouble(), z + random.nextDouble() * 2 - 1, 0.0, 0.0, 0.0)
            }
            else -> super.handleEntityEvent(id)
        }
    }

    override fun addAdditionalSaveData(tag: CompoundTag) {
        tag.putString("Effect", SpellEffect.REGISTRY.getKey(effect).toString())
        tag.putBoolean("PlayerCast", playerCast)
        tag.putInt("Lifetime", lifetime)
        tag.putInt("Level", effectLevel)
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        if (tag.contains("Lifetime")) {
            lifetime = tag.getInt("Lifetime")
        } else {
            lifetime = -1
        }

        playerCast = tag.getBoolean("PlayerCast")

        if (tag.contains("Effect")) {
            effect = SpellEffect.REGISTRY.get(ResourceLocation.parse(tag.getString("Effect"))) as ProjectileSpellEffect
        } else {
            this.discard()
        }

        effectLevel = max(tag.getInt("Level").toDouble(), 1.0).toInt()
    }

    override fun isPickable(): Boolean {
        return true
    }

    override fun getPickRadius() = 1.0f

    override fun shouldBurn() = false

    override fun deflect(
        deflection: ProjectileDeflection,
        entity: Entity?,
        owner: Entity?,
        deflectedByPlayer: Boolean,
    ): Boolean {
        val args = DeflectSpellEventArgs(entity, deflectedByPlayer)
        DEFLECT_SPELL_EVENT.accept(this, args)
        return args.isDeflected && super.deflect(deflection, entity, owner, deflectedByPlayer)
    }

    override fun getLightLevelDependentMagicValue() = 1.0f

    override fun getName(): Component {
        val key = SpellEffect.REGISTRY.getKey(effect)
        return makeDescriptionId("spell", key).asTranslated
    }

    class DeflectSpellEventArgs(
        val source: Entity?,
        val activeDeflection: Boolean,
    ) : CancellableEventArgs() {
        var isDeflected = false
            private set

        fun deflect() {
            isDeflected = true
        }
    }

    companion object {
        val DEFLECT_SPELL_EVENT = PriorityEventHandler<EntitySpellEffect, DeflectSpellEventArgs>()
        private val EFFECT = SynchedEntityData.defineId(EntitySpellEffect::class.java, EntityDataSerializers.INT)
    }
}
