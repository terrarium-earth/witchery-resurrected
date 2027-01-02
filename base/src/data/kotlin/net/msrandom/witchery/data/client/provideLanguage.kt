package net.msrandom.witchery.data.client

import net.minecraft.ChatFormatting
import net.minecraft.core.Holder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.BiomeTags
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.msrandom.kotlinutils.features.ConfigurableFeatureManager
import net.msrandom.kotlinutils.registry.getNonDefaultedKey
import net.msrandom.witchery.block.TrappedPlants
import net.msrandom.witchery.block.BlockStatueGoddess
import net.msrandom.witchery.features.WitcheryFeatureFlags
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.init.WitcheryMobEffects
import net.msrandom.witchery.init.WitcherySpellEffects
import net.msrandom.witchery.init.WitcheryWoodTypes
import net.msrandom.witchery.init.items.*
import net.msrandom.witchery.item.ItemEarmuffs
import net.msrandom.witchery.potion.PotionInsanity
import net.msrandom.witchery.spell.SpellEffect
import net.msrandom.witchery.util.OR_LITERAL
import net.msrandom.witchery.util.OR_TRANSLATION_KEY
import net.msrandom.witchery.util.makeDescriptionId
import net.msrandom.witchery.util.toolTipKey
import net.neoforged.fml.ModContainer
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.LanguageProvider
import org.apache.commons.lang3.StringUtils

private val connectors = listOf("of", "the")

fun capitalize(key: String): String =
    key
        .split('_')
        .joinToString(" ") {
            if (it in connectors) {
                it
            } else {
                StringUtils.capitalize(it)
            }
        }

fun capitalize(key: ResourceLocation): String =
    capitalize(key.path)

fun key(item: Item) = BuiltInRegistries.ITEM.getNonDefaultedKey(item)
fun key(block: Block) = BuiltInRegistries.BLOCK.getNonDefaultedKey(block)
fun capitalize(item: Item) = capitalize(key(item))
fun capitalize(block: Block) = capitalize(key(block))

fun LanguageProvider.lang(item: Item) = add(item, capitalize(item))

fun LanguageProvider.lang(block: Holder<Block>, value: String) = add(block.value(), value)
fun LanguageProvider.lang(block: Block) = add(block, capitalize(block))

fun LanguageProvider.lang(entity: EntityType<*>) = add(entity, capitalize(BuiltInRegistries.ENTITY_TYPE.getKey(entity)))
fun LanguageProvider.lang(mobEffect: Holder<MobEffect>) =
    add(mobEffect.value(), capitalize(BuiltInRegistries.MOB_EFFECT.getNonDefaultedKey(mobEffect.value())))

fun LanguageProvider.lang(effect: SpellEffect, name: String) = add(effect.descriptionId, name)
fun LanguageProvider.lang(effect: SpellEffect) = lang(effect, capitalize(SpellEffect.REGISTRY.getKey(effect)!!))

fun LanguageProvider.datapack(id: ResourceLocation, name: String) =
    add(ConfigurableFeatureManager.nameKey(id), name)

fun LanguageProvider.datapackDescription(id: ResourceLocation, name: String) =
    add(ConfigurableFeatureManager.descriptionKey(id), name)

