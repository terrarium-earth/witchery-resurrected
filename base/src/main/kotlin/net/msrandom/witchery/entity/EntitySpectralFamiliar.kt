package net.msrandom.witchery.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.TagKey
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.goal.*
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.entity.ai.SpectralFamiliarFindTargetGoal
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.util.randomPitch
import net.neoforged.neoforge.common.Tags
import kotlin.math.max

class EntitySpectralFamiliar(type: EntityType<out EntitySpectralFamiliar?>, world: Level) : TamableAnimal(type, world) {
    var targetItem: Item? = null
        private set(item) {
            field = item
            entityData.set(HAS_TARGET, item != null)
        }

    val hasTarget by HAS_TARGET

    private var searches = 0

    init {
        this.goalSelector.addGoal(1, SpectralFamiliarFindTargetGoal(this, 1.33))
        this.goalSelector.addGoal(2, FloatGoal(this))
        this.goalSelector.addGoal(2, TamableAnimalPanicGoal(1.5))
        this.goalSelector.addGoal(3, SitWhenOrderedToGoal(this))
        this.goalSelector.addGoal(4, FollowOwnerGoal(this, 1.0, 10.0f, 5.0f))
        this.goalSelector.addGoal(5, LeapAtTargetGoal(this, 0.3f))
        this.goalSelector.addGoal(6, OcelotAttackGoal(this))
        this.goalSelector.addGoal(7, BreedGoal(this, 0.8))
        this.goalSelector.addGoal(8, WaterAvoidingRandomStrollGoal(this, 0.8, 1.0000001E-5f))
        this.goalSelector.addGoal(9, LookAtPlayerGoal(this, Player::class.java, 10.0f))
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(HAS_TARGET, false)
    }

    override fun addAdditionalSaveData(tag: CompoundTag) {
        super.addAdditionalSaveData(tag)
        val targetItem = this.targetItem
        if (targetItem != null) {
            tag.putString("Target", targetItem.builtInRegistryHolder().key().location().toString())
        }
        tag.putInt("Searches", this.searches)
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        super.readAdditionalSaveData(tag)

        if (tag.contains("Target")) {
            targetItem = ResourceLocation
                .tryParse(tag.getString("Target"))
                ?.let { BuiltInRegistries.ITEM.get(it) }
        } else {
            this.targetItem = null
        }

        this.searches = tag.getInt("Searches")
    }

    override fun doHurtTarget(target: Entity): Boolean {
        return target.hurt(level().damageSources().mobAttack(this), 0.5f)
    }

    override fun mobInteract(player: Player, hand: InteractionHand): InteractionResult {
        if (!isOwnedBy(player)) {
            return InteractionResult.PASS
        }

        if (level().isClientSide) {
            return InteractionResult.SUCCESS
        }

        val stack = player.mainHandItem
        if (stack.isEmpty || !TARGETS.containsKey(stack.item)) {
            isOrderedToSit = !isOrderedToSit
            return InteractionResult.CONSUME
        }

        this.targetItem = stack.item
        ++this.searches
        stack.consume(1, player)
        val disappearProbabilities = doubleArrayOf(0.0, 0.6, 0.75, 0.85, 0.95)
        val chance = this.random.nextDouble()
        if (this.searches > 5 || (this.searches > 1 && chance < disappearProbabilities[max(this.searches - 1, 1)])) {
            this.playSound(SoundEvents.ENDERMAN_TELEPORT, 0.5f, this.randomPitch)
            this.level().broadcastEntityEvent(this, EntityEvent.STOP_ATTACKING)
            this.discard()
        } else {
            player.level().playSound(
                null,
                player.blockPosition(),
                SoundEvents.EXPERIENCE_ORB_PICKUP,
                soundSource,
                0.5f,
                this.randomPitch,
            )
        }

        return InteractionResult.CONSUME
    }

    override fun handleEntityEvent(id: Byte) {
        if (id != EntityEvent.STOP_ATTACKING) {
            super.handleEntityEvent(id)
            return
        }

        for (i in 0..19) {
            level().addParticle(
                ParticleTypes.PORTAL,
                getX() + random.nextDouble() * 2 - 1,
                getY() + random.nextDouble(),
                getZ() + random.nextDouble() * 2 - 1,
                0.0,
                0.0,
                0.0
            )
        }
    }

    fun isValidTarget(block: BlockState): Boolean {
        val target = TARGETS[this.targetItem]
        return target != null && block.`is`(target)
    }

    fun clearItemToFind() {
        this.targetItem = null
    }

    override fun getAmbientSound(): SoundEvent? {
        return SoundEvents.PIG_AMBIENT
    }

    override fun getHurtSound(damageSource: DamageSource): SoundEvent? {
        return SoundEvents.PIG_AMBIENT
    }

    override fun getDeathSound(): SoundEvent? {
        return SoundEvents.PIG_DEATH
    }

    override fun playStepSound(pos: BlockPos, state: BlockState) {
        this.playSound(SoundEvents.PIG_STEP, 0.15f, 1.0f)
    }

    override fun getSoundVolume(): Float {
        return 0.4f
    }

    override fun isFood(stack: ItemStack): Boolean {
        return false
    }

    override fun canMate(other: Animal): Boolean {
        return false
    }

    override fun getBreedOffspring(level: ServerLevel, otherParent: AgeableMob): AgeableMob? {
        return null
    }

    private class OreTarget(private val tag: TagKey<Block>) {
        fun isValid(block: BlockState) = block.`is`(tag)
    }

    companion object {
        private val HAS_TARGET: EntityDataAccessor<Boolean> = SynchedEntityData.defineId(EntitySpectralFamiliar::class.java, EntityDataSerializers.BOOLEAN)
        private val TARGETS = hashMapOf<Item, TagKey<Block>>()

        init {
            TARGETS[Items.DIAMOND] = Tags.Blocks.ORES_DIAMOND
            TARGETS[Items.EMERALD] = Tags.Blocks.ORES_EMERALD

            TARGETS[Items.RAW_GOLD] = Tags.Blocks.ORES_GOLD
            TARGETS[Items.GOLD_INGOT] = Tags.Blocks.ORES_GOLD
            TARGETS[Items.RAW_IRON] = Tags.Blocks.ORES_IRON
            TARGETS[Items.IRON_INGOT] = Tags.Blocks.ORES_IRON
            TARGETS[Items.RAW_COPPER] = Tags.Blocks.ORES_COPPER
            TARGETS[Items.COPPER_INGOT] = Tags.Blocks.ORES_COPPER
            TARGETS[Items.REDSTONE] = Tags.Blocks.ORES_REDSTONE
            TARGETS[Items.LAPIS_LAZULI] = Tags.Blocks.ORES_LAPIS
            TARGETS[Items.COAL] = Tags.Blocks.ORES_COAL
        }
    }
}
