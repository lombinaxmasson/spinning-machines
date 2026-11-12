package com.rotarycraft.addon.rotary.agriculture;

import com.rotarycraft.addon.rotary.RotaryAddon;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class RotaryAgriculture {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, RotaryAddon.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, RotaryAddon.MOD_ID);

    public static final DeferredHolder<Block, CanolaCropBlock> CANOLA = BLOCKS.register("canola",
            () -> new CanolaCropBlock(BlockBehaviour.Properties.of()
                    .noCollission()
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.CROP)
                    .pushReaction(PushReaction.DESTROY)));

    public static final DeferredHolder<Item, BlockItem> CANOLA_SEEDS = ITEMS.register("canola_seeds",
            () -> new BlockItem(CANOLA.get(), new Item.Properties()) {
                @Override
                public String getDescriptionId() {
                    return "item.createrotary.canola_seeds";
                }
            });

    public static final DeferredHolder<Item, Item> CANOLA_HUSKS = ITEMS.register("canola_husks",
            () -> new Item(new Item.Properties()));

    private RotaryAgriculture() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
    }
}
