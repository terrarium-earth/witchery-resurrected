package net.msrandom.witchery.infusions.entity

import net.msrandom.witchery.infusions.WitcheryInfusions
import net.minecraft.core.GlobalPos
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.world.entity.player.Player
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.extensions.ExtendedDataType
import net.msrandom.witchery.extensions.optionalAttachment
import net.msrandom.witchery.infusions.creature.CreaturePowerData
import net.msrandom.witchery.infusions.infusion.Infusion
import net.msrandom.witchery.transformation.emptyStringOptionalCodec
import net.msrandom.witchery.util.Cooldown
import net.msrandom.witchery.util.intClampingCodec
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.registries.NeoForgeRegistries
import java.util.*

object InfusionsDataExtensions :
    ContentRegistrar<AttachmentType<*>>(NeoForgeRegistries.ATTACHMENT_TYPES, WitcheryInfusions.MOD_ID) {
    @JvmField
    val INFUSION_TYPE = ExtendedDataType<Player, Optional<Infusion>>(
        "infusion",
        this,
        Optional.empty(),
        emptyStringOptionalCodec(Infusion.REGISTRY.byNameCodec()),
        ByteBufCodecs.optional(ByteBufCodecs.registry(Infusion.REGISTRY.key())),
    )

    @JvmField
    val INFUSION_CHARGES = ExtendedDataType<Player, Int>(
        "infusion_charges",
        this,
        0,
        intClampingCodec(0, Infusion.MAX_CHARGES),
        ByteBufCodecs.VAR_INT,
    )

    @JvmField
    val CREATURE_POWER = optionalAttachment<Player, CreaturePowerData>(
        "creature_power",
        this,
        CreaturePowerData.CODEC,
        CreaturePowerData.STREAM_CODEC
    )

    @JvmField
    val RECALL_POSITION = optionalAttachment<Player, GlobalPos>("recall_position", this, GlobalPos.CODEC)

    @JvmField
    val WAYSTONE_TELEPORT_COOLDOWN = Cooldown.extensionType<Player>("waystone_teleport_cooldown", this, 1200)

    @JvmField
    val HOME_TELEPORT_COOLDOWN = Cooldown.extensionType<Player>("home_teleport_cooldown", this, 1200)
}
