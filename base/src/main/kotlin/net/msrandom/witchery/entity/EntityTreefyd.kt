package net.msrandom.witchery.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.network.chat.Component
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.goal.*
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.ambient.AmbientCreature
import net.minecraft.world.entity.animal.FlyingAnimal
import net.minecraft.world.entity.animal.WaterAnimal
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.ServerLevelAccessor
import net.msrandom.witchery.entity.familiar.isFamiliar
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.init.WitcherySounds
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.tags.WitcheryTags
import net.msrandom.witchery.util.entityName
import net.msrandom.witchery.util.getPlayer
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.sendChatMessage
import net.msrandom.witchery.util.setValue
import java.util.*

class EntityTreefyd(type: EntityType<EntityTreefyd>, level: Level) : Monster(type, level), OwnableEntity {
    private var friendlyCreatures = FriendlyCreaturesList()

    var isSentinel by SENTINEL

    init {
        this.goalSelector.addGoal(5, WaterAvoidingRandomStrollGoal(this, 1.0))
        this.goalSelector.addGoal(1, FloatGoal(this))
        this.goalSelector.addGoal(4, MeleeAttackGoal(this, 1.0, false))

        this.goalSelector.addGoal(5, object : RandomStrollGoal(this, 0.8) {
            override fun canUse() = !isSentinel && super.canUse()
            override fun canContinueToUse() = !isSentinel && super.canContinueToUse()
        })

        this.goalSelector.addGoal(6, LookAtPlayerGoal(this, Player::class.java, 8.0f))
        this.goalSelector.addGoal(6, RandomLookAroundGoal(this))
        this.targetSelector.addGoal(
            3,
            NearestAttackableTargetGoal(
                this,
                LivingEntity::class.java,
                0,
                false,
                true
            ) { entity ->
                // TODO Tag/creature trait
                if (
                    entity is EntityTreefyd ||
                    entity is FlyingAnimal ||
                    entity is AmbientCreature ||
                    entity is WaterAnimal ||
                    entity.isFamiliar ||
                    entity.type.`is`(WitcheryTags.TREEFYD_IGNORE)
                ) {
                    return@NearestAttackableTargetGoal false
                }

                if (entity is Player && entity.getUUID() == getOwnerUUID()) {
                    return@NearestAttackableTargetGoal false
                }

                !friendlyCreatures.contains(entity)
            }
        )

        this.targetSelector.addGoal(2, HurtByTargetGoal(this))
    }

    override fun getAmbientSoundInterval() = super.getAmbientSoundInterval() * 2

    override fun mobInteract(player: Player, hand: InteractionHand): InteractionResult {
        if (hand != InteractionHand.MAIN_HAND || (player.getUUID() != this.getOwnerUUID())) {
            return super.mobInteract(player, hand)
        }

        if (level().isClientSide()) {
            return InteractionResult.SUCCESS
        }

        val stack = player.getItemInHand(hand)

        val friendlyCreaturesModified = friendlyCreatures.add(player, stack)

        if (friendlyCreaturesModified) {
            target = null
            stack.consume(1, player)
        } else if (stack.item == WitcheryGeneralItems.treefydSeeds) {
            val entity = WitcheryEntities.treefyd.create(level())!!
            entity.moveTo(x + 0.5, y, y + 0.5, 0.0f, 0.0f)
            entity.finalizeSpawn(
                level() as ServerLevelAccessor,
                level().getCurrentDifficultyAt(entity.blockPosition()),
                MobSpawnType.BREEDING,
                null
            )
            entity.setOwnerId(player.getUUID())
            entity.setPersistenceRequired()
            entity.friendlyCreatures = friendlyCreatures.copy()
            this.level().addFreshEntity(entity)
            this.playSound(SoundEvents.SILVERFISH_DEATH, 0.5f, level().randomPitch)
            this.level().broadcastEntityEvent(this, EntityEvent.START_ATTACKING)
            stack.consume(1, player)
        } else if (stack.item == WitcheryIngredientItems.CREEPER_HEART) {
            this.getAttribute(Attributes.MAX_HEALTH)!!.baseValue = 100.0
            this.health = this.maxHealth
            this.getAttribute(Attributes.ATTACK_DAMAGE)!!.baseValue = 4.0
            this.playSound(SoundEvents.SILVERFISH_DEATH, 0.5f, level().randomPitch)
            this.level().broadcastEntityEvent(this, EntityEvent.STOP_ATTACKING)

            stack.consume(1, player)
        } else if (stack.`is`(WitcheryBlocks.DEMON_HEART.asItem())) {
            this.getAttribute(Attributes.MAX_HEALTH)!!.baseValue = 150.0
            this.health = this.maxHealth
            this.getAttribute(Attributes.ATTACK_DAMAGE)!!.baseValue = 5.0
            this.playSound(SoundEvents.ENDER_DRAGON_GROWL, 0.5f, level().randomPitch)
            this.level().broadcastEntityEvent(this, EntityEvent.TAMING_FAILED)

            stack.consume(1, player)
        } else if (stack.item === WitcheryGeneralItems.boline && !this.level().isClientSide) {
            this.isSentinel = !this.isSentinel
        } else {
            return super.mobInteract(player, hand)
        }

        this.listFriendlyCreatures(player)
        return InteractionResult.CONSUME
    }

