package net.msrandom.witchery.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.particles.BlockParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.tags.DamageTypeTags
import net.minecraft.util.Mth
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.goal.*
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.AxeItem
import net.minecraft.world.item.BoneMealItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.block.wood.WitcheryWoodType
import net.msrandom.witchery.init.WitcheryEntities.ent
import net.msrandom.witchery.init.WitcheryWoodTypes
import net.msrandom.witchery.util.capAround
import net.msrandom.witchery.util.getPlayer
import java.util.*
import kotlin.jvm.optionals.getOrNull

class EntityEnt(type: EntityType<out EntityEnt>, world: Level) : Monster(type, world) {
    val ownerUUID: UUID?
        get() = entityData.get(OWNER).getOrNull()

    var owner: Player? = null
        get() {
            if (field == null) {
                field = level().getPlayer(ownerUUID)
            }
            return field
        }
        private set

    private val woodTypeOrNull: WitcheryWoodType?
        get() = WitcheryWoodType.ID_MAPPER.byId(entityData.get(WOOD_TYPE_ID))

    val woodType: WitcheryWoodType
        get() = woodTypeOrNull ?: WitcheryWoodTypes.HAWTHORN

    var isScreaming: Boolean
        get() = entityData.get(SCREAMING)
        set(value) {
            entityData.set(SCREAMING, value)
        }

    private val woodTypeKey
        get() = WitcheryWoodType.ID_MAPPER.byId(entityData.get(WOOD_TYPE_ID))?.let(WitcheryWoodType.KEY_MAPPER.inverse()::get)

    init {
        goalSelector.addGoal(1, FloatGoal(this))
        goalSelector.addGoal(2, MeleeAttackGoal(this, 1.0, true))
        goalSelector.addGoal(3, MoveTowardsTargetGoal(this, 0.9, 32.0f))
        goalSelector.addGoal(4, object : WaterAvoidingRandomStrollGoal(this, 0.6) {
            override fun canUse(): Boolean {
                return isScreaming && super.canUse()
            }
        })
        goalSelector.addGoal(5, LookAtPlayerGoal(this, Player::class.java, 6.0f))
        goalSelector.addGoal(6, RandomLookAroundGoal(this))
        targetSelector.addGoal(1, HurtByTargetGoal(this))
        targetSelector.addGoal(2, NearestAttackableTargetGoal(this, Player::class.java, 0, false, true, null))
        xpReward = 25
    }

    constructor(world: Level, woodType: WitcheryWoodType) : this(ent, world) {
        entityData.set(WOOD_TYPE_ID, WitcheryWoodType.ID_MAPPER.getId(woodType))
    }

    override fun getBoundingBoxForCulling(): AABB {
        return super.getBoundingBoxForCulling().inflate(2.0, 0.0, 2.0).expandTowards(0.0, 5.0, 0.0)
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(OWNER, Optional.empty())
        builder.define(SCREAMING, false)
        builder.define(WOOD_TYPE_ID, -1)
    }

    override fun customServerAiStep() {
        super.customServerAiStep()
        if (!level().isClientSide && this.isAlive) {
            isScreaming = target != null
        }
    }

    override fun decreaseAirSupply(air: Int): Int {
        return air
    }

