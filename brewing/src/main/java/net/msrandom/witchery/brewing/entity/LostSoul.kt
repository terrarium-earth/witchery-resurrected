package net.msrandom.witchery.brewing.entity

import net.msrandom.witchery.brewing.WitcheryBrewing
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.HolderSet
import net.minecraft.core.RegistryCodecs
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.resources.RegistryFileCodec
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.Mth
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.control.FlyingMoveControl
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation
import net.minecraft.world.entity.ai.navigation.PathNavigation
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.entity.ColoredSpiritEntity
import net.msrandom.witchery.entity.ai.FlyingRandomStrollGoal
import net.msrandom.witchery.init.WitcheryParticles.naturePower
import net.msrandom.witchery.particle.NaturePowerParticleOptions
import net.msrandom.witchery.util.asRadians
import net.msrandom.witchery.util.capAround
import kotlin.jvm.optionals.getOrNull

class LostSoul(type: EntityType<LostSoul>, world: Level) : Monster(type, world), ColoredSpiritEntity, VariantHolder<Holder<LostSoul.Type>> {
    private var lifetime = -1

    override val color: Int
        get() = variant.value().color

    init {
        moveControl = FlyingMoveControl(this, 10, true)
        getNavigation().setCanFloat(true)
    }

    override fun registerGoals() {
        super.registerGoals()
        this.goalSelector.addGoal(0, MeleeAttackGoal(this, 1.0, true))
        this.goalSelector.addGoal(1, FlyingRandomStrollGoal(this, 0.5))
        this.goalSelector.addGoal(2, LookAtPlayerGoal(this, Player::class.java, 10.0f, 0.2f))
        this.targetSelector.addGoal(0, NearestAttackableTargetGoal(this, Player::class.java, 0, true, false, null))
    }

    override fun removeWhenFarAway(distanceToClosestPlayer: Double): Boolean {
        return true
    }

    override fun createNavigation(world: Level): PathNavigation {
        return FlyingPathNavigation(this, world)
    }

    fun setLifetime(lifetime: Int) {
        this.lifetime = lifetime
    }

    override fun getWalkTargetValue(pos: BlockPos, level: LevelReader) = 0f

    override fun addAdditionalSaveData(tag: CompoundTag) {
        super.addAdditionalSaveData(tag)
        tag.putString("Type", variant.key!!.location().toString())
        tag.putInt("Lifetime", this.lifetime)
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        super.readAdditionalSaveData(tag)

        if (tag.contains("Type")) {
            val lookup = registryAccess().asGetterLookup().lookupOrThrow(Type.REGISTRY)

            ResourceLocation
                .tryParse(tag.getString("Type"))
                ?.let { ResourceKey.create(Type.REGISTRY, it) }
                ?.let { lookup.get(it).getOrNull() }
                ?.let {
                    variant = it
                }
        }

        this.lifetime = tag.getInt("Lifetime")
    }

    override fun makeStuckInBlock(state: BlockState, motionMultiplier: Vec3) {
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)

        val registry = registryAccess().registryOrThrow(Type.REGISTRY)
        val defaultType = registry.getHolder(Type.PHYSICAL_SOUL_TYPE).or(registry::getAny).orElseThrow()

