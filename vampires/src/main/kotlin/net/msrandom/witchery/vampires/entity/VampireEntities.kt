package net.msrandom.witchery.vampires.entity

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ambient.Bat
import net.minecraft.world.entity.monster.Monster
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.init.WitcheryEntityAttributes
import net.neoforged.neoforge.registries.DeferredHolder
import java.util.function.Supplier

object VampireEntities :
    ContentRegistrar<EntityType<*>>(Registries.ENTITY_TYPE, WitcheryVampires.MOD_ID) {
    @JvmField
    val spawnEggRegistrar = ContentRegistrar(Registries.ITEM, WitcheryVampires.MOD_ID)

    @JvmStatic
    val lilith by createMob(
        "lilith",
        EntityType.Builder
            .of(::EntityLilith, MobCategory.MONSTER)
            .sized(2.4f, 9.5f)
            .eyeHeight(8.75f)
            .fireImmune(),
        0x000000 to 0x2B0000,
    ) {
        Monster.createMonsterAttributes()
            .add(Attributes.ATTACK_DAMAGE, 7.0)
            .add(Attributes.MAX_HEALTH, 200.0)
            .add(Attributes.MOVEMENT_SPEED, 0.35)
            .add(Attributes.FOLLOW_RANGE, 50.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(WitcheryEntityAttributes.touchOfDeathDamageCap, 6.0)
            .add(WitcheryEntityAttributes.playerTouchOfDeathDamageCap, 12.0)
    }

    @JvmStatic
    val elle by createMob(
        "elle",
        EntityType.Builder
            .of(::Elle, MobCategory.CREATURE)
            .sized(0.6f, 1.8f)
            .fireImmune(),
    ) {
        Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 20.0)
            .add(Attributes.MOVEMENT_SPEED, 0.3)
    }

    @JvmStatic
    val sunGrenade by create(
        "sun_grenade",
        EntityType.Builder
            .of(::EntitySunGrenade, MobCategory.MISC)
            .sized(0.25f, 0.25f)
            .updateInterval(1)
            .setTrackingRange(64)
    )

    @JvmStatic
    val vampire by createMob(
        "vampire",
        EntityType.Builder.of(::EntityVampire, MobCategory.CREATURE),
        0x513830 to 0xCC0000
    ) {
        Monster.createMonsterAttributes()
            .add(Attributes.FOLLOW_RANGE, 40.0)
            .add(Attributes.MOVEMENT_SPEED, 0.4)
            .add(Attributes.MAX_HEALTH, 20.0)
            .add(Attributes.ATTACK_DAMAGE, 5.0)
            .add(WitcheryEntityAttributes.touchOfDeathDamageCap, 0.0)
    }

    @JvmStatic
    val attackBat by createMob(
        "attack_bat",
        EntityType.Builder.of(::EntityAttackBat, MobCategory.MONSTER).sized(0.5f, 0.9f),
    ) {
        Bat.createAttributes().add(Attributes.ATTACK_DAMAGE, 4.0)
    }

    private fun <T : Mob> createMob(
        name: String,
        builder: EntityType.Builder<T>,
        eggColor: Pair<Int, Int>? = null,
        attributes: Supplier<AttributeSupplier.Builder>? = null,
    ): DeferredHolder<EntityType<*>, EntityType<T>> =
        WitcheryEntities.createMob(this, spawnEggRegistrar, name, builder, eggColor, attributes)

    private fun <T : Entity> create(
        name: String,
        builder: EntityType.Builder<T>,
    ): DeferredHolder<EntityType<*>, EntityType<T>> = WitcheryEntities.create(this, name, builder)
}
