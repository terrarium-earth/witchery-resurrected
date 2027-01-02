package net.msrandom.witchery.infusions.data

import net.msrandom.witchery.infusions.WitcheryInfusions
import net.minecraft.ChatFormatting
import net.minecraft.data.PackOutput
import net.msrandom.witchery.data.client.lang
import net.msrandom.witchery.infusions.entity.InfusionEntities
import net.msrandom.witchery.infusions.infusion.Infusion
import net.msrandom.witchery.infusions.infusion.Infusions
import net.msrandom.witchery.infusions.item.InfusionItems
import net.msrandom.witchery.util.makeDescriptionId
import net.msrandom.witchery.util.toolTipKey
import net.neoforged.neoforge.common.data.LanguageProvider

class InfusionsLanguageProvider(output: PackOutput) : LanguageProvider(output, WitcheryInfusions.MOD_ID, "en_us") {
    override fun addTranslations() {
        lang(InfusionItems.rubySlippers)
        add("${InfusionItems.rubySlippers.descriptionId}.info1", "There's no place like home.\n\n${ChatFormatting.DARK_PURPLE}Teleport using a waystone (1 min cooldown)\nTeleport to bed (30 min cooldown)${ChatFormatting.RESET}")
        lang(InfusionItems.seepingShoes)
        add("${InfusionItems.seepingShoes.descriptionId}.info1", "Cave spider's bane.\n\n${ChatFormatting.DARK_PURPLE}Remove poison effects when standing on ground${ChatFormatting.RESET}")
        lang(InfusionItems.witchesHand)

        lang(InfusionItems.infernalAnimus)

        lang(InfusionEntities.shotSpiderWeb)
        lang(InfusionEntities.thrownEarth)

        add("${Infusions.otherwhere.descriptionId}.recall_prompt", "Release mouse button to set Recall Point.")
        add("${Infusions.otherwhere.descriptionId}.recall_set", "Recall Point set to %s (%s, %s, %s).")
        add("${Infusions.otherwhere.descriptionId}.teleport_prompt", "Teleport charged, release mouse button to teleport.")
        add("${Infusions.otherwhere.descriptionId}.teleport_too_far", "Too far, hold mouse button longer to teleport further!")

        add(makeDescriptionId("infusion", WitcheryInfusions.identifier("no_infusion")), "You must be infused to use this ability.")
        add(makeDescriptionId("infusion", WitcheryInfusions.identifier("insufficient_infusion_power")), "You are too low on power to use this ability.")

        add(InfusionItems.worldSoul, "Soul of the World")
        add(InfusionItems.otherwhereSpirit, "Spirit of Otherwhere")
        add(InfusionItems.lightGhost, "Ghost of the Light")

        add("gui.medallion.button.infusions", "Infusions")
        add(makeDescriptionId("infusion", Infusion.DEFUSED_KEY), "Defused")
        add(Infusions.light.descriptionId, "Light")
        add(Infusions.overworld.descriptionId, "Overworld")
        add(Infusions.otherwhere.descriptionId, "Otherwhere")
        add(Infusions.infernal.descriptionId, "Infernal")

        add("rite.witchery_infusions.infusion_charging", "Rite of Charging")
        add("rite.witchery_infusions.infusion_charging.info", "Recharge infused power by standing in the circle. Lasts indefinitely, but requires 40 power/s")
        add("rite.witchery_base.enchanted_golden_apple", "Rite of Infusion")
        add("rite.witchery_base.enchanted_golden_apple.info", "Enchant a golden apple with even more power.")
        add("rite.witchery_infusions.light_infusion", "Rite of Infusion")
        add("rite.witchery_infusions.light_infusion.info", "You must stand inside the circle.")
        add("rite.witchery_infusions.earth_infusion", "Rite of Infusion")
        add("rite.witchery_infusions.earth_infusion.info", "You must stand inside the circle.")
        add("rite.witchery_infusions.otherwhere_infusion", "Rite of Infusion")
        add("rite.witchery_infusions.otherwhere_infusion.info", "You must stand inside the circle.")
        add("rite.witchery_infusions.infernal_infusion", "Rite of Infusion")
        add("rite.witchery_infusions.infernal_infusion.info", "You must stand inside the circle.")
        add("rite.witchery_infusions.soaring_brew_infusion", "Rite of Infusion")
        add("rite.witchery_infusions.soaring_brew_infusion.info", "Infuse the Brew of Soaring")
    }
}
