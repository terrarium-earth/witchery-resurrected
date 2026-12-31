package net.msrandom.witchery.rite.sacrifice

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import io.netty.buffer.ByteBuf
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.UUIDUtil
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.block.entity.ActiveRite
import net.msrandom.witchery.rite.Rite
import net.msrandom.witchery.rite.RiteAction
import net.msrandom.witchery.rite.RitualCircle
import net.msrandom.witchery.rite.effect.RiteEffect
import net.msrandom.witchery.util.*
import net.neoforged.bus.api.Event
import net.neoforged.bus.api.ICancellableEvent
import net.neoforged.neoforge.common.NeoForge
import java.util.*
import java.util.function.Function
import kotlin.jvm.optionals.getOrNull

class ItemRiteSacrifice(private val requirements: List<ItemRequirement>) :
    RiteSacrifice<ItemRiteSacrifice.MatchContext, ItemRiteSacrifice.MatchResult, ItemRiteSacrifice.ProcessingContext>() {
    override val type get() = Type

    override fun prepareIfMatches(
        world: Level,
        pos: BlockPos,
        maxDistance: Int,
        matchActions: MutableList<Runnable>,
        context: MatchContext,
    ): SacrificeMatchResult<MatchResult> {
        val groundItemsFound = mutableListOf<ItemEntity>()

        for (requirement in requirements) {
            var found = false

            for (entity in context.itemEntities) {
                if (requirement.ingredient.test(entity.item) && pos.distSqr(entity.blockPosition()) <= maxDistance * maxDistance) {
                    groundItemsFound.add(entity)
                    found = true
                    break
                }
            }

            if (!found) {
                val event = RitualItemMatchEvent(world, pos, requirement, context.itemEntities, maxDistance) { _, _ ->}

                NeoForge.EVENT_BUS.post(event)

                found = event.isCanceled
            }

            if (!found && !requirement.optional) {
                return SacrificeMatchResult.Failure(null)
            }
        }

        matchActions.add {
            context.itemEntities.removeAll(groundItemsFound)
        }

        return SacrificeMatchResult.Success(MatchResult(groundItemsFound))
    }

    override fun consume(
        level: Level,
        pos: BlockPos,
        ticks: Int,
        ritual: ActiveRite,
        matchResult: MatchResult,
        processingContext: ProcessingContext,
    ): SacrificeConsumptionResult {
        val stage = (ticks / 20)
        val requirement = requirements[stage]

        val entities = matchResult.entities(level as ServerLevel).asSequence().toList()

        for (entity in entities) {
            if (entity == null || entity.isRemoved) {
                continue
            }

            val stack = entity.item

            if (requirement.ingredient.test(stack) && pos.distSqr(entity.blockPosition()) <= ritual.rite.maxDistance * ritual.rite.maxDistance) {
                handleItem(level, stack, requirement, entity.x, entity.y, entity.z, ritual, processingContext)

                if (stage == requirements.size - 1) {
                    return SacrificeConsumptionResult.Successful
                }

                return SacrificeConsumptionResult.Ongoing
            }
        }

        val sortedRites = Rite.sortedRites(level.registryAccess())

        val event = RitualItemMatchEvent(level, pos, requirement, entities.filterNotNull(), sortedRites.maxDistance) { stack, position ->
            handleItem(level, stack, requirement, position.x, position.y, position.z, ritual, processingContext)
        }

        NeoForge.EVENT_BUS.post(event)

        if (event.isCanceled || requirement.optional) {
            if (stage == requirements.size - 1) {
                return SacrificeConsumptionResult.Successful
            }

            return SacrificeConsumptionResult.Ongoing
        }

        RiteEffect.sendError("missing_item", ritual.findInitiatingPlayer(level))

        return SacrificeConsumptionResult.Failed
    }

    private fun handleItem(
        world: Level,
        stack: ItemStack,
        requirement: ItemRequirement,
        x: Double,
        y: Double,
        z: Double,
        ritual: ActiveRite,
        context: ProcessingContext,
        pos: BlockPos = BlockPos.containing(Vec3(x, y, z))
    ) {
        val id = requirement.identifier.getOrNull() ?: ItemUnreferenceableIdentifier()

        context.sacrificedItems[id] = ProcessingContext.SacrificedItem(
            stack.copyWithCount(1),
            requirement.replacement.map { it.handleItem(stack) }.orElse(ItemStack.EMPTY)!!,
            pos,
            requirement.identifier,
        )

        if (requirement.action.map { it.perform(world, stack, ritual) }.orElse(false)!!) {
            world.playSound(null, x, y, z, SoundEvents.NOTE_BLOCK_PLING, SoundSource.PLAYERS, 0.5f, world.randomPitch)
            world.addNewParticles(ParticleTypes.SMOKE, x, y, z, xOffset = 0.5)
        } else {
            stack.count = 0

            world.playSound(null, x, y, z, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.5f, world.randomPitch)
            world.addNewParticles(ParticleTypes.POOF, x, y, z, xOffset = 0.5)
        }
    }

    override fun refund(level: Level, ritual: ActiveRite, context: ProcessingContext) {
        for ((_, sacrificedItem) in context.sacrificedItems.entries) {
            level.addFreshEntity(
                ItemEntity(
                    level,
                    0.5 + sacrificedItem.location.x,
                    0.5 + sacrificedItem.location.y,
                    0.5 + sacrificedItem.location.z,
                    sacrificedItem.stack,
                )
            )
        }
    }

    override fun postProcess(level: Level, ritual: ActiveRite, context: ProcessingContext) {
        val iterator = context.sacrificedItems.entries.iterator()

        while (iterator.hasNext()) {
            val sacrificedItem = iterator.next().value

            val returns = sacrificedItem.returns.takeUnless(ItemStack::isEmpty) ?: continue

            level.addFreshEntity(
                ItemEntity(
                    level,
                    0.5 + sacrificedItem.location.x,
                    0.5 + sacrificedItem.location.y,
                    0.5 + sacrificedItem.location.z,
                    returns,
                )
            )

            iterator.remove()
            break
        }
    }

    override fun getDescription(time: Float) = requirements.map {
        val text = ">".asComponent.withStyle(ChatFormatting.DARK_GRAY).append(" ")

        val ingredientName = WitcheryBookUtils.getCurrentName(it.ingredient, time)

        if (it.optional) {
            text.append(ingredientName).append(" ").append("rite.${WitcheryResurrected.MOD_ID}.optional".asTranslated)
        } else {
            text.append(ingredientName.withStyle(ChatFormatting.BLACK))
        }
    }

    override fun processingContext() = ProcessingContext()

    data class MatchContext(val itemEntities: MutableList<ItemEntity>)

    data class MatchResult(
        val matchedIds: List<UUID>,
        private val itemEntities: List<ItemEntity?> = List(matchedIds.size) { null },
    ) {
        constructor(itemEntities: List<ItemEntity>) : this(itemEntities.map { it.uuid }, itemEntities)

        fun entities(level: ServerLevel) = itemEntities.withIndex().asSequence().map { (index, entity) ->
            if (entity != null) {
                return@map entity
            }

            val id = matchedIds[index]

            level.getEntity(id) as? ItemEntity
        }.iterator()

        companion object {
            @JvmField
            val CODEC: Codec<MatchResult> = UUIDUtil.CODEC.listOf().xmap(::MatchResult, MatchResult::matchedIds)
        }
    }

    class ProcessingContext(val sacrificedItems: MutableMap<ItemIdentifier, SacrificedItem> = mutableMapOf()) {
        companion object {
            val CODEC: Codec<ProcessingContext> = SacrificedItem.CODEC.codec().listOf().xmap(
                { items ->
                    items.associateByTo(mutableMapOf()) { item ->
                        val identifier = item.identifier.map<ItemIdentifier>(Function.identity())

                        identifier.orElseGet(::ItemUnreferenceableIdentifier)
                    }
                },
                {
                    it.values.toList()
                }
            ).xmap(::ProcessingContext, ProcessingContext::sacrificedItems)
        }

        interface SacrificedItemSource {
            fun findItems(
                level: Level,
                pos: BlockPos,
                maxDistance: Int,
                matchActions: MutableList<Runnable>,
                context: MatchContext,
            ): List<ItemStack>

            fun consume()
        }

        class SacrificedItem(
            val stack: ItemStack,
            val returns: ItemStack,
            val location: BlockPos,
            val identifier: Optional<ItemReferenceIdentifier>,
        ) {
            companion object {
                @JvmField
                val CODEC: MapCodec<SacrificedItem> = RecordCodecBuilder.mapCodec {
                    it.group(
                        ItemStack.CODEC.fieldOf("Stack").forGetter(SacrificedItem::stack),
                        ItemStack.OPTIONAL_CODEC.fieldOf("Replacement").forGetter(SacrificedItem::returns),
                        BlockPos.CODEC.fieldOf("Location").forGetter(SacrificedItem::location),
                        ItemReferenceIdentifier.CODEC.optionalFieldOf("Id").forGetter(SacrificedItem::identifier)
                    ).apply(it, ::SacrificedItem)
                }
            }
        }
    }

    class ItemRequirement(
        val identifier: Optional<ItemReferenceIdentifier>,
        val ingredient: Ingredient,
        val optional: Boolean,
        val action: Optional<RiteAction>,
        val replacement: Optional<SacrificedItemReturn>,
    ) {
        constructor(item: ItemLike, replacement: SacrificedItemReturn? = null) : this(
            Optional.empty(),
            Ingredient.of(item),
            false,
            Optional.empty(),
            Optional.ofNullable(replacement),
        )

        companion object {
            @JvmField
            val CODEC: Codec<ItemRequirement> = RecordCodecBuilder.create {
                it.group(
                    ItemReferenceIdentifier.CODEC.optionalFieldOf("identifier").forGetter(ItemRequirement::identifier),
                    Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(ItemRequirement::ingredient),
                    Codec.BOOL.optionalFieldOf("optional", false).forGetter(ItemRequirement::optional),
                    RiteAction.REGISTRY.byNameCodec().optionalFieldOf("action").forGetter(ItemRequirement::action),
                    SacrificedItemReturn.CODEC.optionalFieldOf("returns").forGetter(ItemRequirement::replacement),
                ).apply(it, ::ItemRequirement)
            }

            @JvmField
            val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, ItemRequirement> =
                StreamCodec.composite(
                    ByteBufCodecs.optional(ItemReferenceIdentifier.STREAM_CODEC), ItemRequirement::identifier,
                    Ingredient.CONTENTS_STREAM_CODEC, ItemRequirement::ingredient,
                    ByteBufCodecs.BOOL, ItemRequirement::optional,
                    ByteBufCodecs.optional(ByteBufCodecs.registry(RiteAction.REGISTRY.key())), ItemRequirement::action,
                    ByteBufCodecs.optional(SacrificedItemReturn.STREAM_CODEC), ItemRequirement::replacement,
                    ::ItemRequirement,
                )
        }
    }

    object Type : SacrificeType<MatchContext, MatchResult, ProcessingContext> {
        override val key get() = "items"

        override val codec: Codec<ItemRiteSacrifice> = ItemRequirement
            .CODEC
            .listOf()
            .xmap(::ItemRiteSacrifice, ItemRiteSacrifice::requirements)

        override val matchResultCodec get() = MatchResult.CODEC
        override val processingContextCodec get() = ProcessingContext.CODEC

        override val streamCodec: StreamCodec<RegistryFriendlyByteBuf, ItemRiteSacrifice> = ItemRequirement
            .STREAM_CODEC
            .apply(ByteBufCodecs.list())
            .map(::ItemRiteSacrifice, ItemRiteSacrifice::requirements)

        override fun prepareMatchContext(
            level: Level,
            pos: BlockPos,
            maxDistance: Int,
            bounds: AABB,
            circlesFound: List<RitualCircle>,
        ) = MatchContext(level.getEntitiesOfClass(ItemEntity::class.java, bounds))
    }
}

sealed interface ItemIdentifier

class ItemUnreferenceableIdentifier : ItemIdentifier {
    override fun hashCode() = System.identityHashCode(this)
    override fun equals(other: Any?) = this === other
}

data class ItemReferenceIdentifier(val name: String) : ItemIdentifier {
    companion object {
        @JvmField
        val CODEC: Codec<ItemReferenceIdentifier> =
            Codec.STRING.xmap(::ItemReferenceIdentifier, ItemReferenceIdentifier::name)

        @JvmField
        val STREAM_CODEC: StreamCodec<ByteBuf, ItemReferenceIdentifier> =
            ByteBufCodecs.STRING_UTF8.map(::ItemReferenceIdentifier, ItemReferenceIdentifier::name)
    }
}

class RitualItemMatchEvent(
    val level: Level,
    val pos: BlockPos,
    val requirement: ItemRiteSacrifice.ItemRequirement,
    val itemEntities: List<ItemEntity>,
    val maxDistance: Int,
    private val callback: (stack: ItemStack, position: Vec3) -> Unit,
) : Event(), ICancellableEvent {
    fun match(stack: ItemStack, pos: Vec3) {
        isCanceled = true
        callback(stack, pos)
    }
}
