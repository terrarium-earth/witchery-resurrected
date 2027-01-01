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

        add("rite.witchery_mutations.shifting_seasons", "Rite of Shifting Seasons")
        add("rite.witchery_mutations.shifting_seasons.info", "Pick a biome with biome foci and glowstone. Requires 4 in coven.")

        lang(MutationEntities.newt)
        lang(MutationEntities.owl)
        lang(MutationEntities.wingedMonkey)
        lang(MutationEntities.parasyticLouse)

        for (item in MutationItems.entries) {
            if (item != MutationItems.mutationsBook) {
                lang(item)
            }
        }

        for (item in MutationEntities.spawnEggRegistrar.entries) {
            lang(item)
        }

        add(
            MutationItems.mutationsBook,
            "${ChatFormatting.ITALIC}${ChatFormatting.BOLD}Witchcraft${ChatFormatting.RESET}${ChatFormatting.ITALIC}: Mutations",
        )

        add("item.witchery_mutations.mutations_book.intro1", "The mutating sprig is a lovely little twig, capable of changing the form of all manner of things. However, it's not quite so simple to use as something like mutandis.")
        add("item.witchery_mutations.mutations_book.intro2", "Prepare the environment, then place the sprig in the very center; thus can one control what changes occur.")
        add("mutation.witchery_mutations.blood_poppy", "Blood Poppy")
        add("mutation.witchery_mutations.blood_poppy.description", "To create blood poppies, place a leech chest above water, surrounded by poppies. Use the sprig on the chest, and watch the flowers twist; any who tread thereupon will find their blood siphoned.")
        add("mutation.witchery_mutations.clay", "Clay")
        add("mutation.witchery_mutations.clay.description", "Dirt on water, clay on all sides; place the sprig in the dirt, and it will match its surrounds.")
        add("mutation.witchery_mutations.critter_snare", "Critter Snare")
        add("mutation.witchery_mutations.critter_snare.description", "Trap a zombie in a cobweb over water, plant alder saplings all around; sprig in the cobweb, and the saplings will turn to snares.")
        add("mutation.witchery_mutations.ender_bramble", "Ender Bramble")
        add("mutation.witchery_mutations.ender_bramble.description", "Sugarcane in the center, surrounded by spanish moss; a ring-shaped pool of water below. Pearls in grasspers adorn the corners, to a bramble form. The taller the cane, the taller the bramble; step not 'pon it, or be warped somewhere new.")
        add("mutation.witchery_mutations.grass", "Grass")
        add("mutation.witchery_mutations.grass.description", "Mycelium alone, in any environ, will turn to grass when exposed to the sprig.")
        add("mutation.witchery_mutations.grassper", "Grassper")
        add("mutation.witchery_mutations.grassper.description", "Chest above water, grass growing around; sprig to the chest, to induce greed in the plants; they will hold tight whatever is given to them.")
        add("mutation.witchery_mutations.leech_chest", "Leech Chest")
        add("mutation.witchery_mutations.leech_chest.description", "A trapped chest above a ring-shaped pond, vines on all sides; the sprig will grant the chest a taste for blood.")
        add("mutation.witchery_dreams.minedrake", "Minedrake")
        add("mutation.witchery_dreams.minedrake.description", "A dangerous process requiring protective gear. Trap a creeper and mandrake in a cobweb above water, surrounded by full-grown mandrake plants; in the corners, grasspers must hold two mutandis extremiss, a charged attuned stone, and a mote of focused will. A sprig to the cobweb will produce in their place four minedrake plants, which when grown will chase down anything nearby and explode.")
        add("mutation.witchery_mutations.mycelium", "Mycelium")
        add("mutation.witchery_mutations.mycelium.description", "Grass too will change when mutated on its own, becoming mycelium.")
        add("mutation.witchery_mutations.newt", "Newt")
        add("mutation.witchery_mutations.newt.description", "An axolotl in a cobweb, water below; slimes in snares on all sides. In the corners, one grassper holds a charged attuned stone, three hold mutandis extremis; a sprig to the cobweb produces four newts, familiars to enhance brews.")
        add("mutation.witchery_mutations.owl", "Owl")
        add("mutation.witchery_mutations.owl.description", "Trap a wolf in a cobweb, water below; ensnared parrots surround. One grassper holds a charged attuned stone, three hold mutandis extremis; a sprig to the cobweb produces owls, familiars that can enhance broom flight and deliver parcels.")
        add("mutation.witchery_mutations.parasytic_louse", "Parasytic Louse")
        add("mutation.witchery_mutations.parasytic_louse.description", "A silverfish ensnared, lilypads adorn a ring-shaped pool beneath; grasspers in the corners hold a charged attuned stone, tongue of dog, and two doses of mutandis extremis. The resulting louse has a great affinity for potions, and can bite attackers (or its host) to deliver a dose when the host is harmed, or be released to bite anything nearby to the same effect.")
        add("mutation.witchery_mutations.wild_bramble", "Wild Bramble")
        add("mutation.witchery_mutations.wild_bramble.description", "Surround a cactus with spanish moss above a ring-shaped pool; grasspers in the corners hold flaming powder and bone meal in pairs. The cactus will become a thorny bramble, which must be removed with an axe of gold, lest attempts merely cause it to spread.")
        add("mutation.witchery_mutations.winged_monkey", "Winged Monkey")
        add("mutation.witchery_mutations.winged_monkey.description", "A wolf and owl in a cobweb over water; cocoa on all sides, and grasspers in the corners. One holds a poppy, one a charged attuned stone, and two hold mutandis extremis. The creatures will merge into a winged monkey, which can carry a person. Give it a taglock and it will retrieve the person it's bound to!")
        add("mutation.witchery_dreams.wormwood", "Wormwood")
        add("mutation.witchery_dreams.wormwood.description", "Full-grown wheat in the center, wispy cotton surrounds; water beneath each corner. A sprig will turn the wheat into wormwood.")
    }
}
