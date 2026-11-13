package com.rotarycraft.addon.rotary.fluid;

import com.rotarycraft.addon.rotary.RotaryAddon;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class RotaryFluids {

    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, RotaryAddon.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, RotaryAddon.MOD_ID);
    public static final DeferredRegister<Block> FLUID_BLOCKS =
            DeferredRegister.create(Registries.BLOCK, RotaryAddon.MOD_ID);
    public static final DeferredRegister<Item> FLUID_ITEMS =
            DeferredRegister.create(Registries.ITEM, RotaryAddon.MOD_ID);

    public static final DeferredHolder<FluidType, FluidType> LUBRICANT_TYPE = FLUID_TYPES.register("lubricant",
            () -> new DescribedFluidType("fluid_type.createrotary.lubricant"));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> LUBRICANT = FLUIDS.register("lubricant",
            () -> new BaseFlowingFluid.Source(lubricantProperties()));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_LUBRICANT =
            FLUIDS.register("flowing_lubricant", () -> new BaseFlowingFluid.Flowing(lubricantProperties()));
    public static final DeferredHolder<Block, LiquidBlock> LUBRICANT_BLOCK = FLUID_BLOCKS.register("lubricant",
            () -> new LiquidBlock(LUBRICANT.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)));
    public static final DeferredHolder<Item, BucketItem> LUBRICANT_BUCKET = FLUID_ITEMS.register("lubricant_bucket",
            () -> new BucketItem(LUBRICANT.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    public static final DeferredHolder<FluidType, FluidType> ETHANOL_TYPE = FLUID_TYPES.register("ethanol",
            () -> new DescribedFluidType("fluid_type.createrotary.ethanol"));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> ETHANOL = FLUIDS.register("ethanol",
            () -> new BaseFlowingFluid.Source(ethanolProperties()));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_ETHANOL =
            FLUIDS.register("flowing_ethanol", () -> new BaseFlowingFluid.Flowing(ethanolProperties()));
    public static final DeferredHolder<Block, LiquidBlock> ETHANOL_BLOCK = FLUID_BLOCKS.register("ethanol",
            () -> new LiquidBlock(ETHANOL.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)));
    public static final DeferredHolder<Item, BucketItem> ETHANOL_BUCKET = FLUID_ITEMS.register("ethanol_bucket",
            () -> new BucketItem(ETHANOL.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    public static final DeferredHolder<FluidType, FluidType> JET_FUEL_TYPE = FLUID_TYPES.register("jet_fuel",
            () -> new DescribedFluidType("fluid_type.createrotary.jet_fuel"));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> JET_FUEL = FLUIDS.register("jet_fuel",
            () -> new BaseFlowingFluid.Source(jetFuelProperties()));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_JET_FUEL =
            FLUIDS.register("flowing_jet_fuel", () -> new BaseFlowingFluid.Flowing(jetFuelProperties()));
    public static final DeferredHolder<Block, LiquidBlock> JET_FUEL_BLOCK = FLUID_BLOCKS.register("jet_fuel",
            () -> new LiquidBlock(JET_FUEL.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)));
    public static final DeferredHolder<Item, BucketItem> JET_FUEL_BUCKET = FLUID_ITEMS.register("jet_fuel_bucket",
            () -> new BucketItem(JET_FUEL.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    private RotaryFluids() {
    }

    private static BaseFlowingFluid.Properties lubricantProperties() {
        return new BaseFlowingFluid.Properties(LUBRICANT_TYPE, LUBRICANT, FLOWING_LUBRICANT)
                .block(LUBRICANT_BLOCK)
                .bucket(LUBRICANT_BUCKET)
                .slopeFindDistance(2)
                .levelDecreasePerBlock(2)
                .tickRate(15);
    }

    private static BaseFlowingFluid.Properties ethanolProperties() {
        return new BaseFlowingFluid.Properties(ETHANOL_TYPE, ETHANOL, FLOWING_ETHANOL)
                .block(ETHANOL_BLOCK)
                .bucket(ETHANOL_BUCKET)
                .slopeFindDistance(3)
                .levelDecreasePerBlock(2)
                .tickRate(10);
    }

    private static BaseFlowingFluid.Properties jetFuelProperties() {
        return new BaseFlowingFluid.Properties(JET_FUEL_TYPE, JET_FUEL, FLOWING_JET_FUEL)
                .block(JET_FUEL_BLOCK)
                .bucket(JET_FUEL_BUCKET)
                .slopeFindDistance(2)
                .levelDecreasePerBlock(2)
                .tickRate(8);
    }

    public static void register(IEventBus modBus) {
        FLUID_TYPES.register(modBus);
        FLUIDS.register(modBus);
        FLUID_BLOCKS.register(modBus);
        FLUID_ITEMS.register(modBus);
    }

    private static final class DescribedFluidType extends FluidType {

        private final String descriptionId;

        private DescribedFluidType(String descriptionId) {
            super(FluidType.Properties.create()
                    .descriptionId(descriptionId)
                    .density(900)
                    .viscosity(1400)
                    .canConvertToSource(false));
            this.descriptionId = descriptionId;
        }

        @Override
        public String getDescriptionId() {
            return this.descriptionId;
        }
    }
}
