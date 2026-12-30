package net.msrandom.witchery.init.data.rites

import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.rite.sacrifice.BindCirclesItemAction
import net.msrandom.witchery.rite.sacrifice.CopyBindingItemAction
import net.msrandom.witchery.rite.sacrifice.EntityBindingItemAction
import net.msrandom.witchery.rite.sacrifice.LocationBindingItemAction
import net.msrandom.witchery.rite.sacrifice.PlayerBindingItemAction
import net.msrandom.witchery.rite.sacrifice.SummonedItemActionType

// TODO These all can probably be made simpler using components
//  As in, each one basically just sets or copies a data component, which are a registered object
//  So we might be able to make a simple "set or copy component" system to replace summoned item actions entirely
object WitcherySummonedItemActions : ContentRegistrar<SummonedItemActionType<*>>(SummonedItemActionType.REGISTRY, WitcheryResurrected.MOD_ID) {
    val locationBinding by register("location_binding") { SummonedItemActionType.simple(::LocationBindingItemAction) }
    val entityBinding by register("entity_binding") { SummonedItemActionType(EntityBindingItemAction::CODEC) }
    val playerBinding by register("player_binding") { SummonedItemActionType(PlayerBindingItemAction::CODEC) }
    val copyBinding by register("copy_binding") { SummonedItemActionType(CopyBindingItemAction::CODEC) }
    val circleBinding by register("circle_binding") { SummonedItemActionType.simple(::BindCirclesItemAction) }
}
