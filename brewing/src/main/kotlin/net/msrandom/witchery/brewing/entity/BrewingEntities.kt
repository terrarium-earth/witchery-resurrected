package net.msrandom.witchery.brewing.entity

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.monster.Monster
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.kotlinutils.registry.ItemContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.init.WitcheryEntityAttributes
import net.msrandom.witchery.util.getValue
import java.util.function.Supplier

object BrewingEntities : ContentRegistrar<EntityType<*>>(Registries.ENTITY_TYPE, WitcheryBrewing.MOD_ID) {
    @JvmField
    val spawnEggRegistrar = ItemContentRegistrar(WitcheryBrewing.MOD_ID)

    @JvmStatic
    val brew by create(
        "brew",
        EntityType.Builder.of(::EntityBrew, MobCategory.MISC).sized(0.25f, 0.25f).updateInterval(1).setTrackingRange(64)
    )

    @JvmStatic
    val brewSpell by create(
        "brew_spell",
        EntityType.Builder.of(::EntityBrewSpell, MobCategory.MISC).sized(0.25f, 0.25f).updateInterval(1)
            .setTrackingRange(64)
    )

    @JvmStatic
    val areaBrewEffectCloud by create(
        "area_brew_effect_cloud",
        EntityType.Builder.of(::AreaBrewEffectCloud, MobCategory.MISC)
            .sized(AreaBrewEffectCloud.DEFAULT_WIDTH, AreaBrewEffectCloud.HEIGHT)
            .clientTrackingRange(10)
            .updateInterval(Int.MAX_VALUE)
    )

    @JvmStatic
    val leonard by createMob(
        "shade_of_leonard",
        EntityType.Builder
            .of(::EntityLeonard, MobCategory.MONSTER)
            .sized(0.6f, 1.8f)
            .fireImmune(),
        0xB96F3A to 0x2B0000
    ) {
        Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 600.0)
            .add(Attributes.MOVEMENT_SPEED, 0.35)
            .add(Attributes.FOLLOW_RANGE, 50.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(WitcheryEntityAttributes.touchOfDeathDamageCap, 0.0)
            .add(WitcheryEntityAttributes.playerTouchOfDeathDamageCap, 2.0)
    }

    @JvmStatic
    val lostSoul by createMob(
        "lost_soul",
        EntityType.Builder.of(::LostSoul, MobCategory.AMBIENT),
        0xB96F3A to 0x2B0044
    ) {
        Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 20.0)
            .add(Attributes.MOVEMENT_SPEED, 0.4)
            .add(Attributes.ATTACK_DAMAGE, 2.0)
            .add(Attributes.FLYING_SPEED, 0.4)
    }

    // TODO (release) create fitting renderers for flame & droplet effects
    @JvmStatic
    val droplet by create(
        "liquid_brew_droplet",
        EntityType.Builder
            .of(::EntityLiquidBrewDroplet, MobCategory.MISC)
            .sized(0.25f, 0.25f)
            .updateInterval(20)
            .setTrackingRange(64),
    )

    @JvmStatic
    val flames by create(
        "flames",
        EntityType.Builder
            .of(::FlamesEffectEntity, MobCategory.MISC)
            .sized(0.25f, 0.25f)
            .updateInterval(20)
            .setTrackingRange(64)
    )

    private fun <T : Entity> create(
        name: String,
        builder: EntityType.Builder<T>
    ) = WitcheryEntities.create(this, name, builder)

    private fun <T : Mob> createMob(
        name: String,
        builder: EntityType.Builder<T>,
        eggColor: Pair<Int, Int>? = null,
        attributes: Supplier<AttributeSupplier.Builder>? = null,
    ) = WitcheryEntities.createMob(this, spawnEggRegistrar, name, builder, eggColor, attributes)
}
