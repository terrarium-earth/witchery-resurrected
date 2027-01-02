package net.msrandom.witchery.villages.data.client

import net.minecraft.data.PackOutput
import net.msrandom.witchery.data.client.lang
import net.msrandom.witchery.villages.WitcheryVillages
import net.msrandom.witchery.villages.block.VillageBlocks
import net.neoforged.neoforge.common.data.LanguageProvider

class VillagesLanguageProvider(output: PackOutput) : LanguageProvider(output, WitcheryVillages.MOD_ID, "en_us") {
    override fun addTranslations() {
        lang(WitcheryVillages.villageGuard)

        for (block in VillageBlocks.entries) {
            lang(block)
        }

        for (item in WitcheryVillages.spawnEggRegistrar.entries) {
            lang(item)
        }

        add("${WitcheryVillages.MOD_ID}.village.low_reputation", "Your reputation is too low to promote guards.",)
        add("${WitcheryVillages.MOD_ID}.village.small_village", "This village is too small for more guards.",)
        add("${WitcheryVillages.MOD_ID}.village.already_guarded", "This village already has a full complement of guards.",)
        add("${WitcheryVillages.MOD_ID}.village.guard_refuse", "I don't want to be a guard!",)
        add("${WitcheryVillages.MOD_ID}.village.guard_accept", "By your command!")
        add("entity.minecraft.villager.${WitcheryVillages.MOD_ID}.apothecary", "Apothecary")
        add("text.sign.${WitcheryVillages.MOD_ID}.apothecary", "Apothecary")
        add("text.sign.${WitcheryVillages.MOD_ID}.apothecary.runes", "ᚪᛈᚩᚦᛁᛣᛖᚱᛁ")
    }
}
