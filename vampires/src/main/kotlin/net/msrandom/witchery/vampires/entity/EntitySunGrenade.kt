package net.msrandom.witchery.vampires.entity

import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.util.FastColor
import net.minecraft.util.Mth
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.GameRules
import net.minecraft.world.level.Level
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.init.WitcheryParticles
import net.msrandom.witchery.init.getTraitLevel
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.particle.NaturePowerParticleOptions
import net.msrandom.witchery.tags.WitcheryCreatureTraits
import net.msrandom.witchery.tags.contains
import net.msrandom.witchery.tags.hasCreatureTrait
import net.msrandom.witchery.transformation.PlayerTrait.Companion.levelUp
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.util.setValue
import net.msrandom.witchery.vampires.extensions.VampireDataExtensions
import net.msrandom.witchery.vampires.item.VampireItems
import net.msrandom.witchery.vampires.traits.VampiresPlayerTraits
import net.msrandom.witchery.vampires.traits.canLevelUp
import kotlin.math.PI

class EntitySunGrenade : ThrowableItemProjectile {
    companion object {
        private val IMPACT = SynchedEntityData.defineId(EntitySunGrenade::class.java, EntityDataSerializers.BOOLEAN)

        private const val EXPIRATION_TIME = 200
    }

    var expirationTimer = 0
    var explosionTime = -1

    val exploded
        get() = explosionTime >= 0

    var isDone = false

    val explosionRadius: Float
        get() = if (exploded) {
            1f + Mth.sin((explosionTime / 9.0 * PI / 2).toFloat()) * 1.5f + 1.5f
        } else {
            1f
        }

    var impact: Boolean by IMPACT
        private set

    constructor(entityType: EntityType<EntitySunGrenade>, world: Level) : super(entityType, world)
    constructor(world: Level, thrower: LivingEntity) : super(VampireEntities.sunGrenade, thrower, world)

    constructor(world: Level, x: Double, y: Double, z: Double, stack: ItemStack) : super(
        VampireEntities.sunGrenade,
        x,
        y,
        z,
        world,
    ) {
        item = stack
    }

    override fun getDefaultGravity(): Double = if (impact) {
        0.0
    } else {
        0.05
    }

    override fun getDefaultItem() = VampireItems.sunGrenade

    override fun onHitBlock(hit: BlockHitResult) {
        super.onHitBlock(hit)
        impact = true
        deltaMovement = Vec3.ZERO
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(IMPACT, false)
    }

    override fun tick() {
        super.tick()
        if (!exploded) {
            if (!impact) {
                return
            }

            if (++expirationTimer > EXPIRATION_TIME) {
                explosionTime = 0
            }

            if (level().isClientSide && level().random.nextInt(4) == 0) {
                level().addParticle(
                    NaturePowerParticleOptions(
                        WitcheryParticles.naturePower,
                        color = 0xFFFFFF00u.toInt(),
                        lifetime = 10,
                        gravity = -0.3f,
                    ),
                    x - level().random.nextDouble() * 0.2 + 0.1,
                    y - level().random.nextDouble() + bbHeight * 0.3 + 0.1,
                    z - level().random.nextDouble() * 0.2 + 0.1,
                    0.0,
                    0.0,
                    0.0,
                )
            } else if (!level().isClientSide && !isRemoved) {
                for (entity in level().getEntitiesOfClass(
                    LivingEntity::class.java,
                    this.boundingBox.expandTowards(deltaMovement).inflate(1.0)
                )) {
                    if (entity.isPickable && WitcheryCreatureTraits.UNDEAD.contains(entity)) {
                        entity.igniteForSeconds(3f)
                    }
                }
            }

            return
        }

        ++explosionTime
        if (explosionTime > 18) {
            discard()
            return
        }

        if (explosionTime <= 9) {
            return
        }

        if (isDone) {
            return
        }

        isDone = true
        if (level().isClientSide) {
            clientRemove()
            return
        }

        if (level().gameRules.getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            spawnAtLocation(ItemStack(WitcheryIngredientItems.QUARTZ_SPHERE), 0.5f)
        }

        for (entity in level().getEntitiesOfClass(
            LivingEntity::class.java,
            boundingBox
                .expandTowards(deltaMovement)
                .inflate(3.0, 2.0, 3.0)
        )) {
            if (!entity.isPickable) {
                continue
            }

            entity.addEffect(
                MobEffectInstance(
                    MobEffects.BLINDNESS,
                    (level().random.nextInt(3) + 10) * 20,
                )
            )

            if (!entity.hasCreatureTrait(WitcheryCreatureTraits.UNDEAD)) {
                continue
            }

            entity.igniteForSeconds(5f)
            if (entity !is Player) {
                continue
            }

            if (entity.getTraitLevel(VampiresPlayerTraits.vampirism) != 4 || !entity.canLevelUp) {
                continue
            }

            val grenadesTaken = VampireDataExtensions.SUN_GRENADES_TAKEN[entity]

            if (grenadesTaken >= 9) {
                entity.levelUp(VampiresPlayerTraits.vampirism)
            } else {
                VampireDataExtensions.SUN_GRENADES_TAKEN[entity] = grenadesTaken + 1
            }
        }
    }

    private fun clientRemove() {
        repeat(20) {
            val red = random.nextFloat() * 0.4f - 0.2f
            val green = random.nextFloat() * 0.4f - 0.2f
            val blue = random.nextFloat() * 0.4f - 0.2f
            val color = FastColor.ARGB32.colorFromFloat(0.10196078f, red, green, blue)

            level().addParticle(
                NaturePowerParticleOptions(
                    WitcheryParticles.naturePower,
                    color = color,
                    scale = 0.1f,
                    lifetime = random.nextInt(10) + 25,
                    gravity = 0.2f,
                    canMove = true,
                ),
                x,
                y,
                z,
                0.0,
                0.0,
                0.0,
            )
        }
    }

    override fun addAdditionalSaveData(tag: CompoundTag) {
        super.addAdditionalSaveData(tag)
        tag.putInt("ExplosionTime", explosionTime)
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        super.readAdditionalSaveData(tag)
        explosionTime = tag.getInt("ExplosionTime")
    }
}
