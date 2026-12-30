package net.msrandom.witchery.dreams.entity

import net.msrandom.witchery.dreams.WitcheryDreams
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.ai.attributes.Attributes
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.dreams.item.DreamItems
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.util.getValue

object DreamEntities : ContentRegistrar<EntityType<*>>(Registries.ENTITY_TYPE, WitcheryDreams.MOD_ID) {
    val spawnEggRegistrar = ContentRegistrar(Registries.ITEM, WitcheryDreams.MOD_ID)

    @JvmStatic
    val sleepingBody by WitcheryEntities.createLiving(
        this,
        "sleeping_body",
        EntityType.Builder
            .of(::EntitySleepingBody, MobCategory.CREATURE)
            .sized(1.2f, 0.5f)
    ) {
        Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 20.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
    }

    @JvmStatic
    val nightmare by WitcheryEntities.createMob(
        this,
        spawnEggRegistrar,
        "nightmare",
        EntityType.Builder
            .of(::EntityNightmare, MobCategory.MONSTER)
            .sized(0.6f, 1.8f)
            .fireImmune(),
        0xF003D to 0,
    ) {
        Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 100.0)
            .add(Attributes.MOVEMENT_SPEED, 0.35)
            .add(Attributes.ATTACK_DAMAGE, 4.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
    }

    @JvmStatic
    val minedrake by WitcheryEntities.createMob(
        this,
        spawnEggRegistrar,
        "minedrake",
        EntityType.Builder.of(::EntityMinedrake, MobCategory.CREATURE).sized(0.6f, 0.8f).updateInterval(3)
            .setTrackingRange(64),
        0x4C07 to 0x401900,
    ) {
        Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 4.0)
            .add(Attributes.MOVEMENT_SPEED, 0.4)
    }
}
