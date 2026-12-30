package net.msrandom.witchery.mutations

/*
class ForesightIntegration : WitcheryIntegration(WitcheryForesight.MOD_ID) {
    init {
        if (disModLoaded(modId)) {
            Registrar.load()
        }
    }

    object Registrar {
        private val predictionSerializerRegistrar = ContentRegistrar(PredictionSerializer.REGISTRY, WitcheryMutations.MOD_ID)

        @JvmStatic
        val owlRescue by predictionSerializerRegistrar.set("owl_rescue") {
            SimpleIntPredictionSerializer({ weight, descriptionId, duration ->
                PredictionRescue(weight, descriptionId, duration, EntityOwl::class.java) { it.setLifetime(300) }
            })
        }

        fun load() = predictionSerializerRegistrar.initialize()
    }
}*/