    override fun finalizeSpawn(
        level: ServerLevelAccessor,
        difficulty: DifficultyInstance,
        spawnType: MobSpawnType,
        spawnGroupData: SpawnGroupData?
    ): SpawnGroupData? {
        val data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData)
        if (woodTypeOrNull == null) {
            val woodTypes = WitcheryWoodType.ID_MAPPER.toList()

            entityData.set(
                WOOD_TYPE_ID,
                WitcheryWoodType.ID_MAPPER.getId(woodTypes[random.nextInt(woodTypes.size)]),
            )
        }
        return data
    }

    override fun canSpawnSprintParticle(): Boolean {
        return isScreaming
    }

    override fun aiStep() {
        super.aiStep()
        if (!this.level().isClientSide && this.level().random.nextInt(300) == 0) {
            BoneMealItem.growCrop(ItemStack(Items.BONE_MEAL), this.level(), blockPosition().below())
        }
        if (isScreaming && deltaMovement.x * deltaMovement.x + deltaMovement.z * deltaMovement.z > 2.500000277905201E-7 && random.nextInt(
                5
            ) == 0
        ) {
            val i = Mth.floor(this.x)
            val j = Mth.floor(this.y - 0.2)
            val k = Mth.floor(this.z)
            val l = this.level().getBlockState(BlockPos(i, j, k))
            if (!l.isAir) {
                this.level().addParticle(
                    BlockParticleOption(ParticleTypes.BLOCK, l),
                    this.x + (random.nextFloat() - 0.5) * this.bbWidth,
                    this.boundingBox.minY + 0.1,
                    this.z + (random.nextFloat() - 0.5) * this.bbWidth,
                    4.0 * (random.nextFloat() - 0.5),
                    0.5,
                    (random.nextFloat() - 0.5) * 4.0
                )
            }
        }
    }

    override fun addAdditionalSaveData(tag: CompoundTag) {
        super.addAdditionalSaveData(tag)

        if (woodTypeKey != null) {
            tag.putString("WoodType", woodTypeKey.toString())
        }

        val ownerUUID = ownerUUID
        if (ownerUUID != null) {
            tag.putUUID("Owner", ownerUUID)
        }
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        super.readAdditionalSaveData(tag)

        if (tag.contains("WoodType")) {
            entityData.set(
                WOOD_TYPE_ID,
                WitcheryWoodType.ID_MAPPER.getId(WitcheryWoodType.KEY_MAPPER[ResourceLocation.parse(tag.getString("WoodType"))]!!)
            )
        }

        if (tag.contains("Owner")) {
            setOwnerUUID(tag.getUUID("Owner"))
        }
    }

    fun setOwnerUUID(owner: UUID?) {
        setPersistenceRequired()
        entityData.set(OWNER, Optional.ofNullable(owner))
    }

    override fun doHurtTarget(entity: Entity): Boolean {
        val flag = super.doHurtTarget(entity)
        if (flag) {
            setDeltaMovement(deltaMovement.x, deltaMovement.y + 0.4, deltaMovement.z)
        }
        playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0f, 1.0f)
        return flag
    }

    override fun hurt(source: DamageSource, amount: Float): Boolean {
        if (source.`is`(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount)
        }

        var amount = amount
        val entity = source.entity
        // TODO This is applied via attribute, but we need to make sure the axe triple damage is applied nonetheless
        amount = amount.capAround(15.0)
        // TODO Damage type tag
        if (entity is LivingEntity && (source.`is`(DamageTypes.MOB_ATTACK) || source.`is`(DamageTypes.PLAYER_ATTACK)) && !entity.mainHandItem.isEmpty && entity.mainHandItem.item is AxeItem) {
            amount *= 3.0f
        }
        return super.hurt(source, amount)
    }

    override fun getLightLevelDependentMagicValue(): Float {
        return 1.0f
    }

    override fun getAmbientSound(): SoundEvent? {
        return null
    }

    override fun getHurtSound(damageSource: DamageSource): SoundEvent? {
        return SoundEvents.ZOMBIE_HORSE_HURT
    }

    override fun getDeathSound(): SoundEvent? {
        return SoundEvents.ZOMBIE_HORSE_DEATH
    }

    override fun playStepSound(pos: BlockPos?, state: BlockState) {
        if (isScreaming) {
            playSound(SoundEvents.IRON_GOLEM_STEP, 1.0f, 1.0f)
        }
    }

    override fun removeWhenFarAway(distance: Double): Boolean {
        return true
    }

    override fun getWalkTargetValue(pos: BlockPos, level: LevelReader) = 0f

    override fun getCurrentSwingDuration() = super.getCurrentSwingDuration() + 4

    override fun getDefaultLootTable(): ResourceKey<LootTable> =
        woodTypeKey?.let(::lootTable) ?: super.defaultLootTable

    override fun canBeCollidedWith(): Boolean {
        return this.isAlive && !this.isScreaming
    }

    override fun push(entity: Entity) {
        if (this.isScreaming) {
            super.push(entity)
        }
    }

    companion object {
        private val OWNER = SynchedEntityData.defineId(EntityEnt::class.java, EntityDataSerializers.OPTIONAL_UUID)
        private val SCREAMING = SynchedEntityData.defineId(EntityEnt::class.java, EntityDataSerializers.BOOLEAN)
        private val WOOD_TYPE_ID = SynchedEntityData.defineId(EntityEnt::class.java, EntityDataSerializers.INT)

        fun lootTable(woodTypeKey: ResourceLocation): ResourceKey<LootTable> = ResourceKey.create(
            Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(woodTypeKey.namespace, "entities/${woodTypeKey.path}_ent"),
        )
    }
}
