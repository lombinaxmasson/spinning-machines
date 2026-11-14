package com.rotarycraft.addon.rotary.heat;

import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.rotary.RotaryAddon;
import com.rotarycraft.addon.rotary.machine.RotaryProfiles;
import com.simibubi.create.api.stress.BlockStressValues;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class RotaryHeatSources {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, RotaryAddon.MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, RotaryAddon.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RotaryAddon.MOD_ID);

    public static final DeferredHolder<Block, RotaryHeatSourceBlock<RotaryHeaterBlockEntity>> HEATER =
            BLOCKS.register("heater", () -> new RotaryHeatSourceBlock<>(properties(),
                    RotaryHeaterBlockEntity.class, RotaryHeatSources::heaterType));
    public static final DeferredHolder<Item, BlockItem> HEATER_ITEM = ITEMS.register("heater",
            () -> new BlockItem(HEATER.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RotaryHeaterBlockEntity>> HEATER_BE =
            BLOCK_ENTITIES.register("heater", () -> BlockEntityType.Builder
                    .of((pos, state) -> new RotaryHeaterBlockEntity(heaterType(), pos, state), HEATER.get())
                    .build(null));

    public static final DeferredHolder<Block, RotaryHeatSourceBlock<RotaryFrictionHeaterBlockEntity>> FRICTION_HEATER =
            BLOCKS.register("friction_heater", () -> new RotaryHeatSourceBlock<>(properties(),
                    RotaryFrictionHeaterBlockEntity.class, RotaryHeatSources::frictionHeaterType));
    public static final DeferredHolder<Item, BlockItem> FRICTION_HEATER_ITEM = ITEMS.register("friction_heater",
            () -> new BlockItem(FRICTION_HEATER.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RotaryFrictionHeaterBlockEntity>> FRICTION_HEATER_BE =
            BLOCK_ENTITIES.register("friction_heater", () -> BlockEntityType.Builder
                    .of((pos, state) -> new RotaryFrictionHeaterBlockEntity(frictionHeaterType(), pos, state),
                            FRICTION_HEATER.get())
                    .build(null));

    public static final DeferredHolder<Block, RotaryHeatSourceBlock<RotaryIgniterBlockEntity>> IGNITER =
            BLOCKS.register("igniter", () -> new RotaryHeatSourceBlock<>(properties(),
                    RotaryIgniterBlockEntity.class, RotaryHeatSources::igniterType));
    public static final DeferredHolder<Item, BlockItem> IGNITER_ITEM = ITEMS.register("igniter",
            () -> new BlockItem(IGNITER.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RotaryIgniterBlockEntity>> IGNITER_BE =
            BLOCK_ENTITIES.register("igniter", () -> BlockEntityType.Builder
                    .of((pos, state) -> new RotaryIgniterBlockEntity(igniterType(), pos, state), IGNITER.get())
                    .build(null));

    private RotaryHeatSources() {
    }

    private static BlockEntityType<? extends RotaryHeaterBlockEntity> heaterType() {
        return HEATER_BE.get();
    }

    private static BlockEntityType<? extends RotaryFrictionHeaterBlockEntity> frictionHeaterType() {
        return FRICTION_HEATER_BE.get();
    }

    private static BlockEntityType<? extends RotaryIgniterBlockEntity> igniterType() {
        return IGNITER_BE.get();
    }

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.of().strength(3.0F).noOcclusion();
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HEATER_BE.get(),
                (be, side) -> be.getItemHandler(side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FRICTION_HEATER_BE.get(),
                (be, side) -> be.getItemHandler(side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, IGNITER_BE.get(),
                (be, side) -> be.getItemHandler(side));
    }

    public static void registerStressImpacts() {
        BlockStressValues.IMPACTS.register(HEATER.get(), () -> RotaryMath.stressBase(RotaryProfiles.HEATER));
        BlockStressValues.IMPACTS.register(FRICTION_HEATER.get(),
                () -> RotaryMath.stressBase(RotaryProfiles.FRICTION_HEATER));
        BlockStressValues.IMPACTS.register(IGNITER.get(), () -> RotaryMath.stressBase(RotaryProfiles.IGNITER));
    }
}
