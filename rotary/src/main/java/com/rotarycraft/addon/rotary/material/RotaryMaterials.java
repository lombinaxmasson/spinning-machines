package com.rotarycraft.addon.rotary.material;

import com.rotarycraft.addon.rotary.RotaryAddon;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class RotaryMaterials {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, RotaryAddon.MOD_ID);

    public static final DeferredHolder<Item, Item> HSLA_STEEL_INGOT =
            ITEMS.register("hsla_steel_ingot", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BASE_PANEL =
            ITEMS.register("base_panel", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> STEEL_GEAR =
            ITEMS.register("steel_gear", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> ANTHRACITE =
            ITEMS.register("anthracite", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> DRY_ICE =
            ITEMS.register("dry_ice", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> YEAST =
            ITEMS.register("yeast", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> COMPOST =
            ITEMS.register("compost", () -> new CompostItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> SALT =
            ITEMS.register("salt", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BEDROCK_DUST =
            ITEMS.register("bedrock_dust", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BEDROCK_INGOT =
            ITEMS.register("bedrock_ingot", () -> new Item(new Item.Properties()));

    private RotaryMaterials() {
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
