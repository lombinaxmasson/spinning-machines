package com.rotarycraft.addon.rotary.menu;

import com.rotarycraft.addon.common.machine.RotaryMachineMenu;
import com.rotarycraft.addon.common.machine.RotaryMenuHolder;
import com.rotarycraft.addon.rotary.RotaryAddon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class RotaryMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, RotaryAddon.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<RotaryMachineMenu>> MACHINE =
            MENUS.register("machine", () -> IMenuTypeExtension.create((id, inventory, buffer) -> {
                BlockPos pos = buffer.readBlockPos();
                RotaryMenuHolder holder = inventory.player.level().getBlockEntity(pos)
                        instanceof RotaryMenuHolder menuHolder ? menuHolder : null;
                return new RotaryMachineMenu(id, inventory, pos, holder);
            }));

    private RotaryMenus() {
    }

    public static void register(IEventBus modBus) {
        MENUS.register(modBus);
    }
}
