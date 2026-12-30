package net.msrandom.kotlinutils.registry

import com.google.common.base.CaseFormat
import com.mojang.serialization.MapCodec
import net.minecraft.core.Holder
import net.minecraft.core.Registry
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.syncher.EntityDataSerializer
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.schedule.Activity
import net.minecraft.world.flag.FeatureFlagSet
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockBehaviour
import net.msrandom.witchery.WitcheryResurrected
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.attachment.IAttachmentHolder
import net.neoforged.neoforge.registries.DeferredBlock
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredItem
import net.neoforged.neoforge.registries.DeferredRegister
import kotlin.collections.set
import kotlin.properties.PropertyDelegateProvider
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty
import kotlin.reflect.KProperty0

class RegistrationDelegateProvider<T : Any, V : T>(
    private val holders: MutableMap<String, DeferredHolder<T, out T>>,
    private val register: (name: String) -> DeferredHolder<T, V>,
): PropertyDelegateProvider<Any?, ReadOnlyProperty<Any?, V>> {
    private var registrationCallbacks: MutableList<(DeferredHolder<T, V>) -> Unit>? = null

    override fun provideDelegate(
        thisRef: Any?,
        property: KProperty<*>
    ): ReadOnlyProperty<Any?, V> {
        val name = CaseFormat.LOWER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, property.name)
        val holder = register(name)

        holders[property.name] = holder

        registrationCallbacks?.forEach {
            it(holder)
        }

        return ReadOnlyProperty<Any?, V> { _, _ ->
            holder.get()
        }
    }

    fun withHolder(callback: (DeferredHolder<T, V>) -> Unit): RegistrationDelegateProvider<T, V> {
        registrationCallbacks?.add(callback) ?: run {
            registrationCallbacks = mutableListOf(callback)
        }

        return this
    }
}

open class ContentRegistrar<T : Any> protected constructor(private val deferredRegister: DeferredRegister<T>) {
    private val holders = hashMapOf<String, DeferredHolder<T, out T>>()

    val namespace: String
        get() = deferredRegister.namespace

    val entries = Iterable {
        deferredRegister.entries.asSequence().map { it.get() }.iterator()
    }

    constructor(registry: ResourceKey<out Registry<T>>, namespace: String) : this(DeferredRegister.create(registry, namespace))
    constructor(registry: Registry<T>, namespace: String) : this(registry.key(), namespace)

    open fun <V : T> register(name: String, valueSupplier: () -> V): DeferredHolder<T, V> =
        deferredRegister.register(name, valueSupplier)

    fun initialize(bus: IEventBus) {
        deferredRegister.register(bus)
    }

    fun <V : T> registering(valueSupplier: () -> V) = registrationProvider { name ->
        register(name, valueSupplier)
    }

    internal fun <V : T> registrationProvider(register: (name: String) -> DeferredHolder<T, V>) =
        RegistrationDelegateProvider(holders, register)

    @Suppress("UNCHECKED_CAST")
    open fun <V : T> holder(property: KProperty0<V>): DeferredHolder<T, V> =
        holders[property.name] as DeferredHolder<T, V>
}

open class ItemContentRegistrar(private val deferredRegistrar: DeferredRegister.Items) : ContentRegistrar<Item>(deferredRegistrar) {
    val registeringItem
        get() = registeringItem()

    constructor(namespace: String = WitcheryResurrected.MOD_ID) : this(DeferredRegister.createItems(namespace))

    fun <I : BlockItem> registerBlockItem(
        name: String,
        block: () -> Block,
        properties: Item.Properties,
        func: (block: Block, properties: Item.Properties) -> I,
    ): DeferredItem<I> = registerItem(name, properties) { func(block(), it) }

    fun <I : BlockItem> registerBlockItem(name: String, block: () -> Block, func: (block: Block, properties: Item.Properties) -> I): DeferredItem<I> =
        registerBlockItem(name, block, Item.Properties(), func)

    fun <I : BlockItem> registerBlockItem(block: Holder<Block>, properties: Item.Properties, func: (block: Block, properties: Item.Properties) -> I): DeferredItem<I> = registerBlockItem(
        (block.unwrapKey().orElseThrow()).location().path,
        block::value,
        properties,
        func,
    )

