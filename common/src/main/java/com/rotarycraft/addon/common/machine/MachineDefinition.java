package com.rotarycraft.addon.common.machine;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;

public record MachineDefinition(MachineSpec spec,
                                DeferredHolder<Block, RotaryProcessingBlock> block,
                                DeferredHolder<Item, BlockItem> item,
                                DeferredHolder<BlockEntityType<?>, BlockEntityType<RotaryProcessingBlockEntity>> blockEntity) {

    public ResourceLocation id() {
        return this.spec.id();
    }
}
