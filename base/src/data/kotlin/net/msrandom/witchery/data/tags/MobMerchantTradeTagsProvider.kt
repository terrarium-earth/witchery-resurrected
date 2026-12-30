package net.msrandom.witchery.data.tags

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.TagsProvider
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.data.trades.APPLE_BROWN_MUSHROOM
import net.msrandom.witchery.data.trades.APPLE_DIAMOND
import net.msrandom.witchery.data.trades.APPLE_EMERALD
import net.msrandom.witchery.data.trades.APPLE_RED_MUSHROOM
import net.msrandom.witchery.data.trades.APPLE_SADDLE
import net.msrandom.witchery.data.trades.WOLF_BEEF_BONE
import net.msrandom.witchery.data.trades.BEEF_COBWEB
import net.msrandom.witchery.data.trades.BEEF_DIAMOND
import net.msrandom.witchery.data.trades.BEEF_EMERALD
import net.msrandom.witchery.data.trades.BEEF_STRING
import net.msrandom.witchery.data.trades.BLAZE_ROD_DEMON_HEART
import net.msrandom.witchery.data.trades.BLAZE_ROD_ENCHANTED_BOOK
import net.msrandom.witchery.data.trades.BLAZE_ROD_REDSTONE_SOUP
import net.msrandom.witchery.data.trades.BLAZE_ROD_SPECTRAL_DUST
import net.msrandom.witchery.data.trades.BLAZE_ROD_TONGUE_OF_DOG
import net.msrandom.witchery.data.trades.BROWN_MUSHROOM_ARTICHOKE
import net.msrandom.witchery.data.trades.BROWN_MUSHROOM_BELLADONNA
import net.msrandom.witchery.data.trades.BROWN_MUSHROOM_BIRCH_SAPLING
import net.msrandom.witchery.data.trades.BROWN_MUSHROOM_BONE
import net.msrandom.witchery.data.trades.BROWN_MUSHROOM_CACTUS
import net.msrandom.witchery.data.trades.BROWN_MUSHROOM_CARROT
import net.msrandom.witchery.data.trades.BROWN_MUSHROOM_CLAY_BALL
import net.msrandom.witchery.data.trades.BROWN_MUSHROOM_DOG_TONGUE
import net.msrandom.witchery.data.trades.BROWN_MUSHROOM_FLINT
import net.msrandom.witchery.data.trades.BROWN_MUSHROOM_GOLD_NUGGET
import net.msrandom.witchery.data.trades.BROWN_MUSHROOM_IRON_INGOT
import net.msrandom.witchery.data.trades.BROWN_MUSHROOM_JUNGLE_SAPLING
import net.msrandom.witchery.data.trades.BROWN_MUSHROOM_MANDRAKE_ROOT
import net.msrandom.witchery.data.trades.BROWN_MUSHROOM_OAK_SAPLING
import net.msrandom.witchery.data.trades.BROWN_MUSHROOM_POISONOUS_POTATO
import net.msrandom.witchery.data.trades.BROWN_MUSHROOM_POTATO
import net.msrandom.witchery.data.trades.BROWN_MUSHROOM_SPRUCE_SAPLING
import net.msrandom.witchery.data.trades.BROWN_MUSHROOM_SUGAR_CANE
import net.msrandom.witchery.data.trades.CARROT_BROWN_MUSHROOM
import net.msrandom.witchery.data.trades.CARROT_DIAMOND
import net.msrandom.witchery.data.trades.CARROT_EMERALD
import net.msrandom.witchery.data.trades.CARROT_RED_MUSHROOM
import net.msrandom.witchery.data.trades.CARROT_SADDLE
import net.msrandom.witchery.data.trades.WOLF_CHICKEN_BONE
import net.msrandom.witchery.data.trades.CHICKEN_COBWEB
import net.msrandom.witchery.data.trades.CHICKEN_DIAMOND
import net.msrandom.witchery.data.trades.CHICKEN_EMERALD
import net.msrandom.witchery.data.trades.CHICKEN_STRING
import net.msrandom.witchery.data.trades.COD_COBWEB
import net.msrandom.witchery.data.trades.COD_STRING
import net.msrandom.witchery.data.trades.COD_spectralDust
import net.msrandom.witchery.data.trades.DEMON_ENCHANTED_BOOK
import net.msrandom.witchery.data.trades.DEMON_HEART
import net.msrandom.witchery.data.trades.DEMON_REDSTONE_SOUP
import net.msrandom.witchery.data.trades.DEMON_SPECTRAL_DUST
import net.msrandom.witchery.data.trades.DEMON_TONGUE_OF_DOG
import net.msrandom.witchery.data.trades.DIAMOND_DEMON_HEART
import net.msrandom.witchery.data.trades.DIAMOND_ENCHANTED_BOOK
import net.msrandom.witchery.data.trades.DIAMOND_REDSTONE_SOUP
import net.msrandom.witchery.data.trades.DIAMOND_SPECTRAL_DUST
import net.msrandom.witchery.data.trades.DIAMOND_TONGUE_OF_DOG
import net.msrandom.witchery.data.trades.EMERALD_DEMON_HEART
import net.msrandom.witchery.data.trades.EMERALD_ENCHANTED_BOOK
import net.msrandom.witchery.data.trades.EMERALD_REDSTONE_SOUP
import net.msrandom.witchery.data.trades.EMERALD_SPECTRAL_DUST
import net.msrandom.witchery.data.trades.EMERALD_TONGUE_OF_DOG
import net.msrandom.witchery.data.trades.GOLD_INGOT_BLACKSTONE
import net.msrandom.witchery.data.trades.GOLD_INGOT_CRYING_OBSIDIAN
import net.msrandom.witchery.data.trades.GOLD_INGOT_DEMON_HEART
import net.msrandom.witchery.data.trades.GOLD_INGOT_ENCHANTED_BOOK
import net.msrandom.witchery.data.trades.GOLD_INGOT_GRAVEL
import net.msrandom.witchery.data.trades.GOLD_INGOT_NETHER_BRICK
import net.msrandom.witchery.data.trades.GOLD_INGOT_OBSIDIAN
import net.msrandom.witchery.data.trades.GOLD_INGOT_QUARTZ
import net.msrandom.witchery.data.trades.GOLD_INGOT_REDSTONE_SOUP
import net.msrandom.witchery.data.trades.GOLD_INGOT_SOUL_SAND
import net.msrandom.witchery.data.trades.GOLD_INGOT_SPECTRAL_DUST
import net.msrandom.witchery.data.trades.GOLD_INGOT_TONGUE_OF_DOG
import net.msrandom.witchery.data.trades.GUNPOWDER_ARTICHOKE
import net.msrandom.witchery.data.trades.GUNPOWDER_BELLADONNA
import net.msrandom.witchery.data.trades.GUNPOWDER_BIRCH_SAPLING
import net.msrandom.witchery.data.trades.GUNPOWDER_BONE
import net.msrandom.witchery.data.trades.GUNPOWDER_CACTUS
import net.msrandom.witchery.data.trades.GUNPOWDER_CARROT
import net.msrandom.witchery.data.trades.GUNPOWDER_CLAY_BALL
import net.msrandom.witchery.data.trades.GUNPOWDER_DOG_TONGUE
import net.msrandom.witchery.data.trades.GUNPOWDER_FLINT
import net.msrandom.witchery.data.trades.GUNPOWDER_GOLD_NUGGET
import net.msrandom.witchery.data.trades.GUNPOWDER_IRON_INGOT
import net.msrandom.witchery.data.trades.GUNPOWDER_JUNGLE_SAPLING
import net.msrandom.witchery.data.trades.GUNPOWDER_MANDRAKE_ROOT
import net.msrandom.witchery.data.trades.GUNPOWDER_OAK_SAPLING
import net.msrandom.witchery.data.trades.GUNPOWDER_POISONOUS_POTATO
import net.msrandom.witchery.data.trades.GUNPOWDER_POTATO
import net.msrandom.witchery.data.trades.GUNPOWDER_SPRUCE_SAPLING
import net.msrandom.witchery.data.trades.GUNPOWDER_SUGAR_CANE
import net.msrandom.witchery.data.trades.GUNPOWDER_spectralDust
import net.msrandom.witchery.data.trades.MAGMA_CREAM_DEMON_HEART
import net.msrandom.witchery.data.trades.MAGMA_CREAM_ENCHANTED_BOOK
import net.msrandom.witchery.data.trades.MAGMA_CREAM_REDSTONE_SOUP
import net.msrandom.witchery.data.trades.MAGMA_CREAM_SPECTRAL_DUST
import net.msrandom.witchery.data.trades.MAGMA_CREAM_TONGUE_OF_DOG
import net.msrandom.witchery.data.trades.MILK_BUCCKET_ARTICHOKE
import net.msrandom.witchery.data.trades.MILK_BUCCKET_BELLADONNA
import net.msrandom.witchery.data.trades.MILK_BUCCKET_BIRCH_SAPLING
import net.msrandom.witchery.data.trades.MILK_BUCCKET_BONE
import net.msrandom.witchery.data.trades.MILK_BUCCKET_CACTUS
import net.msrandom.witchery.data.trades.MILK_BUCCKET_CARROT
import net.msrandom.witchery.data.trades.MILK_BUCCKET_CLAY_BALL
import net.msrandom.witchery.data.trades.MILK_BUCCKET_DOG_TONGUE
import net.msrandom.witchery.data.trades.MILK_BUCCKET_FLINT
import net.msrandom.witchery.data.trades.MILK_BUCCKET_GOLD_NUGGET
import net.msrandom.witchery.data.trades.MILK_BUCCKET_IRON_INGOT
import net.msrandom.witchery.data.trades.MILK_BUCCKET_JUNGLE_SAPLING
import net.msrandom.witchery.data.trades.MILK_BUCCKET_MANDRAKE_ROOT
import net.msrandom.witchery.data.trades.MILK_BUCCKET_OAK_SAPLING
import net.msrandom.witchery.data.trades.MILK_BUCCKET_POISONOUS_POTATO
import net.msrandom.witchery.data.trades.MILK_BUCCKET_POTATO
import net.msrandom.witchery.data.trades.MILK_BUCCKET_SPRUCE_SAPLING
import net.msrandom.witchery.data.trades.MILK_BUCCKET_SUGAR_CANE
import net.msrandom.witchery.data.trades.WOLF_PORKCHOP_BONE
import net.msrandom.witchery.data.trades.PORKCHOP_COBWEB
import net.msrandom.witchery.data.trades.PORKCHOP_DIAMOND
import net.msrandom.witchery.data.trades.PORKCHOP_EMERALD
import net.msrandom.witchery.data.trades.PORKCHOP_STRING
import net.msrandom.witchery.data.trades.POTATO_BROWN_MUSHROOM
import net.msrandom.witchery.data.trades.POTATO_DIAMOND
import net.msrandom.witchery.data.trades.POTATO_EMERALD
import net.msrandom.witchery.data.trades.POTATO_RED_MUSHROOM
import net.msrandom.witchery.data.trades.RED_MUSHROOM_ARTICHOKE
import net.msrandom.witchery.data.trades.RED_MUSHROOM_BELLADONNA
import net.msrandom.witchery.data.trades.RED_MUSHROOM_BIRCH_SAPLING
import net.msrandom.witchery.data.trades.RED_MUSHROOM_BONE
import net.msrandom.witchery.data.trades.RED_MUSHROOM_CACTUS
import net.msrandom.witchery.data.trades.RED_MUSHROOM_CARROT
import net.msrandom.witchery.data.trades.RED_MUSHROOM_CLAY_BALL
import net.msrandom.witchery.data.trades.RED_MUSHROOM_DOG_TONGUE
import net.msrandom.witchery.data.trades.RED_MUSHROOM_FLINT
import net.msrandom.witchery.data.trades.RED_MUSHROOM_GOLD_NUGGET
import net.msrandom.witchery.data.trades.RED_MUSHROOM_IRON_INGOT
import net.msrandom.witchery.data.trades.RED_MUSHROOM_JUNGLE_SAPLING
import net.msrandom.witchery.data.trades.RED_MUSHROOM_MANDRAKE_ROOT
import net.msrandom.witchery.data.trades.RED_MUSHROOM_OAK_SAPLING
import net.msrandom.witchery.data.trades.RED_MUSHROOM_POISONOUS_POTATO
import net.msrandom.witchery.data.trades.RED_MUSHROOM_POTATO
import net.msrandom.witchery.data.trades.RED_MUSHROOM_SPRUCE_SAPLING
import net.msrandom.witchery.data.trades.RED_MUSHROOM_SUGAR_CANE
import net.msrandom.witchery.data.trades.WHEAT_SADDLE
import net.msrandom.witchery.data.trades.appleArtichoke
import net.msrandom.witchery.data.trades.appleBelladonna
import net.msrandom.witchery.data.trades.appleBirchSapling
import net.msrandom.witchery.data.trades.appleBone
import net.msrandom.witchery.data.trades.appleCactus
import net.msrandom.witchery.data.trades.appleCarrot
import net.msrandom.witchery.data.trades.appleClayBall
import net.msrandom.witchery.data.trades.appleDogTongue
import net.msrandom.witchery.data.trades.appleFlint
import net.msrandom.witchery.data.trades.appleGoldNugget
import net.msrandom.witchery.data.trades.appleIronIngot
import net.msrandom.witchery.data.trades.appleJungleSapling
import net.msrandom.witchery.data.trades.appleMandrakeRoot
import net.msrandom.witchery.data.trades.appleOakSapling
import net.msrandom.witchery.data.trades.applePoisonousPotato
import net.msrandom.witchery.data.trades.applePotato
import net.msrandom.witchery.data.trades.appleSpruceSapling
import net.msrandom.witchery.data.trades.appleStandard
import net.msrandom.witchery.data.trades.appleSugarCane
import net.msrandom.witchery.data.trades.appleTreefyd
import net.msrandom.witchery.data.trades.batStandard
import net.msrandom.witchery.data.trades.batTreefyd
import net.msrandom.witchery.data.trades.batWoolOfBat
import net.msrandom.witchery.data.trades.beefArtichoke
import net.msrandom.witchery.data.trades.beefBelladonna
import net.msrandom.witchery.data.trades.beefBirchSapling
import net.msrandom.witchery.data.trades.beefBone
import net.msrandom.witchery.data.trades.beefCactus
import net.msrandom.witchery.data.trades.beefCarrot
import net.msrandom.witchery.data.trades.beefClayBall
import net.msrandom.witchery.data.trades.beefDogTongue
import net.msrandom.witchery.data.trades.beefFlint
import net.msrandom.witchery.data.trades.beefGoldNugget
import net.msrandom.witchery.data.trades.beefIronIngot
import net.msrandom.witchery.data.trades.beefJungleSapling
import net.msrandom.witchery.data.trades.beefMandrakeRoot
import net.msrandom.witchery.data.trades.beefOakSapling
import net.msrandom.witchery.data.trades.beefPoisonousPotato
import net.msrandom.witchery.data.trades.beefPotato
import net.msrandom.witchery.data.trades.beefSpruceSapling
import net.msrandom.witchery.data.trades.beefStandard
import net.msrandom.witchery.data.trades.beefSugarCane
import net.msrandom.witchery.data.trades.beefTreefyd
import net.msrandom.witchery.data.trades.beefWoolOfBat
import net.msrandom.witchery.data.trades.brownMushroomStandard
import net.msrandom.witchery.data.trades.brownMushroomTreefydSeeds
import net.msrandom.witchery.data.trades.carrotArtichoke
import net.msrandom.witchery.data.trades.carrotBelladonna
import net.msrandom.witchery.data.trades.carrotBirchSapling
import net.msrandom.witchery.data.trades.carrotBone
import net.msrandom.witchery.data.trades.carrotCactus
import net.msrandom.witchery.data.trades.carrotClayBall
import net.msrandom.witchery.data.trades.carrotDogTongue
import net.msrandom.witchery.data.trades.carrotFlint
import net.msrandom.witchery.data.trades.carrotGoldNugget
import net.msrandom.witchery.data.trades.carrotIronIngot
import net.msrandom.witchery.data.trades.carrotJungleSapling
import net.msrandom.witchery.data.trades.carrotMandrakeRoot
import net.msrandom.witchery.data.trades.carrotOakSapling
import net.msrandom.witchery.data.trades.carrotPoisonousPotato
import net.msrandom.witchery.data.trades.carrotPotato
import net.msrandom.witchery.data.trades.carrotSpruceSapling
import net.msrandom.witchery.data.trades.carrotStandard
import net.msrandom.witchery.data.trades.carrotSugarCane
import net.msrandom.witchery.data.trades.carrotTreefyd
import net.msrandom.witchery.data.trades.catStandard
import net.msrandom.witchery.data.trades.catTreefyd
import net.msrandom.witchery.data.trades.chickenArtichoke
import net.msrandom.witchery.data.trades.chickenBelladonna
import net.msrandom.witchery.data.trades.chickenBirchSapling
import net.msrandom.witchery.data.trades.chickenBone
import net.msrandom.witchery.data.trades.chickenCactus
import net.msrandom.witchery.data.trades.chickenCarrot
import net.msrandom.witchery.data.trades.chickenClayBall
import net.msrandom.witchery.data.trades.chickenDogTongue
import net.msrandom.witchery.data.trades.chickenFlint
import net.msrandom.witchery.data.trades.chickenGoldNugget
import net.msrandom.witchery.data.trades.chickenIronIngot
import net.msrandom.witchery.data.trades.chickenJungleSapling
import net.msrandom.witchery.data.trades.chickenMandrakeRoot
import net.msrandom.witchery.data.trades.chickenOakSapling
import net.msrandom.witchery.data.trades.chickenPoisonousPotato
import net.msrandom.witchery.data.trades.chickenPotato
import net.msrandom.witchery.data.trades.chickenSpruceSapling
import net.msrandom.witchery.data.trades.chickenStandard
import net.msrandom.witchery.data.trades.chickenSugarCane
import net.msrandom.witchery.data.trades.chickenTreefyd
import net.msrandom.witchery.data.trades.codArtichoke
import net.msrandom.witchery.data.trades.codBelladonna
import net.msrandom.witchery.data.trades.codBirchSapling
import net.msrandom.witchery.data.trades.codBone
import net.msrandom.witchery.data.trades.codCactus
import net.msrandom.witchery.data.trades.codCarrot
import net.msrandom.witchery.data.trades.codClayBall
import net.msrandom.witchery.data.trades.codCreeperHeart
import net.msrandom.witchery.data.trades.codDogTongue
import net.msrandom.witchery.data.trades.codFlint
import net.msrandom.witchery.data.trades.codGoldNugget
import net.msrandom.witchery.data.trades.codIronIngot
import net.msrandom.witchery.data.trades.codJungleSapling
import net.msrandom.witchery.data.trades.codMandrakeRoot
import net.msrandom.witchery.data.trades.codOakSapling
import net.msrandom.witchery.data.trades.codPoisonousPotato
import net.msrandom.witchery.data.trades.codPotato
import net.msrandom.witchery.data.trades.codSpruceSapling
import net.msrandom.witchery.data.trades.codStandard
import net.msrandom.witchery.data.trades.codSugarCane
import net.msrandom.witchery.data.trades.codTreefyd
import net.msrandom.witchery.data.trades.creeperHeart
import net.msrandom.witchery.data.trades.creeperSpectralDust
import net.msrandom.witchery.data.trades.creeperStandard
import net.msrandom.witchery.data.trades.creeperTreefydSeeds
import net.msrandom.witchery.data.trades.goldIngotFireResistencePotion
import net.msrandom.witchery.data.trades.goldIngotFireResistenceSplashPotion
import net.msrandom.witchery.data.trades.goldIngotIronBoots
import net.msrandom.witchery.data.trades.goldIngotIronNugget
import net.msrandom.witchery.data.trades.goldIngotLeather
import net.msrandom.witchery.data.trades.goldIngotSoulSpeedEnchantedBook
import net.msrandom.witchery.data.trades.goldIngotSpectralArrow
import net.msrandom.witchery.data.trades.goldIngotString
import net.msrandom.witchery.data.trades.goldIngotWaterBottle
import net.msrandom.witchery.data.trades.gunpowderCreeperHeart
import net.msrandom.witchery.data.trades.gunpowderTreefydSeeds
import net.msrandom.witchery.data.trades.horseSaddle
import net.msrandom.witchery.data.trades.horseStandard
import net.msrandom.witchery.data.trades.horseTreefyd
import net.msrandom.witchery.data.trades.meatStandard
import net.msrandom.witchery.data.trades.milkBucketTreefydSeeds
import net.msrandom.witchery.data.trades.mooshroomStandard
import net.msrandom.witchery.data.trades.mooshroomTreefyd
import net.msrandom.witchery.data.trades.pigBrownMushroom
import net.msrandom.witchery.data.trades.pigDiamond
import net.msrandom.witchery.data.trades.pigEmerald
import net.msrandom.witchery.data.trades.pigRedMushroom
import net.msrandom.witchery.data.trades.pigStandard
import net.msrandom.witchery.data.trades.pigTreefyd
import net.msrandom.witchery.data.trades.piglinEquipment
import net.msrandom.witchery.data.trades.piglinFireResistencePotion
import net.msrandom.witchery.data.trades.piglinStandard1
import net.msrandom.witchery.data.trades.piglinStandard2
import net.msrandom.witchery.data.trades.piglinStandard3
import net.msrandom.witchery.data.trades.porkchopArtichoke
import net.msrandom.witchery.data.trades.porkchopBelladonna
import net.msrandom.witchery.data.trades.porkchopBirchSapling
import net.msrandom.witchery.data.trades.porkchopBone
import net.msrandom.witchery.data.trades.porkchopCactus
import net.msrandom.witchery.data.trades.porkchopCarrot
import net.msrandom.witchery.data.trades.porkchopClayBall
import net.msrandom.witchery.data.trades.porkchopDogTongue
import net.msrandom.witchery.data.trades.porkchopFlint
import net.msrandom.witchery.data.trades.porkchopGoldNugget
import net.msrandom.witchery.data.trades.porkchopIronIngot
import net.msrandom.witchery.data.trades.porkchopJungleSapling
import net.msrandom.witchery.data.trades.porkchopMandrakeRoot
import net.msrandom.witchery.data.trades.porkchopOakSapling
import net.msrandom.witchery.data.trades.porkchopPoisonousPotato
import net.msrandom.witchery.data.trades.porkchopPotato
import net.msrandom.witchery.data.trades.porkchopSpruceSapling
import net.msrandom.witchery.data.trades.porkchopStandard
import net.msrandom.witchery.data.trades.porkchopSugarCane
import net.msrandom.witchery.data.trades.porkchopTreefyd
import net.msrandom.witchery.data.trades.porkchopWoolOfBat
import net.msrandom.witchery.data.trades.potatoArtichoke
import net.msrandom.witchery.data.trades.potatoBelladonna
import net.msrandom.witchery.data.trades.potatoMandrakeRoot
import net.msrandom.witchery.data.trades.potatoStandard
import net.msrandom.witchery.data.trades.potatoTreefydSeeds
import net.msrandom.witchery.data.trades.potato_BIRCH_SAPLING
import net.msrandom.witchery.data.trades.potato_BONE
import net.msrandom.witchery.data.trades.potato_CACTUS
import net.msrandom.witchery.data.trades.potato_CARROT
import net.msrandom.witchery.data.trades.potato_CLAY_BALL
import net.msrandom.witchery.data.trades.potato_DOG_TONGUE
import net.msrandom.witchery.data.trades.potato_FLINT
import net.msrandom.witchery.data.trades.potato_GOLD_NUGGET
import net.msrandom.witchery.data.trades.potato_IRON_INGOT
import net.msrandom.witchery.data.trades.potato_JUNGLE_SAPLING
import net.msrandom.witchery.data.trades.potato_OAK_SAPLING
import net.msrandom.witchery.data.trades.potato_POISONOUS_POTATO
import net.msrandom.witchery.data.trades.potato_POTATO
import net.msrandom.witchery.data.trades.potato_SPRUCE_SAPLING
import net.msrandom.witchery.data.trades.potato_SUGAR_CANE
import net.msrandom.witchery.data.trades.redMushroomStandard
import net.msrandom.witchery.data.trades.redMushroomTreefydSeeds
import net.msrandom.witchery.data.trades.spiderCobweb
import net.msrandom.witchery.data.trades.spiderStandard
import net.msrandom.witchery.data.trades.spiderString
import net.msrandom.witchery.data.trades.spiderTreefyd
import net.msrandom.witchery.data.trades.wheatArtichoke
import net.msrandom.witchery.data.trades.wheatBelladonna
import net.msrandom.witchery.data.trades.wheatBirchSapling
import net.msrandom.witchery.data.trades.wheatBone
import net.msrandom.witchery.data.trades.wheatCactus
import net.msrandom.witchery.data.trades.wheatCarrot
import net.msrandom.witchery.data.trades.wheatClayBall
import net.msrandom.witchery.data.trades.wheatDogTongue
import net.msrandom.witchery.data.trades.wheatFlint
import net.msrandom.witchery.data.trades.wheatGoldNugget
import net.msrandom.witchery.data.trades.wheatIronIngot
import net.msrandom.witchery.data.trades.wheatJungleSapling
import net.msrandom.witchery.data.trades.wheatMandrakeRoot
import net.msrandom.witchery.data.trades.wheatOakSapling
import net.msrandom.witchery.data.trades.wheatPoisonousPotato
import net.msrandom.witchery.data.trades.wheatPotato
import net.msrandom.witchery.data.trades.wheatSeedsArtichoke
import net.msrandom.witchery.data.trades.wheatSeedsBelladonna
import net.msrandom.witchery.data.trades.wheatSeedsBirchSapling
import net.msrandom.witchery.data.trades.wheatSeedsBone
import net.msrandom.witchery.data.trades.wheatSeedsCactus
import net.msrandom.witchery.data.trades.wheatSeedsCarrot
import net.msrandom.witchery.data.trades.wheatSeedsClayBall
import net.msrandom.witchery.data.trades.wheatSeedsDogTongue
import net.msrandom.witchery.data.trades.wheatSeedsFlint
import net.msrandom.witchery.data.trades.wheatSeedsGoldNugget
import net.msrandom.witchery.data.trades.wheatSeedsIronIngot
import net.msrandom.witchery.data.trades.wheatSeedsJungleSapling
import net.msrandom.witchery.data.trades.wheatSeedsMandrakeRoot
import net.msrandom.witchery.data.trades.wheatSeedsOakSapling
import net.msrandom.witchery.data.trades.wheatSeedsPoisonousPotato
import net.msrandom.witchery.data.trades.wheatSeedsPotato
import net.msrandom.witchery.data.trades.wheatSeedsSpruceSapling
import net.msrandom.witchery.data.trades.wheatSeedsStandard
import net.msrandom.witchery.data.trades.wheatSeedsSugarCane
import net.msrandom.witchery.data.trades.wheatSeedsTreefyd
import net.msrandom.witchery.data.trades.wheatSeedsWoolOfBat
import net.msrandom.witchery.data.trades.wheatSpruceSapling
import net.msrandom.witchery.data.trades.wheatStandard
import net.msrandom.witchery.data.trades.wheatSugarCane
import net.msrandom.witchery.data.trades.wheatTreefyd
import net.msrandom.witchery.data.trades.wheatWoolOfBat
import net.msrandom.witchery.data.trades.wolfBone
import net.msrandom.witchery.data.trades.wolfDiamond
import net.msrandom.witchery.data.trades.wolfEmerald
import net.msrandom.witchery.data.trades.wolfTreefyd
import net.msrandom.witchery.entity.trade.VillagerTrade
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class MobMerchantTradeTagsProvider(
    output: PackOutput,
    registries: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper?
) : TagsProvider<VillagerTrade>(output, VillagerTrade.REGISTRY, registries, WitcheryResurrected.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(carrotStandard).add(
            carrotMandrakeRoot,
            carrotBelladonna,
            carrotArtichoke,
            carrotOakSapling,
            carrotSpruceSapling,
            carrotBirchSapling,
            carrotJungleSapling,
            carrotSugarCane,
            carrotCactus,
            carrotGoldNugget,
            carrotIronIngot,
            carrotBone,
            carrotFlint,
            carrotDogTongue,
            carrotPotato,
            carrotPoisonousPotato,
            carrotClayBall,
        )

        tag(appleStandard).add(
            appleMandrakeRoot,
            appleBelladonna,
            appleArtichoke,
            appleOakSapling,
            appleSpruceSapling,
            appleBirchSapling,
            appleJungleSapling,
            appleSugarCane,
            appleCactus,
            appleGoldNugget,
            appleIronIngot,
            appleBone,
            appleFlint,
            appleDogTongue,
            applePotato,
            applePoisonousPotato,
            appleCarrot,
            appleClayBall,
        )

        tag(potatoStandard).add(
            potatoMandrakeRoot,
            potatoBelladonna,
            potatoArtichoke,
            potato_OAK_SAPLING,
            potato_SPRUCE_SAPLING,
            potato_BIRCH_SAPLING,
            potato_JUNGLE_SAPLING,
            potato_SUGAR_CANE,
            potato_CACTUS,
            potato_GOLD_NUGGET,
            potato_IRON_INGOT,
            potato_BONE,
            potato_FLINT,
            potato_DOG_TONGUE,
            potato_POTATO,
            potato_POISONOUS_POTATO,
            potato_CARROT,
            potato_CLAY_BALL,
        )

        tag(wheatStandard).add(
            wheatMandrakeRoot,
            wheatBelladonna,
            wheatArtichoke,
            wheatOakSapling,
            wheatSpruceSapling,
            wheatBirchSapling,
            wheatJungleSapling,
            wheatSugarCane,
            wheatCactus,
            wheatGoldNugget,
            wheatIronIngot,
            wheatBone,
            wheatFlint,
            wheatDogTongue,
            wheatPotato,
            wheatPoisonousPotato,
            wheatCarrot,
            wheatClayBall,
        )

        tag(beefStandard).add(
            beefMandrakeRoot,
            beefBelladonna,
            beefArtichoke,
            beefOakSapling,
            beefSpruceSapling,
            beefBirchSapling,
            beefJungleSapling,
            beefSugarCane,
            beefCactus,
            beefGoldNugget,
            beefIronIngot,
            beefBone,
            beefFlint,
            beefDogTongue,
            beefPotato,
            beefPoisonousPotato,
            beefCarrot,
            beefClayBall,
        )

        tag(porkchopStandard).add(
            porkchopMandrakeRoot,
            porkchopBelladonna,
            porkchopArtichoke,
            porkchopOakSapling,
            porkchopSpruceSapling,
            porkchopBirchSapling,
            porkchopJungleSapling,
            porkchopSugarCane,
            porkchopCactus,
            porkchopGoldNugget,
            porkchopIronIngot,
            porkchopBone,
            porkchopFlint,
            porkchopDogTongue,
            porkchopPotato,
            porkchopPoisonousPotato,
            porkchopCarrot,
            porkchopClayBall,
        )

        tag(chickenStandard).add(
            chickenMandrakeRoot,
            chickenBelladonna,
            chickenArtichoke,
            chickenOakSapling,
            chickenSpruceSapling,
            chickenBirchSapling,
            chickenJungleSapling,
            chickenSugarCane,
            chickenCactus,
            chickenGoldNugget,
            chickenIronIngot,
            chickenBone,
            chickenFlint,
            chickenDogTongue,
            chickenPotato,
            chickenPoisonousPotato,
            chickenCarrot,
            chickenClayBall,
        )

        tag(codStandard).add(
            codMandrakeRoot,
            codBelladonna,
            codArtichoke,
            codOakSapling,
            codSpruceSapling,
            codBirchSapling,
            codJungleSapling,
            codSugarCane,
            codCactus,
            codGoldNugget,
            codIronIngot,
            codBone,
            codFlint,
            codDogTongue,
            codPotato,
            codPoisonousPotato,
            codCarrot,
            codClayBall,
        )

        tag(catStandard).addTag(codStandard).add(
            MILK_BUCCKET_MANDRAKE_ROOT,
            MILK_BUCCKET_BELLADONNA,
            MILK_BUCCKET_ARTICHOKE,
            MILK_BUCCKET_OAK_SAPLING,
            MILK_BUCCKET_SPRUCE_SAPLING,
            MILK_BUCCKET_BIRCH_SAPLING,
            MILK_BUCCKET_JUNGLE_SAPLING,
            MILK_BUCCKET_SUGAR_CANE,
            MILK_BUCCKET_CACTUS,
            MILK_BUCCKET_GOLD_NUGGET,
            MILK_BUCCKET_IRON_INGOT,
            MILK_BUCCKET_BONE,
            MILK_BUCCKET_FLINT,
            MILK_BUCCKET_DOG_TONGUE,
            MILK_BUCCKET_POTATO,
            MILK_BUCCKET_POISONOUS_POTATO,
            MILK_BUCCKET_CARROT,
            MILK_BUCCKET_CLAY_BALL,
        )

        tag(redMushroomStandard).add(
            RED_MUSHROOM_MANDRAKE_ROOT,
            RED_MUSHROOM_BELLADONNA,
            RED_MUSHROOM_ARTICHOKE,
            RED_MUSHROOM_OAK_SAPLING,
            RED_MUSHROOM_SPRUCE_SAPLING,
            RED_MUSHROOM_BIRCH_SAPLING,
            RED_MUSHROOM_JUNGLE_SAPLING,
            RED_MUSHROOM_SUGAR_CANE,
            RED_MUSHROOM_CACTUS,
            RED_MUSHROOM_GOLD_NUGGET,
            RED_MUSHROOM_IRON_INGOT,
            RED_MUSHROOM_BONE,
            RED_MUSHROOM_FLINT,
            RED_MUSHROOM_DOG_TONGUE,
            RED_MUSHROOM_POTATO,
            RED_MUSHROOM_POISONOUS_POTATO,
            RED_MUSHROOM_CARROT,
            RED_MUSHROOM_CLAY_BALL,
        )

        tag(brownMushroomStandard).add(
            BROWN_MUSHROOM_MANDRAKE_ROOT,
            BROWN_MUSHROOM_BELLADONNA,
            BROWN_MUSHROOM_ARTICHOKE,
            BROWN_MUSHROOM_OAK_SAPLING,
            BROWN_MUSHROOM_SPRUCE_SAPLING,
            BROWN_MUSHROOM_BIRCH_SAPLING,
            BROWN_MUSHROOM_JUNGLE_SAPLING,
            BROWN_MUSHROOM_SUGAR_CANE,
            BROWN_MUSHROOM_CACTUS,
            BROWN_MUSHROOM_GOLD_NUGGET,
            BROWN_MUSHROOM_IRON_INGOT,
            BROWN_MUSHROOM_BONE,
            BROWN_MUSHROOM_FLINT,
            BROWN_MUSHROOM_DOG_TONGUE,
            BROWN_MUSHROOM_POTATO,
            BROWN_MUSHROOM_POISONOUS_POTATO,
            BROWN_MUSHROOM_CARROT,
            BROWN_MUSHROOM_CLAY_BALL,
        )

        tag(wheatSeedsStandard).add(
            wheatSeedsMandrakeRoot,
            wheatSeedsBelladonna,
            wheatSeedsArtichoke,
            wheatSeedsOakSapling,
            wheatSeedsSpruceSapling,
            wheatSeedsBirchSapling,
            wheatSeedsJungleSapling,
            wheatSeedsSugarCane,
            wheatSeedsCactus,
            wheatSeedsGoldNugget,
            wheatSeedsIronIngot,
            wheatSeedsBone,
            wheatSeedsFlint,
            wheatSeedsDogTongue,
            wheatSeedsPotato,
            wheatSeedsPoisonousPotato,
            wheatSeedsCarrot,
            wheatSeedsClayBall,
        )

        tag(creeperStandard).addTag(codStandard).add(
            GUNPOWDER_MANDRAKE_ROOT,
            GUNPOWDER_BELLADONNA,
            GUNPOWDER_ARTICHOKE,
            GUNPOWDER_OAK_SAPLING,
            GUNPOWDER_SPRUCE_SAPLING,
            GUNPOWDER_BIRCH_SAPLING,
            GUNPOWDER_JUNGLE_SAPLING,
            GUNPOWDER_SUGAR_CANE,
            GUNPOWDER_CACTUS,
            GUNPOWDER_GOLD_NUGGET,
            GUNPOWDER_IRON_INGOT,
            GUNPOWDER_BONE,
            GUNPOWDER_FLINT,
            GUNPOWDER_DOG_TONGUE,
            GUNPOWDER_POTATO,
            GUNPOWDER_POISONOUS_POTATO,
            GUNPOWDER_CARROT,
            GUNPOWDER_CLAY_BALL,
        )

        tag(catTreefyd).add(milkBucketTreefydSeeds, codTreefyd)

        tag(creeperTreefydSeeds).add(gunpowderTreefydSeeds, codTreefyd)
        tag(pigTreefyd).add(carrotTreefyd, appleTreefyd, potatoTreefydSeeds)

        tag(pigStandard).addTags(carrotStandard, appleStandard, potatoStandard)

        tag(pigRedMushroom).add(
            CARROT_RED_MUSHROOM,
            APPLE_RED_MUSHROOM,
            POTATO_RED_MUSHROOM,
        )

        tag(pigBrownMushroom).add(
            CARROT_BROWN_MUSHROOM,
            APPLE_BROWN_MUSHROOM,
            POTATO_BROWN_MUSHROOM,
        )

        tag(pigEmerald).add(
            CARROT_EMERALD,
            APPLE_EMERALD,
            POTATO_EMERALD,
        )

        tag(pigDiamond).add(
            CARROT_DIAMOND,
            APPLE_DIAMOND,
            POTATO_DIAMOND,
        )

        tag(horseTreefyd).add(carrotTreefyd, appleTreefyd, wheatTreefyd)
        tag(horseStandard).addTags(carrotStandard, appleStandard, wheatStandard)

        tag(horseSaddle).add(
            CARROT_SADDLE,
            APPLE_SADDLE,
            WHEAT_SADDLE,
        )

        tag(wolfTreefyd).add(beefTreefyd, porkchopTreefyd, chickenTreefyd)
        tag(meatStandard).addTags(beefStandard, porkchopStandard, chickenStandard)
        tag(wolfBone).add(
            WOLF_BEEF_BONE,
            WOLF_PORKCHOP_BONE,
            WOLF_CHICKEN_BONE,
        )
        tag(wolfEmerald).add(
            BEEF_EMERALD,
            PORKCHOP_EMERALD,
            CHICKEN_EMERALD,
        )
        tag(wolfDiamond).add(
            BEEF_DIAMOND,
            PORKCHOP_DIAMOND,
            CHICKEN_DIAMOND,
        )

        tag(mooshroomTreefyd).add(redMushroomTreefydSeeds, brownMushroomTreefydSeeds)
        tag(mooshroomStandard).addTags(redMushroomStandard, brownMushroomStandard)

        tag(batStandard).addTags(wheatSeedsStandard, wheatStandard, beefStandard, porkchopStandard)

        tag(batTreefyd).add(wheatSeedsTreefyd, wheatTreefyd, beefTreefyd, porkchopTreefyd)

        tag(batWoolOfBat).add(
            wheatSeedsWoolOfBat,
            wheatWoolOfBat,
            beefWoolOfBat,
            porkchopWoolOfBat,
        )

        tag(spiderStandard).addTags(meatStandard, codStandard)
        tag(spiderTreefyd).add(beefTreefyd, porkchopTreefyd, chickenTreefyd, codTreefyd)
        tag(spiderString).add(BEEF_STRING, PORKCHOP_STRING, CHICKEN_STRING, COD_STRING)

        tag(spiderCobweb).add(
            BEEF_COBWEB,
            PORKCHOP_COBWEB,
            CHICKEN_COBWEB,
            COD_COBWEB,
        )

        tag(creeperSpectralDust).add(
            GUNPOWDER_spectralDust,
            COD_spectralDust,
        )

        tag(creeperHeart).add(gunpowderCreeperHeart, codCreeperHeart)

        tag(piglinFireResistencePotion).add(goldIngotFireResistencePotion, goldIngotFireResistenceSplashPotion)

        tag(piglinStandard1).add(
            GOLD_INGOT_QUARTZ,
            GOLD_INGOT_OBSIDIAN,
            GOLD_INGOT_CRYING_OBSIDIAN,
            GOLD_INGOT_SOUL_SAND,
            GOLD_INGOT_NETHER_BRICK,
            GOLD_INGOT_GRAVEL,
            GOLD_INGOT_BLACKSTONE,
        )

        tag(piglinStandard2).add(
            goldIngotString,
            goldIngotLeather,
            goldIngotWaterBottle,
        )
        tag(piglinStandard3).add(
            goldIngotSpectralArrow,
            goldIngotIronNugget,
        )

        tag(piglinEquipment).add(
            goldIngotSoulSpeedEnchantedBook,
            goldIngotIronBoots
        )

        tag(DEMON_ENCHANTED_BOOK).add(
            BLAZE_ROD_ENCHANTED_BOOK,
            MAGMA_CREAM_ENCHANTED_BOOK,
            DIAMOND_ENCHANTED_BOOK,
            EMERALD_ENCHANTED_BOOK,
            GOLD_INGOT_ENCHANTED_BOOK,
        )

        tag(DEMON_SPECTRAL_DUST).add(
            BLAZE_ROD_SPECTRAL_DUST,
            MAGMA_CREAM_SPECTRAL_DUST,
            DIAMOND_SPECTRAL_DUST,
            EMERALD_SPECTRAL_DUST,
            GOLD_INGOT_SPECTRAL_DUST,
        )

        tag(DEMON_TONGUE_OF_DOG).add(
            BLAZE_ROD_TONGUE_OF_DOG,
            MAGMA_CREAM_TONGUE_OF_DOG,
            DIAMOND_TONGUE_OF_DOG,
            EMERALD_TONGUE_OF_DOG,
            GOLD_INGOT_TONGUE_OF_DOG,
        )

        tag(DEMON_REDSTONE_SOUP).add(
            BLAZE_ROD_REDSTONE_SOUP,
            MAGMA_CREAM_REDSTONE_SOUP,
            DIAMOND_REDSTONE_SOUP,
            EMERALD_REDSTONE_SOUP,
            GOLD_INGOT_REDSTONE_SOUP,
        )

        tag(DEMON_HEART).add(
            BLAZE_ROD_DEMON_HEART,
            MAGMA_CREAM_DEMON_HEART,
            DIAMOND_DEMON_HEART,
            EMERALD_DEMON_HEART,
            GOLD_INGOT_DEMON_HEART,
        )
    }
}
