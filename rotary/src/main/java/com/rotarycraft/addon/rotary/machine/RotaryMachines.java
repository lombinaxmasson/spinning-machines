package com.rotarycraft.addon.rotary.machine;

import com.rotarycraft.addon.common.machine.MachineDefinition;
import com.rotarycraft.addon.common.machine.MachineRegistry;
import com.rotarycraft.addon.common.recipe.RotaryRecipeType;
import com.rotarycraft.addon.rotary.RotaryAddon;
import com.rotarycraft.addon.rotary.fluid.RotaryFluids;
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

public final class RotaryMachines {

    public static final MachineRegistry REGISTRY = new MachineRegistry(RotaryAddon.MOD_ID);

    public static final RotaryRecipeType GRINDING = REGISTRY.recipeType("grinding", 1, 1, 0, 1);
    public static final RotaryRecipeType FERMENTING = REGISTRY.recipeType("fermenting", 1, 0, 0, 1);
    public static final RotaryRecipeType CENTRIFUGING = REGISTRY.recipeType("centrifuging", 1, 3, 0, 1);
    public static final RotaryRecipeType FRACTIONATING = REGISTRY.recipeType("fractionating", 1, 0, 1, 1);
    public static final RotaryRecipeType DISTILLING = REGISTRY.recipeType("distilling", 0, 0, 1, 1);
    public static final RotaryRecipeType MELTING = REGISTRY.recipeType("melting", 1, 0, 0, 1);
    public static final RotaryRecipeType OBSIDIANIZING = REGISTRY.recipeType("obsidianizing", 0, 2, 2, 0);
    public static final RotaryRecipeType EXTRACTING = REGISTRY.recipeType("extracting", 1, 2, 1, 0);
    public static final RotaryRecipeType PURIFYING = REGISTRY.recipeType("purifying", 1, 2, 1, 0);
    public static final RotaryRecipeType CRYSTALLIZING = REGISTRY.recipeType("crystallizing", 1, 2, 0, 0);
    public static final RotaryRecipeType COMPACTING = REGISTRY.recipeType("compacting", 1, 2, 0, 0);
    public static final RotaryRecipeType PULSE_SMELTING = REGISTRY.recipeType("pulse_smelting", 1, 2, 2, 0);
    public static final RotaryRecipeType REFRIGERATING = REGISTRY.recipeType("refrigerating", 1, 1, 0, 1);
    public static final RotaryRecipeType BLASTING = REGISTRY.recipeType("blasting", 12, 3, 0, 0);

    public static final MachineDefinition GRINDER = REGISTRY.machine("grinder")
            .profile(RotaryProfiles.GRINDER)
            .recipe(GRINDING)
            .items(1, 2)
            .tanks(0, 4000)
            .build();
    public static final MachineDefinition FERMENTER = REGISTRY.machine("fermenter")
            .profile(RotaryProfiles.FERMENTER)
            .recipe(FERMENTING)
            .items(1, 0)
            .tanks(0, 4000)
            .build();
    public static final MachineDefinition CENTRIFUGE = REGISTRY.machine("centrifuge")
            .profile(RotaryProfiles.CENTRIFUGE)
            .recipe(CENTRIFUGING)
            .items(1, 3)
            .tanks(0, 10000)
            .build();
    public static final MachineDefinition FRACTIONATOR = REGISTRY.machine("fractionator")
            .profile(RotaryProfiles.FRACTIONATOR)
            .recipe(FRACTIONATING)
            .items(1, 0)
            .tanks(8000, 8000)
            .inputFluid(stack -> stack.getFluid().isSame(RotaryFluids.ETHANOL.get()))
            .build();
    public static final MachineDefinition DISTILLER = REGISTRY.machine("distiller")
            .profile(RotaryProfiles.DISTILLER)
            .recipe(DISTILLING)
            .items(0, 0)
            .tanks(8000, 8000)
            .inputFluid(stack -> stack.getFluid().isSame(RotaryFluids.BIOFUEL.get()))
            .duration(160)
            .build();

    public static final MachineDefinition EXTRACTOR = REGISTRY.machine("extractor")
            .profile(RotaryProfiles.EXTRACTOR)
            .recipe(EXTRACTING)
            .items(1, 2)
            .tanks(4000, 0)
            .inputFluid(stack -> stack.getFluid().isSame(Fluids.WATER))
            .build();
    public static final MachineDefinition PURIFIER = REGISTRY.machine("purifier")
            .profile(RotaryProfiles.PURIFIER)
            .recipe(PURIFYING)
            .items(1, 2)
            .tanks(4000, 0)
            .inputFluid(stack -> stack.getFluid().isSame(Fluids.WATER))
            .build();
    public static final MachineDefinition CRYSTALLIZER = REGISTRY.machine("crystallizer")
            .profile(RotaryProfiles.CRYSTALLIZER)
            .recipe(CRYSTALLIZING)
            .items(1, 2)
            .tanks(0, 0)
            .build();
    public static final MachineDefinition COMPACTOR = REGISTRY.machine("compactor")
            .profile(RotaryProfiles.COMPACTOR)
            .recipe(COMPACTING)
            .items(1, 2)
            .tanks(0, 0)
            .build();

