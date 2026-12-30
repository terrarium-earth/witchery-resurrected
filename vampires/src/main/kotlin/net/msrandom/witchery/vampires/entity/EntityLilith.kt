package net.msrandom.witchery.vampires.entity

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.DustParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerBossEvent
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.DamageTypeTags
import net.minecraft.util.Mth
import net.minecraft.util.random.SimpleWeightedRandomList
import net.minecraft.world.BossEvent
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.goal.*
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.entity.monster.RangedAttackMob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.LargeFireball
import net.minecraft.world.entity.projectile.SmallFireball
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.entity.EntitySpellEffect
import net.msrandom.witchery.init.WitcherySpellEffects
import net.msrandom.witchery.init.getTraitLevel
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.spell.ProjectileSpellEffect
import net.msrandom.witchery.transformation.PlayerTrait.Companion.levelUp
import net.msrandom.witchery.transformation.PlayerTrait.Companion.resetTrait
import net.msrandom.witchery.util.*
import net.msrandom.witchery.vampires.block.VampireBlocks
import net.msrandom.witchery.vampires.client.TransformationSounds
import net.msrandom.witchery.vampires.item.ItemGlassGoblet
import net.msrandom.witchery.vampires.traits.VampiresPlayerTraits
import net.msrandom.witchery.vampires.traits.canLevelUp
import java.util.*
import kotlin.jvm.optionals.getOrNull

// TODO Disallow resizing effect
class EntityLilith(type: EntityType<EntityLilith>, level: Level) : Monster(type, level), RangedAttackMob {
    private val bossInfo = ServerBossEvent(this.displayName, BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS)
    var isFriendly: Boolean by FRIENDLY
    var summonerId by SUMMONER.orNull()

    var summoner: Player? = null
        get() {
            if (field != null) return field
            val player = level().getPlayer(summonerId)
            if (player != null) field = player
            return player
        }
        set(value) {
            field = value
            value?.let {
                summonerId = it.uuid
                if (!it.abilities.instabuild) {
                    target = it
                }
            }
        }
    private var weaknessTimer = 0

    init {
        xpReward = 60

        (getNavigation() as GroundPathNavigation).setCanFloat(true)
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(FRIENDLY, false)
        builder.define(SUMMONER, Optional.empty())
    }

    override fun registerGoals() {
        super.registerGoals()
        goalSelector.addGoal(5, WaterAvoidingRandomStrollGoal(this, 1.0))
        goalSelector.addGoal(1, FloatGoal(this))

        goalSelector.addGoal(
            2,
            object : RangedAttackGoal(this, 1.0, 20, 30.0f) {
                override fun canUse() = !isFriendly && super.canUse()
            }
        )

        goalSelector.addGoal(3, RandomStrollGoal(this, 1.0))
        goalSelector.addGoal(4, LookAtPlayerGoal(this, Player::class.java, 6.0f))
        goalSelector.addGoal(5, RandomLookAroundGoal(this))
        targetSelector.addGoal(1, HurtByTargetGoal(this))

        targetSelector.addGoal(
            2,
            object : NearestAttackableTargetGoal<Player>(this, Player::class.java, false) {
                override fun canUse() = !isFriendly && super.canUse()
            }
        )
    }

    override fun startSeenByPlayer(player: ServerPlayer) {
        super.startSeenByPlayer(player)
        bossInfo.addPlayer(player)
    }

    override fun stopSeenByPlayer(player: ServerPlayer) {
        super.stopSeenByPlayer(player)
        bossInfo.removePlayer(player)
    }

    override fun canUsePortal(allowPassengers: Boolean) = false
    override fun getArmorValue() = 8
    override fun makeStuckInBlock(state: BlockState, motionMultiplier: Vec3) {}

    override fun getDefaultDimensions(pose: Pose): EntityDimensions = if (isFriendly) {
        HUMAN_SIZE
    } else {
        super.getDefaultDimensions(pose)
    }

