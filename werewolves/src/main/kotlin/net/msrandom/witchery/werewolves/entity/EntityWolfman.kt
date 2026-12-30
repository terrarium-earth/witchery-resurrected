package net.msrandom.witchery.werewolves.entity

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import com.google.common.base.Predicates
import com.mojang.serialization.Codec
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.tags.DamageTypeTags
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.goal.*
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation
import net.minecraft.world.entity.animal.WolfVariant
import net.minecraft.world.entity.animal.WolfVariants
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.npc.VillagerData
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.SwordItem
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.LevelEvent
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.tags.WitcheryTags
import net.msrandom.witchery.tags.hasCreatureTrait
import net.msrandom.witchery.util.capAround
import net.msrandom.witchery.util.isFullMoon
import net.msrandom.witchery.werewolves.VillagerWerewolfState
import net.msrandom.witchery.werewolves.client.TransformationSounds.ENTITY_WEREWOLF_AMBIENT
import net.msrandom.witchery.werewolves.client.TransformationSounds.ENTITY_WEREWOLF_DEATH
import net.msrandom.witchery.werewolves.client.TransformationSounds.ENTITY_WEREWOLF_HOWL
import net.msrandom.witchery.werewolves.client.TransformationSounds.ENTITY_WEREWOLF_HURT
import net.msrandom.witchery.werewolves.extensions.WerewolvesDataExtensions
import net.msrandom.witchery.werewolves.item.SilverTier
import net.msrandom.witchery.werewolves.traits.defaultWolfVariant
import net.neoforged.neoforge.registries.datamaps.DataMapType
import java.util.function.BooleanSupplier
import kotlin.jvm.optionals.getOrNull

// TODO (datagen) Loot table
class EntityWolfman(type: EntityType<EntityWolfman>, world: Level) : Monster(type, world), VariantHolder<Holder<WolfVariant>> {
    var isSitting: Boolean = false

    var villagerData: VillagerData? = null
    var isInfectious: Boolean = false
        private set

    init {
        (this.getNavigation() as GroundPathNavigation).setCanOpenDoors(true)

        // TODO (hunters)
        // this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, EntityWitchHunter.class, true));
        this.xpReward = 20
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)

