package com.rotarycraft.addon.rotary.client;

import com.rotarycraft.addon.common.machine.RotaryMachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class RotaryMachineScreen extends AbstractContainerScreen<RotaryMachineMenu> {

    public RotaryMachineScreen(RotaryMachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = menu.menuHeight();
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        graphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFFC6C6C6);
        graphics.fill(x, y, x + this.imageWidth, y + 1, 0xFF000000);
        graphics.fill(x, y + this.imageHeight - 1, x + this.imageWidth, y + this.imageHeight, 0xFF000000);
        graphics.fill(x, y, x + 1, y + this.imageHeight, 0xFF000000);
        graphics.fill(x + this.imageWidth - 1, y, x + this.imageWidth, y + this.imageHeight, 0xFF000000);
        for (Slot slot : this.menu.slots) {
            int slotX = x + slot.x - 1;
            int slotY = y + slot.y - 1;
            graphics.fill(slotX, slotY, slotX + 18, slotY + 18, 0xFF8B8B8B);
            graphics.fill(slotX + 1, slotY + 1, slotX + 17, slotY + 17, 0xFF373737);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, 8, 6, 0x404040, false);
        for (int i = 0; i < 4; i++) {
            graphics.drawString(this.font, this.menu.valueLabel(i), 8, this.menu.statusY() + i * 10,
                    0x404040, false);
        }
        graphics.drawString(this.font, Component.translatable("container.inventory"), 8,
                this.menu.playerInventoryY() - 10, 0x404040, false);
    }
}
