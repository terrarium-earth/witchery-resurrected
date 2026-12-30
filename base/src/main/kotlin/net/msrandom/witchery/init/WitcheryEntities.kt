package net.msrandom.witchery.init

import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.item.Item
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.entity.*
import net.msrandom.witchery.entity.item.EntityHuntsmansSpear
import net.msrandom.witchery.entity.monster.EntityHornedHuntsman
import net.msrandom.witchery.entity.monster.EntityMandrake
import net.neoforged.neoforge.common.DeferredSpawnEggItem
import net.neoforged.neoforge.registries.DeferredHolder
import java.util.function.Supplier

object WitcheryEntities : ContentRegistrar<EntityType<*>>(Registries.ENTITY_TYPE, WitcheryResurrected.MOD_ID) {
    @JvmField
    val ENTITY_ATTRIBUTES = mutableListOf<EntityAttributes>()

    val spawnEggRegistrar = ContentRegistrar(Registries.ITEM, WitcheryResurrected.MOD_ID)

    @JvmStatic
    val demon by createMob(
        "demon",
        EntityType.Builder.of(::EntityDemon, MobCategory.CREATURE).sized(1.0f, 2.9f).fireImmune(),
        attributes = {
            Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 100.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(WitcheryEntityAttributes.damageCap, 6.0)
        },
        eggColor = 0x910000 to 0xAE6C0F
    )

    @JvmStatic
    val enchantedBroom by create("enchanted_broom", EntityType.Builder.of(::EntityEnchantedBroom, MobCategory.MISC).sized(1.2f, 0.5f).fireImmune())

    @JvmStatic
    val kettleBrew by create("kettle_brew", EntityType.Builder.of(::KettleBrewProjectile, MobCategory.MISC).sized(0.25f, 0.25f).updateInterval(3).setTrackingRange(64))

