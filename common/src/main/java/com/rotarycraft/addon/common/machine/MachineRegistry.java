package com.rotarycraft.addon.common.machine;

import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.common.recipe.RotaryRecipeType;
import com.simibubi.create.api.stress.BlockStressValues;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class MachineRegistry {

    private final String modId;
    private final DeferredRegister<Block> blocks;
    private final DeferredRegister<Item> items;
    private final DeferredRegister<BlockEntityType<?>> blockEntities;
    private final DeferredRegister<RecipeSerializer<?>> recipeSerializers;
    private final DeferredRegister<RecipeType<?>> recipeTypes;
    private final List<MachineDefinition> machines = new ArrayList<>();

    public MachineRegistry(String modId) {
        this.modId = modId;
        this.blocks = DeferredRegister.create(Registries.BLOCK, modId);
        this.items = DeferredRegister.create(Registries.ITEM, modId);
        this.blockEntities = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, modId);
        this.recipeSerializers = RotaryRecipeType.serializers(modId);
        this.recipeTypes = RotaryRecipeType.types(modId);
    }

    public RotaryRecipeType recipeType(String name, int maxItemInputs, int maxItemOutputs,
                                       int maxFluidInputs, int maxFluidOutputs) {
        return new RotaryRecipeType(this.modId, name, maxItemInputs, maxItemOutputs,
                maxFluidInputs, maxFluidOutputs, this.recipeSerializers, this.recipeTypes);
    }

    public MachineBuilder machine(String name) {
        return new MachineBuilder(this, name);
    }

    public List<MachineDefinition> machines() {
        return Collections.unmodifiableList(this.machines);
    }

    public void register(IEventBus modBus) {
        this.blocks.register(modBus);
        this.items.register(modBus);
        this.blockEntities.register(modBus);
        this.recipeSerializers.register(modBus);
        this.recipeTypes.register(modBus);
    }

    public void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (MachineDefinition machine : this.machines) {
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, machine.blockEntity().get(),
                    (be, side) -> be.getItemHandler(side));
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, machine.blockEntity().get(),
                    (be, side) -> be.getFluidHandler(side));
        }
    }

    public static <T extends net.minecraft.world.level.block.entity.BlockEntity & RotaryItemFluidAccess>
    void registerMachineCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<T> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.getItemHandler(side));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.getFluidHandler(side));
    }

    public void registerStressImpacts() {
        for (MachineDefinition machine : this.machines) {
            RotaryProfile profile = machine.spec().profile();
            BlockStressValues.IMPACTS.register(machine.block().get(),
                    () -> RotaryMath.stressBase(profile));
        }
    }

    public static final class MachineBuilder {

        private final MachineRegistry registry;
        private final String name;
        private RotaryProfile profile;
        private RotaryRecipeType recipeType;
        private int inputSlots = 1;
        private int outputSlots = 1;
        private int inputTankCapacity;
        private int outputTankCapacity;
        private int defaultDurationTicks = 160;
        private Predicate<FluidStack> inputFluidFilter = stack -> true;
        private final List<MachineSpec.TankSpec> extraInputTanks = new ArrayList<>();
        private boolean noShaft;
        private MachineSideConfig sideConfig;
        private BlockBehaviour.Properties properties =
                BlockBehaviour.Properties.of().strength(3.0F).noOcclusion();

        private MachineBuilder(MachineRegistry registry, String name) {
            this.registry = registry;
            this.name = name;
        }

        public MachineBuilder profile(RotaryProfile profile) {
            this.profile = profile;
            return this;
        }

        public MachineBuilder recipe(RotaryRecipeType recipeType) {
            this.recipeType = recipeType;
            return this;
        }

        public MachineBuilder items(int inputSlots, int outputSlots) {
            this.inputSlots = inputSlots;
            this.outputSlots = outputSlots;
            return this;
        }

        public MachineBuilder tanks(int inputTankCapacity, int outputTankCapacity) {
            this.inputTankCapacity = inputTankCapacity;
            this.outputTankCapacity = outputTankCapacity;
            return this;
        }

        public MachineBuilder inputFluid(Predicate<FluidStack> filter) {
            this.inputFluidFilter = filter;
            return this;
        }

        public MachineBuilder extraInputTank(int capacity, Predicate<FluidStack> filter) {
            this.extraInputTanks.add(new MachineSpec.TankSpec(capacity, filter));
            return this;
        }

        public MachineBuilder heatOnly() {
            this.noShaft = true;
            return this;
        }

        public MachineBuilder duration(int defaultDurationTicks) {
            this.defaultDurationTicks = defaultDurationTicks;
            return this;
        }

        public MachineBuilder properties(BlockBehaviour.Properties properties) {
            this.properties = properties;
            return this;
        }

        public MachineBuilder sideConfig(MachineSideConfig sideConfig) {
            this.sideConfig = sideConfig;
            return this;
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        public MachineDefinition build() {
            if (this.profile == null) {
                throw new IllegalStateException("Machine '" + this.name + "' has no profile");
            }
            if (this.recipeType == null) {
                throw new IllegalStateException("Machine '" + this.name + "' has no recipe type");
            }

            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(this.registry.modId, this.name);
            List<MachineSpec.TankSpec> inputTanks = new ArrayList<>();
            inputTanks.add(new MachineSpec.TankSpec(this.inputTankCapacity, this.inputFluidFilter));
            inputTanks.addAll(this.extraInputTanks);
            int inputTankCount = 1 + this.extraInputTanks.size();
            int outputTankCount = this.outputTankCapacity > 0 ? 1 : 0;
            MachineSideConfig config = this.sideConfig != null ? this.sideConfig
                    : MachineSideConfig.defaults(this.inputSlots, this.outputSlots,
                            inputTankCount, outputTankCount, this.noShaft);
            if (!this.noShaft && (config.itemSlots(MachineFace.FRONT).length > 0
                    || config.fluidTanks(MachineFace.FRONT).length > 0)) {
                throw new IllegalStateException("Machine '" + this.name
                        + "' exposes item or fluid IO on its shaft face");
            }
            MachineSpec spec = new MachineSpec(id, this.profile, this.recipeType,
                    this.inputSlots, this.outputSlots, inputTanks, this.outputTankCapacity,
                    this.defaultDurationTicks, this.noShaft, config);

            DeferredHolder<BlockEntityType<?>, BlockEntityType<RotaryProcessingBlockEntity>>[] typeRef =
                    new DeferredHolder[1];

            DeferredHolder<Block, RotaryProcessingBlock> block = this.registry.blocks.register(this.name,
                    () -> new RotaryProcessingBlock(this.properties, this.noShaft, () -> typeRef[0].get()));
            DeferredHolder<Item, BlockItem> item = this.registry.items.register(this.name,
                    () -> new BlockItem(block.get(), new Item.Properties()));
            typeRef[0] = this.registry.blockEntities.register(this.name,
                    () -> BlockEntityType.Builder
                            .of((pos, state) -> new RotaryProcessingBlockEntity(typeRef[0].get(), pos, state, spec),
                                    block.get())
                            .build(null));

            MachineDefinition definition = new MachineDefinition(spec, block, item, typeRef[0]);
            this.registry.machines.add(definition);
            return definition;
        }
    }
}
