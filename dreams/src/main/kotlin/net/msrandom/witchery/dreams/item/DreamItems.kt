package net.msrandom.witchery.dreams.item

import net.msrandom.witchery.dreams.WitcheryDreams
import net.minecraft.world.food.FoodProperties
import net.minecraft.world.item.ArmorItem
import net.minecraft.world.item.BucketItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.item.Rarity
import net.minecraft.world.level.block.Blocks
import net.msrandom.kotlinutils.registry.ItemContentRegistrar
import net.msrandom.witchery.dreams.fluid.DreamFluids
import net.msrandom.witchery.item.ItemWitchesClothes
import net.msrandom.witchery.util.getValue

object DreamItems : ItemContentRegistrar(WitcheryDreams.MOD_ID) {
    @JvmStatic
    val flowingSpiritBrew by register("brew_of_flowing_spirit") { ItemFluidBrew(DreamFluids.spirit, Item.Properties()) }

    @JvmStatic
    val hollowTearsBrew by register("brew_of_hollow_tears") { ItemFluidBrew(DreamFluids.hollowTears, Item.Properties()) }

    @JvmStatic
    val wormwood by registerItem("wormwood")

    @JvmStatic
    val sleepingBrew by registerItem("brew_of_sleeping", ::ItemSleepingBrew)

    @JvmStatic
    val wastingBrew by registerItem("brew_of_wasting", ::ItemWastingBrew)

    @JvmStatic
    val stoneSolidifyingBrew by register("solidifying_brew_of_stone") { ItemSolidifyBrew(Item.Properties(), Blocks.STONE) }

    @JvmStatic
    val dirtSolidifyingBrew by register("solidifying_brew_of_dirt") { ItemSolidifyBrew(Item.Properties(), Blocks.DIRT) }

    @JvmStatic
    val sandSolidifyingBrew by register("solidifying_brew_of_sand") { ItemSolidifyBrew(Item.Properties(), Blocks.SAND) }

    @JvmStatic
    val sandstoneSolidifyingBrew by register("solidifying_brew_of_sandstone") { ItemSolidifyBrew(Item.Properties(), Blocks.SANDSTONE) }

    @JvmStatic
    val erosionSolidifyingBrew by register("solidifying_brew_of_erosion") { ItemSolidifyBrew(Item.Properties(), null) }

    @JvmStatic
    val disturbedCotton by registeringItem

    @JvmStatic
    val fancifulThread by registeringItem

    @JvmStatic
    val tormentedTwine by registeringItem

    @JvmStatic
    val goldenThread by registeringItem

    @JvmStatic
    val charmOfFancifulThinking by registeringItem

    @JvmStatic
    val focusedWill by registeringItem

    @JvmStatic
    val mellifluousHunger by registeringItem

    @JvmStatic
    val condensedFear by registeringItem

    @JvmStatic
    val bitingBelt by registeringItem(Item.Properties().rarity(Rarity.UNCOMMON), ::BitingBeltItem)

    @JvmStatic
    val hawthornBarkBelt by registering {
        ItemWitchesClothes(ArmorItem.Type.LEGGINGS, Item.Properties().rarity(Rarity.RARE).component(WitcheryDreams.barkCharges, 0), 1)
    }

    @JvmStatic
    val alderBarkBelt by registering { ItemWitchesClothes(ArmorItem.Type.LEGGINGS, Item.Properties().rarity(Rarity.RARE).component(WitcheryDreams.barkCharges, 0), 1) }

    @JvmStatic
    val rowanBarkBelt by registering { ItemWitchesClothes(ArmorItem.Type.LEGGINGS, Item.Properties().rarity(Rarity.RARE).component(WitcheryDreams.barkCharges, 0), 1) }

    @JvmStatic
    val flowingSpiritBucket by register("flowing_spirit_bucket") {
        BucketItem(DreamFluids.spirit, Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1))
    }

    @JvmStatic
    val hollowTearsBucket by register("hollow_tears_bucket") {
        BucketItem(DreamFluids.hollowTears, Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1))
    }

    @JvmStatic
    val necromanticStone by registeringItem(Item.Properties().rarity(Rarity.UNCOMMON))
}
