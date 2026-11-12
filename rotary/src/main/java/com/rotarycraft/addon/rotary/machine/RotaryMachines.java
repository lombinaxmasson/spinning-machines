package com.rotarycraft.addon.rotary.machine;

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

public final class RotaryMachines {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, RotaryAddon.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, RotaryAddon.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RotaryAddon.MOD_ID);

    public static final DeferredHolder<Block, GrinderBlock> GRINDER = BLOCKS.register("grinder",
            () -> new GrinderBlock(machineProperties()));
    public static final DeferredHolder<Item, BlockItem> GRINDER_ITEM = ITEMS.register("grinder",
            () -> new BlockItem(GRINDER.get(), new Item.Properties()));

    public static final DeferredHolder<Block, FermenterBlock> FERMENTER = BLOCKS.register("fermenter",
            () -> new FermenterBlock(machineProperties()));
    public static final DeferredHolder<Item, BlockItem> FERMENTER_ITEM = ITEMS.register("fermenter",
            () -> new BlockItem(FERMENTER.get(), new Item.Properties()));

    public static final DeferredHolder<Block, CentrifugeBlock> CENTRIFUGE = BLOCKS.register("centrifuge",
            () -> new CentrifugeBlock(machineProperties()));
    public static final DeferredHolder<Item, BlockItem> CENTRIFUGE_ITEM = ITEMS.register("centrifuge",
            () -> new BlockItem(CENTRIFUGE.get(), new Item.Properties()));

    public static final DeferredHolder<Block, GasEngineBlock> GAS_ENGINE = BLOCKS.register("gas_engine",
            () -> new GasEngineBlock(machineProperties()));
    public static final DeferredHolder<Item, BlockItem> GAS_ENGINE_ITEM = ITEMS.register("gas_engine",
            () -> new BlockItem(GAS_ENGINE.get(), new Item.Properties()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GrinderBlockEntity>> GRINDER_BE =
            BLOCK_ENTITIES.register("grinder", () -> BlockEntityType.Builder
                    .of(GrinderBlockEntity::new, GRINDER.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FermenterBlockEntity>> FERMENTER_BE =
            BLOCK_ENTITIES.register("fermenter", () -> BlockEntityType.Builder
                    .of(FermenterBlockEntity::new, FERMENTER.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CentrifugeBlockEntity>> CENTRIFUGE_BE =
            BLOCK_ENTITIES.register("centrifuge", () -> BlockEntityType.Builder
                    .of(CentrifugeBlockEntity::new, CENTRIFUGE.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GasEngineBlockEntity>> GAS_ENGINE_BE =
            BLOCK_ENTITIES.register("gas_engine", () -> BlockEntityType.Builder
                    .of(GasEngineBlockEntity::new, GAS_ENGINE.get())
                    .build(null));

    private RotaryMachines() {
    }

    private static BlockBehaviour.Properties machineProperties() {
        return BlockBehaviour.Properties.of().strength(3.0F).noOcclusion();
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
    }
}
