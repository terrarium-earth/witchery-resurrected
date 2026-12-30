package net.msrandom.witchery.dreams

import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.Dynamic
import net.minecraft.core.GlobalPos
import net.minecraft.core.Holder
import net.minecraft.core.UUIDUtil
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.NbtOps
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.extensions.ExtendedDataType
import net.msrandom.witchery.extensions.optionalAttachment
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.registries.NeoForgeRegistries
import java.util.UUID

object DreamsDataExtensions :
    ContentRegistrar<AttachmentType<*>>(NeoForgeRegistries.ATTACHMENT_TYPES, WitcheryDreams.MOD_ID) {
    @JvmField
    val SLEEPING_ITEM = ExtendedDataType<Player, ItemStack>(
        "sleeping_item",
        this,
        ItemStack.EMPTY,
        ItemStack.CODEC,
    )

    @JvmField
    val SLEEPING_BODY_ID = optionalAttachment<Player, UUID>(
        "sleeping_body_id",
        this,
        UUIDUtil.CODEC,
    )

    @JvmField
    val NIGHTMARE_TYPES = ExtendedDataType<Player, List<Holder<NightmareType>>>(
        "nightmare_types",
        this,
        emptyList(),
        NightmareType.CODEC.listOf(),
        ByteBufCodecs.holderRegistry(NightmareType.REGISTRY).apply(ByteBufCodecs.list()),
    )

    @JvmField
    val AWAKE_POSITION = optionalAttachment<Player, GlobalPos>(
        "awake_position",
        this,
        GlobalPos.CODEC,
    )

    @JvmField
    val SPIRIT_WORLD_DATA = optionalAttachment<Player, CompoundTag>(
        "spirit_world_data",
        this,
        CompoundTag.CODEC,
    )

    @JvmField
    val OVERWORLD_DATA = optionalAttachment<Player, CompoundTag>(
        "overworld_data",
        this,
        CompoundTag.CODEC,
    )

    @JvmField
    val OVERWORLD_INCORPOREAL_HEALTH = optionalAttachment<Player, Float>(
        "overworld_incorporeal_health",
        this,
        Codec.FLOAT,
    )

    @JvmField
    val OVERWORLD_INCORPOREAL_FOOD_DATA = optionalAttachment<Player, CompoundTag>(
        "overworld_incorporeal_food_data",
        this,
        CompoundTag.CODEC,
    )

    @JvmField
    val OVERWORLD_INCORPOREAL_INVENTORY = optionalAttachment<Player, ListTag>(
        "overworld_incorporeal_inventory",
        this,
        Codec.PASSTHROUGH.comapFlatMap({
            val tag = it.convert(NbtOps.INSTANCE).value
            if (tag is ListTag) {
                val copy = if (tag == it.value) {
                    tag.copy()
                } else {
                    tag
                }

                DataResult.success(copy)
            } else {
                DataResult.error { "Not a list tag $tag" }
            }
        }, {
            Dynamic(NbtOps.INSTANCE, it)
        }),
    )

    @JvmField
    val MANIFESTED_GHOST = ExtendedDataType<Player, Boolean>(
        "manifested_ghost",
        this,
        false,
        Codec.BOOL,
        ByteBufCodecs.BOOL,
    )

    @JvmField
    val NIGHTMARE_LAST_KILL_TIMES = ExtendedDataType<Player, MutableMap<TormentorConfig, Long>>(
        "nightmare_kill_grace_periods",
        this,
        hashMapOf(),
    )

    @JvmField
    val NIGHTMARE_TORMENTORS_SPAWNED = ExtendedDataType<Player, MutableMap<TormentorConfig, Int>>(
        "nightmare_tormenors_spawned",
        this,
        hashMapOf(),
    )

    @JvmField
    val NIGHTMARE_TORMENTORS_LAST_SPAWN_TIME = ExtendedDataType<Player, MutableMap<TormentorConfig, Long>>(
        "nightmare_tormenors_last_spawn_time",
        this,
        hashMapOf(),
    )

    @JvmField
    val NIGHTMARE_TORMENT_CONFIG = optionalAttachment<LivingEntity, TormentorConfig>(
        "nightmare_source_torment_config",
        this,
    )

    @JvmField
    val MANIFESTATION_TICKS_REMAINING = ExtendedDataType<Player, Int>(
        "manifestation_ticks_remaining",
        this,
        0,
        Codec.INT,
    )

    @JvmField
    val NIGHTMARE_TORMENT_VICTIM = optionalAttachment<LivingEntity, UUID>(
        "nightmare_torment_victim",
        this,
        UUIDUtil.CODEC,
    )
}