        builder.define(TYPE, defaultType)
    }

    override fun finalizeSpawn(
        level: ServerLevelAccessor,
        difficulty: DifficultyInstance,
        spawnType: MobSpawnType,
        spawnGroupData: SpawnGroupData?
    ): SpawnGroupData? {
        variant = registryAccess()
            .registryOrThrow(Type.REGISTRY)
            .getRandom(random)
            .orElseThrow()

        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData)
    }

    override fun getVariant(): Holder<Type> = entityData.get(TYPE)
    override fun setVariant(variant: Holder<Type>) = entityData.set(TYPE, variant)

    override fun doHurtTarget(entity: Entity): Boolean {
        var damage = this.getAttributeValue(Attributes.ATTACK_DAMAGE).toFloat()
        var source: DamageSource? = null

        if (this.level().random.nextInt(4) == 0) {
            source = DamageSource(variant.value().damageType, this)
        }

        if (source == null) {
            // TODO should this use the PHYSICAL_SOUL_TYPE damage type instead of presuming what it would be?
            source = damageSources().mobAttack(this)
        }

        if (this.level() is ServerLevel) {
            damage = EnchantmentHelper.modifyDamage(level() as ServerLevel, this.weaponItem, entity, source, damage)
        }

        val wasHurt = entity.hurt(source, damage)
        if (wasHurt) {
            val knockback = this.getKnockback(entity, source)

            if (knockback > 0.0f && entity is LivingEntity) {
                entity.knockback(
                    knockback * 0.5,
                    Mth.sin(yRot.asRadians()).toDouble(),
                    (-Mth.cos(yRot.asRadians())).toDouble(),
                )

                this.deltaMovement = deltaMovement.multiply(0.6, 1.0, 0.6)
            }

            if (this.level() is ServerLevel) {
                EnchantmentHelper.doPostAttackEffects(level() as ServerLevel, entity, source)
            }

            this.setLastHurtMob(entity)
            this.playAttackSound()
        }

        return wasHurt
    }

    override fun isInvulnerableTo(source: DamageSource) =
        super.isInvulnerableTo(source) || !variant.value().hurtsBy.contains(source.typeHolder())

    override fun hurt(source: DamageSource, damage: Float) = super.hurt(source, damage.capAround(15.0))

    override fun customServerAiStep() {
        super.customServerAiStep()
        if (!this.level().isClientSide && this.lifetime != -1 && --this.lifetime <= 0) {
            this.discard()
        }
    }

    override fun handleEntityEvent(id: Byte) {
        if (id == EntityEvent.STOP_ATTACKING) {
            repeat(20) {
                level().addParticle(
                    ParticleTypes.POOF,
                    this.x + random.nextDouble() * 2 - 1,
                    this.y + random.nextDouble(),
                    this.z + random.nextDouble() * 2 - 1,
                    0.0,
                    0.0,
                    0.0
                )
            }
        } else {
            super.handleEntityEvent(id)
        }
    }

    override fun causeFallDamage(fallDistance: Float, multiplier: Float, source: DamageSource) = false
    override fun checkFallDamage(y: Double, onGround: Boolean, state: BlockState, pos: BlockPos) {}
    override fun decreaseAirSupply(air: Int) = air

    override fun tick() {
        super.tick()
        if (this.level().isClientSide) {
            addParticle()
        }
    }

    private fun addParticle() {
        level().addParticle(
            NaturePowerParticleOptions(naturePower, color, 10, -0.1f),
            this.x + (this.random.nextDouble() - 0.5) * this.bbWidth,
            this.y + this.random.nextDouble() * 0.2 + 0.1,
            this.z + (this.random.nextDouble() - 0.5) * this.bbWidth,
            0.0, 0.0, 0.0,
        )
    }

    override fun getAmbientSoundInterval() = super.getAmbientSoundInterval() * 2
    override fun getAmbientSound() = null
    override fun getHurtSound(damageSource: DamageSource) = null
    override fun getDeathSound() = null

    public override fun mobInteract(player: Player, hand: InteractionHand): InteractionResult {
        return InteractionResult.PASS
    }

    companion object {
        private val TYPE = SynchedEntityData.defineId(LostSoul::class.java, WitcheryBrewing.lostSoulType)
    }

    data class Type(
        val damageType: Holder<DamageType>,
        val hurtsBy: HolderSet<DamageType>,
        val color: Int,
    ) {
        companion object {
            @JvmField
            val DIRECT_CODEC: Codec<Type> = RecordCodecBuilder.create {
                it.group(
                    RegistryFileCodec.create(Registries.DAMAGE_TYPE, DamageType.DIRECT_CODEC).fieldOf("hurts_as").forGetter(Type::damageType),
                    RegistryCodecs.homogeneousList(Registries.DAMAGE_TYPE).fieldOf("hurts_by").forGetter(Type::hurtsBy),
                    ExtraCodecs.ARGB_COLOR_CODEC.fieldOf("color").forGetter(Type::color),
                ).apply(it, ::Type)
            }

            @JvmField
            val REGISTRY = WitcheryBrewing.REGISTRIES.syncedData(WitcheryBrewing.identifier("lost_soul_type"), DIRECT_CODEC, DIRECT_CODEC)

            @JvmField
            val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, Holder<Type>> = ByteBufCodecs.holderRegistry(REGISTRY)

            @JvmField
            val PHYSICAL_SOUL_TYPE: ResourceKey<Type> = ResourceKey.create(REGISTRY, WitcheryBrewing.identifier("physical"))
        }
    }
}
