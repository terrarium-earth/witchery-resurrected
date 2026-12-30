package net.msrandom.witchery.vampires.item

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.msrandom.witchery.init.getTraitLevel
import net.msrandom.witchery.item.ItemSimpleEdible
import net.msrandom.witchery.transformation.PlayerTrait.Companion.infect
import net.msrandom.witchery.transformation.PlayerTrait.Companion.levelUp
import net.msrandom.witchery.vampires.traits.VampiresPlayerTraits
import net.msrandom.witchery.vampires.traits.drinkHumanBlood

class ItemLilithsBlood(properties: Properties) : ItemSimpleEdible(properties) {
    override fun use(world: Level, entity: LivingEntity) {
        if (!world.isClientSide && entity is Player) {
            val vampireLevel = entity.getTraitLevel(VampiresPlayerTraits.vampirism)
            if (vampireLevel >= VampiresPlayerTraits.vampirism.get().maxLevel) {
                entity.drinkHumanBlood(2000)
            } else if (vampireLevel == 0) {
                entity.infect(VampiresPlayerTraits.vampirism)
            } else {
                entity.levelUp(VampiresPlayerTraits.vampirism)
            }
        }
    }
}
