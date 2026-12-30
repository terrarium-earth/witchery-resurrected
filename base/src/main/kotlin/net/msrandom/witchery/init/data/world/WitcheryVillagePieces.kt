package net.msrandom.witchery.init.data.world

/*object WitcheryVillagePieces {
    fun <T : WitcheryVillagePiece> add(
        name: String,
        piece: KClass<T>,
        constructor: (start: StructureVillagePieces.Start, box: BoundingBox, facing: Direction, componentType: Int) -> T,
        weight: Int,
        count: (Random, Int) -> Int
    ) {
        val pieceJava = piece.java
        MapGenStructureIO.registerStructureComponent(pieceJava, WitcheryResurrected.MOD_ID + "." + name)

        val creationHandler = object : VillagerBuiltInRegistries.IVillageCreationHandler {
            override fun getVillagePieceWeight(random: Random, size: Int) =
                StructureVillagePieces.PieceWeight(pieceJava, weight, count(random, size))

            override fun getComponentClass() = pieceJava

            override fun buildComponent(
                villagePiece: StructureVillagePieces.PieceWeight,
                startPiece: StructureVillagePieces.Start,
                pieces: MutableList<StructureComponent>,
                random: Random,
                x: Int,
                y: Int,
                z: Int,
                facing: Direction,
                componentType: Int
            ): StructureVillagePieces.Village? {
                val box = BoundingBox.getComponentToAddBoundingBox(x, y, z, 0, 0, 0, 16, 256 - y, 16, facing)
                return if (WitcheryVillagePiece.canPlace(box, pieces)) {
                    constructor(startPiece, box, facing, componentType)
                } else {
                    null
                }
            }
        }

        VillagerBuiltInRegistries.instance().registerVillageCreationHandler(creationHandler)
    }
}*/
