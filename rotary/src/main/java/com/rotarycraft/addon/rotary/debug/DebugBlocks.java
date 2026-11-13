package com.rotarycraft.addon.rotary.debug;

import com.rotarycraft.addon.rotary.RotaryAddon;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DebugBlocks {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, RotaryAddon.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, RotaryAddon.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RotaryAddon.MOD_ID);

    public static final DeferredHolder<Block, DebugGeneratorBlock> DEBUG_GENERATOR = BLOCKS.register("debug_generator",
            () -> new DebugGeneratorBlock(BlockBehaviour.Properties.of().strength(2.0F).noOcclusion()));
    public static final DeferredHolder<Item, BlockItem> DEBUG_GENERATOR_ITEM = ITEMS.register("debug_generator",
            () -> new BlockItem(DEBUG_GENERATOR.get(), new Item.Properties()));

    public static final DeferredHolder<Block, DebugConsumerBlock> DEBUG_CONSUMER = BLOCKS.register("debug_consumer",
            () -> new DebugConsumerBlock(BlockBehaviour.Properties.of().strength(2.0F).noOcclusion()));
    public static final DeferredHolder<Item, BlockItem> DEBUG_CONSUMER_ITEM = ITEMS.register("debug_consumer",
            () -> new BlockItem(DEBUG_CONSUMER.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DebugGeneratorBlockEntity>> DEBUG_GENERATOR_BE =
            BLOCK_ENTITIES.register("debug_generator", () -> BlockEntityType.Builder
                    .of(DebugGeneratorBlockEntity::new, DEBUG_GENERATOR.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DebugConsumerBlockEntity>> DEBUG_CONSUMER_BE =
            BLOCK_ENTITIES.register("debug_consumer", () -> BlockEntityType.Builder
                    .of(DebugConsumerBlockEntity::new, DEBUG_CONSUMER.get())
                    .build(null));

    public static final DeferredHolder<Block, DebugFluidSourceBlock> DEBUG_FLUID_SOURCE = BLOCKS.register(
            "debug_fluid_source", () -> new DebugFluidSourceBlock(
                    BlockBehaviour.Properties.of().strength(2.0F).noOcclusion()));
    public static final DeferredHolder<Item, BlockItem> DEBUG_FLUID_SOURCE_ITEM = ITEMS.register(
            "debug_fluid_source", () -> new BlockItem(DEBUG_FLUID_SOURCE.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DebugFluidSourceBlockEntity>> DEBUG_FLUID_SOURCE_BE =
            BLOCK_ENTITIES.register("debug_fluid_source", () -> BlockEntityType.Builder
                    .of(DebugFluidSourceBlockEntity::new, DEBUG_FLUID_SOURCE.get())
                    .build(null));

    private DebugBlocks() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
    }
}
