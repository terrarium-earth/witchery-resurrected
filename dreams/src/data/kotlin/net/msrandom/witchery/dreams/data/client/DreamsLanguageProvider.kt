package net.msrandom.witchery.dreams.data.client

import net.minecraft.data.PackOutput
import net.msrandom.witchery.data.client.lang
import net.msrandom.witchery.dreams.WitcheryDreams
import net.msrandom.witchery.dreams.item.DreamItems
import net.neoforged.neoforge.common.data.LanguageProvider

class DreamsLanguageProvider(output: PackOutput) : LanguageProvider(output, WitcheryDreams.MOD_ID, "en_us") {
    override fun addTranslations() {
        for (item in DreamItems.entries) {
            lang(item)
        }
        add("rite.witchery_dreams.manifestation", "Rite of Manifestation")
        add("rite.witchery_dreams.manifestation.info", "Allows you to manifest as a Ghost from the spirit realm")
        add("rite.witchery_dreams.necromantic_stone_necromancy", "Rite of Necromancy")
        add("rite.witchery_dreams.necromantic_stone_necromancy.info", "Create a Necromantic Stone. Perform at Night.")
        add("rite.witchery_dreams.waking_nightmare_curse", "Curse of Waking Nightmare")
        add("rite.witchery_dreams.waking_nightmare_curse.info", "Curse the victim to have their Nightmares assail them. Nightmares are weaker in the Overworld.")
        add("rite.witchery_dreams.waking_nightmare_curse_removal", "Rite of Remove Curse")
        add("rite.witchery_dreams.waking_nightmare_curse_removal.info", "Cleanse the taglocked being of Nightmares.")

        add("kettle_recipe.witchery_dreams.flowing_spirit_brew", "Must be brewed in the Spirit World.")
        add("entity.witchery_dreams.minedrake", "Minedrake")
        add("entity.witchery_dreams.sleeping_body", "Sleeping Body")

        add("item.witchery_dreams.biting_belt.info", "Careful, it bites")
        add("item.witchery_dreams.alder_bark_belt.info", "So this is how an Ent feels...")
        add("item.witchery_dreams.hawthorn_bark_belt.info", "So this is how an Ent feels...")
        add("item.witchery_dreams.rowan_bark_belt.info", "So this is how an Ent feels...")

        add("commands.witchery_dreams.manifestation_ticks", "Manifestation Ticks set to %s")

        add("${WitcheryDreams.MOD_ID}.manifestation.can_not_manifest", "Cannot manifest.")
        add("${WitcheryDreams.MOD_ID}.manifestation.can_manifest", "Can manifest for %s seconds.")
        add("","")
        add("${DreamItems.bitingBelt.descriptionId}.wearer", "Wearer")
    }
}
