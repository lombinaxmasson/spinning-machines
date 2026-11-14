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
    public static final RotaryRecipeType EXTRACTING = REGISTRY.recipeType("extracting", 1, 2, 1, 0);
    public static final RotaryRecipeType PURIFYING = REGISTRY.recipeType("purifying", 1, 2, 1, 0);
    public static final RotaryRecipeType CRYSTALLIZING = REGISTRY.recipeType("crystallizing", 1, 2, 0, 0);
    public static final RotaryRecipeType COMPACTING = REGISTRY.recipeType("compacting", 1, 2, 0, 0);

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

    private RotaryMachines() {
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
