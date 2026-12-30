package net.msrandom.witchery.world

import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.ChunkPos
import net.msrandom.witchery.WitcheryResurrected
import net.neoforged.neoforge.common.world.chunk.TicketController

class EntityChunkLoader(
    private val entity: Entity,
    private val radius: Int,
    private val isEnabled: () -> Boolean
) {

    private var chunks = setOf<ChunkPos>()
    private var isStart: Boolean = true
    private var oldPos: ChunkPos? = null

    fun tick() {
        val level = this.entity.level() as? ServerLevel ?: return
        val newPos = this.entity.chunkPosition().takeIf { this.isEnabled() }

        if (this.isStart) {
            this.isStart = false

            val pos = this.entity.chunkPosition()
            for (x in -this.radius..this.radius) {
                for (z in -this.radius..this.radius) {
                    controller.forceChunk(level, this.entity, pos.x + x, pos.z + z, false, false)
                }
            }
        }

        if (newPos != this.oldPos) {
            val newChunks = mutableSetOf<ChunkPos>()
            if (newPos != null) {
                for (x in -this.radius..this.radius) {
                    for (z in -this.radius..this.radius) {
                        newChunks.add(ChunkPos(newPos.x + x, newPos.z + z))
                    }
                }
            }

            this.chunks.filterNot(newChunks::contains).forEach { pos ->
                controller.forceChunk(level, this.entity, pos.x, pos.z, false, false)
            }

            newChunks.filterNot(this.chunks::contains).forEach { pos ->
                controller.forceChunk(level, this.entity, pos.x, pos.z, true, false)
            }

            this.chunks = newChunks
            this.oldPos = newPos
        }
    }

    fun close() {
        val level = this.entity.level() as? ServerLevel ?: return
        this.chunks.forEach { pos ->
            controller.forceChunk(level, this.entity, pos.x, pos.z, false, false)
        }
    }

    companion object {

        val controller = TicketController(WitcheryResurrected.identifier("entity_chunk_loader"))
    }
}