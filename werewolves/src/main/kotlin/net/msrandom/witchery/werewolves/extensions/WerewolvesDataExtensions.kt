package net.msrandom.witchery.werewolves.extensions

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import com.mojang.serialization.Codec
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.RegistryFixedCodec
import net.minecraft.util.StringRepresentable
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.animal.WolfVariant
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.extensions.ExtendedDataType
import net.msrandom.witchery.extensions.optionalAttachment
import net.msrandom.witchery.util.Cooldown
import net.msrandom.witchery.util.intClampingCodec
import net.msrandom.witchery.werewolves.VillagerWerewolfState
import net.msrandom.witchery.werewolves.traits.GenericQuestState
import net.msrandom.witchery.werewolves.traits.HowlQuestState
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.registries.NeoForgeRegistries

object WerewolvesDataExtensions : ContentRegistrar<AttachmentType<*>>(NeoForgeRegistries.ATTACHMENT_TYPES, WitcheryWerewolves.MOD_ID) {
    @JvmField
    val WEREWOLF_STATE = create<Villager, VillagerWerewolfState>(
        "werewolf_state",
        VillagerWerewolfState.None,
        StringRepresentable.fromValues(VillagerWerewolfState.entries::toTypedArray),
    )

    @JvmField
    val SCHEDULED_ARMOR_REMOVAL = optionalAttachment<Player, ScheduledArmorRemoval>("scheduled_armor_removal", this)

    @JvmField
    val WOLF_BODY_ARMOR = create<Player, ItemStack>(
        "wolf_body_armor",
        ItemStack.EMPTY,
        ItemStack.OPTIONAL_CODEC,
        ItemStack.OPTIONAL_STREAM_CODEC,
    )

    @JvmField
    val WEREWOLF_VARIANT = optionalAttachment<Player, Holder<WolfVariant>>(
        "werewolf_variant",
        this,
        RegistryFixedCodec.create(Registries.WOLF_VARIANT),
        ByteBufCodecs.holderRegistry(Registries.WOLF_VARIANT),
    )

    @JvmField
    val HOWL_COOLDOWN = Cooldown.extensionType<Player>("howl_cooldown", this, 1200)

    @JvmField
    val BONE_DIG_COOLDOWN = Cooldown.extensionType<Player>("bone_dig_cooldown", this, 60)

    @JvmField
    val SHEEP_KILLS = create<Player, Int>(
        "sheep_kills",
        -1,
        intClampingCodec(-1, 30),
    )

    @JvmField
    val HUNTSMAN_QUEST_STATE = create<Player, GenericQuestState>(
        "huntsman_quest_state",
        GenericQuestState.NOT_STATED,
        StringRepresentable.fromValues(GenericQuestState.entries::toTypedArray),
    )

    @JvmField
    val LEAP_KILLS = create<Player, Int>(
        "leap_kills",
        -1,
        intClampingCodec(-1, 10),
    )

    @JvmField
    val WOLVES_TAMED = create<Player, Int>(
        "wolves_tamed",
        -1,
        intClampingCodec(-1, 6),
    )

    @JvmField
    val HOWL_QUEST_STATE = create<Player, HowlQuestState>(
        "howl_quest_state",
        HowlQuestState.NotStarted,
        HowlQuestState.CODEC,
    )

    @JvmField
    val HOGLIN_KILLS = create<Player, Int>(
        "hoglin_kills",
        -1,
        intClampingCodec(-1, 20),
    )

    @JvmField
    val HUMAN_KILL_QUEST_STATE = create<Player, GenericQuestState>(
        "human_kill_quest_state",
        GenericQuestState.NOT_STATED,
        StringRepresentable.fromValues(GenericQuestState.entries::toTypedArray),
    )

    private fun <E : Entity, T : Any> create(
        name: String,
        defaultValue: T,
        codec: Codec<T>? = null,
        networkCodec: StreamCodec<in RegistryFriendlyByteBuf, T>? = null,
    ) = ExtendedDataType<E, T>(name, this, defaultValue, codec, networkCodec)
}

data class ScheduledArmorRemoval(
    val slot: EquipmentSlot,
    val armor: ItemStack,
    val damage: Int,
)
