package net.msrandom.witchery.mutations.data.client

import net.minecraft.ChatFormatting
import net.msrandom.witchery.mutations.WitcheryMutations
import net.minecraft.data.PackOutput
import net.msrandom.witchery.data.client.lang
import net.msrandom.witchery.mutations.entity.MutationEntities
import net.msrandom.witchery.mutations.item.MutationItems
import net.neoforged.neoforge.common.data.LanguageProvider

class MutationsLanguageProvider(output: PackOutput) : LanguageProvider(output, WitcheryMutations.MOD_ID, "en_us") {
    override fun addTranslations() {
        val parasyticLouse = MutationItems.parasyticLouse.descriptionId

        add("$parasyticLouse.holder", "Holder")
        add("$parasyticLouse.attacker", "Attacker")
        add("$parasyticLouse.effects", "%s Effects:")
        add("$parasyticLouse.before_damage", "Before Damage:")
        add("$parasyticLouse.after_damage", "After Damage:")

        lang(MutationEntities.newt)
        lang(MutationEntities.owl)
        lang(MutationEntities.wingedMonkey)
        lang(MutationEntities.parasyticLouse)

        for (item in MutationItems.entries) {
            if (item != MutationItems.mutationsBook) {
                lang(item)
            }
        }

        add(
            MutationItems.mutationsBook,
            "${ChatFormatting.ITALIC}${ChatFormatting.BOLD}Witchcraft${ChatFormatting.RESET}${ChatFormatting.ITALIC}: Mutations",
        )

        add("mutation.witchery_mutations.blood_poppy", "")
        add("mutation.witchery_mutations.blood_poppy.description", "")
        add("mutation.witchery_mutations.clay", "")
        add("mutation.witchery_mutations.clay.description", "")
        add("mutation.witchery_mutations.critter_snare", "")
        add("mutation.witchery_mutations.critter_snare.description", "")
        add("mutation.witchery_mutations.ender_bramble", "")
        add("mutation.witchery_mutations.ender_bramble.description", "")
        add("mutation.witchery_mutations.grass", "")
        add("mutation.witchery_mutations.grass.description", "")
        add("mutation.witchery_mutations.grassper", "")
        add("mutation.witchery_mutations.grassper.description", "")
        add("mutation.witchery_mutations.leech_chest", "")
        add("mutation.witchery_mutations.leech_chest.description", "")
        add("mutation.witchery_mutations.minedrake", "")
        add("mutation.witchery_mutations.minedrake.description", "")
        add("mutation.witchery_mutations.mycelium", "")
        add("mutation.witchery_mutations.mycelium.description", "")
        add("mutation.witchery_mutations.newt", "")
        add("mutation.witchery_mutations.newt.description", "")
        add("mutation.witchery_mutations.owl", "")
        add("mutation.witchery_mutations.owl.description", "")
        add("mutation.witchery_mutations.parasytic_louse", "")
        add("mutation.witchery_mutations.parasytic_louse.description", "")
        add("mutation.witchery_mutations.wild_bramble", "")
        add("mutation.witchery_mutations.wild_bramble.description", "")
        add("mutation.witchery_mutations.winged_monkey", "")
        add("mutation.witchery_mutations.winged_monkey.description", "")
        add("mutation.witchery_mutations.wormwood", "")
        add("mutation.witchery_mutations.wormwood.description", "")
        add("mutation.witchery_mutations.void_bramble", "")
        add("mutation.witchery_mutations.void_bramble.description", "")
    }
}
