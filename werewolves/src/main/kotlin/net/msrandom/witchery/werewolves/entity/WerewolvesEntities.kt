package net.msrandom.witchery.werewolves.entity

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.monster.Monster
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.init.WitcheryEntities
import java.util.function.Supplier

object WerewolvesEntities : ContentRegistrar<EntityType<*>>(Registries.ENTITY_TYPE, WitcheryWerewolves.MOD_ID) {
    @JvmStatic
    val spawnEggRegistrar = ContentRegistrar(Registries.ITEM, WitcheryWerewolves.MOD_ID)

    @JvmStatic
    val hellhound by createMob(
        "hellhound",
        EntityType.Builder
            .of(::EntityHellhound, MobCategory.MONSTER)
            .sized(0.9f, 0.9f)
            .fireImmune(),
        0xD86500 to 0x5B1208,
    ) {
        Monster.createMonsterAttributes()
            .add(Attributes.MOVEMENT_SPEED, 0.3)
            .add(Attributes.MAX_HEALTH, 20.0)
            .add(Attributes.ATTACK_DAMAGE, 4.0)
    }

    @JvmStatic
    val werewolf by createMob(
        "werewolf",
        EntityType.Builder.of(::EntityWolfman, MobCategory.MONSTER).sized(0.6f, 1.8f),
        0x2D2D2D to 0x606060
    ) {
        Monster.createMonsterAttributes()
            .add(Attributes.FOLLOW_RANGE, 40.0)
            .add(Attributes.MOVEMENT_SPEED, 0.4)
            .add(Attributes.ATTACK_DAMAGE, 5.0)
            .add(Attributes.MAX_HEALTH, 80.0)
    }

    private fun <T : Mob> createMob(
        name: String,
        builder: EntityType.Builder<T>,
        eggColor: Pair<Int, Int>? = null,
        attributes: Supplier<AttributeSupplier.Builder>? = null,
    ) = WitcheryEntities.createMob(this, spawnEggRegistrar, name, builder, eggColor, attributes)
}
