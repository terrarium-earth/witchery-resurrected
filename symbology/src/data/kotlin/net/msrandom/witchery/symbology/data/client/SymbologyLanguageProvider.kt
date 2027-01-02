package net.msrandom.witchery.symbology.data.client

import net.minecraft.ChatFormatting
import net.msrandom.witchery.symbology.WitcherySymbology
import net.minecraft.data.PackOutput
import net.msrandom.witchery.data.client.capitalize
import net.msrandom.witchery.data.client.lang
import net.msrandom.witchery.init.WitcherySpellEffects
import net.msrandom.witchery.symbology.block.LightBlock
import net.msrandom.witchery.symbology.item.SymbologyItems
import net.msrandom.witchery.symbology.spell.MysticBranchDirection
import net.msrandom.witchery.symbology.spell.SymbologySpellEffects
import net.neoforged.neoforge.common.data.LanguageProvider

class SymbologyLanguageProvider(output: PackOutput) : LanguageProvider(output, WitcherySymbology.MOD_ID, "en_us") {
    override fun addTranslations() {
        add("witchery_symbology.knowledge.no_spells", "No Mystic Branch knowledge.")
        add("witchery_symbology.knowledge.known_spells", "Knows: %s")
        add("block.witchery_symbology.light", "Light Spell")

        lang(SymbologyItems.mysticBranch)
        add(SymbologyItems.symbologyBook, "${ChatFormatting.ITALIC}${ChatFormatting.BOLD}Witchcraft${ChatFormatting.RESET}${ChatFormatting.ITALIC}: Symbology")

        add("rite.witchery_symbology.mystic_branch_infusion", "Rite of Infusion")
        add("rite.witchery_symbology.mystic_branch_infusion.info", "Infuse a Mystic Branch. Perform at Night.")

        add("item.witchery_symbology.mystic_branch.unknown_symbol", "Unknown Spell")
        add("item.witchery_symbology.mystic_branch.no_infusion", "No Infusion Power")
        add("item.witchery_symbology.mystic_branch.insufficient_infusion_power", "Not Enough Infusion Power")
        add("item.witchery_symbology.mystic_branch.weak_infusion", "Infernal Infusion is required for Infernal Symbols")
        add("witchery_symbology.knowledge.knowledge_granted", "Knowledge Granted")

        add("${SymbologyItems.symbologyBook.descriptionId}.description", "Drawing symbols with a ${ChatFormatting.ITALIC}Mystic Branch${ChatFormatting.RESET}, allows a practitioner to sculpt natural energies.\nOnly ${ChatFormatting.ITALIC}Infused${ChatFormatting.RESET} practitioners can use this type of magic.\nForbidden curses require the ${ChatFormatting.ITALIC}Infernal Infusion${ChatFormatting.RESET}.")

        for (direction in MysticBranchDirection.entries) {
            add("spell_symbol.${WitcherySymbology.MOD_ID}.${direction.serializedName}", capitalize(direction.serializedName))
        }

        for (effect in SymbologySpellEffects.entries) {
            lang(effect)
        }

        add(SymbologySpellEffects.death.infoKey, "${ChatFormatting.DARK_RED}Infernal${ChatFormatting.RESET}: Death")
        add(SymbologySpellEffects.combust.infoKey, "Start a fire")
        add(SymbologySpellEffects.daze.infoKey, "Stun the target")
        add(SymbologySpellEffects.dredge.infoKey, "Dig")
        add(SymbologySpellEffects.ease.infoKey, "Minor Healing")
        add(SymbologySpellEffects.foul.infoKey, "${ChatFormatting.DARK_RED}Infernal${ChatFormatting.RESET}: Desecrate (ground target)")
        add(SymbologySpellEffects.immure.infoKey, "${ChatFormatting.DARK_RED}Infernal${ChatFormatting.RESET}: Mind control")
        add(SymbologySpellEffects.light.infoKey, "Create Light.")
        add(SymbologySpellEffects.maim.infoKey, "${ChatFormatting.DARK_RED}Infernal${ChatFormatting.RESET}: Maim the target")
        add(SymbologySpellEffects.meliorate.infoKey, "Calm the skies")
        add(SymbologySpellEffects.pluck.infoKey, "Pull a dropped item")
        add(SymbologySpellEffects.sap.infoKey, "Dispel a Daze")
        add(SymbologySpellEffects.seal.infoKey, "Lock a door")
        add(SymbologySpellEffects.smother.infoKey, "Extinguish light")
        add(SymbologySpellEffects.spout.infoKey, "Create water")
        add(SymbologySpellEffects.temper.infoKey, "Strengthen a block")
        add(SymbologySpellEffects.unseal.infoKey, "Open a locked door")
        add(SymbologySpellEffects.ward.infoKey, "Shield (ground target)")

        add(WitcherySpellEffects.cloy.infoKey, "Nauseate the target")
        add(WitcherySpellEffects.deprive.infoKey, "Disarm the target")
        add(WitcherySpellEffects.hinder.infoKey, "Slow the target")
        add(WitcherySpellEffects.reel.infoKey, "Reel in the target")
        add(WitcherySpellEffects.repel.infoKey, "Push away the target")
        add(WitcherySpellEffects.rot.infoKey, "${ChatFormatting.BLUE}Soulfire${ChatFormatting.RESET}: Cause pain equivalent to your own")
    }
}
