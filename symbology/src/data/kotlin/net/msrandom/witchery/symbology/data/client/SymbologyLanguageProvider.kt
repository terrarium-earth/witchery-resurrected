package net.msrandom.witchery.symbology.data.client

import net.msrandom.witchery.symbology.WitcherySymbology
import net.minecraft.data.PackOutput
import net.msrandom.witchery.data.client.lang
import net.msrandom.witchery.init.WitcherySpellEffects
import net.msrandom.witchery.symbology.item.SymbologyItems
import net.msrandom.witchery.symbology.spell.SymbologySpellEffects
import net.neoforged.neoforge.common.data.LanguageProvider

class SymbologyLanguageProvider(output: PackOutput) : LanguageProvider(output, WitcherySymbology.MOD_ID, "en_us") {
    override fun addTranslations() {
        add("witchery_symbology.knowledge.no_spells", "No Mystic Branch knowledge.")
        add("witchery_symbology.knowledge.known_spells", "Knows: %s")

        lang(SymbologyItems.mysticBranch)
        lang(SymbologyItems.symbologyBook)

        add("rite.witchery_symbology.mystic_branch_infusion", "Rite of Infusion")
        add("rite.witchery_symbology.mystic_branch_infusion.info", "Infuse a Mystic Branch. Perform at Night.")

        lang(SymbologySpellEffects.pluck)
        add("spell.witchery_sybmology..info", "")

    }
}
