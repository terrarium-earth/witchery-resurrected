package net.msrandom.witchery.client

import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.resources.ResourceLocation
import net.msrandom.witchery.WitcheryResurrected

// TODO Move to individual models instead
object WitcheryModelLayers {
    @JvmField
    val WITCHES_ROBES = ModelLayerLocation(
        WitcheryResurrected.identifier("witches_robes"),
        "main",
    )

    @JvmField
    val STATUE_OF_THE_GODDESS = ModelLayerLocation(
        WitcheryResurrected.identifier("statue_of_the_goddess"),
        "main",
    )

    @JvmField
    val BROOM = ModelLayerLocation(
        WitcheryResurrected.identifier("broom"),
        "main",
    )

    @JvmField
    val DEMON = ModelLayerLocation(
        WitcheryResurrected.identifier("demon"),
        "main",
    )

    @JvmField
    val GROTESQUE = ModelLayerLocation(
        WitcheryResurrected.identifier("demon"),
        "grotesque",
    )

    @JvmField
    val EARMUFFS = ModelLayerLocation(
        WitcheryResurrected.identifier("earmuffs"),
        "main",
    )

    @JvmField
    val ENT = ModelLayerLocation(
        WitcheryResurrected.identifier("ent"),
        "main",
    )

    @JvmField
    val HORNED_HUNTSMAN = ModelLayerLocation(
        WitcheryResurrected.identifier("horned_huntsman"),
        "main",
    )

    @JvmField
    val MANDRAKE = ModelLayerLocation(
        WitcheryResurrected.identifier("mandrake"),
        "main",
    )
}