    fun <I : BlockItem> registerBlockItem(block: Holder<Block>, func: (block: Block, properties: Item.Properties) -> I): DeferredItem<I> =
        registerBlockItem(block, Item.Properties(), func)

    fun registerBlockItem(
        name: String,
        block: () -> Block,
        properties: Item.Properties,
    ): DeferredItem<BlockItem> = registerBlockItem(name, block, properties, ::BlockItem)

    fun registerBlockItem(name: String, block: () -> Block): DeferredItem<BlockItem> =
        registerBlockItem(name, block, ::BlockItem)

    fun registerBlockItem(block: Holder<Block>, properties: Item.Properties): DeferredItem<BlockItem> = registerBlockItem(
        block,
        properties,
        ::BlockItem,
    )

    fun registerBlockItem(block: Holder<Block>): DeferredItem<BlockItem> =
        registerBlockItem(block, ::BlockItem)

    fun <I : Item> registerItem(
        name: String,
        props: Item.Properties,
        func: (Item.Properties) -> I,
    ): DeferredItem<I> = register(name) { func(props) }

    fun <I : Item> registerItem(name: String, func: (Item.Properties) -> I): DeferredItem<I> =
        registerItem(name, Item.Properties(), func)

    fun registerItem(name: String, props: Item.Properties): DeferredItem<Item> =
        registerItem(name, props, ::Item)

    fun registerItem(name: String): DeferredItem<Item> = registerItem(
        name,
        Item.Properties(),
        ::Item,
    )

    fun <I : BlockItem> registeringBlockItem(
        block: () -> Block,
        properties: Item.Properties,
        func: (block: Block, properties: Item.Properties) -> I,
    ) = registrationProvider { name ->
        registerBlockItem(name, block, properties, func)
    }

    fun <I : BlockItem> registeringBlockItem(block: () -> Block, func: (block: Block, properties: Item.Properties) -> I) = registrationProvider { name ->
        registerBlockItem(name, block, func)
    }

    fun registeringBlockItem(
        block: () -> Block,
        properties: Item.Properties,
    ) = registrationProvider { name ->
        registerBlockItem(name, block, properties)
    }

    fun registeringBlockItem(block: () -> Block) = registrationProvider { name ->
        registerBlockItem(name, block)
    }

    fun <I : Item> registeringItem(
        props: Item.Properties,
        func: (Item.Properties) -> I,
    ) = registrationProvider { name ->
        registerItem(name, props, func)
    }

    fun <I : Item> registeringItem(func: (Item.Properties) -> I) = registrationProvider { name ->
        registerItem(name, func)
    }

    fun registeringItem(props: Item.Properties) = registrationProvider { name ->
        registerItem(name, props)
    }

    fun registeringItem() = registrationProvider(::registerItem)

    override fun <V : Item> register(name: String, valueSupplier: () -> V): DeferredItem<V> =
        deferredRegistrar.register(name, valueSupplier)

    override fun <V : Item> holder(property: KProperty0<V>) =
        super.holder(property) as DeferredItem<V>
}

open class BlockContentRegistrar(private val deferredRegistrar: DeferredRegister.Blocks) : ContentRegistrar<Block>(deferredRegistrar) {
    val registeringBlock
        get() = registeringBlock()

    constructor(namespace: String = WitcheryResurrected.MOD_ID) : this(DeferredRegister.createBlocks(namespace))

    fun <B : Block> registerBlock(
        name: String,
        func: (props: BlockBehaviour.Properties) -> B,
        props: BlockBehaviour.Properties,
    ): DeferredBlock<B> = register(name) { func(props) }

    fun <B : Block> registerBlock(
        name: String,
        func: (props: BlockBehaviour.Properties) -> B,
    ): DeferredBlock<B> = registerBlock(name, func, BlockBehaviour.Properties.of())

    fun registerBlock(name: String, props: BlockBehaviour.Properties): DeferredBlock<Block> =
        registerBlock(name, ::Block, props)

    fun registerBlock(name: String): DeferredBlock<Block> = registerBlock(name, BlockBehaviour.Properties.of())

