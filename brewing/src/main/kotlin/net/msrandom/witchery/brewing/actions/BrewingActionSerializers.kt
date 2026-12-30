package net.msrandom.witchery.brewing.actions

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.msrandom.witchery.brewing.actions.effects.CustomEffectBrewAction
import net.msrandom.witchery.brewing.actions.effects.MobEffectBrewAction
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected

object BrewingActionSerializers : ContentRegistrar<BrewActionType<*>>(BrewActionType.REGISTRY, WitcheryBrewing.MOD_ID) {
    val clear by register("clear") { SimpleActionType(::ClearBrewAction) }
    val explode by register("explode") { SimpleActionType(::ExplodeBrewAction) }
    val setLocation by register("add_target") { SimpleActionType(::AddTargetBrewAction) }
    val triggerRitual by register("trigger_ritual") { SimpleActionType(::TriggerRitualBrewAction) }
    val setVictim by register("trigger_entity_ritual") { SimpleActionType(::TriggerEntityRitualBrewAction) }
    val capacity by register("capacity", CapacityBrewAction::Serializer)
    val upgrade by register("upgrade", UpgradeBrewAction::Serializer)
    val modifier by register("modifier", EffectModifierBrewAction::Serializer)
    val speed by register("quaffing_speed", QuaffingSpeedBrewAction::Serializer)
    val setColor by register("set_color", SetColorBrewAction::Serializer)
    val dispersal by register("dispersal", DispersalBrewAction::Serializer)
    val potionEffect by register("potion_effect", MobEffectBrewAction::Type)
    val brewEffect by register("brew_effect", CustomEffectBrewAction::Serializer)
}
