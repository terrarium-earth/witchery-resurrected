package net.msrandom.witchery.brewing.block.entity

class CapacityCounter {
    var total = 0
        private set

    var used = 0
        private set

    var remaining
        get() = total - used
        set(value) {
            val added = value - total + used

            if (added < 0)
                used -= added
            else
                total += added
        }
}