    fun <B : Block> registeringBlock(
        func: (props: BlockBehaviour.Properties) -> B,
        props: BlockBehaviour.Properties,
    ) = registrationProvider { name ->
        registerBlock(name, func, props)
    }

    fun <B : Block> registeringBlock(func: (props: BlockBehaviour.Properties) -> B) = registrationProvider { name ->
        registerBlock(name, func)
    }

    fun registeringBlock(props: BlockBehaviour.Properties) = registrationProvider { name ->
        registerBlock(name, props)
    }

    fun registeringBlock() = registrationProvider(::registerBlock)

    override fun <V : Block> register(name: String, valueSupplier: () -> V): DeferredBlock<V> =
        deferredRegistrar.register(name, valueSupplier)

    override fun <V : Block> holder(property: KProperty0<V>) =
        super.holder(property) as DeferredBlock<V>
}

object DataComponentTypeRegistrar {
    fun <T : Any> ContentRegistrar<DataComponentType<*>>.register(
        name: String,
        builder: DataComponentType.Builder<T>.() -> DataComponentType.Builder<T>
    ) = register(name) { builder(DataComponentType.builder()).build() }

    fun <T : Any> ContentRegistrar<DataComponentType<*>>.registering(builder: DataComponentType.Builder<T>.() -> DataComponentType.Builder<T>) = registrationProvider { name ->
        register(name, builder)
    }
}

object EntityTypeRegistrar {
    fun <T : Entity> ContentRegistrar<EntityType<*>>.register(
        name: String,
        factory: EntityType.EntityFactory<T>,
        mobCategory: MobCategory,
        builder: EntityType.Builder<T>.() -> EntityType.Builder<T>,
    ) = register(name) {
        builder(EntityType.Builder.of(factory, mobCategory)).build("$namespace.$name")
    }

    fun <T : Entity> ContentRegistrar<EntityType<*>>.registering(
        factory: EntityType.EntityFactory<T>,
        mobCategory: MobCategory,
        builder: EntityType.Builder<T>.() -> EntityType.Builder<T>,
    ) = registrationProvider { name ->
        register(name, factory, mobCategory, builder)
    }
}

object BlockEntityTypeRegistrar {
    fun <T : BlockEntity> ContentRegistrar<BlockEntityType<*>>.register(
        block: Holder<Block>,
        factory: BlockEntityType.BlockEntitySupplier<T>,
    ) = register(block.unwrapKey().orElseThrow().location().path) {
        BlockEntityType.Builder.of(factory, block.value()).build(null)
    }
}

object AttachmentTypeRegistrar {
    fun <T : Any> ContentRegistrar<AttachmentType<*>>.register(
        name: String,
        defaultValueConstructor: (IAttachmentHolder) -> T,
        builder: AttachmentType.Builder<T>.() -> AttachmentType.Builder<T>,
    ) = register(name) {
        builder(AttachmentType.builder(defaultValueConstructor)).build()
    }

    fun <T : Any> ContentRegistrar<AttachmentType<*>>.registering(
        defaultValueConstructor: (IAttachmentHolder) -> T,
        builder: AttachmentType.Builder<T>.() -> AttachmentType.Builder<T>,
    ) = registrationProvider { name ->
        register(name, defaultValueConstructor, builder)
    }
}

object SoundEventRegistrar {
    val ContentRegistrar<SoundEvent>.registeringVariableRange
        get() = registeringVariableRange()

    fun ContentRegistrar<SoundEvent>.registerFixedRange(
        name: String,
        range: Float
    ) = register(name) {
        SoundEvent.createFixedRangeEvent(ResourceLocation.fromNamespaceAndPath(namespace, name), range)
    }

    fun ContentRegistrar<SoundEvent>.registerVariableRange(
        name: String,
    ) = register(name) {
        SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(namespace, name))
    }

    fun ContentRegistrar<SoundEvent>.registeringFixedRange(range: Float) = registrationProvider { name ->
        registerFixedRange(name, range)
    }

    fun ContentRegistrar<SoundEvent>.registeringVariableRange() = registrationProvider { name ->
        registerVariableRange(name)
    }
}

