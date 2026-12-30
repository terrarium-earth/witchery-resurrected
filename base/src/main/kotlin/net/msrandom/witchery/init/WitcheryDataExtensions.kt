package net.msrandom.witchery.init

import com.mojang.serialization.Codec
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.core.UUIDUtil
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.ComponentSerialization
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.RegistryFixedCodec
import net.minecraft.tags.TagKey
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.trading.MerchantOffers
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.entity.familiar.FamiliarInstance
import net.msrandom.witchery.entity.familiar.getBoundFamiliarEntityById
import net.msrandom.witchery.extensions.ExtendedDataType
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.optionalAttachment
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.rite.curse.Curse
import net.msrandom.witchery.ritual.SmallRitual
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.transformation.PlayerForm.Companion.pushSizeForm
import net.msrandom.witchery.transformation.PlayerTrait
import net.msrandom.witchery.transformation.applyAttributeModifiers
import net.neoforged.neoforge.attachment.AttachmentSyncHandler
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.attachment.IAttachmentHolder
import net.neoforged.neoforge.attachment.IAttachmentSerializer
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.NeoForgeRegistries
import java.util.*
import kotlin.jvm.optionals.getOrNull

var Player.currentForm: Holder<PlayerForm>?
    get() = getExistingDataOrNull(WitcheryDataExtensions.playerForm)?.getOrNull()
    set(value) {
        WitcheryDataExtensions.playerForm[this] = Optional.ofNullable(value)
    }

// TODO Move this to the relevant module. And potentially make it so this is just a custom entity instead of a condition(as that's easier for module compat)
fun Mob.withoutLoot() {
    WitcheryDataExtensions.noLoot[this] = true
}

fun Player.getTraitLevel(trait: Holder<PlayerTrait>): Int =
    WitcheryDataExtensions.playerTraitLevels[this].getOrDefault(trait, 0)

fun Player.hasTrait(trait: Holder<PlayerTrait>) =
    getTraitLevel(trait) > 0

fun Player.hasTraitTag(tag: TagKey<PlayerTrait>) = WitcheryDataExtensions.playerTraitLevels[this].keys.any {
    it.`is`(tag)
}

fun Player.getAllowedHoldableItems(): Sequence<Item> {
    val form = WitcheryDataExtensions.playerForm[this]

    return WitcheryDataExtensions.playerTraitLevels[this].keys.asSequence().flatMap { traitType ->
        val stats = traitType.getData(PlayerTrait.STATS_DATA_MAP)

        stats?.get(form)?.holdableItems?.asSequence() ?: emptySequence()
    }.map { it.value() }
}

object WitcheryDataExtensions : ContentRegistrar<AttachmentType<*>>(NeoForgeRegistries.ATTACHMENT_TYPES, WitcheryResurrected.MOD_ID) {
    @JvmField
    val playerTraitLevels = create<Player, Map<Holder<PlayerTrait>, Int>>(
        "trait_levels",
        defaultValue = emptyMap(),
        codec = Codec.unboundedMap(PlayerTrait.REGISTRY.holderByNameCodec(), ExtraCodecs.POSITIVE_INT),
        networkCodec = ByteBufCodecs.map(
            ::HashMap,
            ByteBufCodecs.holderRegistry(PlayerTrait.REGISTRY.key()),
            ByteBufCodecs.VAR_INT,
        ),
        onSet = { entity, oldTraits, newTraits ->
            if (entity.level().isClientSide) {
                return@create
            }

            val form = entity.currentForm

            entity.applyAttributeModifiers(oldTraits, newTraits, form)
        },
    )

    @JvmField
    val playerForm: DeferredHolder<AttachmentType<*>, AttachmentType<Optional<Holder<PlayerForm>>>> = createOptional<Player, Holder<PlayerForm>>(
        "form",
        codec = RegistryFixedCodec.create(PlayerForm.REGISTRY),
        networkCodec = ByteBufCodecs.holderRegistry(PlayerForm.REGISTRY),
        copyOnDeath = false,
        onSet = { entity, optionalOldForm, optionalNewForm ->
            val oldForm = optionalOldForm.getOrNull()
            val newForm = optionalNewForm.getOrNull()

            entity.pushSizeForm(newForm)

            entity.refreshDimensions()

            // TODO This event won't run on death
            PlayerForm.PLAYER_TRANSFORM_EVENT.accept(entity, PlayerForm.PlayerTransformEventArgs(newForm, oldForm))

            if (entity.level().isClientSide) {
                return@createOptional
            }

            val traits = playerTraitLevels[entity]

            entity.applyAttributeModifiers(traits, traits, newForm)
        },
    )

    @JvmField
    val curses = create<LivingEntity, Map<Holder<Curse>, Int>>(
        "curses",
        defaultValue = emptyMap(),
        codec = Codec.unboundedMap(Curse.REGISTRY.holderByNameCodec(), ExtraCodecs.POSITIVE_INT),
        networkCodec = ByteBufCodecs.map(
            ::HashMap,
            ByteBufCodecs.holderRegistry(Curse.REGISTRY.key()),
            ByteBufCodecs.VAR_INT,
        ),
    )

    @JvmField
    val depthsTicks = create<LivingEntity, Int>(
        "depth_ticks",
        defaultValue = 0,
        codec = ExtraCodecs.NON_NEGATIVE_INT,
    )

    @JvmField
    val mobMerchantOffers = create<Mob, MerchantOffers>(
        "merchant_offers",
        defaultValue = MerchantOffers(),
        codec = MerchantOffers.CODEC,
    )

    @JvmField
    val masterId = createOptional<Mob, UUID>(
        "master_id",
        UUIDUtil.STRING_CODEC,
    )

    @JvmField
    val noLoot = create<Mob, Boolean>(
        "no_loot",
        defaultValue = false,
        codec = Codec.BOOL,
    )

    @JvmField
    val BOUND_FAMILIAR = createOptional<Player, FamiliarInstance>(
        "bound_familiar",
        FamiliarInstance.CODEC,
        FamiliarInstance.STREAM_CODEC,
    )

    @JvmField
    val FAMILIAR_NAME = createOptional<Player, Component>(
        "familiar_name",
        ComponentSerialization.FLAT_CODEC,
    )

    @JvmField
    val IS_FAMILIAR = create<Entity, Boolean>(
        "is_familiar",
        false,
        Codec.BOOL,
    )

    @JvmField
    val ACTIVE_ITEM_RITUAL = createOptional<ItemEntity, SmallRitual.ActiveRitual>("active_ritual")

    @JvmField
    val RITUAL_NEEDS_POWER = create<ItemEntity, Boolean>("ritual_needs_power", false)

    private fun <E : Entity, T : Any> create(
        name: String,
        defaultValue: T,
        codec: Codec<T>? = null,
        networkCodec: StreamCodec<in RegistryFriendlyByteBuf, T>? = null,
        copyOnDeath: Boolean = true,
        onSet: ((entity: E, oldValue: T, newValue: T) -> Unit)? = null,
    ) = ExtendedDataType(name, this, defaultValue, codec, networkCodec, copyOnDeath = copyOnDeath, onSet = onSet)

    private fun <E : Entity, T : Any> createOptional(
        name: String,
        codec: Codec<T>? = null,
        networkCodec: StreamCodec<in RegistryFriendlyByteBuf, T>? = null,
        copyOnDeath: Boolean = true,
        onSet: ((entity: E, oldValue: Optional<T>, newValue: Optional<T>) -> Unit)? = null,
    ) = optionalAttachment(
        name,
        this,
        codec,
        networkCodec,
        copyOnDeath = copyOnDeath,
        onSet = onSet,
    )
}
