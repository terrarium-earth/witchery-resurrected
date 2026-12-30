package net.msrandom.witchery.brewing.entity

import net.msrandom.witchery.brewing.WitcheryBrewing
import com.google.common.collect.Maps
import net.minecraft.core.Direction
import net.minecraft.core.particles.ColorParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.FastColor
import net.minecraft.util.Mth
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.*
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.material.PushReaction
import net.msrandom.witchery.brewing.actions.SplashBrewData
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.util.findEntity
import java.util.*
import kotlin.math.pow
import kotlin.math.roundToInt

class AreaBrewEffectCloud(entityType: EntityType<AreaBrewEffectCloud>, level: Level) : Entity(entityType, level), TraceableEntity {
    private val victims: MutableMap<Entity, Int> = Maps.newHashMap()
    private var duration = INFINITE_DURATION
    private var waitTime = DEFAULT_WAIT_TIME
    private var reapplicationDelay = DEFAULT_REAPPLICATION_DELAY
    private var durationOnUse = DEFAULT_DURATION_ON_USE
    private var radiusOnUse = DEFAULT_RADIUS_ON_USE
    private var radiusPerTick = DEFAULT_RADIUS_PER_TICK
    private var brewData: SplashBrewData? = null
    var ownerUUID: UUID? = null
    private var owner: LivingEntity? = null

    init {
        noPhysics = true
    }

    constructor(level: Level, x: Double, y: Double, z: Double, brewData: SplashBrewData, caster: Entity?) : this(BrewingEntities.areaBrewEffectCloud, level) {
        setPos(x, y, z)

        val throwingSkillBonus = if (caster == null) {
            0f
        } else if (caster !is Player) {
            1.5f
        } else {
            WitcheryBrewing.THROWING_SKILL[caster] * 0.03f
        }

        setRadius(2f + brewData.extent * 3f + throwingSkillBonus)
        setBrewData(brewData)

        setRadiusOnUse(-0.5f)
        setWaitTime(10)
        setRadiusPerTick(-getRadius() / duration.toFloat())

        if (caster is LivingEntity) {
            setOwner(caster)
        }
    }

    private fun setBrewData(brewData: SplashBrewData) {
        this.brewData = brewData

        entityData.set(COLOR, FastColor.ARGB32.color(0xFF, brewData.color))

        val durationScale = 2f.pow(brewData.linger - 1)
        setDuration(Mth.ceil(300 * durationScale))
    }

    protected override fun defineSynchedData(entityData: SynchedEntityData.Builder) {
        entityData.define(DATA_RADIUS, DEFAULT_RADIUS)
        entityData.define(DATA_WAITING, false)
        entityData.define(COLOR, -1)
    }

    fun setRadius(radius: Float) {
        if (!this.level().isClientSide()) {
            this.getEntityData().set(DATA_RADIUS, Mth.clamp(radius, 0.0f, MAX_RADIUS))
        }
    }

    override fun refreshDimensions() {
        val x = this.getX()
        val y = this.getY()
        val z = this.getZ()
        super.refreshDimensions()
        this.setPos(x, y, z)
    }

    fun getRadius(): Float {
        return this.getEntityData().get(DATA_RADIUS)
    }

    private fun setWaiting(waiting: Boolean) {
        this.getEntityData().set(DATA_WAITING, waiting)
    }

    fun isWaiting(): Boolean {
        return this.getEntityData().get(DATA_WAITING)
    }

    fun setDuration(duration: Int) {
        this.duration = duration
    }

    override fun tick() {
        super.tick()
        if (!this.level().isClientSide()) {
            this.serverTick()
        } else {
            this.clientTick()
        }
    }