        builder.define(VARIANT, registryAccess().defaultWolfVariant)
    }

    override fun registerGoals() {
        this.goalSelector.addGoal(0, FloatGoal(this))
        this.goalSelector.addGoal(1, BreakDoorGoal(this, Predicates.alwaysTrue()))
        this.goalSelector.addGoal(2, MeleeAttackGoal(this, 0.8, false))
        this.goalSelector.addGoal(5, WaterAvoidingRandomStrollGoal(this, 1.0))
        this.goalSelector.addGoal(5, MoveTowardsRestrictionGoal(this, 1.0))
        this.goalSelector.addGoal(6, MoveThroughVillageGoal(this, 1.0, false, 4, BooleanSupplier { true }))
        this.goalSelector.addGoal(7, RandomStrollGoal(this, 1.0))
        this.goalSelector.addGoal(8, LookAtPlayerGoal(this, Player::class.java, 8.0f))
        this.goalSelector.addGoal(8, RandomLookAroundGoal(this))

        this.targetSelector.addGoal(1, HurtByTargetGoal(this).setAlertOthers())

        this.targetSelector.addGoal(
            2, NearestAttackableTargetGoal(this, Player::class.java, 0, true, false) { target ->
                !target.hasCreatureTrait(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE)
            }
        )

        this.targetSelector.addGoal(
            2,
            NearestAttackableTargetGoal(this, Villager::class.java, 0, false, false, null)
        )
    }

    override fun getArmorValue(): Int {
        var i = super.getArmorValue() + 10
        if (i > 20) {
            i = 20
        }
        return i
    }

    override fun aiStep() {
        if (this.level().isClientSide) {
            super.aiStep()
            return
        }

        if (this.villagerData != null && this.tickCount % 100 == 3 && !level().isFullMoon && !this.hasEffect(WitcheryWerewolves.WOLFSBANE)) {
            val entity = EntityType.VILLAGER.create(level())

            val state = if (this.isInfectious) {
                VillagerWerewolfState.Infectious
            } else {
                VillagerWerewolfState.Infected
            }

            WerewolvesDataExtensions.WEREWOLF_STATE.set(entity!!, state)
            entity.setVillagerData(villagerData)
            setProperties(entity, this)
        }

        super.aiStep()
    }

    override fun canBeAffected(effectInstance: MobEffectInstance): Boolean {
        return !effectInstance.`is`(MobEffects.POISON) && super.canBeAffected(effectInstance)
    }

    override fun hurt(source: DamageSource, damage: Float): Boolean {
        if (source.`is`(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, damage)
        }

        if (isSilverDamage(source)) {
            return super.hurt(source, (damage * 1.5f).capAround(15.0))
        }

        return super.hurt(source, damage.capAround(1.0))
    }

    override fun getAmbientSoundInterval(): Int {
        return super.getAmbientSoundInterval() * 4
    }

    override fun getAmbientSound(): SoundEvent {
        return if (random.nextInt(20) == 0) {
            ENTITY_WEREWOLF_HOWL
        } else {
            ENTITY_WEREWOLF_AMBIENT
        }
    }

    override fun getHurtSound(damageSource: DamageSource): SoundEvent = ENTITY_WEREWOLF_HURT

    override fun getDeathSound(): SoundEvent = ENTITY_WEREWOLF_DEATH

    override fun addAdditionalSaveData(tag: CompoundTag) {
        super.addAdditionalSaveData(tag)

        getVariant().unwrapKey().ifPresent { key ->
            tag.putString("variant", key.location().toString())
        }

        if (villagerData != null) {
            tag.put(
                "VillagerData",
                VillagerData.CODEC.encodeStart(NbtOps.INSTANCE, villagerData).getOrThrow(),
            )
        }

        tag.putBoolean("Infectious", this.isInfectious)
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        super.readAdditionalSaveData(tag)

        ResourceLocation.tryParse(tag.getString("variant"))
            ?.let { ResourceKey.create(Registries.WOLF_VARIANT, it) }
            ?.let {
                registryAccess()
                    .registryOrThrow(it.registryKey())
                    .getHolder(it)
                    .getOrNull()
            }
            ?.let {
                variant = it
            }

        if (tag.contains("VillagerData")) {
            this.villagerData =
                VillagerData.CODEC.parse(NbtOps.INSTANCE, tag.getCompound("VillagerData")).getOrThrow()
        }

        this.isInfectious = tag.getBoolean("Infectious")
    }

    override fun finalizeSpawn(
        level: ServerLevelAccessor,
        difficulty: DifficultyInstance,
        spawnType: MobSpawnType,
        spawnGroupData: SpawnGroupData?
    ): SpawnGroupData? {
        this.variant = WolfVariants.getSpawnVariant(registryAccess(), level.getBiome(blockPosition()))

        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData)
    }

    fun setInfectious() {
        this.isInfectious = true
    }

    override fun removeWhenFarAway(distanceToClosestPlayer: Double): Boolean {
        return false
    }

    override fun setVariant(variant: Holder<WolfVariant>) {
        getEntityData().set(VARIANT, variant)
    }

    override fun getVariant(): Holder<WolfVariant> = getEntityData().get(VARIANT)

    companion object {
        val VARIANT: EntityDataAccessor<Holder<WolfVariant>> = SynchedEntityData.defineId(
            EntityWolfman::class.java,
            EntityDataSerializers.WOLF_VARIANT
        )

        fun convertToCuredVillager(target: Mob?, data: VillagerData?) {
            if (target == null || target.level().isClientSide) {
                return
            }

            val entity = EntityType.VILLAGER.create(target.level())!!

            if (data != null) {
                entity.villagerData = data
            }

            setProperties(entity, target)
        }

        fun setProperties(entity: Mob, original: Mob) {
            entity.copyPosition(original)
            entity.setPersistenceRequired()
            original.discard()
            original.level().addFreshEntity(entity)
            original.level().levelEvent(LevelEvent.SOUND_DRAGON_FIREBALL, original.blockPosition(), 0)
        }

        @JvmStatic
        fun isSilverDamage(source: DamageSource): Boolean {
            if (source.`is`(WitcheryTags.SILVER_DAMAGE)) {
                return true
            }

            if (source.`is`(DamageTypeTags.IS_PROJECTILE) || source.entity == null || source.entity !is LivingEntity) {
                return false
            }

            val item = source.weaponItem?.item ?: return false

            return item is SwordItem && item.tier == SilverTier
        }
    }

    data class WerewolfVariant(
        val wolfmanTexture: ResourceLocation,
    ) {
        val realTexture: ResourceLocation = wolfmanTexture.withPath { "textures/$it.png" }

        companion object {
            @JvmField
            val CODEC: Codec<WerewolfVariant> = ResourceLocation.CODEC
                .fieldOf("wolfman_texture")
                .codec()
                .xmap(::WerewolfVariant, WerewolfVariant::wolfmanTexture)

            @JvmField
            val DATA_MAP: DataMapType<WolfVariant, WerewolfVariant> = DataMapType
                .builder(WitcheryWerewolves.identifier("werewolf_variant"), Registries.WOLF_VARIANT, CODEC)
                .synced(CODEC, false)
                .build()
        }
    }
}
