package net.msrandom.witchery.dreams.entity

import com.mojang.authlib.properties.PropertyMap
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.tags.DamageTypeTags
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.attributes.AttributeInstance
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.ResolvableProfile
import net.minecraft.world.level.Level
import net.msrandom.witchery.dreams.DreamsDataExtensions
import net.msrandom.witchery.dreams.WitcheryDreams
import net.msrandom.witchery.dreams.entity.DreamsEntityDataSerializers.gameProfile
import net.msrandom.witchery.dreams.hasNightmare
import net.msrandom.witchery.dreams.world.SpiritWorldHandler.endGhostWalking
import net.msrandom.witchery.dreams.world.SpiritWorldHandler.returnPlayerToOverworld
import net.msrandom.witchery.dreams.world.SpiritWorldHandler.teleportBack
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.util.findEntity
import net.msrandom.witchery.util.get
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.util.put
import net.msrandom.witchery.util.setValue
import java.util.*
import kotlin.jvm.optionals.getOrNull

class EntitySleepingBody(type: EntityType<EntitySleepingBody>, world: Level) : Mob(type, world) {

    var profile: ResolvableProfile by PROFILE
    var skinCustomization: Byte by SKIN_CUSTOMIZATION
    var isHavingANightmare: Boolean by IS_HAVING_A_NIGHTMARE
    var mainHand: ItemStack by MAIN_HAND
    var offHand: ItemStack by OFF_HAND
    var helmet: ItemStack by HELMET
    var chestplate: ItemStack by CHESTPLATE
    var leggings: ItemStack by LEGGINGS
    var boots: ItemStack by BOOTS

