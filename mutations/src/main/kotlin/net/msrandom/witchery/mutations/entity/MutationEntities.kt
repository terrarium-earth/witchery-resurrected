package net.msrandom.witchery.mutations.entity

import net.msrandom.witchery.mutations.WitcheryMutations
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.AgeableMob
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.monster.Monster
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.init.WitcheryEntities

object MutationEntities : ContentRegistrar<EntityType<*>>(Registries.ENTITY_TYPE, WitcheryMutations.MOD_ID) {
    val spawnEggRegistrar = ContentRegistrar(Registries.ITEM, WitcheryMutations.MOD_ID)

    @JvmStatic
    val parasyticLouse by WitcheryEntities.createMob(
        this,
        spawnEggRegistrar,
        "parasytic_louse",
        EntityType.Builder.of(::EntityParasyticLouse, MobCategory.MONSTER).sized(0.3f, 0.7f),
        attributes = {
            Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 8.0)
        },
    )

    @JvmStatic
    val owl by WitcheryEntities.createMob(
        this,
        spawnEggRegistrar,
        "owl",
        EntityType.Builder.of(::Owl, MobCategory.CREATURE).sized(0.6f, 0.8f),
        0xE2E2E2 to 0x5C4F49,
    ) {
        Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 10.0)
            .add(Attributes.MOVEMENT_SPEED, 0.3)
            .add(Attributes.FLYING_SPEED, 0.3)
            .add(Attributes.ATTACK_DAMAGE, 4.0)
    }

    @JvmStatic
    val newt by WitcheryEntities.createMob(
        this,
        spawnEggRegistrar,
        "newt",
        EntityType.Builder.of(::Newt, MobCategory.CREATURE).sized(0.8f, 0.8f),
        0x734227 to 0x5B7F00,
        {
            AgeableMob.createMobAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.5)
                .add(Attributes.MAX_HEALTH, 10.0)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.STEP_HEIGHT, 1.0)
        }
    )

    @JvmStatic
    val wingedMonkey by WitcheryEntities.createMob(
        this,
        spawnEggRegistrar,
        "winged_monkey",
        EntityType.Builder.of(::WingedMonkey, MobCategory.CREATURE).sized(0.8f, 0.8f),
        0x687980 to 0x7394B5,
    ) {
        Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 20.0)
            .add(Attributes.MOVEMENT_SPEED, 0.3)
            .add(Attributes.FLYING_SPEED, 0.25)
            .add(Attributes.ATTACK_DAMAGE, 4.0)
    }
}