    public static final MachineDefinition PULSE_FURNACE = REGISTRY.machine("pulse_furnace")
            .profile(RotaryProfiles.PULSE_FURNACE)
            .recipe(PULSE_SMELTING)
            .items(1, 2)
            .tanks(4000, 0)
            .inputFluid(stack -> stack.getFluid().isSame(Fluids.WATER))
            .extraInputTank(2000, stack -> stack.getFluid().isSame(RotaryFluids.JET_FUEL.get()))
            .duration(100)
            .build();
    public static final MachineDefinition BLAST_FURNACE = REGISTRY.machine("blast_furnace")
            .profile(RotaryProfiles.BLAST_FURNACE)
            .recipe(BLASTING)
            .items(12, 3)
            .tanks(0, 0)
            .heatOnly()
            .duration(225)
            .build();
    public static final MachineDefinition REFRIGERATOR = REGISTRY.machine("refrigerator")
            .profile(RotaryProfiles.REFRIGERATOR)
            .recipe(REFRIGERATING)
            .items(1, 1)
            .tanks(0, 4000)
            .duration(100)
            .build();

    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, RotaryAddon.MOD_ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, RotaryAddon.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RotaryAddon.MOD_ID);

    public static final DeferredHolder<Block, GasEngineBlock> GAS_ENGINE = BLOCKS.register("gas_engine",
            () -> new GasEngineBlock(machineProperties()));
    public static final DeferredHolder<Item, BlockItem> GAS_ENGINE_ITEM = ITEMS.register("gas_engine",
            () -> new BlockItem(GAS_ENGINE.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GasEngineBlockEntity>> GAS_ENGINE_BE =
            BLOCK_ENTITIES.register("gas_engine", () -> BlockEntityType.Builder
                    .of(GasEngineBlockEntity::new, GAS_ENGINE.get())
                    .build(null));

    public static final DeferredHolder<Block, BigFurnaceBlock> BIG_FURNACE = BLOCKS.register("big_furnace",
            () -> new BigFurnaceBlock(machineProperties(), RotaryMachines::bigFurnaceType));
    public static final DeferredHolder<Item, BlockItem> BIG_FURNACE_ITEM = ITEMS.register("big_furnace",
            () -> new BlockItem(BIG_FURNACE.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BigFurnaceBlockEntity>> BIG_FURNACE_BE =
            BLOCK_ENTITIES.register("big_furnace", () -> BlockEntityType.Builder
                    .of((pos, state) -> new BigFurnaceBlockEntity(RotaryMachines.bigFurnaceType(), pos, state),
                            BIG_FURNACE.get())
                    .build(null));

    public static final DeferredHolder<Block, ObsidianBlock> OBSIDIAN = BLOCKS.register("obsidian",
            () -> new ObsidianBlock(machineProperties(), RotaryMachines::obsidianType));
    public static final DeferredHolder<Item, BlockItem> OBSIDIAN_ITEM = ITEMS.register("obsidian",
            () -> new BlockItem(OBSIDIAN.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ObsidianBlockEntity>> OBSIDIAN_BE =
            BLOCK_ENTITIES.register("obsidian", () -> BlockEntityType.Builder
                    .of((pos, state) -> new ObsidianBlockEntity(RotaryMachines.obsidianType(), pos, state),
                            OBSIDIAN.get())
                    .build(null));

    public static final DeferredHolder<Block, LavaMakerBlock> LAVA_MAKER = BLOCKS.register("lava_maker",
            () -> new LavaMakerBlock(machineProperties(), RotaryMachines::lavaMakerType));
    public static final DeferredHolder<Item, BlockItem> LAVA_MAKER_ITEM = ITEMS.register("lava_maker",
            () -> new BlockItem(LAVA_MAKER.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LavaMakerBlockEntity>> LAVA_MAKER_BE =
            BLOCK_ENTITIES.register("lava_maker", () -> BlockEntityType.Builder
                    .of((pos, state) -> new LavaMakerBlockEntity(RotaryMachines.lavaMakerType(), pos, state),
                            LAVA_MAKER.get())
                    .build(null));

    private RotaryMachines() {
    }

    private static BlockEntityType<? extends BigFurnaceBlockEntity> bigFurnaceType() {
        return BIG_FURNACE_BE.get();
    }

    private static BlockEntityType<? extends ObsidianBlockEntity> obsidianType() {
        return OBSIDIAN_BE.get();
    }

    private static BlockEntityType<? extends LavaMakerBlockEntity> lavaMakerType() {
        return LAVA_MAKER_BE.get();
    }

    private static BlockBehaviour.Properties machineProperties() {
        return BlockBehaviour.Properties.of().strength(3.0F).noOcclusion();
    }

    public static void register(IEventBus modBus) {
        REGISTRY.register(modBus);
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
    }
}
