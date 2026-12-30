package net.msrandom.witchery.symbology.client

class QuadStripRenderer {
    private var started = false

    fun drawVertices(
        vertex1: () -> Unit,
        vertex2: () -> Unit,
    ) {
        if (!started) {
            vertex1()
            vertex2()
            started = true
        } else {
            vertex2()
            vertex1()
        }
    }

    fun finish(
        vertex1: () -> Unit,
        vertex2: () -> Unit,
    ) {
        vertex1()
        vertex2()
    }
}
