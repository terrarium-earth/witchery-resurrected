package net.msrandom.witchery.tags

import net.minecraft.tags.TagKey
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.transformation.PlayerTrait

object WitcheryCreatureTraits {
    @JvmField
    val IGNORE_MAGICAL_PROTECTION: TagKey<PlayerForm> = TagKey.create(PlayerForm.REGISTRY, WitcheryResurrected.identifier("ignore_magical_protection"))

    @JvmField
    val DISALLOW_POPPETS = CreatureTrait.key(WitcheryResurrected.identifier("disallow_poppets"))

    @JvmField
    val NO_VAMPIRIC_POPPET: TagKey<PlayerTrait> = TagKey.create(PlayerTrait.REGISTRY.key(), WitcheryResurrected.identifier("no_vampiric_poppet"))

    @JvmField
    val UNDEAD = CreatureTrait.key(WitcheryResurrected.identifier("undead"))

    @JvmField
    val IGNORES_POISON_AND_REGEN = CreatureTrait.key(WitcheryResurrected.identifier("ignores_poison_and_regen"))

    @JvmField
    val INVERTED_HEALING_AND_HARM = CreatureTrait.key(WitcheryResurrected.identifier("inverted_healing_and_harm"))
}
