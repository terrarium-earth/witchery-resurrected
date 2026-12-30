package net.msrandom.witchery.vampires.extensions

import net.msrandom.witchery.vampires.WitcheryVampires
import com.mojang.serialization.Codec
import net.minecraft.core.SectionPos
import net.minecraft.core.Vec3i
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.player.Player
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.extensions.ExtendedDataType
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.extensions.optionalAttachment
import net.msrandom.witchery.extensions.set
import net.msrandom.witchery.util.Cooldown
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.util.intClampingCodec
import net.msrandom.witchery.vampires.traits.VampireAbility
import net.msrandom.witchery.vampires.traits.VampireUltimate
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.common.util.NeoForgeExtraCodecs
import net.neoforged.neoforge.registries.NeoForgeRegistries

var Player.bloodPower: Int
    get() = VampireDataExtensions.BLOOD_POWER[this]
    set(value) {
        VampireDataExtensions.BLOOD_POWER[this] = value.coerceAtLeast(0)
    }

fun Player.tryDecreaseBloodPower(quantity: Int): Boolean {
    if (abilities.instabuild) {
        return true
    }

    val blood = bloodPower

    if (blood >= quantity) {
        this.bloodPower = blood - quantity
        return true
    }

    return false
}

object VampireDataExtensions : ContentRegistrar<AttachmentType<*>>(NeoForgeRegistries.ATTACHMENT_TYPES, WitcheryVampires.MOD_ID) {
    @JvmField
    val VILLAGER_SLEEP_COUNTER =
        create<Villager, Int>("sleep_counter", 0, ExtraCodecs.NON_NEGATIVE_INT)

    @JvmField
    val BOOK_PAGES_READ = create<Player, Int>("book_pages_read", 0, Codec.intRange(0, 7))

    @JvmField
    val MORTAL_BLOOD = ExtendedDataType<LivingEntity, Int>(
        "mortal_blood",
        this,
        -1,
        Codec.intRange(-1, Int.MAX_VALUE),
        ByteBufCodecs.VAR_INT,
    )

    @JvmField
    val BLOOD_POWER = create<Player, Int>("blood_power", 0, ExtraCodecs.NON_NEGATIVE_INT, ByteBufCodecs.VAR_INT)

    @JvmField
    val LAST_FOOD_LEVEL = create<Player, Int>("last_food_level", -1)

    @JvmField
    val SELECTED_ABILITY = optionalAttachment<Player, VampireAbility>(
        "selected_ability",
        this,
        VampireAbility.CODEC,
        VampireAbility.STREAM_CODEC,
        dictatedByClient = true,
    )

    @JvmField
    val ABILITY_COOLDOWN = create<Player, Cooldown>("ability_cooldown", Cooldown(10, 0))

    @JvmField
    val ULTIMATE = optionalAttachment<Player, VampireUltimate>("ultimate", this, VampireUltimate.CODEC, VampireUltimate.STREAM_CODEC)

    @JvmField
    val TIME_SPENT_IN_DARKNESS =
        create<Player, Int>("time_spent_in_darkness", 0, intClampingCodec(0, 12000))

    @JvmField
    val TIMES_DRANK_CLEANLY_FROM_VILLAGER =
        create<Player, Int>("times_drank_cleanly_from_villager", 0, intClampingCodec(0, 5))

    @JvmField
    val TIMES_DRANK_CLEANLY_FROM_CAGED_VILLAGER =
        create<Player, Int>("times_drank_cleanly_from_caged_villager", 0, intClampingCodec(0, 5))

    @JvmStatic
    val villagesVisited: AttachmentType<Set<SectionPos>> by register("villages_visited") {
        val codec: Codec<Set<SectionPos>> =
            NeoForgeExtraCodecs.setOf(Vec3i.CODEC.xmap({ SectionPos.of(it.x, it.y, it.z) }, { it }))

        AttachmentType.builder<Set<SectionPos>> { -> hashSetOf() }
            .serialize(codec)
            .copyOnDeath()
            .build()
    }

    @JvmField
    val BLAZES_DIRECTLY_KILLED = create<Player, Int>("blazes_directly_killed", 0, intClampingCodec(0, 19))

    @JvmField
    val SUN_GRENADES_TAKEN = create<Player, Int>("sun_grenades_taken", 0, intClampingCodec(0, 9))

    private fun <E : Entity, T : Any> create(
        name: String,
        defaultValue: T,
        codec: Codec<T>? = null,
        networkCodec: StreamCodec<in RegistryFriendlyByteBuf, T>? = null,
        dictatedByClient: Boolean = false,
    ) = ExtendedDataType<E, T>(name, this, defaultValue, codec, networkCodec, dictatedByClient = dictatedByClient)
}