    override fun handleEntityEvent(id: Byte) {
        when (id) {
            EntityEvent.START_ATTACKING -> {
                repeat(20) {
                    level().addParticle(
                        ParticleTypes.ITEM_SLIME,
                        x + random.nextDouble() * 2 - 1,
                        y + random.nextDouble() * 2,
                        z + random.nextDouble() * 2 - 1,
                        0.0,
                        0.0,
                        0.0
                    )
                    level().addParticle(
                        ParticleTypes.POOF,
                        x + random.nextDouble() * 2 - 1,
                        y + random.nextDouble() * 2,
                        z + random.nextDouble() * 2 - 1,
                        0.0,
                        0.0,
                        0.0
                    )
                }
            }

            EntityEvent.STOP_ATTACKING -> {
                repeat(20) {
                    level().addParticle(
                        ParticleTypes.ITEM_SLIME,
                        x + random.nextDouble() - 0.5,
                        y + random.nextDouble() * 2,
                        z + random.nextDouble() - 0.5,
                        0.0,
                        0.0,
                        0.0,
                    )
                }
            }

            EntityEvent.TAMING_FAILED -> {
                repeat(20) {
                    level().addParticle(
                        ParticleTypes.FLAME,
                        x + random.nextDouble() - 0.5,
                        y + random.nextDouble() * 2,
                        z + random.nextDouble() - 0.5,
                        0.0,
                        0.0,
                        0.0
                    )
                }
            }

            else -> super.handleEntityEvent(id)
        }
    }

    private fun listFriendlyCreatures(player: Player) {
        val ownerUUID = getOwnerUUID()
        val owner = getOwner()

        var ownerName: Component? = null
        if (owner != null) {
            ownerName = owner.displayName ?: owner.name
        } else if (ownerUUID != null) {
            ownerName = entityName(level(), ownerUUID, true)
        }

        val description = friendlyCreatures.description(level(), ownerName)
        player.sendChatMessage((displayName ?: name).copy().append(" (").append(description).append(")"))
    }

    override fun doHurtTarget(entity: Entity): Boolean {
        if (!this.level().isClientSide && entity is Player) {
            if (!entity.hasEffect(MobEffects.BLINDNESS)) {
                entity.addEffect(MobEffectInstance(MobEffects.BLINDNESS, 100, 0), this)
            }
        }
        return super.doHurtTarget(entity)
    }

    override fun getMaxFallDistance() = if (this.target == null) {
        3
    } else {
        health.toInt() + 2
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(OWNER, Optional.empty())
        builder.define(SENTINEL, false)
    }

    override fun addAdditionalSaveData(tag: CompoundTag) {
        super.addAdditionalSaveData(tag)
        val ownerUUID = getOwnerUUID()
        if (ownerUUID != null) {
            tag.putUUID("Owner", ownerUUID)
        }

        val friendly = FriendlyCreaturesList.CODEC
            .encode(friendlyCreatures, NbtOps.INSTANCE, NbtOps.INSTANCE.mapBuilder())
            .build(CompoundTag())
            .getOrThrow()

        tag.put("Friendly", friendly)

        tag.putBoolean("Sentinel", this.isSentinel)
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        super.readAdditionalSaveData(tag)
        if (tag.contains("Owner")) {
            this.setOwnerId(tag.getUUID("Owner"))
        }

        val friendly = tag.get("Friendly")

        if (friendly != null) {
            friendlyCreatures = NbtOps.INSTANCE.getMap(friendly)
                .flatMap {
                    FriendlyCreaturesList.CODEC.decode(NbtOps.INSTANCE, it)
                }
                .getOrThrow()
        }

        this.isSentinel = tag.getBoolean("Sentinel")
    }

    override fun getOwnerUUID(): UUID? = entityData.get(OWNER).orElse(null)

    override fun getOwner() = level().getPlayer(ownerUUID)

    fun setOwnerId(owner: UUID?) {
        this.setPersistenceRequired()
        this.entityData.set(OWNER, Optional.ofNullable(owner))
    }

    override fun getHurtSound(source: DamageSource): SoundEvent = SoundEvents.SILVERFISH_HURT
    override fun getAmbientSound(): SoundEvent = WitcherySounds.ENTITY_TREEFYD_AMBIENT.value()
    override fun getDeathSound(): SoundEvent = SoundEvents.CREEPER_DEATH

    override fun removeWhenFarAway(distanceToClosestPlayer: Double) = false

    override fun getWalkTargetValue(pos: BlockPos, level: LevelReader) = 0f

    companion object {
        private val OWNER: EntityDataAccessor<Optional<UUID>> = SynchedEntityData.defineId(EntityTreefyd::class.java, EntityDataSerializers.OPTIONAL_UUID)
        private val SENTINEL: EntityDataAccessor<Boolean> = SynchedEntityData.defineId(EntityTreefyd::class.java, EntityDataSerializers.BOOLEAN)
    }
}
