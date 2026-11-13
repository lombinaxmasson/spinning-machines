package com.rotarycraft.addon.rotary.power;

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

public final class RotaryPower {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, RotaryAddon.MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, RotaryAddon.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RotaryAddon.MOD_ID);

    public static final DeferredHolder<Block, RotaryFeMotorBlock> FE_MOTOR = BLOCKS.register("fe_motor",
            () -> new RotaryFeMotorBlock(properties()));
    public static final DeferredHolder<Item, BlockItem> FE_MOTOR_ITEM = ITEMS.register("fe_motor",
            () -> new BlockItem(FE_MOTOR.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RotaryFeMotorBlockEntity>> FE_MOTOR_BE =
            BLOCK_ENTITIES.register("fe_motor", () -> BlockEntityType.Builder
                    .of((pos, state) -> new RotaryFeMotorBlockEntity(RotaryPower.FE_MOTOR_BE.get(), pos, state),
                            FE_MOTOR.get())
                    .build(null));

    public static final DeferredHolder<Block, RotaryFeGeneratorBlock> FE_GENERATOR = BLOCKS.register("fe_generator",
            () -> new RotaryFeGeneratorBlock(properties()));
    public static final DeferredHolder<Item, BlockItem> FE_GENERATOR_ITEM = ITEMS.register("fe_generator",
            () -> new BlockItem(FE_GENERATOR.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RotaryFeGeneratorBlockEntity>> FE_GENERATOR_BE =
            BLOCK_ENTITIES.register("fe_generator", () -> BlockEntityType.Builder
                    .of((pos, state) -> new RotaryFeGeneratorBlockEntity(RotaryPower.FE_GENERATOR_BE.get(), pos, state),
                            FE_GENERATOR.get())
                    .build(null));

    private RotaryPower() {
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
