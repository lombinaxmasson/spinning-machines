package com.rotarycraft.addon.rotary.agriculture;

import com.rotarycraft.addon.common.heat.RotaryHeat;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.common.machine.MachineInventory;
import com.rotarycraft.addon.common.machine.MachineSideConfig;
import com.rotarycraft.addon.common.machine.MachineSides;
import com.rotarycraft.addon.common.machine.RotaryItemFluidAccess;
import com.rotarycraft.addon.common.machine.RotaryMenuHolder;
import com.rotarycraft.addon.common.machine.RotaryProcessBlockEntity;
import com.rotarycraft.addon.common.recipe.RotaryProcessingRecipe;
import com.rotarycraft.addon.rotary.machine.RotaryMachines;
import com.rotarycraft.addon.rotary.machine.RotaryProfiles;
import com.rotarycraft.addon.rotary.material.RotaryMaterials;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

public class ComposterBlockEntity extends RotaryProcessBlockEntity
        implements RotaryItemFluidAccess, RotaryMenuHolder {

    public static final int COMPOSTABLE_SLOT = 0;
    public static final int YEAST_SLOT = 1;
    public static final int OUTPUT_SLOT = 2;
    public static final int MIN_TEMPERATURE = 40;
    public static final int MAX_TEMPERATURE = 70;
    public static final int MAX_HEAT_TEMPERATURE = 100;
    private static final MachineSideConfig SIDES = MachineSideConfig.defaults(2, 1, 0, 0, true);

    private final MachineInventory inventory = new MachineInventory(2, 1, this::setChanged) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == YEAST_SLOT) {
                return stack.is(RotaryMaterials.YEAST.get());
            }
            if (slot == COMPOSTABLE_SLOT) {
                return ComposterBlockEntity.this.findRecipe(stack) != null;
            }
            return super.isItemValid(slot, stack);
        }
    };

    private int temperatureCelsius = RotaryHeat.AMBIENT_CELSIUS;
    private RecipeManager recipeManager;
    private List<RecipeHolder<RotaryProcessingRecipe>> recipes = List.of();
    private int recipeRefresh;
    private RotaryProcessingRecipe recipe;
    private Status status = Status.NO_RECIPE;

    private enum Status {
        NO_RECIPE("no_recipe", ChatFormatting.DARK_GRAY),
        NEEDS_HEAT("needs_heat", ChatFormatting.RED),
        TOO_HOT("too_hot", ChatFormatting.RED),
        NEEDS_YEAST("needs_yeast", ChatFormatting.RED),
        OUTPUT_FULL("output_full", ChatFormatting.GOLD),
        WORKING("working", ChatFormatting.GREEN);

        private final String translationKey;
        private final ChatFormatting color;

        Status(String key, ChatFormatting color) {
            this.translationKey = "createrotary.goggles." + key;
            this.color = color;
        }
    }

    public ComposterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.COMPOSTER;
    }

    public int temperatureCelsius() {
        return this.temperatureCelsius;
    }

    public Component processingStatus() {
        Component message = this.status == Status.WORKING
                ? Component.translatable(this.status.translationKey, Math.round(this.progressPercent() * 100.0F))
                : Component.translatable(this.status.translationKey);
        return message.copy().withStyle(this.status.color);
    }

    @Override
    public IItemHandler menuInventory() {
        return this.inventory;
    }

    @Override
    public int menuInputSlots() {
        return 2;
    }

    @Override
    public int menuOutputSlots() {
        return 1;
    }

    @Override
    public String menuKind() {
        return "composter";
    }

    @Override
    public int menuValue(int index) {
        return switch (index) {
            case 0 -> Math.round(this.progressPercent() * 100.0F);
            case 1 -> this.temperatureCelsius;
            case 2 -> this.inventory.getStackInSlot(YEAST_SLOT).getCount();
            default -> this.isWorkingNow() ? 1 : 0;
        };
    }

    @Override
    public BlockPos menuPos() {
        return this.worldPosition;
    }

    @Override
    public Component menuTitle() {
        return this.getBlockState().getBlock().getName();
    }

    @Override
    public IItemHandler getItemHandler(Direction side) {
        Direction facing = this.getBlockState().getValue(DirectionalKineticBlock.FACING);
        return MachineSides.items(facing, side, this.inventory, SIDES);
    }

    @Override
    public IFluidHandler getFluidHandler(Direction side) {
        return null;
    }

    @Override
    protected void processServerTick() {
        if (this.level == null) {
            return;
        }
        this.updateTemperature();
        RecipeManager manager = this.level.getRecipeManager();
        if (manager != this.recipeManager || --this.recipeRefresh <= 0) {
            this.refreshRecipes(manager);
        }
        Status previous = this.status;
        this.status = this.checkStatus();
        if (previous != this.status) {
            this.setChanged();
            this.sendData();
        }
        super.processServerTick();
    }

    @Override
    protected boolean canProcess() {
        return this.status == Status.WORKING;
    }

    @Override
    protected float processDuration() {
        return 100.0F;
    }

    @Override
    protected float progressPerTick() {
        return 1.0F + Math.max(0, this.temperatureCelsius - MIN_TEMPERATURE) / 8.0F;
    }

    @Override
    protected boolean processOnce() {
        if (this.recipe == null) {
            return false;
        }
        List<ItemStack> results = this.recipe.rollResults(this.level.getRandom());
        if (!this.inventory.canFitOutputs(results)) {
            return false;
        }
        this.inventory.consumeInput(COMPOSTABLE_SLOT, 1);
        for (ItemStack result : results) {
            this.inventory.addOutput(result);
        }
        int safeTemperature = Mth.clamp(this.temperatureCelsius, MIN_TEMPERATURE, MAX_TEMPERATURE);
        if (this.level.getRandom().nextInt(75 - safeTemperature) == 0) {
            this.inventory.consumeInput(YEAST_SLOT, 1);
        }
        this.setChanged();
        this.recipeRefresh = 0;
        return true;
    }

    private void updateTemperature() {
        int ambient = RotaryHeat.AMBIENT_CELSIUS;
        int external = RotaryHeat.scan(this.level, this.worldPosition).temperatureCelsius();
        int target = external > ambient ? Mth.clamp(10 + external / 6, 20, MAX_HEAT_TEMPERATURE) : ambient;
        if (this.adjacent(Blocks.FIRE)) {
            target = 60;
        }
        if (this.adjacent(Blocks.LAVA)) {
            target = 90;
        }
        if (this.adjacent(Blocks.WATER)) {
            target -= 5;
        }
        if (this.adjacent(Blocks.ICE) || this.adjacent(Blocks.PACKED_ICE) || this.adjacent(Blocks.BLUE_ICE)) {
            target -= 15;
        }
        target = Mth.clamp(target, 0, MAX_HEAT_TEMPERATURE);
        int temperature = RotaryHeat.approach(this.temperatureCelsius, target);
        if (temperature != this.temperatureCelsius) {
            this.temperatureCelsius = temperature;
            this.setChanged();
        }
    }

    private boolean adjacent(net.minecraft.world.level.block.Block block) {
        for (Direction direction : Direction.values()) {
            if (this.level.getBlockState(this.worldPosition.relative(direction)).is(block)) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private void refreshRecipes(RecipeManager manager) {
        this.recipeRefresh = 20;
        this.recipeManager = manager;
        RecipeType<RotaryProcessingRecipe> type =
                (RecipeType<RotaryProcessingRecipe>) (RecipeType<?>) RotaryMachines.COMPOSTING.rawType();
        this.recipes = manager.getAllRecipesFor(type);
    }

    private RotaryProcessingRecipe findRecipe(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        if (this.recipes.isEmpty() && this.level != null) {
            this.refreshRecipes(this.level.getRecipeManager());
        }
        for (RecipeHolder<RotaryProcessingRecipe> holder : this.recipes) {
            RotaryProcessingRecipe candidate = holder.value();
            if (!candidate.getIngredients().isEmpty() && candidate.getIngredients().get(0).test(stack)) {
                return candidate;
            }
        }
        return null;
    }

    private Status checkStatus() {
        this.recipe = this.findRecipe(this.inventory.getStackInSlot(COMPOSTABLE_SLOT));
        if (this.recipe == null) {
            return Status.NO_RECIPE;
        }
        if (!this.inventory.getStackInSlot(YEAST_SLOT).is(RotaryMaterials.YEAST.get())) {
            return Status.NEEDS_YEAST;
        }
        if (this.temperatureCelsius < MIN_TEMPERATURE) {
            return Status.NEEDS_HEAT;
        }
        if (this.temperatureCelsius > MAX_TEMPERATURE) {
            return Status.TOO_HOT;
        }
        if (!this.inventory.canFitOutputs(this.recipe.rollResults(this.level.getRandom()))) {
            return Status.OUTPUT_FULL;
        }
        return Status.WORKING;
    }

    public boolean tryInsertItem(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) {
            return false;
        }
        int slot = held.is(RotaryMaterials.YEAST.get()) ? YEAST_SLOT
                : this.findRecipe(held) != null ? COMPOSTABLE_SLOT : -1;
        if (slot < 0) {
            return false;
        }
        if (this.level == null || this.level.isClientSide) {
            return true;
        }
        ItemStack existing = this.inventory.getStackInSlot(slot);
        if (!existing.isEmpty() && !ItemStack.isSameItemSameComponents(existing, held)) {
            return false;
        }
        int limit = Math.min(this.inventory.getSlotLimit(slot), held.getMaxStackSize());
        int space = limit - existing.getCount();
        if (space <= 0) {
            return false;
        }
        int move = Math.min(held.getCount(), space);
        ItemStack toInsert = held.copyWithCount(move);
        if (!this.inventory.insertItem(slot, toInsert, true).isEmpty()) {
            return false;
        }
        this.inventory.insertItem(slot, toInsert, false);
        if (!player.getAbilities().instabuild) {
            held.shrink(move);
        }
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Inventory", this.inventory.serializeNBT(registries));
        tag.putInt("Temperature", this.temperatureCelsius);
        tag.putInt("ProcessingStatus", this.status.ordinal());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Inventory")) {
            this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        this.temperatureCelsius = tag.contains("Temperature")
                ? tag.getInt("Temperature") : RotaryHeat.AMBIENT_CELSIUS;
        int savedStatus = tag.getInt("ProcessingStatus");
        this.status = savedStatus >= 0 && savedStatus < Status.values().length
                ? Status.values()[savedStatus] : Status.NO_RECIPE;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        this.addStatusTooltip(tooltip::add);
        return true;
    }

    public void addStatusTooltip(Consumer<Component> tooltip) {
        tooltip.accept(Component.translatable("createrotary.goggles.composter_temperature",
                        this.temperatureCelsius, MIN_TEMPERATURE, MAX_TEMPERATURE)
                .withStyle(this.temperatureCelsius >= MIN_TEMPERATURE && this.temperatureCelsius <= MAX_TEMPERATURE
                        ? ChatFormatting.GREEN : ChatFormatting.RED));
        tooltip.accept(this.processingStatus());
        this.addPausedProgress(tooltip);
        ItemStack yeast = this.inventory.getStackInSlot(YEAST_SLOT);
        tooltip.accept(Component.translatable("createrotary.goggles.yeast_count", yeast.getCount())
                .withStyle(yeast.isEmpty() ? ChatFormatting.RED : ChatFormatting.GRAY));
    }
}
