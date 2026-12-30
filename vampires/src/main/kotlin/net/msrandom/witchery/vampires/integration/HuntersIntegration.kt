package net.msrandom.witchery.vampires.integration

import net.msrandom.witchery.vampires.WitcheryVampires
/*
import net.minecraft.world.entity.EquipmentSlot
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.hunters.WitcheryHunters
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.integration.WitcheryIntegration
import net.msrandom.witchery.vampires.item.ItemDawnHunterClothes
import net.neoforged.fml.common.Loader

class HuntersIntegration : WitcheryIntegration(WitcheryHunters.MOD_ID) {
    init {
        if (Loader.isModLoaded(modId)) {
            Registrar.load()
        }
    }

    override fun isWitchHunterTarget(player: Player): Boolean {
        if (VampiresConfig.vampireHunterSpawnChance <= 0.0 || player.abilities.instabuild) {
            return false
        }
        if (player.getTraitLevel(TransformationPlayerTraits.vampirism) < 10) {
            return false
        }
        if (player.random.nextDouble() * 100 < VampiresConfig.vampireHunterSpawnChance) {
            val village: Village? = player.world.villageCollection.getNearestVillage(player.position, 128)
            if (village != null && village.getPlayerReputation(player.uuid) < -1) {
                return player.world.getEntitiesOfClass(EntityWitchHunter::class.java, player.boundingBox.inflate(64.0, 16.0, 64.0)).isEmpty()
            }
        }
        return false
    }

    object Registrar {
        private val itemsInitializer = ContentRegistrar(Registries.ITEM, WitcheryVampires.MOD_ID)

        @JvmStatic
        val dawnHunterHat by create("dawn_hunter_hat", EquipmentSlot.HEAD)

        @JvmStatic
        val dawnHunterCoat by create("dawn_hunter_coat", EquipmentSlot.CHEST)

        @JvmStatic
        val dawnHunterLeggings by create("dawn_hunter_leggings", EquipmentSlot.LEGS)

        @JvmStatic
        val dawnHunterBoots by create("dawn_hunter_boots", EquipmentSlot.FEET)

        fun load() {
            itemsInitializer.initialize()
        }

        private fun create(name: String, slot: EquipmentSlot) =
            WitcheryGeneralItems.register(WitcheryVampires.identifier(name), {  ItemDawnHunterClothes(slot) }, itemsInitializer)
    }
}
*/
