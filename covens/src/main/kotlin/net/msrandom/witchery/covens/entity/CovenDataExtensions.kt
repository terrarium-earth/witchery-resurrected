package net.msrandom.witchery.covens.entity

import net.msrandom.witchery.covens.WitcheryCovens
import com.mojang.serialization.Codec
import net.minecraft.core.UUIDUtil
import net.minecraft.util.ExtraCodecs
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.extensions.ExtendedDataType
import net.msrandom.witchery.extensions.optionalAttachment
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.registries.NeoForgeRegistries
import java.util.UUID

object CovenDataExtensions : ContentRegistrar<AttachmentType<*>>(NeoForgeRegistries.ATTACHMENT_TYPES, WitcheryCovens.MOD_ID) {
    @JvmStatic
    val covenWitches = attachmentType<Player, List<CovenWitchData>>(
        "coven_witches",
        emptyList(),
        CovenWitchData.CODEC.codec().listOf(),
    )

    @JvmStatic
    val questGiver = optionalAttachment<Player, QuestCovenWitchData>(
        "quest_giver_coven_witch",
        this,
        QuestCovenWitchData.CODEC,
    )

    @JvmStatic
    val covenWitchQuestPetId = optionalAttachment<LivingEntity, UUID>(
        "coven_witch_quest_id",
        this,
        UUIDUtil.CODEC,
    )

    @JvmStatic
    val killedCovenWitchQuestPet = attachmentType<Player, Boolean>(
        "killed_coven_witch_quest_pet",
        false,
        Codec.BOOL,
    )

    @JvmStatic
    val questItemsAcquired = attachmentType<Player, Int>(
        "quest_items_acquired",
        0,
        ExtraCodecs.NON_NEGATIVE_INT,
    )

    private inline fun <reified E : Entity, T : Any> attachmentType(
        name: String,
        defaultValue: T,
        codec: Codec<T>,
    ) = ExtendedDataType<E, T>(name, this, defaultValue, codec)
}
