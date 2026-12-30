package net.msrandom.witchery.dreams.entity

import net.msrandom.witchery.dreams.WitcheryDreams
import com.google.common.base.Predicates
import net.minecraft.core.BlockPos
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.Difficulty
import net.minecraft.world.InteractionHand
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.goal.*
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.dreams.block.DreamBlocks.flowingSpirit
import net.msrandom.witchery.dreams.item.DreamItems.charmOfFancifulThinking
import net.msrandom.witchery.dreams.sound.DreamSounds
import net.msrandom.witchery.init.items.WitcheryGeneralItems.spearOfTheHuntsman
import net.msrandom.witchery.util.capAround
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.util.setValue
import java.util.function.BooleanSupplier

class EntityNightmare(type: EntityType<EntityNightmare>, level: Level) : Monster(type, level) {
    private var defenseTimer = 0

    init {
        this.goalSelector.addGoal(5, WaterAvoidingRandomStrollGoal(this, 1.0))
        this.goalSelector.addGoal(1, FloatGoal(this))
        this.goalSelector.addGoal(2, BreakDoorGoal(this, Predicates.alwaysTrue()))
        this.goalSelector.addGoal(3, MeleeAttackGoal(this, 1.0, true))
        this.goalSelector.addGoal(4, MoveTowardsTargetGoal(this, 0.9, 32.0f))
        this.goalSelector.addGoal(5, MoveTowardsRestrictionGoal(this, 1.0))
        this.goalSelector.addGoal(6, MoveThroughVillageGoal(this, 1.0, false, 4, BooleanSupplier { false }))
        this.goalSelector.addGoal(7, RandomStrollGoal(this, 1.0))
        this.goalSelector.addGoal(8, LookAtPlayerGoal(this, Player::class.java, 8.0f))
        this.goalSelector.addGoal(8, RandomLookAroundGoal(this))
        this.targetSelector.addGoal(1, HurtByTargetGoal(this))

        this.targetSelector.addGoal(
            2,
            NearestAttackableTargetGoal(
                this,
                Player::class.java,
                0,
                false,
                true,
                null,
            )
        )

        this.xpReward = 25
        setCanPickUpLoot(false)
    }

    override fun getAmbientSoundInterval(): Int {
        return super.getAmbientSoundInterval() * 2
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(TARGETING, false)
        builder.define(DEFENDED, false)
    }

    override fun makeStuckInBlock(state: BlockState, motionMultiplier: Vec3) {
    }

    override fun causeFallDamage(fallDistance: Float, multiplier: Float, source: DamageSource): Boolean {
        return false
    }

    var isTargeting: Boolean by TARGETING
    var isDefended: Boolean by DEFENDED

    override fun customServerAiStep() {
        super.customServerAiStep()
        if (!this.level().isClientSide && this.isAlive()) {
            this.isTargeting = this.getTarget() != null
        }
    }

    override fun decreaseAirSupply(air: Int): Int {
        return air
    }

    override fun aiStep() {
        super.aiStep()

        if (level().dimension() === WitcheryDreams.SPIRIT_WORLD) {
            getAttribute(Attributes.ATTACK_DAMAGE)!!.removeModifier(WAKING_NIGHTMARE_DAMAGE_MODIFIER)
        } else {
            getAttribute(Attributes.ATTACK_DAMAGE)!!.addOrUpdateTransientModifier(WAKING_NIGHTMARE_DAMAGE_MODIFIER)
        }

        if (!this.level().isClientSide) {
            if (this.defenseTimer > 0 && --this.defenseTimer == 0) {
                this.isDefended = false
            }
        }
    }

    override fun getCurrentSwingDuration(): Int {
        return super.getCurrentSwingDuration() + 9
    }

    override fun doHurtTarget(entity: Entity): Boolean {
        swing(InteractionHand.MAIN_HAND)

        if (entity is Player) {
            var armorProtected = entity.getOffhandItem().`is`(charmOfFancifulThinking)

            if (!armorProtected) {
                for (i in entity.getInventory().items.indices) {
                    if (entity.getInventory().items.get(i).getItem() === charmOfFancifulThinking) {
                        armorProtected = true
                        break
                    }
                }
            }

            if (!armorProtected) {
                val index = entity.getRandom().nextInt(entity.getInventory().armor.size)
                val armor = entity.getInventory().armor.get(index)
                if (!armor.isEmpty()) {
                    entity.drop(armor, true, false)
                    entity.getInventory().armor.set(index, ItemStack.EMPTY)
                }
            }
        }

        return super.doHurtTarget(entity)
    }

    override fun hurt(source: DamageSource, damage: Float): Boolean {
        if (source.`is`(DamageTypes.GENERIC_KILL)) {
            return super.hurt(source, damage)
        }

        if (source.`is`(DamageTypes.THORNS)) {
            return false
        }

        if (this.isDefended) {
            return false
        }

        var weakeningWeapon = false

        val sourceEntity = source.entity

        if (sourceEntity is LivingEntity) {
            if (!sourceEntity.mainHandItem.isEmpty && sourceEntity.mainHandItem.item === spearOfTheHuntsman) {
                weakeningWeapon = true
            }
        }

        if (!this.level().isClientSide && !level().getBlockState(blockPosition()).`is`(flowingSpirit)) {
            if (level().dimension() == WitcheryDreams.SPIRIT_WORLD) {
                this.defenseTimer = if (weakeningWeapon) {
                    40
                } else {
                    80
                }
            } else {
                this.defenseTimer = if (weakeningWeapon) {
                    30
                } else {
                    40
                }
            }

            this.isDefended = true
        }

        return super.hurt(source, damage.capAround(15.0))
    }

    override fun getAmbientSound(): SoundEvent? {
        return DreamSounds.ENTITY_NIGHTMARE_AMBIENT.value()
    }

    override fun getHurtSound(damageSource: DamageSource): SoundEvent {
        return DreamSounds.ENTITY_NIGHTMARE_DEATH.value()
    }

    override fun getDeathSound(): SoundEvent {
        return DreamSounds.ENTITY_NIGHTMARE_HURT.value()
    }

    override fun removeWhenFarAway(distanceToClosestPlayer: Double): Boolean {
        return true
    }

    override fun getWalkTargetValue(pos: BlockPos, level: LevelReader): Float {
        return 0f
    }

    companion object {
        private val WAKING_NIGHTMARE_DAMAGE_MODIFIER =
            AttributeModifier(WitcheryDreams.identifier("waking_nightmare"), -3.5, AttributeModifier.Operation.ADD_VALUE)

        private val TARGETING = SynchedEntityData.defineId(EntityNightmare::class.java, EntityDataSerializers.BOOLEAN)
        private val DEFENDED = SynchedEntityData.defineId(EntityNightmare::class.java, EntityDataSerializers.BOOLEAN)
    }
}
