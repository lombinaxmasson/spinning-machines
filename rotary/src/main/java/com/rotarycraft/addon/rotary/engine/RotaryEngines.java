package com.rotarycraft.addon.rotary.engine;

import com.rotarycraft.addon.rotary.RotaryAddon;
import com.rotarycraft.addon.rotary.fluid.RotaryFluids;
import com.rotarycraft.addon.rotary.machine.RotaryProfiles;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class RotaryEngines {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, RotaryAddon.MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, RotaryAddon.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RotaryAddon.MOD_ID);

    public static final FuelEngineSpec HP_GAS_SPEC = new FuelEngineSpec(
            RotaryProfiles.HP_GAS_ENGINE,
            stack -> stack.getFluid().isSame(RotaryFluids.ETHANOL.get()),
            stack -> stack.getFluid().isSame(Fluids.WATER),
            8, 4, 6, 8000, 8000);
    public static final FuelEngineSpec MICRO_TURBINE_SPEC = new FuelEngineSpec(
            RotaryProfiles.MICRO_TURBINE,
            stack -> stack.getFluid().isSame(RotaryFluids.JET_FUEL.get()),
            null,
            10, 0, 20, 8000, 0);
    public static final FuelEngineSpec JET_ENGINE_SPEC = new FuelEngineSpec(
            RotaryProfiles.JET_ENGINE,
            stack -> stack.getFluid().isSame(RotaryFluids.JET_FUEL.get()),
            null,
            100, 0, 10, 16000, 0);

    public static final DeferredHolder<Block, RotaryFuelEngineBlock> HP_GAS_ENGINE = BLOCKS.register(
            "hp_gas_engine", () -> new RotaryFuelEngineBlock(properties(), () -> RotaryEngines.HP_GAS_ENGINE_BE.get()));
    public static final DeferredHolder<Item, BlockItem> HP_GAS_ENGINE_ITEM = ITEMS.register(
            "hp_gas_engine", () -> new BlockItem(HP_GAS_ENGINE.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RotaryFuelEngineBlockEntity>> HP_GAS_ENGINE_BE =
            BLOCK_ENTITIES.register("hp_gas_engine", () -> BlockEntityType.Builder
                    .of((pos, state) -> new RotaryFuelEngineBlockEntity(RotaryEngines.HP_GAS_ENGINE_BE.get(),
                            pos, state, HP_GAS_SPEC), HP_GAS_ENGINE.get())
                    .build(null));

    public static final DeferredHolder<Block, RotaryFuelEngineBlock> MICRO_TURBINE = BLOCKS.register(
            "micro_turbine", () -> new RotaryFuelEngineBlock(properties(), () -> RotaryEngines.MICRO_TURBINE_BE.get()));
    public static final DeferredHolder<Item, BlockItem> MICRO_TURBINE_ITEM = ITEMS.register(
            "micro_turbine", () -> new BlockItem(MICRO_TURBINE.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RotaryFuelEngineBlockEntity>> MICRO_TURBINE_BE =
            BLOCK_ENTITIES.register("micro_turbine", () -> BlockEntityType.Builder
                    .of((pos, state) -> new RotaryFuelEngineBlockEntity(RotaryEngines.MICRO_TURBINE_BE.get(),
                            pos, state, MICRO_TURBINE_SPEC), MICRO_TURBINE.get())
                    .build(null));

    public static final DeferredHolder<Block, RotaryFuelEngineBlock> JET_ENGINE = BLOCKS.register(
            "jet_engine", () -> new RotaryFuelEngineBlock(properties(), () -> RotaryEngines.JET_ENGINE_BE.get()));
    public static final DeferredHolder<Item, BlockItem> JET_ENGINE_ITEM = ITEMS.register(
            "jet_engine", () -> new BlockItem(JET_ENGINE.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RotaryFuelEngineBlockEntity>> JET_ENGINE_BE =
            BLOCK_ENTITIES.register("jet_engine", () -> BlockEntityType.Builder
                    .of((pos, state) -> new RotaryFuelEngineBlockEntity(RotaryEngines.JET_ENGINE_BE.get(),
                            pos, state, JET_ENGINE_SPEC), JET_ENGINE.get())
                    .build(null));

    public static final DeferredHolder<Block, RotaryWindEngineBlock> WIND_ENGINE = BLOCKS.register(
            "wind_engine", () -> new RotaryWindEngineBlock(properties()));
    public static final DeferredHolder<Item, BlockItem> WIND_ENGINE_ITEM = ITEMS.register(
            "wind_engine", () -> new BlockItem(WIND_ENGINE.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RotaryWindEngineBlockEntity>> WIND_ENGINE_BE =
            BLOCK_ENTITIES.register("wind_engine", () -> BlockEntityType.Builder
                    .of((pos, state) -> new RotaryWindEngineBlockEntity(RotaryEngines.WIND_ENGINE_BE.get(), pos, state), WIND_ENGINE.get())
                    .build(null));

    private RotaryEngines() {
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