    @JvmStatic
    val mandrake by createMob(
        "mandrake",
        EntityType.Builder.of(::EntityMandrake, MobCategory.MONSTER),
        attributes = {
            Monster.createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, 0.65)
        },
        eggColor = 0xA56D59 to 0x21872F
    )

    @JvmStatic
    val hornedHuntsman by createMob(
        "horned_huntsman",
        EntityType.Builder.of(::EntityHornedHuntsman, MobCategory.MONSTER).sized(1.4f, 3.2f).fireImmune(),
        attributes = {
            Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 400.0)
                .add(Attributes.MOVEMENT_SPEED, 0.35)
                .add(Attributes.FOLLOW_RANGE, 50.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.ARMOR, 4.0)
                .add(WitcheryEntityAttributes.damageCap, 1.5)
                .add(WitcheryEntityAttributes.touchOfDeathDamageCap, 6.0)
                .add(WitcheryEntityAttributes.playerTouchOfDeathDamageCap, 15.0)
        },
        eggColor = 0x002D03 to 0x3D281C
    )

    @JvmStatic
    val ent by createMob(
        "ent",
        EntityType.Builder.of(::EntityEnt, MobCategory.MONSTER).sized(1.2f, 3.0f),
        attributes = {
            Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 200.0)
                .add(Attributes.MOVEMENT_SPEED, 0.4)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(WitcheryEntityAttributes.damageCap, 6.0)
        },
        eggColor = 0x517755 to 0x575850
    )

    @JvmStatic
    val illusionCreeper by createLiving(
        "illusion_creeper",
        EntityType.Builder.of<EntityIllusion>({ type, level -> EntityIllusion(type, level, EntityType.CREEPER) }, MobCategory.MONSTER).fireImmune(),
        attributes = EntityIllusion::createIllusionAttributes
    )

    @JvmStatic
    val illusionSpider by createLiving("illusion_spider", EntityType.Builder.of(::EntityIllusionSpider, MobCategory.MONSTER).fireImmune(), attributes = EntityIllusion::createIllusionAttributes)

    @JvmStatic
    val illusionZombie by createLiving("illusion_zombie", EntityType.Builder.of(::EntityIllusionZombie, MobCategory.MONSTER).fireImmune(), attributes = EntityIllusion::createIllusionAttributes)

    @JvmStatic
    val huntsmansSpear by create("spear_of_the_huntsman", EntityType.Builder.of(::EntityHuntsmansSpear, MobCategory.MISC).sized(0.5f, 0.5f).updateInterval(10).setTrackingRange(64))

    @JvmStatic
    val spellEffect by create("spell_effect", EntityType.Builder.of(::EntitySpellEffect, MobCategory.MISC).sized(1.0f, 1.0f).updateInterval(3).setTrackingRange(64))

    @JvmStatic
    val treefyd by createMob(
        "treefyd",
        EntityType.Builder
            .of(::EntityTreefyd, MobCategory.MONSTER)
            .sized(0.4f, 1.8f),
        eggColor = 0x478729 to 0x903236,
    ) {
        Mob.createMobAttributes()
            .add(Attributes.MOVEMENT_SPEED, 0.25)
            .add(Attributes.ATTACK_DAMAGE, 3.0)
            .add(Attributes.MAX_HEALTH, 50.0)
    }

    @JvmStatic
    val wanderingSpirit by createMob(
        "wandering_spirit",
        EntityType.Builder.of(::EntityWanderingSpirit, MobCategory.AMBIENT).sized(0.25f, 0.25f),
        eggColor = 0xFFA530 to 0xEECA00,
    ) {
        Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 4.0)
            .add(Attributes.MOVEMENT_SPEED, 0.4)
            .add(Attributes.FLYING_SPEED, 0.4)
    }

    @JvmStatic
    val villageSpirit by create(
        "village_spirit",
        EntityType.Builder.of(::EntityVillageSpirit, MobCategory.MISC).sized(0.25f, 0.25f),
    )

    @JvmStatic
    val spectralFamiliar by createMob(
        "spectral_familiar",
        EntityType.Builder
            .of(::EntitySpectralFamiliar, MobCategory.CREATURE)
            .sized(0.8f, 0.8f),
    ) {
        Mob
            .createMobAttributes()
            .add(Attributes.MAX_HEALTH, 40.0)
            .add(Attributes.MOVEMENT_SPEED, 0.3)
            .add(Attributes.ATTACK_DAMAGE, 3.0)
    }

    private fun <T : Entity> create(
        name: String,
        builder: EntityType.Builder<T>,
    ) = create(this, name, builder)

    fun <T : Entity> create(
        registrar: ContentRegistrar<EntityType<*>>,
        name: String,
        builder: EntityType.Builder<T>,
    ): DeferredHolder<EntityType<*>, EntityType<T>> = registrar.register(name) {
        builder.build("${WitcheryResurrected.MOD_ID}.$name")
    }

    private fun <T : LivingEntity> createLiving(
        name: String,
        builder: EntityType.Builder<T>,
        attributes: Supplier<AttributeSupplier.Builder>? = null,
    ) = createLiving(this, name, builder, attributes)

    fun <T : LivingEntity> createLiving(
        registrar: ContentRegistrar<EntityType<*>>,
        name: String,
        builder: EntityType.Builder<T>,
        attributes: Supplier<AttributeSupplier.Builder>? = null,
    ): DeferredHolder<EntityType<*>, EntityType<T>> {
        val type = create(registrar, name, builder)

        if (attributes != null) {
            ENTITY_ATTRIBUTES.add(EntityAttributes(type, attributes))
        }

        return type
    }

    private fun <T : Mob> createMob(
        name: String,
        builder: EntityType.Builder<T>,
        eggColor: Pair<Int, Int>? = null,
        attributes: Supplier<AttributeSupplier.Builder>? = null,
    ) = createMob(this, spawnEggRegistrar, name, builder, eggColor, attributes)

    fun <T : Mob> createMob(
        registrar: ContentRegistrar<EntityType<*>>,
        spawnEggRegistrar: ContentRegistrar<Item>,
        name: String,
        builder: EntityType.Builder<T>,
        eggColor: Pair<Int, Int>? = null,
        attributes: Supplier<AttributeSupplier.Builder>? = null,
    ): DeferredHolder<EntityType<*>, EntityType<T>> {
        val type = createLiving(registrar, name, builder, attributes)

        if (eggColor != null) {
            val (primary, secondary) = eggColor

            spawnEggRegistrar.register("${name}_spawn_egg") { DeferredSpawnEggItem(type, primary, secondary, Item.Properties()) }
        }

        return type
    }

    data class EntityAttributes(val type: Supplier<out EntityType<out LivingEntity>>, val attributes: Supplier<AttributeSupplier.Builder>)
}
