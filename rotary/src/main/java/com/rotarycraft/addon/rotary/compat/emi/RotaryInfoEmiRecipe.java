package com.rotarycraft.addon.rotary.compat.emi;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class RotaryInfoEmiRecipe extends BasicEmiRecipe {

    private final List<EmiStack> displays;
    private final List<Component> lines;

    public RotaryInfoEmiRecipe(EmiRecipeCategory category, ResourceLocation id,
                               List<EmiStack> displays, List<Component> lines) {
        super(category, id, 160, 120);
        this.displays = List.copyOf(displays);
        this.lines = List.copyOf(lines);
        this.outputs.addAll(this.displays);
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        for (int i = 0; i < this.displays.size(); i++) {
            widgets.addSlot(this.displays.get(i), 8 + (i % 6) * 18, 16 + (i / 6) * 18);
        }
        int y = 16 + ((this.displays.size() + 5) / 6) * 18 + 4;
        for (Component line : this.lines) {
            widgets.addText(line, 8, y, 0x404040, false);
            y += 11;
        }
    }
}
