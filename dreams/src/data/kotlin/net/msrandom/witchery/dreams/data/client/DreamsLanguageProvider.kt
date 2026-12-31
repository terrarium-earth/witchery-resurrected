package net.msrandom.witchery.dreams.data.client

import net.minecraft.data.PackOutput
import net.msrandom.witchery.data.client.lang
import net.msrandom.witchery.dreams.WitcheryDreams
import net.msrandom.witchery.dreams.entity.DreamEntities
import net.msrandom.witchery.dreams.item.DreamItems
import net.neoforged.neoforge.common.data.LanguageProvider

class DreamsLanguageProvider(output: PackOutput) : LanguageProvider(output, WitcheryDreams.MOD_ID, "en_us") {
    override fun addTranslations() {
        for (item in DreamItems.entries) {
            lang(item)
        }

        for (item in DreamEntities.spawnEggRegistrar.entries) {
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

        add("item.witchery_dreams.dreamwalkers_guide_book.introduction", "\\n\\n    A Dreamwalker's\\n          Guide\\n\\n\\n How to Make the Most\\n  of Your Time in the\\n      Spirit World")
        add("item.witchery_dreams.dreamwalkers_guide_book.table_of_contents", "   Table of Contents\\n\\n\\n\\n\\n1. Getting Started\\n\\n2. Brewing Spirit\\n\\n3. Astral Projection\\n\\n4. Avoiding Nightmares\\n\\n5. Misc. Entries\\n")
        add("item.witchery_dreams.dreamwalkers_guide_book.getting_started.1", "    Getting Started\\n\\n\\n With Nightmares warded off from a sleeping mind, the greatest danger to a Dreamwalking Witch is their sleeping body. It is defenseless and unaware, thus damage it sustains awakens and, if severe enough, kills the Practitioner.")
        add("item.witchery_dreams.dreamwalkers_guide_book.getting_started.2", " Progress here begins -much like in the Mundane Plane- with the use of Mutandis.\\n Magic in the Spirit Realm is largely congruent with that of the Mundane World, with the exception of magicks utilizing the chalk glyphs and sigils of Circle Magic. ")
        add("item.witchery_dreams.dreamwalkers_guide_book.getting_started.3", " Since the Land of Dreams is a combined manifestation of the thoughts of all thinking and feeling beings, pieces of planes other than the Mundane World may be encountered. The sight of the Hellscape of the Nether bordering an Icy Forest can be a surreal experience.")
        add("item.witchery_dreams.dreamwalkers_guide_book.getting_started.4", "These pockets of the Infernal Plane provide a convenient place to harvest Netherrack, but the fuel for more potent Soul Fire cannot be found. This is worth noting since many of the main draws for visiting the Land of Dreams require the congealed Souls of the Dead.")
        add("item.witchery_dreams.dreamwalkers_guide_book.brewing_spirit.1", "     Brewing Spirit\\n\\n\\n Flowing Spirit is prized among Practioners of the Art for its unique properties, and is needed for many of their more powerful crafts and magicks. It is for this reason that any competent Witch will eventually")
        add("item.witchery_dreams.dreamwalkers_guide_book.brewing_spirit.2", "delve into the Spirit Realm.\\n The most notable of these properties is the regenerative effects of the fluid on the living.\\n Flowing Spirit, like cotton, is one of the few things that can be carried by a sleeping mind back to their corporeal body.")
        add("item.witchery_dreams.dreamwalkers_guide_book.brewing_spirit.3", " Brewing Spirit is complicated by the fact that the orange flames of natural fire are insufficient to warp spirits into a malleable enough state for the process, and -as mentioned in the previous chapter- the fuel necessary to create Soul Fire is unraveled by the")
        add("item.witchery_dreams.dreamwalkers_guide_book.brewing_spirit.4", "nature of the Land of Dreams. Souls here erode into simple and less useful spirits when outside the protection of a Witch.\\n There is an exception to this rule. Ancient Cities, one of the only uninhabited edifices present in the Spirit World, seem to harbor enough Soul Sand for a Witch's use.")
        add("item.witchery_dreams.dreamwalkers_guide_book.brewing_spirit.5", " The Brew of Flowing Spirit is created in a Kettle, boiling over the blue flames of Soul Fire, with the following ingredients:")
        add("item.witchery_dreams.dreamwalkers_guide_book.astral_projection.1", "   Astral Projection\\n\\n\\n One of the more advanced uses of the Spirit Realm is bridging one's mind across planar boundaries, taking on a semi- corporeal form outside of the Spirit World.\\n The process for this requires first a Rite")
        add("item.witchery_dreams.dreamwalkers_guide_book.astral_projection.2", "of Manifestation performed on one of the Material Planes, and a Spirit Portal constructed from within the Land of Dreams.\\n The Rite, which gets more powerful with a larger coven, provides only a limited amount of time in which you can manifest outside the Land of  ")
        add("item.witchery_dreams.dreamwalkers_guide_book.astral_projection.3", "Dreams. Once that timer runs out, your spiritual body will lose all corporeality, leaving everything behind as your mind is reeled back into the Spirit World.\\n Before this, however, your Manifestation cannot be dispelled, even in situations that may kill your physical body. This makes ")
        add("item.witchery_dreams.dreamwalkers_guide_book.astral_projection.4", "Ghostwalking an ideal tool for entering into dangerous, if planned, excursions.\\n A Witch manifesting as a Ghost may return to the Spirit World with an Icy Needle, and will awaken if their body is harmed. In either of these situations, the Witch may begin manifesting again without renewing the")
        add("item.witchery_dreams.dreamwalkers_guide_book.astral_projection.5", "Rite.\\n The greatest danger to a Witch who is Astral Projecting, just as with a sleeping Witch, is their comatose body: If it sustains enough damage, it will die, killing its owner in the process.")
        add("item.witchery_dreams.dreamwalkers_guide_book.avoiding_nightmares.1", "  Avoiding Nightmares\\n\\n\\n Once one is asleep peacefully, a Dreamwalker is not entirely safe from the effects of malicious Spirits, Demons, and Souls.\\n Nightmares have the ability to infect the Dreams of those who enter their influence. ")
        add("item.witchery_dreams.dreamwalkers_guide_book.avoiding_nightmares.2", " A sleeping Witch's body is still protected by its Dream Weaver and other wards, but each time a dreaming Witch crosses paths with a Practioner assailed by a Nightmare, they risk the Nightmare breaking through their protections. \\n For most malicious Spirits this is no")
        add("item.witchery_dreams.dreamwalkers_guide_book.avoiding_nightmares.3", "worse a risk than drinking a sleeping tincture to Dreamwalk, but there are a few notable exceptions.\\n First, if the Witch interacts directly with the malevolent entity -most notably by trying to defend its victim- no amount of protection will ward off its affliction.\\n The second exception")
        add("item.witchery_dreams.dreamwalkers_guide_book.avoiding_nightmares.4", "is a Demonic Nightmare, which occurs when a Witch sleeps to the melodic beating of a Demon's heart. This invites Demons to the Spirit World, where they will assault all Lucid Dreamers. This influence persists even after the Practitioner who opened the door awakes, and only ")
        add("item.witchery_dreams.dreamwalkers_guide_book.avoiding_nightmares.5", "subsides once all afflicted have returned to their bodies.\\n The final Nightmare of note is unleashed when a Dreamwalking Witch, whether through carelessness, ignorance, or malice, draws undo attention in an area afflicted by Sculk. The warped and twisted infection")
        add("item.witchery_dreams.dreamwalkers_guide_book.avoiding_nightmares.6", "is far more potent in the Land of Dreams, and any noise that reaches a shrieker will draw its wrath.\\n Since the only natural Soul Sand within the Spirit Realm is found within ancient cities, it is recommended to bring extra wool and be extra cautious while harvesting its Souls.")
        add("item.witchery_dreams.dreamwalkers_guide_book.avoiding_nightmares.7", " Of course, if that is unappealing, a couple of Demons' hearts should suffice to distill your own -though that still requires a Demonic Nightmare.")
        add("item.witchery_dreams.dreamwalkers_guide_book.misc_entries.1", "      Misc. Entries\\n\\n\\nIn addition to these larger areas of note, a number of smaller entries are likely to be useful to Witches who spend time Dreamwalking.")
        add("item.witchery_dreams.dreamwalkers_guide_book.misc_entries.2", "1. The following items can be carried into the Spirit Realm: Mutandis, Icy Needles\"}, {raw: \"2. The following items can be carried out of the Spirit Realm:\\nWispy Cotton, Disturbed Cotton, Mellifluous Hunger, Phantom Membrane,\\nBrew of Flowing Spirit,\\nSubdued Spirit, Icy Needles")
        add("item.witchery_dreams.dreamwalkers_guide_book.misc_entries.3", "2. The following items can be carried out of the Spirit Realm:\\nWispy Cotton, Disturbed Cotton, Mellifluous Hunger, Phantom Membrane,\\nBrew of Flowing Spirit,\\nSubdued Spirit, Icy Needles")
        add("item.witchery_dreams.dreamwalkers_guide_book.misc_entries.4", "3. A tired mind will encounter Phantoms in the Spirit Realm, which can be overcome to instead have a restful Dream.")
        add("item.witchery_dreams.dreamwalkers_guide_book.misc_entries.5", "4. A Spirit Portal is built with a Snow frame enclosing a two block tall, two block wide area, and opened with Flowing Spirit. It is only visible from the Land of Dreams.")
        add("item.witchery_dreams.dreamwalkers_guide_book.misc_entries.6", "5. In addition to a Dream Weaver of Nightmares, Wispy Cotton, Flowing Spirit, and an Owl Familiar all offer some protection against Nightmares.")
        add("item.witchery_dreams.dreamwalkers_guide_book.misc_entries.7", "6. Sleeping in the Mundane World will transport you to a similar part of the Spirit Realm, just as sleeping in the Nether will bring you to an infernal aspect of it. Likewise, Ghostwalking will deposit you on the Plane closest to where the Spirit Portal lay.")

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