    private fun clientTick() {
        val isWaiting = this.isWaiting()
        val radius = this.getRadius()

        if (isWaiting && this.random.nextBoolean()) {
            return
        }

        val particleCount: Int
        val particleRadius: Float

        if (isWaiting) {
            particleCount = 2
            particleRadius = 0.2f
        } else {
            particleCount = Mth.ceil(Math.PI.toFloat() * radius * radius)
            particleRadius = radius
        }

        repeat(particleCount) {
            val angle = this.random.nextFloat() * (Math.PI * 2).toFloat()
            val distance = Mth.sqrt(this.random.nextFloat()) * particleRadius
            val x = this.x + Mth.cos(angle) * distance
            val y = this.y
            val z = this.z + Mth.sin(angle) * distance

            val color = if (isWaiting && random.nextBoolean()) {
                -1
            } else {
                entityData.get(COLOR)
            }

            val particle = ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, color)

            this.level().addAlwaysVisibleParticle(particle, x, y, z, 0.0, 0.0, 0.0)
        }
    }

    private fun serverTick() {
        if (this.duration != INFINITE_DURATION && this.tickCount - this.waitTime >= this.duration) {
            this.discard()
            return
        }

        val isWaiting = this.isWaiting()
        val shouldWait = this.tickCount < this.waitTime
        if (isWaiting != shouldWait) {
            this.setWaiting(shouldWait)
        }

        if (shouldWait) {
            return
        }

        var radius = this.getRadius()
        if (this.radiusPerTick != 0.0f) {
            radius += this.radiusPerTick
            if (radius < MINIMAL_RADIUS) {
                this.discard()
                return
            }

            this.setRadius(radius)
        }

        if (this.tickCount % TIME_BETWEEN_APPLICATIONS != 0) {
            return
        }


        this.victims.entries.removeIf { (_, end) -> this.tickCount >= end }

        val brewData = brewData
        if (brewData == null || brewData.effects.isEmpty()) {
            this.victims.clear()
            return
        }

        val permissionEntity = owner ?: ownerUUID?.let(level()::findEntity)

        for (instance in brewData.effects) {
            instance.affectBlock(
                this,
                owner,
                true,
                permissionEntity,
                level(),
                blockPosition(),
                Direction.UP,
                radius.roundToInt(),
            )
        }

        val entities = this.level().getEntitiesOfClass(LivingEntity::class.java, this.boundingBox)
        if (entities.isEmpty()) {
            return
        }

        for (entity in entities) {
            if (this.victims.containsKey(entity) || !entity.isAffectedByPotions) {
                continue
            }

            val xd = entity.x - this.x
            val zd = entity.z - this.z
            val dist = xd * xd + zd * zd

            if (dist > radius * radius) {
                continue
            }

            this.victims[entity] = this.tickCount + this.reapplicationDelay

            for (instance in brewData.effects) {
                instance.weaklyAffectEntity(this, owner, entity, 0.5)
            }

            if (this.radiusOnUse != 0.0f) {
                radius += this.radiusOnUse
                if (radius < MINIMAL_RADIUS) {
                    this.discard()
                    return
                }

                this.setRadius(radius)
            }

            if (this.durationOnUse != 0 && this.duration != INFINITE_DURATION) {
                this.duration += this.durationOnUse
                if (this.duration <= 0) {
                    this.discard()
                    return
                }
            }
        }
    }

    fun setRadiusOnUse(radiusOnUse: Float) {
        this.radiusOnUse = radiusOnUse
    }

    fun setRadiusPerTick(radiusPerTick: Float) {
        this.radiusPerTick = radiusPerTick
    }

    fun setWaitTime(waitTime: Int) {
        this.waitTime = waitTime
    }

    private fun setOwner(owner: LivingEntity?) {
        this.owner = owner
        this.ownerUUID = owner?.getUUID()
    }

    override fun getOwner(): LivingEntity? {
        if (this.owner == null && this.ownerUUID != null && this.level() is ServerLevel) {
            val owner = (this.level() as ServerLevel).getEntity(this.ownerUUID)
            if (owner is LivingEntity) {
                this.owner = owner
            }
        }

        return this.owner
    }

    override fun readAdditionalSaveData(compound: CompoundTag) {
        this.tickCount = compound.getInt("Age")

        if (compound.contains("Duration")) {
            this.duration = compound.getInt("Duration")
        } else {
            this.duration = INFINITE_DURATION
        }

        this.waitTime = compound.getInt("WaitTime")
        this.reapplicationDelay = compound.getInt("ReapplicationDelay")
        this.durationOnUse = compound.getInt("DurationOnUse")
        this.radiusOnUse = compound.getFloat("RadiusOnUse")
        this.radiusPerTick = compound.getFloat("RadiusPerTick")
        this.setRadius(compound.getFloat("Radius"))

        if (compound.hasUUID("Owner")) {
            this.ownerUUID = compound.getUUID("Owner")
        }

        val ops = this.registryAccess().createSerializationContext(NbtOps.INSTANCE)

        if (compound.contains("BrewData")) {
            SplashBrewData.CODEC
                .parse(ops, compound.get("BrewData"))
                .resultOrPartial()
                .ifPresent(::setBrewData)
        }
    }

    override fun addAdditionalSaveData(compound: CompoundTag) {
        compound.putInt("Age", this.tickCount)
        compound.putInt("Duration", this.duration)
        compound.putInt("WaitTime", this.waitTime)
        compound.putInt("ReapplicationDelay", this.reapplicationDelay)
        compound.putInt("DurationOnUse", this.durationOnUse)
        compound.putFloat("RadiusOnUse", this.radiusOnUse)
        compound.putFloat("RadiusPerTick", this.radiusPerTick)
        compound.putFloat("Radius", this.getRadius())

        val ops = this.registryAccess().createSerializationContext(NbtOps.INSTANCE)

        if (this.ownerUUID != null) {
            compound.putUUID("Owner", this.ownerUUID)
        }

        if (brewData != null) {
            compound.put("BrewData", SplashBrewData.CODEC.encodeStart(ops, brewData).orThrow)
        }
    }

    override fun onSyncedDataUpdated(accessor: EntityDataAccessor<*>) {
        if (DATA_RADIUS == accessor) {
            this.refreshDimensions()
        }

        super.onSyncedDataUpdated(accessor)
    }

    override fun getPistonPushReaction(): PushReaction {
        return PushReaction.IGNORE
    }

    override fun getDimensions(pose: Pose): EntityDimensions {
        return EntityDimensions.scalable(this.getRadius() * 2.0f, HEIGHT)
    }

    override fun hurt(source: DamageSource, amount: Float): Boolean {
        return false
    }

    companion object {
        private const val TIME_BETWEEN_APPLICATIONS = 5
        private val DATA_RADIUS: EntityDataAccessor<Float> =
            SynchedEntityData.defineId(AreaBrewEffectCloud::class.java, EntityDataSerializers.FLOAT)
        private val DATA_WAITING: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(AreaBrewEffectCloud::class.java, EntityDataSerializers.BOOLEAN)
        private val COLOR: EntityDataAccessor<Int> =
            SynchedEntityData.defineId(AreaBrewEffectCloud::class.java, EntityDataSerializers.INT)

        private const val MAX_RADIUS = 32.0f
        private const val DEFAULT_DURATION_ON_USE = 0
        private const val DEFAULT_RADIUS_ON_USE = 0.0f
        private const val DEFAULT_RADIUS_PER_TICK = 0.0f
        private const val MINIMAL_RADIUS = 0.5f
        private const val DEFAULT_RADIUS = 3.0f
        const val DEFAULT_WIDTH = DEFAULT_RADIUS * 2.0f
        const val HEIGHT: Float = 0.5f
        const val INFINITE_DURATION: Int = -1
        private const val DEFAULT_WAIT_TIME = 20
        private const val DEFAULT_REAPPLICATION_DELAY = 20
    }
}
