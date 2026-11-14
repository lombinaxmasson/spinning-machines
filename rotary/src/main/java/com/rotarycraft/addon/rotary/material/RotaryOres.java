package com.rotarycraft.addon.rotary.material;

import com.rotarycraft.addon.rotary.RotaryAddon;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class RotaryOres {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, RotaryAddon.MOD_ID);

    public static final List<OreKind> KINDS;

    static {
        List<OreKind> kinds = new ArrayList<>();
        kinds.add(register("coal"));
        kinds.add(register("iron"));
        kinds.add(register("gold"));
        kinds.add(register("copper"));
        kinds.add(register("redstone"));
        kinds.add(register("lapis"));
        kinds.add(register("diamond"));
        kinds.add(register("emerald"));
        kinds.add(register("quartz"));
        kinds.add(register("zinc"));
        KINDS = List.copyOf(kinds);
    }

    private RotaryOres() {
    }

    private static OreKind register(String id) {
        return new OreKind(id,
                ITEMS.register(id + "_dust", () -> new Item(new Item.Properties())),
                ITEMS.register(id + "_slurry", () -> new Item(new Item.Properties())),
                ITEMS.register(id + "_solution", () -> new Item(new Item.Properties())),
                ITEMS.register(id + "_crystal", () -> new Item(new Item.Properties())));
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }

    public record OreKind(String id, DeferredHolder<Item, Item> dust,
                          DeferredHolder<Item, Item> slurry, DeferredHolder<Item, Item> solution,
                          DeferredHolder<Item, Item> crystal) {

        public List<DeferredHolder<Item, Item>> products() {
            return List.of(this.dust, this.slurry, this.solution, this.crystal);
        }
    }
}