    override fun isPushable(): Boolean = false
    override fun shouldShowName(): Boolean = true

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(PROFILE, ResolvableProfile(Optional.empty(), Optional.empty(), PropertyMap()))
        builder.define(SKIN_CUSTOMIZATION, 0.toByte())
        builder.define(IS_HAVING_A_NIGHTMARE, false)
        builder.define(MAIN_HAND, ItemStack.EMPTY)
        builder.define(OFF_HAND, ItemStack.EMPTY)
        builder.define(HELMET, ItemStack.EMPTY)
        builder.define(CHESTPLATE, ItemStack.EMPTY)
        builder.define(LEGGINGS, ItemStack.EMPTY)
        builder.define(BOOTS, ItemStack.EMPTY)
    }

    override fun mobInteract(player: Player, hand: InteractionHand): InteractionResult {
        return InteractionResult.FAIL
    }

    override fun hurt(damageSource: DamageSource, amount: Float): Boolean {
        if (this.level().isClientSide || damageSource.`is`(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(damageSource, amount)
        }

        val attackingPlayer = damageSource.directEntity as? Player
        if (attackingPlayer != null && attackingPlayer.abilities.instabuild) {
            return super.hurt(damageSource, amount)
        }

        if (damageSource.entity == null) {
            return false
        }

        // Only killable if real player is online
        val player = this.level().findEntity(profile.id.getOrNull()) as? Player ?: return false

        pullPlayerBack(player)
        discard()

        return player.hurt(damageSource, amount)
    }

    private fun pullPlayerBack(player: Player) {
        if (player.level().dimension() === WitcheryDreams.SPIRIT_WORLD) {
            teleportBack(player)
            return
        }

        // We can access overworld data since player is not in the spirit world
        if (!player.getData(DreamsDataExtensions.MANIFESTED_GHOST)) {
            return
        }

        endGhostWalking(player)

        if (level().dimension() === player.level().dimension()) {
            // No need to change dimensions, but teleport back to sleeping position
            player.setPos(blockX + 0.5, y, blockZ + 0.5)
            returnPlayerToOverworld(player, true)
        } else {
            // Player must be teleported back to the dimension they slept from
            player.setData(DreamsDataExtensions.MANIFESTED_GHOST, false)

            teleportBack(player) { teleportedPlayer ->
                returnPlayerToOverworld(teleportedPlayer as Player, true)
            }
        }
    }

    override fun tick() {
        super.tick()

        if (this.level().isClientSide) {
            return
        }

        val player = this.level().findEntity(profile.id.getOrNull()) as? Player ?: return

        if (player.level().dimension() != WitcheryDreams.SPIRIT_WORLD && !DreamsDataExtensions.MANIFESTED_GHOST[player]) {
            discard()
        } else if (player.isAlive) {
            this.isHavingANightmare = player.hasNightmare
        }
    }

    override fun addAdditionalSaveData(tag: CompoundTag) {
        super.addAdditionalSaveData(tag)

        val ops = this.registryAccess().createSerializationContext(NbtOps.INSTANCE)

        tag.put(PROFILE_KEY, ResolvableProfile.CODEC, profile)
        tag.putByte(SKIN_CUSTOMIZATION_KEY, skinCustomization)
        tag.putBoolean(IS_HAVING_A_NIGHTMARE_KEY, isHavingANightmare)
        tag.put(MAIN_HAND_KEY, ItemStack.OPTIONAL_CODEC, ops, mainHand)
        tag.put(OFF_HAND_KEY, ItemStack.OPTIONAL_CODEC, ops, offHand)
        tag.put(HELMET_KEY, ItemStack.OPTIONAL_CODEC, ops, helmet)
        tag.put(CHESTPLATE_KEY, ItemStack.OPTIONAL_CODEC, ops, chestplate)
        tag.put(LEGGINGS_KEY, ItemStack.OPTIONAL_CODEC, ops, leggings)
        tag.put(BOOTS_KEY, ItemStack.OPTIONAL_CODEC, ops, boots)
        tag.putInt(STINGER_COUNT_KEY, this.stingerCount)
        tag.putInt(ARROW_COUNT_KEY, this.arrowCount)
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        super.readAdditionalSaveData(tag)

        tag.get(PROFILE_KEY, ResolvableProfile.CODEC, NbtOps.INSTANCE)?.let { this.profile = it }
        tag.getByte(SKIN_CUSTOMIZATION_KEY).let { this.skinCustomization = it }
        tag.getBoolean(IS_HAVING_A_NIGHTMARE_KEY).let { this.isHavingANightmare = it }
        tag.get(MAIN_HAND_KEY, ItemStack.OPTIONAL_CODEC, NbtOps.INSTANCE)?.let { this.mainHand = it }
        tag.get(OFF_HAND_KEY, ItemStack.OPTIONAL_CODEC, NbtOps.INSTANCE)?.let { this.offHand = it }
        tag.get(HELMET_KEY, ItemStack.OPTIONAL_CODEC, NbtOps.INSTANCE)?.let { this.helmet = it }
        tag.get(CHESTPLATE_KEY, ItemStack.OPTIONAL_CODEC, NbtOps.INSTANCE)?.let { this.chestplate = it }
        tag.get(LEGGINGS_KEY, ItemStack.OPTIONAL_CODEC, NbtOps.INSTANCE)?.let { this.leggings = it }
        tag.get(BOOTS_KEY, ItemStack.OPTIONAL_CODEC, NbtOps.INSTANCE)?.let { this.boots = it }
        tag.getInt(STINGER_COUNT_KEY).let { this.stingerCount = it }
        tag.getInt(ARROW_COUNT_KEY).let { this.arrowCount = it }
    }

    internal fun AttributeInstance?.copyFrom(other: AttributeInstance?) {
        if (other == null || this == null) return

        this.baseValue = other.baseValue
        for (modifier in other.modifiers) {
            this.addPermanentModifier(modifier)
        }
    }

    fun setOwner(player: Player) {
        this.entityData[PROFILE] = ResolvableProfile(player.gameProfile)
        this.entityData[MAIN_HAND] = player.mainHandItem.copy()
        this.entityData[OFF_HAND] = player.offhandItem.copy()
        this.entityData[HELMET] = player.getItemBySlot(EquipmentSlot.HEAD).copy()
        this.entityData[CHESTPLATE] = player.getItemBySlot(EquipmentSlot.CHEST).copy()
        this.entityData[LEGGINGS] = player.getItemBySlot(EquipmentSlot.LEGS).copy()
        this.entityData[BOOTS] = player.getItemBySlot(EquipmentSlot.FEET).copy()
        this.stingerCount = player.stingerCount
        this.arrowCount = player.arrowCount
        this.isHavingANightmare = player.hasNightmare

        this.isLeftHanded = player.mainArm == HumanoidArm.LEFT
        this.getAttribute(Attributes.SCALE).copyFrom(player.getAttribute(Attributes.SCALE))
        this.getAttribute(Attributes.MAX_HEALTH).copyFrom(player.getAttribute(Attributes.MAX_HEALTH))
        this.getAttribute(Attributes.MAX_ABSORPTION).copyFrom(player.getAttribute(Attributes.MAX_ABSORPTION))

        this.health = player.health
        this.customName = player.name
    }

    companion object {
        private const val PROFILE_KEY = "Profile"
        private const val SKIN_CUSTOMIZATION_KEY = "SkinCustomization"
        private const val IS_HAVING_A_NIGHTMARE_KEY = "IsHavingANightmare"
        private const val MAIN_HAND_KEY = "MainHand"
        private const val OFF_HAND_KEY = "OffHand"
        private const val HELMET_KEY = "Helmet"
        private const val CHESTPLATE_KEY = "Chestplate"
        private const val LEGGINGS_KEY = "Leggings"
        private const val BOOTS_KEY = "Boots"
        private const val STINGER_COUNT_KEY = "StingerCount"
        private const val ARROW_COUNT_KEY = "ArrowCount"

        private val PROFILE: EntityDataAccessor<ResolvableProfile> = SynchedEntityData.defineId(EntitySleepingBody::class.java, gameProfile)
        private val SKIN_CUSTOMIZATION: EntityDataAccessor<Byte> = SynchedEntityData.defineId(EntitySleepingBody::class.java, EntityDataSerializers.BYTE)
        private val IS_HAVING_A_NIGHTMARE: EntityDataAccessor<Boolean> = SynchedEntityData.defineId(EntitySleepingBody::class.java, EntityDataSerializers.BOOLEAN)

        private val MAIN_HAND: EntityDataAccessor<ItemStack> = SynchedEntityData.defineId(EntitySleepingBody::class.java, EntityDataSerializers.ITEM_STACK)
        private val OFF_HAND: EntityDataAccessor<ItemStack> = SynchedEntityData.defineId(EntitySleepingBody::class.java, EntityDataSerializers.ITEM_STACK)

        private val HELMET: EntityDataAccessor<ItemStack> = SynchedEntityData.defineId(EntitySleepingBody::class.java, EntityDataSerializers.ITEM_STACK)
        private val CHESTPLATE: EntityDataAccessor<ItemStack> = SynchedEntityData.defineId(EntitySleepingBody::class.java, EntityDataSerializers.ITEM_STACK)
        private val LEGGINGS: EntityDataAccessor<ItemStack> = SynchedEntityData.defineId(EntitySleepingBody::class.java, EntityDataSerializers.ITEM_STACK)
        private val BOOTS: EntityDataAccessor<ItemStack> = SynchedEntityData.defineId(EntitySleepingBody::class.java, EntityDataSerializers.ITEM_STACK)
    }
}