    override fun customServerAiStep() {
        super.customServerAiStep()

        // TODO Scale animation, should go from 1/3x the normal size of the naga model to 1x the size

        if (tickCount % 20 == 0) {
            if (weaknessTimer > 0) {
                --weaknessTimer
            }
            // TODO (brewing)
            if (/*!hasEffect(BrewingPotions.cold) && */!hasEffect(MobEffects.WEAKNESS) && weaknessTimer == 0) {
                heal(5.0f)
            } else if (weaknessTimer == 0) {
                heal(1.0f)
            }
        }

        bossInfo.progress = this.health / this.maxHealth

        if (isFriendly || tickCount % 20 != 0 || level().random.nextInt(5) != 0) {
            return
        }

        if (level().isClientSide) {
            return
        }

        val players = level().getEntitiesOfClass(Player::class.java, boundingBox.inflate(32.0, 16.0, 32.0))
        for (player in players) {
            if (player.abilities.instabuild) {
                continue
            }

            if (player.hasEffect(MobEffects.FIRE_RESISTANCE)) {
                player.removeEffect(MobEffects.FIRE_RESISTANCE)
            }

            if (!level().random.nextBoolean()) {
                continue
            }

            level().playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, soundSource, 0.5f, level().randomPitch)

            repeat(3 + random.nextInt(4)) {
                val fireball = SmallFireball(
                    level(),
                    player.x + random.nextDouble() * 4.0 - 2.0,
                    player.y + random.nextInt(2) + 14.0,
                    player.z + random.nextDouble() * 4.0 - 2.0,
                    Vec3(
                        0.0,
                        -0.2,
                        0.0,
                    ),
                )

                level().addFreshEntity(fireball)
            }
        }
    }

    override fun decreaseAirSupply(air: Int) = air

    override fun hurt(source: DamageSource, damage: Float): Boolean {
        if (source.`is`(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, damage)
        }

        if (source.entity != null && source.directEntity is LargeFireball && source.entity is Player) {
            weaknessTimer = 10
        }

        return super.hurt(source, damage.capAround(12.0))
    }

    override fun addAdditionalSaveData(tag: CompoundTag) {
        super.addAdditionalSaveData(tag)
        tag.putBoolean("Friendly", isFriendly)

        summonerId?.let { tag.putUUID("Summoner", it) }
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        super.readAdditionalSaveData(tag)
        isFriendly = tag.getBoolean("Friendly")

        if (tag.contains("Summoner")) {
            summonerId = tag.getUUID("Summoner")
        }
    }

    override fun doHurtTarget(entity: Entity): Boolean {
        swing(InteractionHand.MAIN_HAND)
        val flag = entity.hurt(damageSources().mobAttack(this), (getAttributeValue(Attributes.ATTACK_DAMAGE) + random.nextInt(15)).toFloat())
        if (flag) {
            entity.deltaMovement += Vec3(0.0, 0.4, 0.0)
        }
        playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0f, 1.0f)
        return flag
    }

    override fun handleEntityEvent(id: Byte) {
        when (id) {
            EntityEvent.STOP_ATTACKING -> {
                repeat(20) {
                    level().addParticle(ParticleTypes.PORTAL, x + random.nextDouble() * 2 - 1, y + random.nextDouble() * 2, z + random.nextDouble() * 2 - 1, 0.0, 0.0, 0.0)
                }
            }
            EntityEvent.TAMING_FAILED -> {
                repeat(20) {
                    level().addParticle(ParticleTypes.PORTAL, x + random.nextDouble() * 1.6 - 0.8, y + random.nextDouble() * 0.8, z + random.nextDouble() * 1.6 - 0.8, 0.0, 0.0, 0.0)
                }
            }
            EntityEvent.TAMING_SUCCEEDED -> {
                repeat(20) {
                    level().addParticle(DustParticleOptions.REDSTONE, x + random.nextDouble() * 2 - 1, y + random.nextDouble() * 1.5, z + random.nextDouble() * 2 - 1, 0.0, 0.0, 0.0)
                }
            }
            else -> super.handleEntityEvent(id)
        }
    }

    override fun getLightLevelDependentMagicValue() = 1.0f
    override fun getAmbientSound() = if (isFriendly) null else TransformationSounds.ENTITY_LILITH_AMBIENT
    override fun getHurtSound(source: DamageSource): SoundEvent = TransformationSounds.ENTITY_LILITH_HURT

    override fun getDeathSound(): SoundEvent = if (isFriendly) {
        TransformationSounds.ENTITY_LILITH_HURT
    } else {
        TransformationSounds.ENTITY_LILITH_DEATH
    }

    override fun getWalkTargetValue(pos: BlockPos, level: LevelReader) = 0f

    override fun die(source: DamageSource) {
        if (source.`is`(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            super.die(source)
            return
        }

        if (level().isClientSide) {
            return
        }

        val cachedRemovalReason = removalReason
        playSound(SoundEvents.ENDERMAN_TELEPORT, 0.5f, randomPitch)
        level().broadcastEntityEvent(this, EntityEvent.STOP_ATTACKING)
        this.health = this.maxHealth
        isFriendly = true
        refreshDimensions()
        target = null
        val iterator = activeEffects.iterator()
        while (iterator.hasNext()) {
            if (WitcheryPotion.isCurable(iterator.next())) {
                iterator.remove()
            }
        }

        var player = summoner

        val attacker = source.entity
        if (attacker is Player && attacker.level() == level() && attacker.isAlive && distanceToSqr(attacker) <= 4096) {
            player = attacker
        }

        if (player == null) {
            val bounds = AABB(
                x - 32,
                y - 16,
                z - 32,
                x + 32,
                y + 16,
                z + 32,
            )

            val players = level().getEntitiesOfClass(Player::class.java, bounds)
            if (players.isNotEmpty()) {
                player = players.minBy { distanceToSqr(it) }
            }
        }

        if (player != null) {
            teleportTo(player.x - 1.0 + random.nextDouble() * 2.0, player.y + 0.05, player.z - 1.0 + random.nextDouble() * 2.0)
            playSound(SoundEvents.ENDERMAN_TELEPORT, 0.5f, randomPitch)
            level().broadcastEntityEvent(this, EntityEvent.STOP_ATTACKING)
            player.sendOverlayMessage(("entity." + WitcheryVampires.MOD_ID + ".lilith.quest.complete").asTranslated.withStyle(ChatFormatting.DARK_PURPLE))
            playSound(TransformationSounds.ENTITY_LILITH_AMBIENT, 0.5f, randomPitch)
        } else {
            remove(cachedRemovalReason ?: RemovalReason.KILLED)
        }
    }

    override fun removeWhenFarAway(distanceToClosestPlayer: Double) = false

    override fun mobInteract(player: Player, hand: InteractionHand): InteractionResult {
        if (level().isClientSide || hand != InteractionHand.MAIN_HAND || !isFriendly) {
            return InteractionResult.FAIL
        }

        val stack = player.getItemInHand(hand)
        playSound(TransformationSounds.ENTITY_LILITH_AMBIENT, 1f, randomPitch)

        if (stack.isEmpty) {
            player.sendOverlayMessage(("entity." + WitcheryVampires.MOD_ID + ".lilith.quest.complete2").asTranslated.withStyle(ChatFormatting.DARK_PURPLE))
            return InteractionResult.sidedSuccess(level().isClientSide)
        }

        val vampireLevel = player.getTraitLevel(VampiresPlayerTraits.vampirism)
        if (stack.item is ItemGlassGoblet) {
            if (vampireLevel != 0) {
                player.sendOverlayMessage(("entity." + WitcheryVampires.MOD_ID + ".lilith.quest.already_vampire").asTranslated.withStyle(ChatFormatting.DARK_PURPLE))
                return InteractionResult.sidedSuccess(level().isClientSide)
            }

            player.sendOverlayMessage(("entity." + WitcheryVampires.MOD_ID + ".lilith.quest.vampire_success").asTranslated.withStyle(ChatFormatting.DARK_PURPLE))
            player.setItemInHand(hand, ItemStack.EMPTY)
            // TODO change this sound event to have proper subtitle
            level().playSound(
                null,
                player.x,
                player.y + player.bbHeight * 0.85,
                player.z,
                TransformationSounds.ENTITY_VAMPIRE_BLOOD_DRINK,
                player.soundSource,
                0.5f,
                randomPitch,
            )
            level().broadcastEntityEvent(this, EntityEvent.TAMING_FAILED)
            level().addFreshEntity(ItemEntity(level(), player.x, player.y, player.z, (stack.item as ItemGlassGoblet).getNewGoblet(stack, this)))
            player.getCapability(BloodContainer.CAPABILITY)?.clear()
        } else if (stack.item === VampireBlocks.garlic.asItem()) {
            if (vampireLevel <= 0) {
                player.sendOverlayMessage(("entity." + WitcheryVampires.MOD_ID + ".lilith.quest.already_human").asTranslated.withStyle(ChatFormatting.DARK_PURPLE))
                return InteractionResult.sidedSuccess(level().isClientSide)
            }

            player.sendOverlayMessage(("entity." + WitcheryVampires.MOD_ID + ".lilith.quest.vampire_cured").asTranslated.withStyle(ChatFormatting.DARK_PURPLE))
            player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY)
            player.resetTrait(VampiresPlayerTraits.vampirism)
            player.playSound(SoundEvents.FIRE_EXTINGUISH, 0.5f, randomPitch)
            level().broadcastEntityEvent(this, EntityEvent.TAMING_SUCCEEDED)

            level().addNewParticles(
                DustParticleOptions.REDSTONE,
                player.x,
                player.y,
                player.z,
                xOffset = 1.0,
                yOffset = 1.5,
            )
        } else if (stack.item === Items.POPPY) {
            if (vampireLevel != 6 || !player.canLevelUp) {
                player.sendOverlayMessage(("entity." + WitcheryVampires.MOD_ID + ".lilith.quest.cannot_fly").asTranslated.withStyle(ChatFormatting.DARK_PURPLE))
                return InteractionResult.sidedSuccess(level().isClientSide)
            }

            player.sendOverlayMessage(("entity." + WitcheryVampires.MOD_ID + ".lilith.quest.can_fly").asTranslated.withStyle(ChatFormatting.DARK_PURPLE))
            player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY)
            player.levelUp(VampiresPlayerTraits.vampirism)
            playSound(SoundEvents.FIRE_EXTINGUISH, 0.5f, randomPitch)
            level().broadcastEntityEvent(this, EntityEvent.TAMING_SUCCEEDED)
        } else {
            val enchants = EnchantmentHelper.selectEnchantment(random, stack, 40, registryAccess().registryOrThrow(Registries.ENCHANTMENT).holders().map { it })
            if (enchants.isEmpty()) {
                player.sendOverlayMessage(("entity." + WitcheryVampires.MOD_ID + ".lilith.quest.complete2").asTranslated.withStyle(ChatFormatting.DARK_PURPLE))
                return InteractionResult.sidedSuccess(level().isClientSide)
            }

            player.sendOverlayMessage(("entity." + WitcheryVampires.MOD_ID + ".lilith.quest.item_enchanted").asTranslated.withStyle(ChatFormatting.DARK_PURPLE))
            for (enchantment in enchants) {
                if (stack.getEnchantmentLevel(enchantment.enchantment) == 0) {
                    stack.enchant(enchantment.enchantment, enchantment.level)
                }
            }

            if (stack.isDamageableItem) {
                stack.damageValue = 0
            }

            player.setItemInHand(hand, stack)
        }

        playSound(SoundEvents.ENDERMAN_TELEPORT, 0.5f, randomPitch)
        level().broadcastEntityEvent(this, EntityEvent.STOP_ATTACKING)
        discard()

        return InteractionResult.sidedSuccess(level().isClientSide)
    }

    override fun performRangedAttack(target: LivingEntity, distanceFactor: Float) {
        if (!level().random.nextBoolean()) {
            return
        }

        swing(InteractionHand.MAIN_HAND)
        val xOffset = target.x - x
        val yOffset = target.boundingBox.minY + target.bbHeight / 2.0f - (y + bbHeight / 2.0f)
        val zOffset = target.z - z
        val distance = Mth.sqrt(distanceFactor) * 0.5f

        if (level().isClientSide) {
            return
        }

        if (level().random.nextInt(3) == 0) {
            val fireballEntity = LargeFireball(level(), this, Vec3(xOffset + random.nextGaussian() * distance, yOffset, zOffset + random.nextGaussian() * distance), 1)
            val vec3 = getViewVector(1.0f)
            fireballEntity.setPos(x + vec3.x, y + bbHeight / 2.0f + 0.5, z + vec3.z)
            if (!level().isClientSide) {
                level().levelEvent(LevelEvent.SOUND_EXTINGUISH_FIRE, blockPosition(), 0)
                level().addFreshEntity(fireballEntity)
            }
        } else {
            SPELLS.getRandom(random).getOrNull()?.data?.let {
                level().levelEvent(LevelEvent.SOUND_EXTINGUISH_FIRE, blockPosition(), 0)
                val effect = EntitySpellEffect(
                    level(),
                    this,
                    Vec3(xOffset + random.nextGaussian() * distance, yOffset, zOffset + random.nextGaussian() * distance),
                    it,
                    1,
                )

                effect.setPos(x, y + bbHeight / 2.0f, z)
                level().addFreshEntity(effect)
            }
        }
    }

    override fun getJumpPower(): Float {
        if (!isFriendly) {
            return super.getJumpPower() * 2f
        }

        return super.getJumpPower()
    }

    companion object {
        private val SPELLS = SimpleWeightedRandomList.builder<ProjectileSpellEffect>()
            .add(WitcherySpellEffects.rot, 1)
            .add(WitcherySpellEffects.repel, 5)
            .add(WitcherySpellEffects.hinder, 1)
            .add(WitcherySpellEffects.cloy, 1)
            .add(WitcherySpellEffects.reel, 5)
            .build()

        private val FRIENDLY = SynchedEntityData.defineId(EntityLilith::class.java, EntityDataSerializers.BOOLEAN)
        private val SUMMONER = SynchedEntityData.defineId(EntityLilith::class.java, EntityDataSerializers.OPTIONAL_UUID)

        private val HUMAN_SIZE = EntityDimensions.fixed(0.8f, 2.5f)
    }
}
