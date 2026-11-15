package com.rotarycraft.addon.rotary.machine;

import com.rotarycraft.addon.common.machine.MachineDefinition;
import com.rotarycraft.addon.common.machine.MachineFace;
import com.rotarycraft.addon.common.machine.MachineIoMode;
import com.rotarycraft.addon.common.machine.MachineRegistry;
import com.rotarycraft.addon.common.machine.MachineSideConfig;
import com.rotarycraft.addon.common.recipe.RotaryRecipeType;
import com.rotarycraft.addon.rotary.RotaryAddon;
import com.rotarycraft.addon.rotary.agriculture.ComposterBlock;
import com.rotarycraft.addon.rotary.agriculture.ComposterBlockEntity;
import com.rotarycraft.addon.rotary.agriculture.FertilizerBlock;
import com.rotarycraft.addon.rotary.agriculture.FertilizerBlockEntity;
import com.rotarycraft.addon.rotary.agriculture.SprinklerBlock;
import com.rotarycraft.addon.rotary.agriculture.SprinklerBlockEntity;
import com.rotarycraft.addon.rotary.agriculture.WoodcutterBlock;
import com.rotarycraft.addon.rotary.agriculture.WoodcutterBlockEntity;
import com.rotarycraft.addon.rotary.fluid.RotaryFluids;
import com.rotarycraft.addon.rotary.special.AggregatorBlock;
import com.rotarycraft.addon.rotary.special.AggregatorBlockEntity;
import com.rotarycraft.addon.rotary.special.BedrockBreakerBlock;
import com.rotarycraft.addon.rotary.special.BedrockBreakerBlockEntity;
import com.rotarycraft.addon.rotary.special.GasTankBlock;
import com.rotarycraft.addon.rotary.special.GasTankBlockEntity;
import com.rotarycraft.addon.rotary.special.GrindstoneBlock;
import com.rotarycraft.addon.rotary.special.GrindstoneBlockEntity;
import com.rotarycraft.addon.rotary.special.PileDriverBlock;
import com.rotarycraft.addon.rotary.special.PileDriverBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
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
    public static final RotaryRecipeType DRYING = REGISTRY.recipeType("drying", 0, 1, 1, 0);
    public static final RotaryRecipeType WETTING = REGISTRY.recipeType("wetting", 1, 1, 1, 0);
    public static final RotaryRecipeType COMPOSTING = REGISTRY.recipeType("composting", 1, 1, 0, 0);
    public static final RotaryRecipeType MAGNETIZING = REGISTRY.recipeType("magnetizing", 1, 1, 0, 0);

    public static final MachineDefinition GRINDER = REGISTRY.machine("grinder")
            .profile(RotaryProfiles.GRINDER)
            .recipe(GRINDING)
            .items(1, 2)
            .tanks(0, 4000)
            .sideConfig(MachineSideConfig.builder()
                    .items(MachineFace.allExcept(MachineFace.FRONT, MachineFace.BOTTOM), 0)
                    .items(MachineFace.allExcept(MachineFace.FRONT), 1, 2)
                    .itemMode(0, MachineIoMode.INPUT)
                    .itemMode(1, MachineIoMode.OUTPUT)
                    .itemMode(2, MachineIoMode.OUTPUT)
                    .fluids(MachineFace.allExcept(MachineFace.FRONT), 0, 1)
                    .fluidMode(0, MachineIoMode.INPUT)
                    .fluidMode(1, MachineIoMode.OUTPUT)
                    .build())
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

    public static final MachineDefinition DRYING_BED = REGISTRY.machine("drying_bed")
            .profile(RotaryProfiles.DRYING_BED)
            .recipe(DRYING)
            .items(0, 1)
            .tanks(2000, 0)
            .inputFluid(stack -> stack.getFluid().isSame(Fluids.WATER)
                    || stack.getFluid().isSame(Fluids.LAVA)
                    || stack.getFluid().isSame(BuiltInRegistries.FLUID.get(
                            ResourceLocation.fromNamespaceAndPath("create", "honey"))))
            .heatOnly()
            .duration(400)
            .build();
    public static final MachineDefinition WETTER = REGISTRY.machine("wetter")
            .profile(RotaryProfiles.WETTER)
            .recipe(WETTING)
            .items(1, 1)
            .tanks(1000, 0)
            .inputFluid(stack -> stack.getFluid().isSame(RotaryFluids.LUBRICANT.get())
                    || stack.getFluid().isSame(RotaryFluids.JET_FUEL.get()))
            .heatOnly()
            .duration(200)
            .build();
    public static final MachineDefinition MAGNETIZER = REGISTRY.machine("magnetizer")
            .profile(RotaryProfiles.MAGNETIZER)
            .recipe(MAGNETIZING)
            .items(1, 1)
            .tanks(0, 0)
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

    public static final DeferredHolder<Block, WoodcutterBlock> WOODCUTTER = BLOCKS.register("woodcutter",
            () -> new WoodcutterBlock(machineProperties(), RotaryMachines::woodcutterType));
    public static final DeferredHolder<Item, BlockItem> WOODCUTTER_ITEM = ITEMS.register("woodcutter",
            () -> new BlockItem(WOODCUTTER.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodcutterBlockEntity>> WOODCUTTER_BE =
            BLOCK_ENTITIES.register("woodcutter", () -> BlockEntityType.Builder
                    .of((pos, state) -> new WoodcutterBlockEntity(RotaryMachines.woodcutterType(), pos, state),
                            WOODCUTTER.get())
                    .build(null));

    public static final DeferredHolder<Block, SprinklerBlock> SPRINKLER = BLOCKS.register("sprinkler",
            () -> new SprinklerBlock(machineProperties(), RotaryMachines::sprinklerType));
    public static final DeferredHolder<Item, BlockItem> SPRINKLER_ITEM = ITEMS.register("sprinkler",
            () -> new BlockItem(SPRINKLER.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SprinklerBlockEntity>> SPRINKLER_BE =
            BLOCK_ENTITIES.register("sprinkler", () -> BlockEntityType.Builder
                    .of((pos, state) -> new SprinklerBlockEntity(RotaryMachines.sprinklerType(), pos, state),
                            SPRINKLER.get())
                    .build(null));

    public static final DeferredHolder<Block, FertilizerBlock> FERTILIZER = BLOCKS.register("fertilizer",
            () -> new FertilizerBlock(machineProperties(), RotaryMachines::fertilizerType));
    public static final DeferredHolder<Item, BlockItem> FERTILIZER_ITEM = ITEMS.register("fertilizer",
            () -> new BlockItem(FERTILIZER.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FertilizerBlockEntity>> FERTILIZER_BE =
            BLOCK_ENTITIES.register("fertilizer", () -> BlockEntityType.Builder
                    .of((pos, state) -> new FertilizerBlockEntity(RotaryMachines.fertilizerType(), pos, state),
                            FERTILIZER.get())
                    .build(null));

    public static final DeferredHolder<Block, ComposterBlock> COMPOSTER = BLOCKS.register("composter",
            () -> new ComposterBlock(machineProperties(), RotaryMachines::composterType));
    public static final DeferredHolder<Item, BlockItem> COMPOSTER_ITEM = ITEMS.register("composter",
            () -> new BlockItem(COMPOSTER.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ComposterBlockEntity>> COMPOSTER_BE =
            BLOCK_ENTITIES.register("composter", () -> BlockEntityType.Builder
                    .of((pos, state) -> new ComposterBlockEntity(RotaryMachines.composterType(), pos, state),
                            COMPOSTER.get())
                    .build(null));

    public static final DeferredHolder<Block, BedrockBreakerBlock> BEDROCK_BREAKER = BLOCKS.register("bedrock_breaker",
            () -> new BedrockBreakerBlock(machineProperties(), RotaryMachines::bedrockBreakerType));
    public static final DeferredHolder<Item, BlockItem> BEDROCK_BREAKER_ITEM = ITEMS.register("bedrock_breaker",
            () -> new BlockItem(BEDROCK_BREAKER.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BedrockBreakerBlockEntity>> BEDROCK_BREAKER_BE =
            BLOCK_ENTITIES.register("bedrock_breaker", () -> BlockEntityType.Builder
                    .of((pos, state) -> new BedrockBreakerBlockEntity(RotaryMachines.bedrockBreakerType(), pos, state),
                            BEDROCK_BREAKER.get())
                    .build(null));

    public static final DeferredHolder<Block, PileDriverBlock> PILE_DRIVER = BLOCKS.register("pile_driver",
            () -> new PileDriverBlock(machineProperties(), RotaryMachines::pileDriverType));
    public static final DeferredHolder<Item, BlockItem> PILE_DRIVER_ITEM = ITEMS.register("pile_driver",
            () -> new BlockItem(PILE_DRIVER.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PileDriverBlockEntity>> PILE_DRIVER_BE =
            BLOCK_ENTITIES.register("pile_driver", () -> BlockEntityType.Builder
                    .of((pos, state) -> new PileDriverBlockEntity(RotaryMachines.pileDriverType(), pos, state),
                            PILE_DRIVER.get())
                    .build(null));

    public static final DeferredHolder<Block, GrindstoneBlock> GRINDSTONE = BLOCKS.register("grindstone",
            () -> new GrindstoneBlock(machineProperties(), RotaryMachines::grindstoneType));
    public static final DeferredHolder<Item, BlockItem> GRINDSTONE_ITEM = ITEMS.register("grindstone",
            () -> new BlockItem(GRINDSTONE.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GrindstoneBlockEntity>> GRINDSTONE_BE =
            BLOCK_ENTITIES.register("grindstone", () -> BlockEntityType.Builder
                    .of((pos, state) -> new GrindstoneBlockEntity(RotaryMachines.grindstoneType(), pos, state),
                            GRINDSTONE.get())
                    .build(null));

    public static final DeferredHolder<Block, AggregatorBlock> AGGREGATOR = BLOCKS.register("aggregator",
            () -> new AggregatorBlock(machineProperties(), RotaryMachines::aggregatorType));
    public static final DeferredHolder<Item, BlockItem> AGGREGATOR_ITEM = ITEMS.register("aggregator",
            () -> new BlockItem(AGGREGATOR.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AggregatorBlockEntity>> AGGREGATOR_BE =
            BLOCK_ENTITIES.register("aggregator", () -> BlockEntityType.Builder
                    .of((pos, state) -> new AggregatorBlockEntity(RotaryMachines.aggregatorType(), pos, state),
                            AGGREGATOR.get())
                    .build(null));

    public static final DeferredHolder<Block, GasTankBlock> GAS_TANK = BLOCKS.register("gas_tank",
            () -> new GasTankBlock(machineProperties(), RotaryMachines::gasTankType));
    public static final DeferredHolder<Item, BlockItem> GAS_TANK_ITEM = ITEMS.register("gas_tank",
            () -> new BlockItem(GAS_TANK.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GasTankBlockEntity>> GAS_TANK_BE =
            BLOCK_ENTITIES.register("gas_tank", () -> BlockEntityType.Builder
                    .of((pos, state) -> new GasTankBlockEntity(RotaryMachines.gasTankType(), pos, state),
                            GAS_TANK.get())
                    .build(null));

    private RotaryMachines() {
    }

    private static BlockEntityType<? extends BedrockBreakerBlockEntity> bedrockBreakerType() {
        return BEDROCK_BREAKER_BE.get();
    }

    private static BlockEntityType<? extends PileDriverBlockEntity> pileDriverType() {
        return PILE_DRIVER_BE.get();
    }

    private static BlockEntityType<? extends GrindstoneBlockEntity> grindstoneType() {
        return GRINDSTONE_BE.get();
    }

    private static BlockEntityType<? extends AggregatorBlockEntity> aggregatorType() {
        return AGGREGATOR_BE.get();
    }

    private static BlockEntityType<? extends GasTankBlockEntity> gasTankType() {
        return GAS_TANK_BE.get();
    }

    private static BlockEntityType<? extends WoodcutterBlockEntity> woodcutterType() {
        return WOODCUTTER_BE.get();
    }

    private static BlockEntityType<? extends SprinklerBlockEntity> sprinklerType() {
        return SPRINKLER_BE.get();
    }

    private static BlockEntityType<? extends FertilizerBlockEntity> fertilizerType() {
        return FERTILIZER_BE.get();
    }

    private static BlockEntityType<? extends ComposterBlockEntity> composterType() {
        return COMPOSTER_BE.get();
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
