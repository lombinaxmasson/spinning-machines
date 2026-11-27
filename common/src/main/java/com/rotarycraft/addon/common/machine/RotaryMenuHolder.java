package com.rotarycraft.addon.common.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.items.IItemHandler;

public interface RotaryMenuHolder extends MenuProvider {

    IItemHandler menuInventory();

    int menuInputSlots();

    int menuOutputSlots();

    String menuKind();

    int menuValue(int index);

    BlockPos menuPos();

    Component menuTitle();

    @Override
    default Component getDisplayName() {
        return this.menuTitle();
    }

    @Override
    default AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new RotaryMachineMenu(id, inventory, this.menuPos(), this);
    }
}
