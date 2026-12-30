package net.msrandom.witchery.entity

import com.mojang.logging.LogUtils
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.BlockParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.util.Mth
import net.minecraft.util.valueproviders.UniformInt
import net.minecraft.world.Difficulty
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.goal.*
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.animal.AbstractGolem
import net.minecraft.world.entity.monster.RangedAttackMob
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.LargeFireball
import net.minecraft.world.item.*
import net.minecraft.world.item.enchantment.EnchantmentInstance
import net.minecraft.world.item.trading.ItemCost
import net.minecraft.world.item.trading.Merchant
import net.minecraft.world.item.trading.MerchantOffer
import net.minecraft.world.item.trading.MerchantOffers
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.LevelEvent
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.entity.ai.DemonTradeWithPlayerGoal
import net.msrandom.witchery.entity.ai.GenericLookAtTradingPlayerGoal
import net.msrandom.witchery.extensions.MobMerchant
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.items.WitcheryBrewItems
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.util.isNewMoon
import java.util.*
import java.util.function.Consumer
import kotlin.math.floor

class EntityDemon(type: EntityType<out EntityDemon>, level: Level) : AbstractGolem(type, level), RangedAttackMob,
    Merchant {
    private var lastTradedPlayer: Player? = null
    private var offerList: MerchantOffers? = null
    private var explosionTime = -1

    private var lastRestockGameTime: Long = 0
    private var restocked = false
    private var lastRestockCheckDayTime: Long = 0

    val isTrading: Boolean
        get() = lastTradedPlayer != null

    init {
        goalSelector.addGoal(1, object : MeleeAttackGoal(this, 1.0, true) {
            val notProtected get(): Boolean {
                val target = target

                return target == null || getCharmHand(target) == null
            }

            override fun canUse() = super.canUse() && notProtected
            override fun canContinueToUse() = super.canContinueToUse() && notProtected
        })

        goalSelector.addGoal(2, RangedAttackGoal(this, 1.0, 20, 60, 15.0f))
        goalSelector.addGoal(3, DemonTradeWithPlayerGoal(this))
        goalSelector.addGoal(4, GenericLookAtTradingPlayerGoal(this))
        goalSelector.addGoal(5, MoveTowardsTargetGoal(this, 0.9, 32.0f))
        goalSelector.addGoal(6, MoveThroughVillageGoal(this, 0.6, true, 4) { false })
        goalSelector.addGoal(7, MoveTowardsRestrictionGoal(this, 1.0))
        goalSelector.addGoal(8, WaterAvoidingRandomStrollGoal(this, 0.6))
        goalSelector.addGoal(9, LookAtPlayerGoal(this, Player::class.java, 6.0f))
        goalSelector.addGoal(10, RandomLookAroundGoal(this))
        targetSelector.addGoal(1, HurtByTargetGoal(this))
        targetSelector.addGoal(2, NearestAttackableTargetGoal(this, Player::class.java, 0, true, false, null))
        targetSelector.addGoal(3, NearestAttackableTargetGoal(this, Villager::class.java, 0, true, false, null))
        xpReward = 10
    }

    private fun getCharmHand(entity: LivingEntity): EquipmentSlot? {
        val mainHandItem = entity.mainHandItem

        if (mainHandItem.`is`(WitcheryGeneralItems.devilTongueCharm)) {
            return EquipmentSlot.MAINHAND
        }

        val offHandItem = entity.offhandItem

        if (offHandItem.`is`(WitcheryGeneralItems.devilTongueCharm)) {
            return EquipmentSlot.OFFHAND
        }

        return null
    }

    override fun getAttackBoundingBox(): AABB = super.getAttackBoundingBox().inflate(2.17, 0.0, 2.17)

    public override fun mobInteract(player: Player, hand: InteractionHand): InteractionResult {
        val stack = player.getItemInHand(hand)
        val flag = !stack.isEmpty && (stack.item is SpawnEggItem || stack.item === Items.NAME_TAG)
        if (!flag && this.isAlive && !isTrading && !this.isBaby) {
            if (!this.level().isClientSide) {
                updateSpecialPrices(player)
                this.tradingPlayer = player
                openTradingScreen(player, displayName, 0)
            }
            // TODO is CONSUME good?
            return InteractionResult.sidedSuccess(level().isClientSide())
        }
        return super.mobInteract(player, hand)
    }

    override fun decreaseAirSupply(air: Int): Int {
        return air
    }

    override fun customServerAiStep() {
        super.customServerAiStep()

        if (level().isNewMoon && level().dayTime >= 12000L && shouldRestock()) {
            restock()
        }
    }

    override fun aiStep() {
        super.aiStep()

        if (level().difficulty == Difficulty.PEACEFUL) {
            target = null
        }

        if (explosionTime == 0) {
            explosionTime = -1
            this.level().explode(this, this.x, this.y, this.z, 3.0f, Level.ExplosionInteraction.MOB)
        } else if (explosionTime > 0) {
            --explosionTime
        }

        if (deltaMovement.x * deltaMovement.x + deltaMovement.z * deltaMovement.z > 0 && random.nextInt(5) == 0) {
            val i = Mth.floor(this.x)
            val j = Mth.floor(this.y - 0.2)
            val k = Mth.floor(this.z)
            val state: BlockState = this.level().getBlockState(BlockPos(i, j, k))
            if (!state.isAir) {
                this.level().addParticle(
                    BlockParticleOption(ParticleTypes.BLOCK, state),
                    this.x + (random.nextFloat() - 0.5) * this.bbWidth,
                    this.boundingBox.minY + 0.1,
                    this.z + (random.nextFloat() - 0.5) * this.bbWidth,
                    4.0 * (random.nextFloat() - 0.5),
                    0.5,
                    (random.nextFloat() - 0.5) * 4.0,
                )
            }
        }
    }

    override fun addAdditionalSaveData(tag: CompoundTag) {
        super.addAdditionalSaveData(tag)

        offerList?.let {
            tag.put(
                "Offers",
                MerchantOffers.CODEC.encodeStart(this.registryAccess().createSerializationContext(NbtOps.INSTANCE), it)
                    .getOrThrow()
            )
        }


        tag.putLong("LastRestock", this.lastRestockGameTime)
        tag.putBoolean("Restocked", this.restocked)
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        super.readAdditionalSaveData(tag)

        if (tag.contains("Offers")) {
            MerchantOffers.CODEC
                .parse(
                    registryAccess().createSerializationContext(NbtOps.INSTANCE),
                    tag.get("Offers")
                )
                .resultOrPartial { LOGGER.warn("Failed to load offers: $it") }
                .ifPresent(Consumer { this.offerList = it })
        }

        this.lastRestockGameTime = tag.getLong("LastRestock")
        this.restocked = tag.getBoolean("Restocked")
    }

    override fun doHurtTarget(entity: Entity): Boolean {
        val flag = entity.hurt(damageSources().mobAttack(this), (random.nextInt(15) + 7).toFloat())
        if (flag) {
            entity.setDeltaMovement(entity.deltaMovement.x, entity.deltaMovement.y + 0.4, entity.deltaMovement.z)
        }
        playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0f, 1.0f)
        return flag
    }

    override fun getCurrentSwingDuration() = super.getCurrentSwingDuration() + 4

    override fun getLightLevelDependentMagicValue() = 1.0f
    override fun getAmbientSound(): SoundEvent? = SoundEvents.BLAZE_AMBIENT
    override fun getHurtSound(damageSource: DamageSource): SoundEvent? = SoundEvents.WITHER_HURT

    override fun getDeathSound(): SoundEvent? = SoundEvents.WITHER_DEATH

    override fun playStepSound(pos: BlockPos, block: BlockState) {
        playSound(SoundEvents.IRON_GOLEM_STEP, 1.0f, 1.0f)
    }

    override fun causeFallDamage(fallDistance: Float, multiplier: Float, source: DamageSource) = false
    override fun getAmbientSoundInterval() = 120

    override fun removeWhenFarAway(distance: Double) = true

    override fun performRangedAttack(targetEntity: LivingEntity, attackStrength: Float) {
        if (getCharmHand(targetEntity) == null || this.level().random.nextDouble() < 0.05) {
            val targetOffsetX = targetEntity.x - this.x
            val targetOffsetY: Double =
                targetEntity.boundingBox.minY + targetEntity.bbHeight / 2.0f - (this.y + this.bbHeight / 2.0f)
            val targetOffsetZ = targetEntity.z - this.z
            val spread = Mth.sqrt(attackStrength) * 0.5f

            val fireballEntity = LargeFireball(
                this.level(),
                this,
                Vec3(targetOffsetX + random.nextGaussian() * spread, targetOffsetY, targetOffsetZ + random.nextGaussian() * spread),
                1,
            )

            val spawnOffset = 1.0
            val vec3 = getViewVector(1.0f)
            fireballEntity.setPosRaw(x + vec3.x * spawnOffset, y + this.bbHeight / 2.0f + 0.5, z + vec3.z * spawnOffset)

            if (!this.level().isClientSide) {
                this.level().levelEvent(LevelEvent.SOUND_EXTINGUISH_FIRE, blockPosition(), 0)
                this.level().addFreshEntity(fireballEntity)
            }
        }
    }

    override fun finalizeSpawn(
        level: ServerLevelAccessor,
        difficulty: DifficultyInstance,
        spawnType: MobSpawnType,
        spawnGroupData: SpawnGroupData?
    ): SpawnGroupData? {
        addEffect(MobEffectInstance(MobEffects.JUMP, MobEffectInstance.INFINITE_DURATION, 4, false, false))
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData)
    }

    override fun getTradingPlayer() = lastTradedPlayer

    override fun setTradingPlayer(player: Player?) {
        val wasTrading = lastTradedPlayer != null
        lastTradedPlayer = player

        if (wasTrading && player == null && !this.level().isClientSide()) {
            for (offer in this.getOffers()) {
                offer.resetSpecialPriceDiff()
            }
        }
    }

    override fun notifyTrade(offer: MerchantOffer) {
        offer.increaseUses()

        val itemToBuy = offer.result.item
        if (!this.level().isClientSide && (itemToBuy === Items.MAGMA_CREAM || itemToBuy === Items.BLAZE_ROD)) {
            playSound(SoundEvents.WITHER_SHOOT, this.soundVolume, this.voicePitch)
            explosionTime = 50
        } else {
            playSound(SoundEvents.PLAYER_BREATH, soundVolume, voicePitch)
        }

        val player = this.tradingPlayer ?: return

        val charmHand = getCharmHand(player)

        if (charmHand != null) {
            player.getItemBySlot(charmHand).hurtAndBreak(5, player, charmHand)
        }
    }

    override fun notifyTradeUpdated(stack: ItemStack) {
        if (!this.level().isClientSide && this.ambientSoundTime > -this.ambientSoundInterval + 20) {
            this.ambientSoundTime = -this.ambientSoundInterval
            this.makeSound(this.getTradeUpdatedSound(!stack.isEmpty))
        }
    }

    override fun isClientSide() = level().isClientSide

    override fun getVillagerXp() = 0

    override fun overrideXp(xp: Int) {}

    override fun showProgressBar() = false

    override fun getNotifyTradeSound(): SoundEvent = SoundEvents.PLAYER_BREATH

    private fun getTradeUpdatedSound(isYesSound: Boolean) = if (isYesSound) {
        notifyTradeSound
    } else {
        SoundEvents.WITHER_AMBIENT
    }

    private fun resetNumberOfRestocks() {
        this.catchUpDemand()
        this.restocked = false
    }

    override fun canRestock() = true

    private fun restock() {
        this.updateDemand()

        for (offer in this.getOffers()) {
            offer.resetUses()
        }

        this.resendOffersToTradingPlayer()
        this.lastRestockGameTime = this.level().gameTime
        this.restocked = true
    }

    private fun resendOffersToTradingPlayer() {
        val offers = this.getOffers()
        val player = this.tradingPlayer

        if (player == null || offers.isEmpty()) {
            return
        }

        player.sendMerchantOffers(
            player.containerMenu.containerId,
            offers,
            0,
            getVillagerXp(),
            showProgressBar(),
            canRestock(),
        )
    }

    private fun needsToRestock(): Boolean {
        for (offer in this.getOffers()) {
            if (offer.needsRestock()) {
                return true
            }
        }

        return false
    }

    private fun allowedToRestock() = !restocked

    private fun shouldRestock(): Boolean {
        val nextRestockTime = this.lastRestockGameTime + 192_000L
        val gameTime = this.level().gameTime
        var shouldRestock = gameTime > nextRestockTime
        val dayTime = this.level().dayTime
        if (this.lastRestockCheckDayTime > 0L) {
            val checkTime = this.lastRestockCheckDayTime / 24000L
            val currentTime = dayTime / 24000L
            shouldRestock = shouldRestock or (currentTime > checkTime)
        }

        this.lastRestockCheckDayTime = dayTime
        if (shouldRestock) {
            this.lastRestockGameTime = gameTime
            this.resetNumberOfRestocks()
        }

        return this.allowedToRestock() && this.needsToRestock()
    }

    private fun catchUpDemand() {
        if (!restocked) {
            for (offer in this.getOffers()) {
                offer.resetUses()
            }

            this.updateDemand()
        }

        this.resendOffersToTradingPlayer()
    }

    private fun updateDemand() {
        for (offer in this.getOffers()) {
            offer.updateDemand()
        }
    }

    private fun updateSpecialPrices(player: Player) {
        if (getCharmHand(player) == null) {
            return
        }

        for (offer in getOffers()) {
            val discountPercent = 0.3

            val discountValue = floor(discountPercent * offer.baseCostA.count.toDouble())
                .toInt()
                .coerceAtLeast(1)

            offer.addToSpecialPriceDiff(-discountValue)
        }
    }

    override fun getOffers(): MerchantOffers {
        if (offerList == null) {
            val offers = MerchantOffers()

            type
                .builtInRegistryHolder()
                .getData(MobMerchant.MobMerchantInfo.DATA_MAP)
                ?.addOffers(
                    this,
                    level() as ServerLevel,
                    offers
                )

            this.offerList = offers
        }

        return offerList!!
    }

    override fun overrideOffers(offers: MerchantOffers) {}

    companion object {
        private val LOGGER = LogUtils.getLogger()
    }
}
