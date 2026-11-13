package com.rotarycraft.addon.rotary.transmission;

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

public final class RotaryTransmissions {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, RotaryAddon.MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, RotaryAddon.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RotaryAddon.MOD_ID);

    public static final DeferredHolder<Block, RotaryGearboxBlock> GEARBOX = BLOCKS.register("gearbox",
            () -> new RotaryGearboxBlock(properties()));
    public static final DeferredHolder<Item, BlockItem> GEARBOX_ITEM = ITEMS.register("gearbox",
            () -> new BlockItem(GEARBOX.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RotaryGearboxBlockEntity>> GEARBOX_BE =
            BLOCK_ENTITIES.register("gearbox", () -> BlockEntityType.Builder
                    .of((pos, state) -> new RotaryGearboxBlockEntity(RotaryTransmissions.GEARBOX_BE.get(), pos, state), GEARBOX.get())
                    .build(null));

    public static final DeferredHolder<Block, RotaryCvtBlock> CVT = BLOCKS.register("cvt",
            () -> new RotaryCvtBlock(properties()));
    public static final DeferredHolder<Item, BlockItem> CVT_ITEM = ITEMS.register("cvt",
            () -> new BlockItem(CVT.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RotaryCvtBlockEntity>> CVT_BE =
            BLOCK_ENTITIES.register("cvt", () -> BlockEntityType.Builder
                    .of((pos, state) -> new RotaryCvtBlockEntity(RotaryTransmissions.CVT_BE.get(), pos, state), CVT.get())
                    .build(null));

    public static final DeferredHolder<Block, RotaryWormBlock> WORM = BLOCKS.register("worm",
            () -> new RotaryWormBlock(properties()));
    public static final DeferredHolder<Item, BlockItem> WORM_ITEM = ITEMS.register("worm",
            () -> new BlockItem(WORM.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RotaryWormBlockEntity>> WORM_BE =
            BLOCK_ENTITIES.register("worm", () -> BlockEntityType.Builder
                    .of((pos, state) -> new RotaryWormBlockEntity(RotaryTransmissions.WORM_BE.get(), pos, state), WORM.get())
                    .build(null));

    private RotaryTransmissions() {
    }

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.of().strength(3.0F).noOcclusion();
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
    }
}
