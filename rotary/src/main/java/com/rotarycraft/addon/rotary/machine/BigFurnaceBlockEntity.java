package com.rotarycraft.addon.rotary.machine;

import com.rotarycraft.addon.common.heat.RotaryHeat;
import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.common.machine.MachineFluidHandler;
import com.rotarycraft.addon.common.machine.MachineInventory;
import com.rotarycraft.addon.common.machine.MachineSideConfig;
import com.rotarycraft.addon.common.machine.MachineSides;
import com.rotarycraft.addon.common.machine.RotaryItemFluidAccess;
import com.rotarycraft.addon.common.machine.RotaryMenuHolder;
import com.rotarycraft.addon.common.machine.RotaryProcessBlockEntity;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate.StressImpact;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;

public class BigFurnaceBlockEntity extends RotaryProcessBlockEntity
        implements RotaryItemFluidAccess, RotaryMenuHolder {

    public static final int INPUT_SLOTS = 18;
    public static final int OUTPUT_SLOTS = 18;
    public static final int SMELT_TEMPERATURE = 400;
    public static final int LAVA_CAPACITY = 8000;
    private static final int LAVA_TEMPERATURE = 600;
    private static final MachineSideConfig SIDES =
            MachineSideConfig.defaults(INPUT_SLOTS, OUTPUT_SLOTS, 1, 0, false);

    private final MachineInventory inventory = new MachineInventory(INPUT_SLOTS, OUTPUT_SLOTS, this::onInventoryChanged) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return super.isItemValid(slot, stack) && BigFurnaceBlockEntity.this.smeltingResult(stack) != null;
        }
    };
    private final FluidTank lavaTank = new FluidTank(LAVA_CAPACITY,
            stack -> stack.getFluid().isSame(Fluids.LAVA)) {
        @Override
        protected void onContentsChanged() {
            BigFurnaceBlockEntity.this.setChanged();
        }
    };
    private final IFluidHandler fluidHandler =
            new MachineFluidHandler(List.of(this.lavaTank), new FluidTank(0));

    private boolean canSmelt;
    private boolean outputBlocked;
    private int scanCooldown;
    private int temperatureCelsius = RotaryHeat.AMBIENT_CELSIUS;
    private int targetTemperatureCelsius = RotaryHeat.AMBIENT_CELSIUS;

    public BigFurnaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.BIG_FURNACE;
    }

    public int temperatureCelsius() {
        return this.temperatureCelsius;
    }

    public boolean isOutputBlocked() {
        return this.outputBlocked;
    }

    public int inputCount() {
        int count = 0;
        for (int i = 0; i < INPUT_SLOTS; i++) {
            if (!this.inventory.getStackInSlot(i).isEmpty()) {
                count++;
            }
        }
        return count;
    }

    public FluidTank lavaTank() {
        return this.lavaTank;
    }

    private int operationTicks() {
        if (this.temperatureCelsius >= 1000) {
            return 75;
        }
        if (this.temperatureCelsius >= 600) {
            return 150;
        }
        return 200;
    }

    private void onInventoryChanged() {
        this.scanCooldown = 0;
        this.setChanged();
    }

    @Override
    public IItemHandler menuInventory() {
        return this.inventory;
    }

    @Override
    public int menuInputSlots() {
        return INPUT_SLOTS;
    }

    @Override
    public int menuOutputSlots() {
        return OUTPUT_SLOTS;
    }

    @Override
    public String menuKind() {
        return "big_furnace";
    }

    @Override
    public int menuValue(int index) {
        return switch (index) {
            case 0 -> Math.round(this.progressPercent() * 100.0F);
            case 1 -> this.temperatureCelsius;
            case 2 -> this.isWorkingNow() ? 1 : 0;
            default -> SMELT_TEMPERATURE;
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

    public IItemHandler getItemHandler(Direction side) {
        Direction facing = this.getBlockState().getValue(DirectionalKineticBlock.FACING);
        return MachineSides.items(facing, side, this.inventory, SIDES);
    }

    public IFluidHandler getFluidHandler(Direction side) {
        Direction facing = this.getBlockState().getValue(DirectionalKineticBlock.FACING);
        return MachineSides.fluids(facing, side, (MachineFluidHandler) this.fluidHandler, SIDES);
    }

    @Override
    protected void processServerTick() {
        RotaryHeat.Info heat = RotaryHeat.scan(this.level, this.worldPosition);
        this.targetTemperatureCelsius = heat.temperatureCelsius();
        if (!this.lavaTank.isEmpty()) {
            this.targetTemperatureCelsius = Math.max(this.targetTemperatureCelsius, LAVA_TEMPERATURE);
            if (this.level.getGameTime() % 20L == 0L) {
                this.lavaTank.drain(15, IFluidHandler.FluidAction.EXECUTE);
            }
        }
        int temperature = RotaryHeat.approach(this.temperatureCelsius, this.targetTemperatureCelsius);
        if (temperature != this.temperatureCelsius) {
            this.temperatureCelsius = temperature;
            this.setChanged();
        }

        this.refreshSmeltingState();
        super.processServerTick();
        if (this.scanCooldown == 0) {
            this.refreshSmeltingState();
            this.setWorking(this.canProcess());
        }
    }

    @Override
    protected boolean canProcess() {
        return this.canSmelt && this.temperatureCelsius >= SMELT_TEMPERATURE && this.hasPower();
    }

    @Override
    protected float processDuration() {
        return this.operationTicks();
    }

    @Override
    protected boolean processOnce() {
        return this.smeltAll();
    }

    private boolean hasPower() {
        float speed = Math.abs(this.getTheoreticalSpeed());
        if (speed < 1.0E-4F) {
            return false;
        }
        if (StressImpact.isEnabled()) {
            float needed = RotaryMath.stressBase(this.profile()) * speed;
            float own = this.lastStressApplied * speed;
            if (this.capacity + 1.0E-3F < this.stress - own + needed) {
                return false;
            }
        }
        return true;
    }

    private void refreshSmeltingState() {
        if (--this.scanCooldown > 0) {
            return;
        }
        this.scanCooldown = 10;
        this.canSmelt = false;
        this.outputBlocked = false;
        for (int i = 0; i < INPUT_SLOTS; i++) {
            ItemStack result = this.smeltingResult(this.inventory.getStackInSlot(i));
            if (result == null) {
                continue;
            }
            if (this.canFit(INPUT_SLOTS + i, result)) {
                this.canSmelt = true;
                this.outputBlocked = false;
                return;
            }
            this.outputBlocked = true;
        }
    }

    private ItemStack smeltingResult(ItemStack input) {
        if (input.isEmpty() || this.level == null) {
            return null;
        }
        return this.level.getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(input), this.level)
                .map(holder -> holder.value().getResultItem(this.level.registryAccess()))
                .filter(stack -> !stack.isEmpty())
                .orElse(null);
    }

    private boolean smeltAll() {
        boolean any = false;
        for (int i = 0; i < INPUT_SLOTS; i++) {
            ItemStack input = this.inventory.getStackInSlot(i);
            ItemStack result = this.smeltingResult(input);
            if (result == null) {
                continue;
            }
            int outputSlot = INPUT_SLOTS + i;
            if (!this.canFit(outputSlot, result)) {
                continue;
            }
            this.inventory.consumeInput(i, 1);
            this.addToOutput(outputSlot, result);
            any = true;
        }
        if (any) {
            this.setChanged();
            this.sendData();
        }
        return any;
    }

    private boolean canFit(int slot, ItemStack result) {
        ItemStack existing = this.inventory.getStackInSlot(slot);
        if (existing.isEmpty()) {
            return result.getCount() <= this.inventory.getSlotLimit(slot);
        }
        if (!ItemStack.isSameItemSameComponents(existing, result)) {
            return false;
        }
        int space = Math.min(this.inventory.getSlotLimit(slot), existing.getMaxStackSize())
                - existing.getCount();
        return space >= result.getCount();
    }

    private void addToOutput(int slot, ItemStack result) {
        ItemStack existing = this.inventory.getStackInSlot(slot);
        if (existing.isEmpty()) {
            this.inventory.setStackInSlot(slot, result.copy());
        } else {
            existing.grow(result.getCount());
            this.inventory.setStackInSlot(slot, existing);
        }
    }

    public ItemInteractionResult tryInsertItem(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (this.level == null || this.level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        for (int i = 0; i < INPUT_SLOTS; i++) {
            ItemStack existing = this.inventory.getStackInSlot(i);
            if (!existing.isEmpty() && !ItemStack.isSameItemSameComponents(existing, held)) {
                continue;
            }
            int limit = Math.min(this.inventory.getSlotLimit(i), held.getMaxStackSize());
            int space = limit - existing.getCount();
            if (space <= 0) {
                continue;
            }
            int move = Math.min(held.getCount(), space);
            ItemStack toInsert = held.copyWithCount(move);
            if (!this.inventory.insertItem(i, toInsert, true).isEmpty()) {
                continue;
            }
            this.inventory.insertItem(i, toInsert, false);
            if (!player.getAbilities().instabuild) {
                held.shrink(move);
            }
            return ItemInteractionResult.SUCCESS;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    public boolean tryExtractOutput(Player player) {
        for (int i = INPUT_SLOTS; i < INPUT_SLOTS + OUTPUT_SLOTS; i++) {
            ItemStack output = this.inventory.getStackInSlot(i);
            if (output.isEmpty()) {
                continue;
            }
            ItemStack extracted = this.inventory.extractItem(i, output.getCount(), false);
            if (!player.getInventory().add(extracted)) {
                player.drop(extracted, false);
            }
            return true;
        }
        return false;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Inventory", this.inventory.serializeNBT(registries));
        CompoundTag lavaTag = new CompoundTag();
        this.lavaTank.writeToNBT(registries, lavaTag);
        tag.put("LavaTank", lavaTag);
        tag.putInt("Temperature", this.temperatureCelsius);
        tag.putBoolean("OutputBlocked", this.outputBlocked);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Inventory")) {
            this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        if (tag.contains("LavaTank")) {
            this.lavaTank.readFromNBT(registries, tag.getCompound("LavaTank"));
        }
        this.temperatureCelsius = tag.contains("Temperature")
                ? tag.getInt("Temperature") : RotaryHeat.AMBIENT_CELSIUS;
        this.outputBlocked = tag.getBoolean("OutputBlocked");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.translatable("createrotary.goggles.temperature",
                        this.temperatureCelsius, SMELT_TEMPERATURE)
                .withStyle(this.temperatureCelsius >= SMELT_TEMPERATURE
                        ? ChatFormatting.GRAY : ChatFormatting.RED));
        tooltip.add(Component.literal(String.format(Locale.ROOT, "Items: %d / %d", this.inputCount(), INPUT_SLOTS))
                .withStyle(ChatFormatting.DARK_GRAY));
        if (this.isWorkingNow()) {
            tooltip.add(Component.translatable("createrotary.goggles.working",
                            Math.round(this.progressPercent() * 100.0F))
                    .withStyle(ChatFormatting.GREEN));
        } else if (this.isOutputBlocked()) {
            tooltip.add(Component.translatable("createrotary.goggles.output_full")
                    .withStyle(ChatFormatting.GOLD));
        }
        if (!this.lavaTank.isEmpty()) {
            tooltip.add(Component.translatable("createrotary.goggles.input_tank",
                            this.lavaTank.getFluid().getHoverName(), this.lavaTank.getFluidAmount(),
                            this.lavaTank.getCapacity())
                    .withStyle(ChatFormatting.GOLD));
        }
        this.addPausedProgress(tooltip::add);
        return added;
    }
}
