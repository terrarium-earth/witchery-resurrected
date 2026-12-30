package net.msrandom.witchery.client.gui

fun interface WordCallback {
    operator fun invoke(oldWord: String, formattedWord: String, x: Int, y: Int)
}
