package com.rotarycraft.addon.common.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class RotaryMachineMenu extends AbstractContainerMenu {

    private static final int SLOT_SIZE = 18;
    private static final int MARGIN = 8;
    private static MenuType<?> menuType;

    public static void setMenuType(MenuType<?> type) {
        menuType = type;
    }

    private final BlockPos pos;
    private final RotaryMenuHolder holder;
    private final IItemHandler handler;
    private final int inputSlots;
    private final int outputSlots;
    private final int machineSlots;
    private final String kind;
    private final boolean clientSide;
    private final int[] clientData = new int[4];
    private final int statusY;
    private final int playerInventoryY;
    private final int menuHeight;
    private final ContainerData data;

    public RotaryMachineMenu(int id, Inventory inventory, BlockPos pos, RotaryMenuHolder holder) {
        super(menuType, id);
        this.pos = pos;
        this.holder = holder;
        this.clientSide = inventory.player.level().isClientSide;
        if (holder != null) {
            this.handler = holder.menuInventory();
            this.inputSlots = holder.menuInputSlots();
            this.outputSlots = holder.menuOutputSlots();
            this.kind = holder.menuKind();
        } else {
            this.handler = new ItemStackHandler(0);
            this.inputSlots = 0;
            this.outputSlots = 0;
            this.kind = "machine";
        }
        this.machineSlots = this.inputSlots + this.outputSlots;

        int inputRows = this.inputSlots == 0 ? 0 : (this.inputSlots + 8) / 9;
        int outputRows = this.outputSlots == 0 ? 0 : (this.outputSlots + 8) / 9;
        int machineRows = inputRows + (outputRows > 0 ? 1 + outputRows : 0);
        int machineBottom = 18 + machineRows * SLOT_SIZE;
        this.statusY = machineBottom + 4;
        this.playerInventoryY = this.statusY + 4 * 10 + 4;
        this.menuHeight = this.playerInventoryY + 82 + 6;

        for (int i = 0; i < this.inputSlots; i++) {
            this.addSlot(this.machineSlot(i, MARGIN + (i % 9) * SLOT_SIZE, 18 + (i / 9) * SLOT_SIZE));
        }
        int outputStartY = 18 + inputRows * SLOT_SIZE + (outputRows > 0 ? SLOT_SIZE : 0);
        for (int i = 0; i < this.outputSlots; i++) {
            this.addSlot(this.machineSlot(this.inputSlots + i,
                    MARGIN + (i % 9) * SLOT_SIZE, outputStartY + (i / 9) * SLOT_SIZE));
        }
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(inventory, column + row * 9 + 9,
                        MARGIN + column * SLOT_SIZE, this.playerInventoryY + row * SLOT_SIZE));
            }
        }
        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(inventory, column,
                    MARGIN + column * SLOT_SIZE, this.playerInventoryY + 58));
        }

        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                if (RotaryMachineMenu.this.clientSide || RotaryMachineMenu.this.holder == null) {
                    return RotaryMachineMenu.this.clientData[index];
                }
                return RotaryMachineMenu.this.holder.menuValue(index);
            }

            @Override
            public void set(int index, int value) {
                RotaryMachineMenu.this.clientData[index] = value;
            }

            @Override
            public int getCount() {
                return 4;
            }
        };
        this.addDataSlots(this.data);
    }

    private Slot machineSlot(int index, int x, int y) {
        if (this.handler instanceof MachineInventory machineInventory) {
            return new RotaryMenuSlot(machineInventory, index, x, y);
        }
        return new SlotItemHandler(this.handler, index, x, y);
    }

    public int menuHeight() {
        return this.menuHeight;
    }

    public int statusY() {
        return this.statusY;
    }

    public int playerInventoryY() {
        return this.playerInventoryY;
    }

    public Component menuTitle() {
        return this.holder != null
                ? this.holder.menuTitle()
                : Component.translatable("createrotary.menu.machine");
    }

    public Component valueLabel(int index) {
        int value = this.data.get(index);
        if (this.kind.equals("fertilizer")) {
            return switch (index) {
                case 0 -> Component.translatable("createrotary.menu.value.range", value);
                case 1 -> Component.translatable("createrotary.menu.value.water", value);
                case 2 -> Component.translatable("createrotary.menu.value.fertilizer", value);
                default -> workingLabel(value);
            };
        }
        if (this.kind.equals("composter")) {
            return switch (index) {
                case 0 -> Component.translatable("createrotary.menu.value.progress", value);
                case 1 -> Component.translatable("createrotary.menu.value.temperature", value);
                case 2 -> Component.translatable("createrotary.menu.value.yeast", value);
                default -> workingLabel(value);
            };
        }
        return switch (index) {
            case 0 -> Component.translatable("createrotary.menu.value.progress", value);
            case 1 -> Component.translatable("createrotary.menu.value.temperature", value);
            case 2 -> workingLabel(value);
            default -> Component.translatable("createrotary.menu.value.required", value);
        };
    }

    private static Component workingLabel(int value) {
        return Component.translatable(value == 1
                ? "createrotary.menu.value.working" : "createrotary.menu.value.idle");
    }

    @Override
    public boolean stillValid(Player player) {
        if (!(player.level().getBlockEntity(this.pos) instanceof RotaryMenuHolder)) {
            return false;
        }
        return player.distanceToSqr(this.pos.getX() + 0.5D, this.pos.getY() + 0.5D,
                this.pos.getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return result;
        }
        ItemStack stack = slot.getItem();
        result = stack.copy();
        if (index < this.machineSlots) {
            if (!this.moveItemStackTo(stack, this.machineSlots, this.machineSlots + 36, true)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stack, 0, this.inputSlots, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == result.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return result;
    }
}