object RecipeTypeRegistrar {
    fun <T : Recipe<*>> ContentRegistrar<RecipeType<*>>.register(name: String) = register(name) {
        RecipeType.simple<T>(ResourceLocation.fromNamespaceAndPath(namespace, name))
    }

    fun <T : Recipe<*>> ContentRegistrar<RecipeType<*>>.registering() = registrationProvider { name ->
        register<T>(name)
    }
}

object RecipeSerializerRegistrar {
    fun <T : Recipe<*>> ContentRegistrar<RecipeSerializer<*>>.register(name: String, codec: MapCodec<T>, streamCodec: StreamCodec<RegistryFriendlyByteBuf, T>) = register(name) {
        object : RecipeSerializer<T> {
            override fun codec() = codec
            override fun streamCodec() = streamCodec
        }
    }

    fun <T : Recipe<*>> ContentRegistrar<RecipeSerializer<*>>.registering(codec: MapCodec<T>, streamCodec: StreamCodec<RegistryFriendlyByteBuf, T>) = registrationProvider { name ->
        register(name, codec, streamCodec)
    }
}

object EntityDataSerializerRegistrar {
    fun <T : Any> ContentRegistrar<EntityDataSerializer<*>>.register(name: String, streamCodec: StreamCodec<in RegistryFriendlyByteBuf, T>) = register(name) {
        EntityDataSerializer.forValueType(streamCodec)
    }

    fun <T : Any> ContentRegistrar<EntityDataSerializer<*>>.registering(streamCodec: StreamCodec<in RegistryFriendlyByteBuf, T>) = registrationProvider { name ->
        register(name, streamCodec)
    }
}

object MenuTypeRegistrar {
    fun <T : AbstractContainerMenu> ContentRegistrar<MenuType<*>>.register(name: String, menuSupplier: MenuType.MenuSupplier<T>, requiredFeatures: FeatureFlagSet = FeatureFlags.DEFAULT_FLAGS) = register(name) {
        MenuType(menuSupplier, requiredFeatures)
    }

    fun <T : AbstractContainerMenu> ContentRegistrar<MenuType<*>>.registering(menuSupplier: MenuType.MenuSupplier<T>, requiredFeatures: FeatureFlagSet = FeatureFlags.DEFAULT_FLAGS) = registrationProvider { name ->
        register(name, menuSupplier, requiredFeatures)
    }
}

object ParticleTypeRegistrar {
    val ContentRegistrar<ParticleType<*>>.registering
        get() = registering()

    fun ContentRegistrar<ParticleType<*>>.register(name: String, overrideLimiter: Boolean = false) = register(name) {
        SimpleParticleType(overrideLimiter)
    }

    fun ContentRegistrar<ParticleType<*>>.registering(overrideLimiter: Boolean = false) = registrationProvider { name ->
        register(name, overrideLimiter)
    }

    fun <T : ParticleOptions> ContentRegistrar<ParticleType<*>>.register(
        name: String,
        codec: (type: ParticleType<T>) -> MapCodec<T>,
        streamCodec: (type: ParticleType<T>) -> StreamCodec<in RegistryFriendlyByteBuf, T>,
        overrideLimiter: Boolean = false,
    ) = register(name) {
        object : ParticleType<T>(overrideLimiter) {
            override fun codec() = codec(this)
            override fun streamCodec() = streamCodec(this)
        }
    }

    fun <T : ParticleOptions> ContentRegistrar<ParticleType<*>>.registering(
        codec: (type: ParticleType<T>) -> MapCodec<T>,
        streamCodec: (type: ParticleType<T>) -> StreamCodec<in RegistryFriendlyByteBuf, T>,
        overrideLimiter: Boolean = false,
    ) = registrationProvider { name ->
        register(name, codec, streamCodec, overrideLimiter)
    }
}

object ActivityRegistrar {
    val ContentRegistrar<Activity>.registering
        get() = registering()

    fun  ContentRegistrar<Activity>.register(name: String) = register(name) {
        Activity(ResourceLocation.fromNamespaceAndPath(namespace, name).toString())
    }

    fun ContentRegistrar<Activity>.registering() = registrationProvider { name ->
        register(name)
    }
}
