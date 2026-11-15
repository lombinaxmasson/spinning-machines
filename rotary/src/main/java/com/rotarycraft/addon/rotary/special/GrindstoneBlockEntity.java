package com.rotarycraft.addon.rotary.special;

import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.common.machine.MachineFluidHandler;
import com.rotarycraft.addon.common.machine.MachineInventory;
import com.rotarycraft.addon.common.machine.MachineIoMode;
import com.rotarycraft.addon.common.machine.MachineSideConfig;
import com.rotarycraft.addon.common.machine.MachineSides;
import com.rotarycraft.addon.common.machine.RotaryItemFluidAccess;
import com.rotarycraft.addon.common.machine.RotaryProcessBlockEntity;
import com.rotarycraft.addon.rotary.machine.RotaryProfiles;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate.StressImpact;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;

public class GrindstoneBlockEntity extends RotaryProcessBlockEntity implements RotaryItemFluidAccess {

    public static final int WATER_CAPACITY = 1000;
    public static final int WATER_PER_REPAIR = 100;
    private static final MachineSideConfig SIDES = MachineSideConfig.defaults(1, 1, 1, 0, false);

    private final MachineInventory inventory = new MachineInventory(1, 1, this::setChanged) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && isRepairable(stack) && stack.getDamageValue() > 0
                    && super.isItemValid(slot, stack);
        }
    };
    private final FluidTank waterTank = new FluidTank(WATER_CAPACITY,
            stack -> stack.getFluid().isSame(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            GrindstoneBlockEntity.this.setChanged();
        }
    };
    private final IFluidHandler fluidHandler =
            new MachineFluidHandler(List.of(this.waterTank), List.of(MachineIoMode.INPUT));

    public GrindstoneBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected RotaryProfile profile() {
        return RotaryProfiles.GRINDSTONE;
    }

    public FluidTank waterTank() {
        return this.waterTank;
    }

    public ItemStack tool() {
        return this.inventory.getStackInSlot(0);
    }

    @Override
    public IItemHandler getItemHandler(Direction side) {
        Direction facing = this.getBlockState().getValue(DirectionalKineticBlock.FACING);
        return MachineSides.items(facing, side, this.inventory, SIDES);
    }

    @Override
    public IFluidHandler getFluidHandler(Direction side) {
        Direction facing = this.getBlockState().getValue(DirectionalKineticBlock.FACING);
        return MachineSides.fluids(facing, side, (MachineFluidHandler) this.fluidHandler, SIDES);
    }

    @Override
    protected boolean canProcess() {
        ItemStack stack = this.inventory.getStackInSlot(0);
        if (!isRepairable(stack) || stack.getDamageValue() <= 0
                || this.waterTank.getFluidAmount() < WATER_PER_REPAIR
                || !this.hasEnoughSpeed() || !this.hasTorqueHeadroom()) {
            return false;
        }
        if (stack.getDamageValue() == 1) {
            ItemStack repaired = stack.copy();
            repaired.setDamageValue(0);
            return this.inventory.canFitOutput(repaired);
        }
        return true;
    }

    @Override
    protected float processDuration() {
        return 20.0F;
    }

    @Override
    protected float progressPerTick() {
        float ratio = Math.abs(this.getSpeed()) / Math.max(1.0E-4F, this.requiredRpm());
        return Math.min(ratio, 8.0F);
    }

    @Override
    protected boolean processOnce() {
        ItemStack stack = this.inventory.getStackInSlot(0);
        if (!isRepairable(stack) || stack.getDamageValue() <= 0) {
            return false;
        }
        int damage = stack.getDamageValue();
        if (damage == 1) {
            ItemStack repaired = stack.copy();
            repaired.setDamageValue(0);
            if (!this.inventory.canFitOutput(repaired)) {
                return false;
            }
            this.inventory.consumeInput(0, 1);
            this.inventory.addOutput(repaired);
        } else {
            stack.setDamageValue(damage - 1);
            this.inventory.setStackInSlot(0, stack);
        }
        this.waterTank.drain(WATER_PER_REPAIR, IFluidHandler.FluidAction.EXECUTE);
        this.setChanged();
        return true;
    }

    private boolean hasTorqueHeadroom() {
        if (!StressImpact.isEnabled()) {
            return true;
        }
        float speed = Math.abs(this.getTheoreticalSpeed());
        if (speed < 1.0E-4F) {
            return false;
        }
        float needed = RotaryMath.stressBase(this.requiredTorqueNm(), this.requiredSpeedRadPerSec()) * speed;
        float own = this.lastStressApplied * speed;
        return this.capacity + 1.0E-3F >= this.stress - own + needed;
    }

    private static boolean isRepairable(ItemStack stack) {
        return !stack.isEmpty() && stack.isDamageableItem() && stack.has(DataComponents.TOOL);
    }

    public boolean tryInsertTool(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!isRepairable(held) || held.getDamageValue() <= 0) {
            return false;
        }
        if (this.level == null || this.level.isClientSide) {
            return true;
        }
        ItemStack existing = this.inventory.getStackInSlot(0);
        if (!existing.isEmpty()) {
            return false;
        }
        this.inventory.setStackInSlot(0, held.copyWithCount(1));
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        return true;
    }

    public boolean tryExtractOutput(Player player) {
        ItemStack output = this.inventory.getStackInSlot(1);
        if (output.isEmpty()) {
            return false;
        }
        ItemStack extracted = this.inventory.extractItem(1, output.getCount(), false);
        if (!player.getInventory().add(extracted)) {
            player.drop(extracted, false);
        }
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Inventory", this.inventory.serializeNBT(registries));
        CompoundTag waterTag = new CompoundTag();
        this.waterTank.writeToNBT(registries, waterTag);
        tag.put("WaterTank", waterTag);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Inventory")) {
            this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        if (tag.contains("WaterTank")) {
            this.waterTank.readFromNBT(registries, tag.getCompound("WaterTank"));
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        this.addStatusTooltip(tooltip::add);
        return added;
    }

    public void addStatusTooltip(Consumer<Component> tooltip) {
        ItemStack stack = this.inventory.getStackInSlot(0);
        if (stack.isEmpty()) {
            tooltip.accept(Component.translatable("createrotary.goggles.no_tool")
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tooltip.accept(Component.translatable("createrotary.goggles.tool_damage",
                            stack.getDamageValue(), stack.getMaxDamage())
                    .withStyle(ChatFormatting.GRAY));
        }
        if (this.waterTank.isEmpty()) {
            tooltip.accept(Component.translatable("createrotary.goggles.needs_water")
                    .withStyle(ChatFormatting.RED));
        } else {
            tooltip.accept(Component.translatable("createrotary.goggles.input_tank",
                            this.waterTank.getFluid().getHoverName(), this.waterTank.getFluidAmount(),
                            this.waterTank.getCapacity())
                    .withStyle(ChatFormatting.GRAY));
        }
        tooltip.accept(Component.translatable(this.isWorkingNow()
                        ? "createrotary.goggles.repairing" : "createrotary.goggles.idle")
                .withStyle(this.isWorkingNow() ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        this.addPausedProgress(tooltip);
    }
}
