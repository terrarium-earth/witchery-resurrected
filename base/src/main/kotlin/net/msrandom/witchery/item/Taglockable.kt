package net.msrandom.witchery.item

interface Taglockable {
    // TODO Use capability or something better
    val hasTargetTaglock
        get() = false
}
