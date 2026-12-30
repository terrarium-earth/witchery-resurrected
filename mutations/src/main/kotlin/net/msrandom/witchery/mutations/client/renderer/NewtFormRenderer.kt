package net.msrandom.witchery.mutations.client.renderer

import net.msrandom.witchery.client.transformation.EntityFormRenderer
import net.msrandom.witchery.mutations.client.renderer.entity.NewtRenderer
import net.msrandom.witchery.mutations.entity.Newt
import net.msrandom.witchery.mutations.entity.MutationEntities

class NewtFormRenderer : EntityFormRenderer<Newt, NewtRenderer>(MutationEntities.newt) {
    override fun shouldRenderArm() = false
}