fun LanguageProvider.addWitcheryTranslations(modContainer: ModContainer) {
    fun lang(key: String, value: String) = add(key, value)
    fun lang(item: Item, value: String) = add(item, value)
    fun lang(block: Block, value: String) = add(block, value)

    lang(CREATIVE_MOD_TAB_DESCRIPTION_ID, modContainer.modInfo.displayName)

    lang("gui.medallion.button.forms", "Forms")
    lang("gui.medallion.button.traits", "Traits")
    lang("tip.witchery_base.hold_shift", "Hold Shift for more info")

    lang(WitcheryBlocks.CANDELABRA_3, "Candelabra")
    lang(WitcheryBlocks.CANDELABRA_5, "Candelabra")
    lang(WitcheryBlocks.CANDELABRA_7, "Candelabra")
    lang(WitcheryBlocks.CANDELABRA_9, "Candelabra")

    lang("rite.witchery_base.enchanted_golden_apple_infusion", "Rite of Infusion")
    lang("rite.witchery_base.enchanted_golden_apple_infusion.info", "Infuse a golden apple with additional healing magic.")

    lang(WitcheryBlocks.CHALICE)
    lang(WitcheryBlocks.FULL_CHALICE)
    lang(WitcheryIngredientItems.BONE_NEEDLE)
    lang(WitcheryIngredientItems.BROOM)
    lang(WitcheryIngredientItems.ENCHANTED_BROOM)
    lang(WitcheryIngredientItems.ATTUNED_STONE)
    lang(WitcheryIngredientItems.CHARGED_ATTUNED_STONE, "Attuned Stone (Charged)")
    lang(WitcheryIngredientItems.WAYSTONE)
    lang(WitcheryIngredientItems.boundWaystone)
    lang(WitcheryIngredientItems.bloodedWaystone)
    lang(WitcheryIngredientItems.mutandis)
    lang(WitcheryIngredientItems.mutandisExtremis)
    lang(WitcheryIngredientItems.QUICKLIME)
    lang(WitcheryIngredientItems.GYPSUM)
    lang(WitcheryIngredientItems.WOOD_ASH)
    lang(WitcheryIngredientItems.BELLADONNA)
    lang(WitcheryIngredientItems.MANDRAKE_ROOT)
    lang(WitcheryBlocks.DEMON_HEART)
    lang(WitcheryIngredientItems.BAT_WOOL, "Wool of Bat")
    lang(WitcheryIngredientItems.DOG_TONGUE, "Tongue of Dog")
    lang(WitcheryGeneralItems.SOFT_CLAY_JAR)
    lang(WitcheryGeneralItems.CLAY_JAR)
    lang(WitcheryFumeItems.FOUL_FUME)
    lang(WitcheryFumeItems.DIAMOND_VAPOR)
    lang(WitcheryFumeItems.VITRIOL_OIL, "Oil of Vitriol")
    lang(WitcheryFumeItems.HORNED_ONE_EXHALE, "Exhale of the Horned One")
    lang(WitcheryFumeItems.GODDESS_BREATH, "Breath of the Goddess")
    lang(WitcheryFumeItems.REBIRTH_HINT, "Hint of Rebirth")
    lang(WitcheryFumeItems.MAGIC_WHIFF, "Whiff of Magic")
    lang(WitcheryFumeItems.MISFORTUNE_REEK, "Reek of Misfortune")
    lang(WitcheryFumeItems.PURITY_ODOR, "Odor of Purity")
    lang(WitcheryFumeItems.GODDESS_TEAR, "Tear of the Goddess")
    lang(WitcheryIngredientItems.REFINED_EVIL)
    lang(WitcheryFumeItems.LUCK_DROP, "Drop of Luck")
    lang(WitcheryBrewItems.REDSTONE_SOUP)
    lang(WitcheryBrewItems.FLYING_OINTMENT)
    lang(WitcheryGeneralItems.anointingPaste)
    lang(
        WitcheryBookItems.CIRCLE_MAGIC_BOOK,
        "${ChatFormatting.ITALIC}${ChatFormatting.BOLD}Witchcraft${ChatFormatting.RESET}${ChatFormatting.ITALIC}: Circle Magic"
    )
    lang(
        WitcheryBookItems.KETTLE_BREWING_BOOK,
        "${ChatFormatting.ITALIC}${ChatFormatting.BOLD}Witchcraft${ChatFormatting.RESET}${ChatFormatting.ITALIC}: Kettle Brewing"
    )
    lang(WitcheryIngredientItems.ODD_PORKCHOP, "Raw Porkchop?")
    lang(WitcheryIngredientItems.COOKED_ODD_PORKCHOP, "Cooked Porkchop?")
    lang(WitcheryBlocks.ROWAN_DOOR)
    lang(WitcheryBlocks.ALDER_DOOR)
    lang(WitcheryBlocks.ALDER_DOOR.asItem().toolTipKey, "Craft with another door to disguise")
    lang("${WitcheryBlocks.ALDER_DOOR.descriptionId}.disguise", "Disguised as ${ChatFormatting.LIGHT_PURPLE}%s")
    lang(WitcheryBlocks.hawthornDoor)
    add("item.witchery_base.bound_waystone.info", "Dimension: %s x: %s y: %s z: %s")
    add("item.witchery_base.rowan_door_key.info", "Dimension: %s x: %s y: %s z: %s")
    lang(WitcheryIngredientItems.DOOR_KEY)
    lang(WitcheryBrewItems.VINES_BREW, "Brew of Vines")
    lang(WitcheryBrewItems.WEBS_BREW, "Brew of Webs")
    lang(WitcheryBrewItems.THORNS_BREW, "Brew of Thorns")
    lang(WitcheryBrewItems.INK_BREW, "Brew of Ink")
    lang(WitcheryBrewItems.SPROUTING_BREW, "Brew of Sprouting")
    lang(WitcheryBrewItems.EROSION_BREW, "Brew of Erosion")
    lang(WitcheryBrewItems.SUBSTITUTION_BREW, "Brew of Substitution")
    lang(WitcheryBrewItems.GROTESQUE_BREW, "Brew of the Grotesque")
    lang(WitcheryGeneralItems.boline)
    lang("${WitcheryGeneralItems.boline.descriptionId}.tip", "Like shears, but can harvest%strapped plants.")
    lang(WitcheryIngredientItems.NULL_CATALYST)
    lang(WitcheryBrewItems.CONGEALED_SPIRIT)
    lang(WitcheryBrewItems.MYSTIC_UNGUENT)
    lang(WitcheryIngredientItems.ROWAN_BERRIES)
    lang(WitcheryFumeItems.ENDER_DEW)
    lang(WitcheryIngredientItems.ARTICHOKE)
    lang(WitcheryIngredientItems.FUME_FILTER)
    lang(WitcheryIngredientItems.IMPREGNATED_LEATHER)
    lang(WitcheryGeneralItems.arthana)
    lang(WitcheryGeneralItems.TAGLOCK_KIT)
    lang(WitcheryGeneralItems.BOUND_TAGLOCK_KIT)
    lang(WitcheryPoppetItems.POPPET)
    lang(WitcheryPoppetItems.EARTH_PROTECTION)
    lang(WitcheryPoppetItems.WATER_PROTECTION)
    lang(WitcheryPoppetItems.STARVATION_PROTECTION)
    lang(WitcheryPoppetItems.FIRE_PROTECTION)
    lang(WitcheryPoppetItems.TOOL_PROTECTION)
    lang(WitcheryPoppetItems.DEATH_PROTECTION)
    lang(WitcheryPoppetItems.voodooProtection)
    lang(WitcheryPoppetItems.ARMOR_PROTECTION)
    lang(WitcheryPoppetItems.VOODOO)
    lang(WitcheryPoppetItems.VAMPIRIC)
    lang(WitcheryPoppetItems.poppetProtectionPoppet, "Voodoo Protection Poppet")
    lang(WitcheryGeneralItems.CIRCLE_TALISMAN)
    lang("${WitcheryGeneralItems.CIRCLE_TALISMAN.descriptionId}.small", "Small")
    lang("${WitcheryGeneralItems.CIRCLE_TALISMAN.descriptionId}.medium", "Medium")
    lang("${WitcheryGeneralItems.CIRCLE_TALISMAN.descriptionId}.large", "Large")
    lang("${WitcheryGeneralItems.CIRCLE_TALISMAN.descriptionId}.ritual_circle_glyph", "Ritual")
    lang("${WitcheryGeneralItems.CIRCLE_TALISMAN.descriptionId}.otherwhere_circle_glyph", "Otherwhere")
    lang("${WitcheryGeneralItems.CIRCLE_TALISMAN.descriptionId}.infernal_circle_glyph", "Infernal")
    lang(WitcheryGeneralItems.DIVINER_WATER)
    lang(WitcheryGeneralItems.DIVINER_LAVA)
    lang(WitcheryIngredientItems.ENT_TWIG)

    lang("item.witchery_base.brew_bag", "Brew Bag")
    add(WitcheryEntities.illusionCreeper, "Creeper")
    add(WitcheryEntities.illusionSpider, "Spider")
    lang(WitcheryEntities.kettleBrew)
    add(WitcheryEntities.huntsmansSpear, "Spear of the Huntsman")
    lang(WitcheryEntities.spectralFamiliar)

    lang(WitcheryBlocks.HEART_GLYPH)
    lang(WitcheryBlocks.GLYPH_RITUAL)
    lang(WitcheryBlocks.GLYPH_OTHERWHERE)
    lang(WitcheryBlocks.GLYPH_INFERNAL)

    add("witchery_base.familiar.set", "Familiar Set")
    add("gui.witchery_base.reset", "Reset")
    add("player_trait.witchery_werewolves.lycanthropy", "Lycanthropy")
    add("player_trait.witchery_vampires.vampirism", "Vampirism")

    lang(WitcheryBlocks.HEART_GLYPH.asItem())
    lang(WitcheryBlocks.GLYPH_RITUAL.asItem())
    lang(WitcheryBlocks.GLYPH_OTHERWHERE.asItem())
    lang(WitcheryBlocks.GLYPH_INFERNAL.asItem())

    lang(WitcheryGeneralItems.polynesiaCharm)
    lang(WitcheryGeneralItems.polynesiaCharm.toolTipKey, "He talks to the animals...")
    lang(WitcheryGeneralItems.devilTongueCharm)
    lang(
        WitcheryGeneralItems.devilTongueCharm.toolTipKey,
        "Even demons find your wit irresistible... most of the time."
    )
    lang(WitcheryEquipmentItems.WITCH_HAT, "Witches' Hat")

    lang(
        "${WitcheryEquipmentItems.WITCH_HAT.descriptionId}.info1",
        "How original... a pointy hat."
    )

    lang(
        "${WitcheryEquipmentItems.WITCH_HAT.descriptionId}.info2",
        "${ChatFormatting.BLUE}+35%% chance of second brew${ChatFormatting.BLACK}"
    )

    for (effect in WitcherySpellEffects.entries) {
        lang(effect)
    }

    lang("item.witchery_base.treefyd_seeds.info", "Plant in the ground to grow Audrey 2, too")
    lang("item.witchery_base.anointing_paste.tip", "Polish a cauldron with magic")

    lang(WitcheryBlocks.belladonnaCrop.asItem())
    lang(WitcheryBlocks.mandrakeCrop.asItem())
    lang(WitcheryBlocks.artichokeCrop.asItem())
    lang(WitcheryBlocks.snowbellCrop.asItem())

    lang(WitcheryBlocks.belladonnaCrop, capitalize(key(WitcheryBlocks.belladonnaCrop).withSuffix("_crops")))
    lang(WitcheryBlocks.mandrakeCrop, capitalize(key(WitcheryBlocks.mandrakeCrop).withSuffix("_crops")))
    lang(WitcheryBlocks.artichokeCrop, capitalize(key(WitcheryBlocks.artichokeCrop).withSuffix("_crops")))
    lang(WitcheryBlocks.snowbellCrop, capitalize(key(WitcheryBlocks.snowbellCrop).withSuffix("_crops")))

    lang(WitcheryBlocks.ALTAR)
    lang(WitcheryBlocks.WITCHES_OVEN)
    lang(WitcheryBlocks.DISTILLERY)
    lang(WitcheryBlocks.KETTLE)
    lang(WitcheryBlocks.POPPET_SHELF)

    for (woodType in arrayOf(WitcheryWoodTypes.ROWAN, WitcheryWoodTypes.ALDER, WitcheryWoodTypes.HAWTHORN)) {
        lang(woodType.log)
        lang(woodType.strippedLog)
        lang(woodType.planks)
        lang(woodType.fence)
        lang(woodType.fenceGate)
        lang(woodType.sapling)
        lang(woodType.leaves)
        lang(woodType.stairs)
        lang(woodType.slab)
        lang(woodType.trapdoor)
        lang(woodType.pressurePlate)
        lang(woodType.button)
        lang(woodType.boat)
        lang(woodType.chestBoat)
        lang(woodType.sign)
        lang(woodType.hangingSign)
        lang(woodType.pottedSapling)
        lang(woodType.wood)
        lang(woodType.strippedWood)

        add(woodType.logsBlockTag, capitalize(woodType.logsBlockTag.location))
        add(woodType.logsItemTag, capitalize(woodType.logsItemTag.location.withSuffix("_")))
    }

    lang(WitcheryBlocks.barrier)

    lang(WitcheryBlocks.SPANISH_MOSS)
    lang(WitcheryBlocks.LEAPING_LILY)

    lang(WitcheryBlocks.EMBER_MOSS)
    lang(WitcheryBlocks.FUME_FUNNEL)
    lang(WitcheryBlocks.FILTERED_FUME_FUNNEL)

    lang(WitcheryEntities.demon)
    lang(WitcheryEntities.enchantedBroom)
    lang(WitcheryEntities.mandrake)

    lang("witchery_base.book.altar_power", "Altar power: ")
    lang(
        "item.witchery_base.kettle_brewing_book.description",
        "${ChatFormatting.DARK_GRAY}1.${ChatFormatting.BLACK} Throw the ingredients into a heated, water-filled kettle. Altars provide power, if needed.\n${ChatFormatting.DARK_GRAY}2.${ChatFormatting.BLACK} Fill the brew into an empty glass bottle."
    )
    lang(
        "item.witchery_base.circle_magic_book.description",
        "${ChatFormatting.DARK_GRAY}1.${ChatFormatting.BLACK} Draw circles using colored chalk, with a heart glyph at the centre. An altar is often needed for power.\n${ChatFormatting.DARK_GRAY}2.${ChatFormatting.BLACK} Drop the foci items into the circle.\n${ChatFormatting.DARK_GRAY}3.${ChatFormatting.BLACK} Activate the heart glyph."
    )
    lang(
        "item.witchery_base.circle_magic_book.chalks",
        "Chalk & sizes:\n7x7, 11x11, 15x15\n${ChatFormatting.GRAY}Ritual${ChatFormatting.BLACK}, ${ChatFormatting.DARK_PURPLE}Otherwhere${ChatFormatting.BLACK}, ${ChatFormatting.DARK_RED}Infernal"
    )
    lang("item.witchery_base.circle_magic_book.any_circles", "Any circles allowed")
    lang(
        "item.witchery_base.circle_magic_book.other_rituals",
        "Other Rituals\n\nRites that do not require a heart glyph altar.\nDraw the circle and drop one of the items required inside of it."
    )

    lang("small_ritual.witchery_base.bind_waystone", "Bind Waystone")
    lang(
        "small_ritual.witchery_base.bind_waystone.description",
        "Bind up to eight waystones to a position, or one to a creature standing in the circle using Altar power."
    )
    lang("small_ritual.witchery_base.transpose", "Transpose")
    lang("small_ritual.witchery_base.transpose.description", "Transpose to a bound waystone.\nStand in the circle.")

    lang("rite.witchery_base.circle_binding", "Rite of Binding")
    lang("rite.witchery_base.circle_binding.info", "Pulls the circles into the talisman.")
    lang("rite.witchery_base.waystone_binding", "Rite of Binding")
    lang("rite.witchery_base.waystone_binding.info", "Binds the Waystone to the location of the ritual.")
    lang("rite.witchery_base.attuned_stone_charging", "Rite of Charging")
    lang("rite.witchery_base.attuned_stone_charging.info", "Charges the Attuned Stone.")
    lang("rite.witchery_base.infusion_charging", "Rite of Charging")
    lang(
        "rite.witchery_base.infusion_charging.info",
        "Recharge infused power by standing in the circle.  Lasts indefinitely, but requires 40 power/s."
    )
    lang("rite.witchery_base.waystone_transposition", "Rite of Transposition")
    lang("rite.witchery_base.waystone_transposition.info", "Teleport to the bound Waystone's location.")
    lang("rite.witchery_base.entity_transposition", "Rite of Transposition")
    lang("rite.witchery_base.entity_transposition.info", "Summon the taglock kit's bound creature or player.")
    lang("rite.witchery_base.ore_transposition", "Rite of Transposition")
    lang("rite.witchery_base.ore_transposition.info", "Transpose iron from the ore below.")
    lang("rite.witchery_base.sanctity", "Rite of Sanctity")
    lang(
        "rite.witchery_base.sanctity.info",
        "Monsters cannot enter the circle. Lasts indefinitely, but requires 16 power/s."
    )
    lang("rite.witchery_base.imprisonment", "Rite of Imprisonment")
    lang(
        "rite.witchery_base.imprisonment.info",
        "Monsters cannot leave the circle. Lasts indefinitely, but requires 16 power/s."
    )
    lang("rite.witchery_base.protection", "Rite of Protection")
    lang(
        "rite.witchery_base.protection.info",
        "Conjure a dome, impenetrable to monsters. Lasts indefinitely, but requires 24 power/s."
    )
    lang("rite.witchery_base.large_protection", "Rite of Protection")
    lang(
        "rite.witchery_base.large_protection.info",
        "Conjure a dome, impenetrable to all. Lasts indefinitely, but requires 28 power/s."
    )
    lang("rite.witchery_base.portable_protection", "Rite of Protection")
    lang("rite.witchery_base.portable_protection.info", "Conjure an impenetrable dome for 60 seconds.")
    lang("rite.witchery_base.earth_wrath", "Rite of Earth's Wrath")
    lang("rite.witchery_base.earth_wrath.info", "Raise a volcano. A lava pool must lie below.")
    lang("rite.witchery_base.sky_wrath", "Rite of Sky's Wrath")
    lang("rite.witchery_base.sky_wrath.info", "Call a focused lightning storm inside the circle.")
    lang("rite.witchery_base.large_sky_wrath", "Rite of Sky's Wrath")
    lang("rite.witchery_base.large_sky_wrath.info", "Call a focused lightning storm outside the circle.")
    lang("rite.witchery_base.total_eclipse", "Rite of Total Eclipse")
    lang("rite.witchery_base.total_eclipse.info", "Block out the sun.")
    lang("rite.witchery_base.broken_earth", "Rite of Broken Earth")
    lang("rite.witchery_base.broken_earth.info", "Part the earth, the position of the foci controls the direction.")
    lang("rite.witchery_base.moving_earth", "Rite of Moving Earth")
    lang("rite.witchery_base.moving_earth.info", "Raise a column of earth.")
    lang("rite.witchery_base.banishing", "Rite of Banishing")
    lang("rite.witchery_base.banishing.info", "Send nearby Demons back to the Pit.")
    lang("rite.witchery_base.demon_summoning", "Rite of Summoning")
    lang("rite.witchery_base.demon_summoning.info", "Call forth a Demon. The inner area must be clear 7x7x4 blocks!")
    lang("rite.witchery_base.wither_summoning", "Rite of Summoning")
    lang("rite.witchery_base.wither_summoning.info", "Call forth a Wither. The inner area must be clear 7x7x4 blocks!")
    lang("rite.witchery_base.sky_broom_infusion", "Rite of Infusion")
    lang("rite.witchery_base.sky_broom_infusion.info", "Perform at night.")
    lang("rite.witchery_base.waystone_copy_binding", "Rite of Binding")
    lang("rite.witchery_base.waystone_copy_binding.info", "Binds the Waystone location on one waystone to another waystone.")
    lang("rite.witchery_base.fertility", "Rite of Fertility")
    lang("rite.witchery_base.fertility.info", "Makes nearby land fertile. Heals sick villagers.")
    lang("rite.witchery_base.blight_curse", "Curse of Blight")
    lang("rite.witchery_base.blight_curse.info", "Makes nearby land infertile and causes sickness.")
    lang("rite.witchery_base.blindness_curse", "Curse of Blindness")
    lang("rite.witchery_base.blindness_curse.info", "Makes nearby creatures blind.")
    lang("rite.witchery_base.earth_hell_curse", "Curse of Hell on Earth")
    lang("rite.witchery_base.earth_hell_curse.info", "Only works in the Overworld at night, requires 200 power/s.")
    lang("rite.witchery_base.witch_summoning", "Rite of Summoning")
    lang("rite.witchery_base.witch_summoning.info", "Summon a witch. The inner area must be clear 7x7x4 blocks!")
    lang("rite.witchery_base.familiar_binding", "Rite of Binding")
    lang("rite.witchery_base.familiar_binding.info", "Binds a familiar to your service")
    lang("rite.witchery_base.spectral_familiar_summoning", "Rite of Summoning")
    lang("rite.witchery_base.spectral_familiar_summoning.info", "Summon a familiar to find things for you. Try giving it a diamond. The inner area must be clear 7x7x4 blocks!")
    lang("rite.witchery_base.familiar_summoning", "Rite of Summoning")
    lang("rite.witchery_base.familiar_summoning.info", "Summon your killed or dismissed familiar")
    lang("rite.witchery_base.corrupt_poppet_curse", "Curse of Corrupt Poppet")
    lang("rite.witchery_base.corrupt_poppet_curse.info", "Destroy voodoo protection of taglocked being. Needs Cat Familiar")
    lang("small_ritual.witchery_base.find_structure", "Locate Village")
    lang("small_ritual.witchery_base.find_structure.description", "Compels the spirit to lead you to the closest village.")
    lang("witchery_base.book.heat_source", "Required Heat: ")

    lang("rite.witchery_base.area_nullified", "Ritual cannot begin, circle magic is being nullified in this area.")
    lang(WitcheryBlocks.VOID_BRAMBLE, "Void Bramble")
    lang(WitcheryBlocks.fluidCauldron, "Witches' Cauldron")
    lang(WitcheryBlocks.creativeAltar)
    lang(WitcheryGeneralItems.subduedSpirit)
    lang(WitcheryGeneralItems.spectralDust)
    lang(WitcheryBookItems.biomesBook, "Book of Biomes")
    lang(WitcheryEntities.wanderingSpirit)
    add(WitcheryEntities.villageSpirit, "Wandering Spirit")
    lang(WitcheryEntities.ent)
    lang(WitcheryEntities.treefyd)
    lang(WitcheryGeneralItems.treefydSeeds, "Treefyd Seed")
    lang(WitcheryIngredientItems.toeOfFrog)

    add(BiomeTags.IS_BEACH, "Beach")
    add(BiomeTags.IS_FOREST, "Forest")
    add(BiomeTags.IS_BADLANDS, "Badlands")
    add(BiomeTags.IS_MOUNTAIN, "Mountain")
    add(BiomeTags.IS_SAVANNA, "Savanna")
    add(BiomeTags.IS_RIVER, "River")
    add(BiomeTags.IS_OCEAN, "Ocean")

    lang("rite.witchery_base.natures_power", "Rite of Nature's Power")
    lang("rite.witchery_base.natures_power.info", "Release nature on a barren area.")

    lang(WitcheryEquipmentItems.WITCH_ROBES)

    lang(
        "${WitcheryEquipmentItems.WITCH_ROBES.descriptionId}.info1",
        "For the discerning witch about town."
    )

    lang(
        "${WitcheryEquipmentItems.WITCH_ROBES.descriptionId}.info2",
        "${ChatFormatting.DARK_PURPLE}Creepers will ignore the wearer.${ChatFormatting.BLACK}\n\n${ChatFormatting.BLUE}+35%% chance of second brew (except necromantic)${ChatFormatting.BLACK}"
    )

    lang(WitcheryIngredientItems.CREEPER_HEART)
    lang(WitcheryBlocks.GLINT_WEED, "Glint Weed")
    lang(WitcheryBrewItems.LOVE_BREW, "Brew of Love")

    lang("rite.witchery_base.unknown_rite", "Unknown rite.")
    lang("rite.witchery_base.missing_item", "Missing foci item.")
    lang("rite.witchery_base.missing_creature_sacrifice", "Missing creature sacrifice.")
    lang("rite.witchery_base.no_altar", "No altar nearby.")
    lang("rite.witchery_base.insufficient_altar_power", "Altar has insufficient power.")
    lang("rite.witchery_base.no_lava", "No lava below.")
    lang("rite.witchery_covens.seer_stone_infusion", "Rite of Infusion")
    lang("rite.witchery_covens.seer_stone_infusion.info", "Infuse a stone to commune with a coven. Perform at Night")

    lang(WitcheryBrewItems.FROST_BREW, "Brew of Frost")
    lang(WitcheryBrewItems.DEPTHS_BREW, "Brew of the Depths")
    lang(WitcheryBrewItems.frogsTongueBrew, "Brew of Frog's Tongue")
    lang(WitcheryIngredientItems.icyNeedle)
    lang(WitcheryIngredientItems.FROZEN_HEART)
    lang(WitcheryEquipmentItems.icySlippers)
    lang(
        "${WitcheryEquipmentItems.icySlippers.descriptionId}.info1", "Cool to the touch.\n\n" +
                "${ChatFormatting.DARK_PURPLE}Freezes nearby water and${ChatFormatting.BLACK}\n" +
                "${ChatFormatting.DARK_PURPLE}turns lava to obsidian (damages shoes)${ChatFormatting.BLACK}\n." +
                "${ChatFormatting.DARK_PURPLE}Can trigger Ice Pressure Plates.${ChatFormatting.BLACK}"
    )

    lang(WitcheryBlocks.WICKER_BUNDLE)
    lang(WitcheryBlocks.BLOODIED_WICKER_BUNDLE)
    lang(WitcheryFumeItems.DEMONIC_BLOOD)
    lang(WitcheryEntities.hornedHuntsman)

    lang(
        "item.witchery_base.taglock_kit.player_absent",
        "Cannot get taglocks for the following players not in this world: %s."
    )
    lang("item.witchery_base.taglock_kit.own_taglock", "Cannot remove your own taglock.")

    lang(
        "herbology_description.witchery_base.belladonna_flower",
        "Deadly nightshade, so is this plant known, and deadly poisons from it grown. It grows in tilled earth in stages. Tall grass yields seeds."
    )
    lang(
        "herbology_description.witchery_base.ember_moss",
        "A plant with a unique defense, when disturbed it bursts into flames. Harvest with shears. It can live anywhere, but spreads only on grass, dirt and sand. Mutate this plant from another with Mutandis."
    )
    lang(
        "herbology_description.witchery_base.glint_weed",
        "Emits an unearthly glow that illuminates it's surround. It can live anywhere, but spreads only on grass, dirt and sand. Mutate this plant from another with Mutandis."
    )
    lang(
        "herbology_description.witchery_base.mandrake_root",
        "It's parsnip-shaped root has the look of a man. Harvest at night, lest it waken and scream. It grows in tilled earth in stages. Tall grass yields seeds."
    )
    lang(
        "herbology_description.witchery_base.snowbell_flower",
        "A curious plant, cold as the snow, freezes moisture as it grows. It grows in tilled earth in stages. Tall grass yields seeds."
    )
    lang(
        "herbology_description.witchery_base.spanish_moss",
        "A creeper-like moss that grows best on trees, forms the best poppets that can be. Harvest with shears to keep it intact. Mutate this plant from another with Mutandis."
    )
    lang(
        "herbology_description.witchery_base.wild_bramble",
        "This thorny bramble spreads around, when you try to pull it down. Mutate this plant from cactus and spanish moss."
    )
    lang(
        "herbology_description.witchery_base.ender_bramble",
        "This strange bramble keeps creatures at bay; for when they get close it teleports them away. Mutate this plant from sugar cane and spanish moss."
    )
    lang(
        "herbology_description.witchery_base.void_bramble",
        "This strange bramble keeps creatures at bay; for when they get close it teleports them away. Created and fueled with magic no rituals will function near to it."
    )
    lang(
        "herbology_description.witchery_base.artichoke_globe",
        "A water-bred plant with strange effect, fills the belly then empties it. It grows on still water in stages. Tall grass yields seeds."
    )
    lang(
        "herbology_description.witchery_base.alder_sapling",
        "The alder wood appears to bleed when cut, this tree brings misfortune to all. Mutate the sapling from another plant with Mutandis."
    )
    lang(
        "herbology_description.witchery_base.hawthorn_sapling",
        "Hawthorn is the tree of purity, it has a long history in the field of herbalism. Mutate the sapling from another plant with Mutandis."
    )
    lang(
        "herbology_description.witchery_base.rowan_sapling",
        "The rowan, or mountain-ash has an affinity with magic other trees seldom match. Mutate the sapling from another plant with Mutandis."
    )

    lang("rite.witchery_base.misfortune_curse", "Curse of Misfortune")
    lang("rite.witchery_base.misfortune_curse.info", "Curse the taglocked being. Perform in a storm.")
    lang("rite.witchery_base.misfortune_curse_removal", "Rite of Remove Curse")
    lang(
        "rite.witchery_base.misfortune_curse_removal.info",
        "Cleanse the taglocked being of misfortune. Things may get worse."
    )
    lang("rite.witchery_base.broiling", "Rite of Broiling")
    lang("rite.witchery_base.broiling.info", "Cooks any food placed in the circle. May overcook food.")
    lang("rite.witchery_base.circle_center_unclear", "The area around the central glyph is not clear of blocks.")

    lang("entity.witchery_base.ent.name", "Ent")

    lang("item.witchery_base.taglock_kit.player_noticed_taglock", "Failed to get taglock, other player noticed!")
    lang("item.witchery_base.taglock_kit.noticed_taglock", "Someone just tried to take a taglock from you, but failed!")

    lang(WitcheryIngredientItems.DOOR_KEYRING, "Rowan Keyring")
    lang(WitcheryBlocks.STATUE_GODDESS, "Statue of The Goddess")
    lang("rite.witchery_base.insanity_curse", "Curse of Insanity")
    lang("rite.witchery_base.insanity_curse.info", "Curse the taglocked being with monster visions. Perform in a storm.")
    lang("rite.witchery_base.insanity_curse_removal", "Rite of Remove Curse")
    lang("rite.witchery_base.insanity_curse_removal.info", "Cleanse the taglocked being of insanity. Things may get worse.")
    lang("block.witchery_base.statue_of_the_goddess.curse_removal", "The Goddess cures your %s.")
    lang("curse.witchery_base.misfortune.goddess_removal", "misfortune")
    lang("curse.witchery_base.insanity.goddess_removal", "insanity")
    lang("curse.witchery_base.sinking.goddess_removal", "sinking problem")
    lang("curse.witchery_base.overheating.goddess_removal", "temperature problem")

    lang(WitcheryMobEffects.insanity)

    for (effectId in PotionInsanity.EFFECTS) {
        add(
            PotionInsanity.insanityDescriptionId(effectId),
            capitalize(effectId),
        )
    }

    lang(WitcheryIngredientItems.WORMY_APPLE)

    lang(WitcheryIngredientItems.QUARTZ_SPHERE)
    lang(WitcheryIngredientItems.HAPPENSTANCE_OIL)

    lang(WitcheryBlocks.ENDER_BRAMBLE)
    lang(WitcheryBlocks.WILD_BRAMBLE)

    lang("rite.witchery_base.sinking_curse", "Curse of Sinking")
    lang("rite.witchery_base.sinking_curse.info", "Curse the taglocked being with extra weight. Perform in a storm.")
    lang("rite.witchery_base.sinking_curse_removal", "Rite of Remove Curse")
    lang("rite.witchery_base.sinking_curse_removal.info", "Cleanse the taglocked being of sinking. Things may get worse.")

    lang("entity.witchery_base.coven_witch.name", "Coven Witch")
    lang("rite.witchery_base.overheating_curse", "Curse of Overheating")
    lang("rite.witchery_base.overheating_curse.info", "Curse the taglocked being to overheat.")
    lang("rite.witchery_base.overheating_curse_removal", "Rite of Remove Curse")
    lang(
        "rite.witchery_base.overheating_curse_removal.info",
        "Cleanse the taglocked being of overheating. Things may get worse."
    )
    lang("rite.witchery_base.invalid_dimension", "The rite cannot be performed in this dimension.")
    lang("rite.witchery_base.weak_coven", "You require more coven members to perform this rite.")
    lang("rite.witchery_base.no_biome_note", "Biome note can not be empty.")
    lang("rite.witchery_base.glyphic_transformation", "Rite of Glyphic Transformation")
    lang("rite.witchery_base.glyphic_transformation.info", "Drop chalk of the desired color, 1=small, 2=medium, 3=large.")

    lang("curse.witchery_base.misfortune", "Curse of Misfortune")
    lang("curse.witchery_base.insanity", "Curse of Insanity")
    lang("curse.witchery_brewing.sinking", "Curse of Sinking")
    lang("curse.witchery_brewing.overheating", "Curse of Overheating")

    lang("witchery_base.curses.no_curses", "No curses.")
    lang("witchery_base.familiar.no_familiar", "No familiar.")
    lang("witchery_base.familiar.familiar", "%s familiar called %s.")

    lang("rite.witchery_base.optional", "(optional)")
    lang("chant.witchery_base.no_place_like_home", "There's no place like home")
    lang("chant.witchery_base.unknown_chant", "Unknown chant")
    lang("rite.witchery_base.manifestation.countdown", "You feel less corporeal, only %s seconds remain.")
    lang("rite.witchery_base.slipper_cooldown", "Nothing happens (wait %s minute(s)).")
    lang("rite.witchery_base.forestation", "Rite of the Forest")
    lang("rite.witchery_base.forestation.info", "Grow a forest, replace the sapling for the desired type.")
    lang("rite.witchery_base.rite_too_far", "The rite cannot be performed so far away (a large coven may be needed).")

    lang(WitcheryGeneralItems.spearOfTheHuntsman, "Spear of the Huntsman")
    lang("entity.witchery_base.spear_of_the_huntsman.name", "Spear of the Huntsman")
    lang(
        "item.witchery_base.spear_of_the_huntsman.tip",
        "${ChatFormatting.DARK_PURPLE}Can summon a wolf, if struck while blocking${ChatFormatting.BLACK}."
    )

    lang("item.witchery_base.taglock_kit.unbound", "Not bound")
    lang("item.witchery_base.taglock_kit.taglock_merge", "${ChatFormatting.ITALIC}Stack %s${ChatFormatting.ITALIC} on to bind${ChatFormatting.RESET}")
    lang("item.witchery_base.vampiric_poppet.info", "%s -> %s")
    lang("item.witchery_base.vampiric_poppet.target_taglock_merge", "${ChatFormatting.ITALIC}Stack %s${ChatFormatting.ITALIC} on to bind to target destination${ChatFormatting.RESET}")

    lang(WitcheryFumeItems.PURIFIED_MILK, "Purified Milk")

    lang("rite.witchery_base.magic_dissipating", "Something is dissipating the magic.")

    lang(WitcheryBlocks.OCCLUDED_SUMMONS_STATUE, "Statue of Occluded Summons")
    lang(WitcheryBlocks.BROKEN_CURSES_STATUE, "Statue of Broken Curses")

    lang("rite.witchery_base.player_statue_binding", "Rite of Binding")
    lang("rite.witchery_base.player_statue_binding.info", "Binds a person in the circle to the statue.")
    lang("rite.witchery_base.player_waystone_binding", "Rite of Binding")
    lang("rite.witchery_base.player_waystone_binding.info", "Create a Blooded Waystone bound to the location of a creature.")

    for (earmuffHolder in WitcheryEquipmentItems.EARMUFFS.values) {
        lang(earmuffHolder.get())
    }

    lang(ItemEarmuffs.TOOLTIP_KEY, "Protection from Mandrakes")

    lang(BlockStatueGoddess.AND_TRANSLATION_KEY, BlockStatueGoddess.AND_LITERAL)
    lang(OR_TRANSLATION_KEY, OR_LITERAL)

    lang(WitcheryGeneralItems.CREATIVE_MEDALLION, "Medallion of Blood and Beast")
    lang(
        WitcheryGeneralItems.CREATIVE_MEDALLION.toolTipKey,
        "${modContainer.modInfo.displayName} creative token%sAllows you to use features of the mod without progressing to them."
    )

    lang(WitcheryMobEffects.GROTESQUE)
    lang(WitcheryMobEffects.ENSLAVED)

    for (spawnEgg in WitcheryEntities.spawnEggRegistrar.entries) {
        lang(spawnEgg)
    }

    add(TrappedPlants.DESCRIPTION_ID, "Trapped Plant with %s")

    lang("item.witchery_base.biomes_book.rainfall", "> Rainfall: %s")
    lang("item.witchery_base.biomes_book.snows", "> Snows: %s")
    lang("item.witchery_base.biomes_book.lightning", "> Lightning: %s")
    lang("item.witchery_base.biomes_book.temperature", "> Temperature: %s")
    lang("item.witchery_base.biomes_book.humid_temperature", "> Temperature: %s (Humid)")
    lang("witchery_base.no", "No")
    lang("witchery_base.yes", "Yes")

    datapack(WitcheryFeatureFlags.ENCHANTED_GOLDEN_APPLE_INFUSION_RITE, "Enchanted Golden Apple Rite")
    datapack(WitcheryFeatureFlags.STATUE_OF_THE_GODDESS_RECIPE, "Statue of The Goddess Recipe")
    datapack(WitcheryFeatureFlags.VOID_BRAMBLE_RECIPE, "Void Bramble Recipe")

    datapackDescription(WitcheryFeatureFlags.ENCHANTED_GOLDEN_APPLE_INFUSION_RITE, "Add a Rite of Infusion for Enchanted Golden Apples")
    datapackDescription(WitcheryFeatureFlags.STATUE_OF_THE_GODDESS_RECIPE, "Add a recipe for the Statue of The Goddess")
    datapackDescription(WitcheryFeatureFlags.VOID_BRAMBLE_RECIPE, "Add a recipe for Void Brambles")

    lang(ConfigurableFeatureManager.OPTIONAL_NAME_KEY, "Optional")
}
